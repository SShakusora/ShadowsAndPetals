package com.sshakusora.shadowsandpetals.common.block.rockery;

import com.sshakusora.shadowsandpetals.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.util.BlockSnapshot;
import net.neoforged.neoforge.event.EventHooks;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/**
 * A group of stone blocks that can be carved into a rockery.
 */
public record RockeryPlacement(RockeryDimensions dimensions, BlockPos root, Direction facing) {
    private static final int SILENT = Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;

    /**
     * Finds the largest rockery that fits the stone around a block, trying the preferred facing first.
     */
    @Nullable
    public static RockeryPlacement find(BlockGetter level, BlockPos pos, Direction preferredFacing) {
        List<RockeryDimensions> sizes = RockeryDimensions.ALL.stream()
                .sorted(Comparator.comparingInt(RockeryDimensions::partCount).reversed())
                .toList();
        Direction[] facings = {preferredFacing, preferredFacing.getClockWise(),
                preferredFacing.getCounterClockWise(), preferredFacing.getOpposite()};
        for (RockeryDimensions dimensions : sizes) {
            for (Direction facing : facings) {
                for (int part = 0; part < dimensions.partCount(); part++) {
                    BlockPos root = pos.subtract(dimensions.worldOffset(part, facing));
                    RockeryPlacement placement = new RockeryPlacement(dimensions, root, facing);
                    if (placement.isStone(level)) {
                        return placement;
                    }
                }
            }
        }
        return null;
    }

    public List<BlockPos> positions() {
        List<BlockPos> positions = new ArrayList<>();
        for (int part = 0; part < dimensions.partCount(); part++) {
            positions.add(root.offset(dimensions.worldOffset(part, facing)));
        }
        return positions;
    }

    public boolean isStone(BlockGetter level) {
        return positions().stream().allMatch(pos -> level.getBlockState(pos).is(Blocks.STONE));
    }

    /**
     * Replaces the stone with the rockery.
     *
     * @return false if the placement was canceled, leaving the stone unchanged
     */
    public boolean carve(ServerLevel level, ServerPlayer player) {
        RockeryBlock block = ModBlocks.ROCKERY.get();
        List<BlockPos> positions = positions();
        List<BlockSnapshot> snapshots = positions.stream()
                .map(pos -> BlockSnapshot.create(level.dimension(), level, pos)).toList();
        // Neighbors are only updated once the structure is complete and nothing canceled it.
        for (int part = 0; part < positions.size(); part++) {
            block.placePart(level, root, facing, new RockeryPart(dimensions, part), SILENT);
        }
        if (EventHooks.onMultiBlockPlace(player, snapshots, Direction.UP)) {
            snapshots.forEach(snapshot -> snapshot.restore(SILENT));
            return false;
        }
        for (BlockPos pos : positions) {
            BlockState state = level.getBlockState(pos);
            level.blockUpdated(pos, block);
            state.updateNeighbourShapes(level, pos, Block.UPDATE_ALL);
        }
        return true;
    }
}
