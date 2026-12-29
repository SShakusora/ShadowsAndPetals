package com.sshakusora.shadowsandpetals.common.block.curtain;

import com.sshakusora.shadowsandpetals.common.blockentity.curtain.CurtainBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * Resolves logical curtains and coordinates paired interaction, redstone, and
 * single-anchor animation clocks across all curtain sizes.
 */
record CurtainStructure(
        AbstractCurtainBlock block,
        BlockPos anchor,
        Direction facing,
        CurtainSide side,
        List<BlockPos> members
) {
    CurtainStructure {
        anchor = anchor.immutable();
        members = members.stream().map(BlockPos::immutable).toList();
    }

    static Optional<CurtainStructure> resolve(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof AbstractCurtainBlock curtain)) {
            return Optional.empty();
        }
        BlockPos anchor = curtain.anchorOf(pos, state);
        BlockState anchorState = level.getBlockState(anchor);
        if (!curtain.isValidStructure(level, anchor, anchorState)) {
            return Optional.empty();
        }
        return Optional.of(new CurtainStructure(
                curtain,
                anchor,
                anchorState.getValue(AbstractCurtainBlock.FACING),
                anchorState.getValue(AbstractCurtainBlock.SIDE),
                List.of(curtain.structurePositions(anchor, anchorState))
        ));
    }

    static CurtainSide sideForPlacement(
            Level level, BlockPos railPos, Direction facing, boolean sneaking
    ) {
        Direction leftDir = facing.getClockWise();
        Direction[] directions = {leftDir, leftDir.getOpposite()};
        Set<BlockPos> seenAnchors = new LinkedHashSet<>();
        for (Direction direction : directions) {
            for (int distance = 1; distance <= 2; distance++) {
                Optional<CurtainStructure> resolved = resolve(level, railPos.relative(direction, distance));
                if (resolved.isEmpty() || !seenAnchors.add(resolved.get().anchor())) {
                    continue;
                }
                CurtainStructure neighbour = resolved.get();
                if (neighbour.facing() != facing) {
                    continue;
                }
                if (sneaking) {
                    return neighbour.side();
                }
                return direction == leftDir ? CurtainSide.RIGHT : CurtainSide.LEFT;
            }
        }
        return CurtainSide.LEFT;
    }

    static boolean isPoweredPair(Level level, BlockPos pos, BlockState state) {
        Optional<CurtainStructure> current = resolve(level, pos);
        if (current.isEmpty()) {
            return state.getValue(AbstractCurtainBlock.POWERED) || level.hasNeighborSignal(pos);
        }
        CurtainStructure structure = current.get();
        if (structure.hasStoredPower(level) || structure.hasLiveRedstoneSignal(level)) {
            return true;
        }
        return findPartner(level, structure)
                .map(partner -> partner.hasStoredPower(level) || partner.hasLiveRedstoneSignal(level))
                .orElse(false);
    }

    static void setPowered(Level level, BlockPos pos, boolean powered) {
        resolve(level, pos).ifPresentOrElse(
                structure -> structure.applyPowered(level, powered),
                () -> level.setBlock(pos, level.getBlockState(pos).setValue(AbstractCurtainBlock.POWERED, powered), Block.UPDATE_ALL)
        );
    }

    static void togglePair(Level level, BlockPos pos, boolean requestedOpen) {
        Optional<CurtainStructure> current = resolve(level, pos);
        if (current.isEmpty()) {
            return;
        }
        CurtainStructure structure = current.get();
        Optional<CurtainStructure> partner = findPartner(level, structure);
        boolean localPowered = structure.hasLiveRedstoneSignal(level);
        boolean partnerPowered = partner.map(candidate -> candidate.hasLiveRedstoneSignal(level)).orElse(false);
        boolean targetOpen = requestedOpen || localPowered || partnerPowered;
        long gameTime = level.getGameTime();

        structure.setOpen(level, targetOpen, gameTime);
        partner.ifPresent(candidate -> candidate.setOpen(level, targetOpen, gameTime));
    }

    private static Optional<CurtainStructure> findPartner(Level level, CurtainStructure structure) {
        return resolve(level, structure.partnerRailPosition())
                .filter(partner -> partner.railPosition().equals(structure.partnerRailPosition())
                        && partner.facing() == structure.facing()
                        && partner.side() != structure.side()
                        && partner.partnerRailPosition().equals(structure.railPosition()));
    }

    private static Direction towardPartner(Direction facing, CurtainSide side) {
        return side == CurtainSide.LEFT
                ? facing.getClockWise().getOpposite()
                : facing.getClockWise();
    }

    BlockPos railPosition() {
        return block.railPosOf(anchor);
    }

    BlockPos partnerRailPosition() {
        return railPosition().relative(towardPartner(facing, side));
    }

    boolean hasLiveRedstoneSignal(Level level) {
        return members.stream().anyMatch(level::hasNeighborSignal);
    }

    boolean hasStoredPower(Level level) {
        return members.stream()
                .map(level::getBlockState)
                .filter(state -> state.is(block))
                .anyMatch(state -> state.getValue(AbstractCurtainBlock.POWERED));
    }

    void applyPowered(Level level, boolean powered) {
        for (BlockPos member : members) {
            BlockState state = level.getBlockState(member);
            if (state.is(block) && state.getValue(AbstractCurtainBlock.POWERED) != powered) {
                level.setBlock(member, state.setValue(AbstractCurtainBlock.POWERED, powered), Block.UPDATE_ALL);
            }
        }
    }

    void setOpen(Level level, boolean open, long gameTime) {
        if (level.isClientSide()) {
            return;
        }
        boolean powered = hasLiveRedstoneSignal(level);
        boolean shouldAnimate = members.stream()
                .map(level::getBlockState)
                .filter(state -> state.is(block))
                .anyMatch(state -> state.getValue(AbstractCurtainBlock.OPEN) != open);

        if (shouldAnimate && level.getBlockEntity(anchor) instanceof CurtainBlockEntity curtain) {
            curtain.recordTransition(gameTime, open);
        }

        for (BlockPos member : members) {
            BlockState state = level.getBlockState(member);
            if (!state.is(block)) {
                continue;
            }
            BlockState next = state.setValue(AbstractCurtainBlock.POWERED, powered);
            if (shouldAnimate) {
                next = next.setValue(AbstractCurtainBlock.OPEN, open);
            }
            if (next != state) {
                level.setBlock(member, next, Block.UPDATE_ALL);
            }
        }

        if (shouldAnimate) {
            BlockState anchorState = level.getBlockState(anchor);
            level.sendBlockUpdated(anchor, anchorState, anchorState, Block.UPDATE_CLIENTS);
        }
    }
}
