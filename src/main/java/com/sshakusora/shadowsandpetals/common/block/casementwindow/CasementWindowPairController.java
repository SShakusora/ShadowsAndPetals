package com.sshakusora.shadowsandpetals.common.block.casementwindow;

import com.sshakusora.shadowsandpetals.common.blockentity.CasementWindowBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;

public final class CasementWindowPairController {
    private CasementWindowPairController() {
    }

    public static boolean togglePair(Level level, BlockPos pos, boolean requestedOpen) {
        BlockState state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof CasementWindowBlock)
                || state.getValue(CasementWindowBlock.ANIMATING)) {
            return false;
        }

        // The server owns the block state and animation clock. The client
        // only acknowledges the interaction so that the server packet is
        // the first and only local animation transition.
        if (level.isClientSide()) {
            return true;
        }

        Optional<BlockPos> partnerPos = findPartner(level, pos, state);
        if (partnerPos.isPresent()
                && level.getBlockState(partnerPos.get()).getValue(CasementWindowBlock.ANIMATING)) {
            return false;
        }

        long gameTime = level.getGameTime();
        boolean changed = setWindowIfNeeded(
                level, pos, state, requestedOpen, gameTime);
        BlockPos soundPos = changed ? pos : null;
        if (partnerPos.isPresent()) {
            BlockPos partner = partnerPos.get();
            boolean partnerChanged = setWindowIfNeeded(
                    level,
                    partner,
                    level.getBlockState(partner),
                    requestedOpen,
                    gameTime
            );
            if (soundPos == null && partnerChanged) {
                soundPos = partner;
            }
            changed |= partnerChanged;
        }
        if (soundPos != null) {
            if (requestedOpen) {
                CasementWindowSounds.play(level, soundPos, level.getBlockState(soundPos), true);
            } else if (level.getBlockEntity(soundPos) instanceof CasementWindowBlockEntity window) {
                // One owner per operation, even for mixed-material pairs. Never re-elect at completion.
                window.armClosingSound();
            }
        }
        return changed;
    }

    private static Optional<BlockPos> findPartner(Level level, BlockPos pos, BlockState state) {
        BlockPos candidatePos = CasementWindowGeometry.partnerPosition(
                pos,
                state.getValue(CasementWindowBlock.FACING),
                state.getValue(CasementWindowBlock.SIDE)
        );
        BlockState candidate = level.getBlockState(candidatePos);
        return isCompatible(state, candidate, candidatePos, pos)
                ? Optional.of(candidatePos)
                : Optional.empty();
    }

    private static boolean isCompatible(
            BlockState current,
            BlockState candidate,
            BlockPos candidatePos,
            BlockPos currentPos
    ) {
        if (!(candidate.getBlock() instanceof CasementWindowBlock)
                || current.getValue(CasementWindowBlock.FACING) != candidate.getValue(CasementWindowBlock.FACING)
                || candidate.getValue(CasementWindowBlock.SIDE)
                != current.getValue(CasementWindowBlock.SIDE).mirror()) {
            return false;
        }
        return CasementWindowGeometry.partnerPosition(
                candidatePos,
                candidate.getValue(CasementWindowBlock.FACING),
                candidate.getValue(CasementWindowBlock.SIDE)
        ).equals(currentPos);
    }

    private static boolean setWindowIfNeeded(
            Level level,
            BlockPos pos,
            BlockState state,
            boolean targetOpen,
            long gameTime
    ) {
        if (state.getValue(CasementWindowBlock.OPEN) == targetOpen) {
            return false;
        }

        BlockState updated = state
                .setValue(CasementWindowBlock.OPEN, targetOpen)
                .setValue(CasementWindowBlock.ANIMATING, true);

        if (level.getBlockEntity(pos) instanceof CasementWindowBlockEntity window) {
            window.recordTransition(gameTime, targetOpen);
        }

        // ChunkHolder broadcasts the state and BE data separately. The renderer
        // handles either arrival order instead of relying on sendBlockUpdated.
        level.setBlock(pos, updated, Block.UPDATE_ALL);
        level.scheduleTick(pos, state.getBlock(), CasementWindowBlock.ANIMATION_TICKS);
        return true;
    }
}
