package com.sshakusora.shadowsandpetals.common.blockentity.irori;

import com.sshakusora.shadowsandpetals.common.block.irori.*;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.Nullable;

import java.util.HashSet;
import java.util.Map;
import java.util.Set;

/**
 * Coordinates the lower {@link IroriBlock#HAS_GRILL} flags and the upper
 * {@link IroriGrillPartHolder} footprint for one connected Irori component.
 */
final class IroriGrillStructure {
    private IroriGrillStructure() {
    }

    static boolean canInstall(Level level, BlockPos masterPos, Map<BlockPos, IroriGrillPart> parts) {
        for (BlockPos lowerPos : parts.keySet()) {
            BlockPos upperPos = lowerPos.above();
            BlockState state = level.getBlockState(upperPos);
            if (IroriGrillPartHolder.isGrillPart(state)
                    && IroriGrillPartHolder.masterPosition(upperPos, state).equals(masterPos)) {
                continue;
            }
            if (!state.canBeReplaced()) {
                return false;
            }
        }
        return true;
    }

    static void clear(
            Level level,
            IroriBlockEntity master,
            IroriComponentTopology.ComponentSnapshot topology,
            boolean dropCompositeTeapots
    ) {
        master.runWithGrillMutation(() -> removeParts(
                level, master.getBlockPos(), topology.positions(), Set.of(), dropCompositeTeapots));
        setLowerGrillFlags(level, topology, Set.of());
    }

    static void refresh(
            Level level,
            IroriBlockEntity master,
            IroriComponentTopology.ComponentSnapshot topology,
            boolean installed
    ) {
        if (!installed) {
            clear(level, master, topology, true);
            return;
        }

        BlockPos masterPos = master.getBlockPos();
        Map<BlockPos, IroriGrillPart> parts = IroriGrillPart.forComponent(topology.layout(), masterPos);
        // Publish lower HAS_GRILL before touching upper blocks so updateShape sees valid support.
        setLowerGrillFlags(level, topology, topology.centerPositions());

        master.runWithGrillMutation(() -> {
            removeParts(level, masterPos, topology.positions(), parts.keySet(), true);
            applyParts(level, parts);
        });
    }

    private static void setLowerGrillFlags(
            Level level,
            IroriComponentTopology.ComponentSnapshot topology,
            Set<BlockPos> grillPositions
    ) {
        for (BlockPos componentPos : topology.positions()) {
            BlockState componentState = level.getBlockState(componentPos);
            if (!componentState.hasProperty(IroriBlock.HAS_GRILL)) {
                continue;
            }

            boolean shouldHaveGrill = grillPositions.contains(componentPos);
            if (componentState.getValue(IroriBlock.HAS_GRILL) != shouldHaveGrill) {
                level.setBlock(
                        componentPos,
                        componentState.setValue(IroriBlock.HAS_GRILL, shouldHaveGrill),
                        Block.UPDATE_ALL
                );
            }
        }
    }

    static void removeParts(
            Level level,
            BlockPos masterPos,
            @Nullable Set<BlockPos> component,
            Set<BlockPos> expectedLowerPositions,
            boolean dropCompositeTeapots
    ) {
        Set<BlockPos> candidateLowerPositions = new HashSet<>();
        if (component != null) {
            candidateLowerPositions.addAll(component);
        }
        for (int dx = 0; dx <= 1; dx++) {
            for (int dz = 0; dz <= 1; dz++) {
                candidateLowerPositions.add(masterPos.offset(dx, 0, dz));
            }
        }

        for (BlockPos lowerPos : candidateLowerPositions) {
            if (expectedLowerPositions.contains(lowerPos)) {
                continue;
            }

            BlockPos upperPos = lowerPos.above();
            BlockState state = level.getBlockState(upperPos);
            if (!IroriGrillPartHolder.isGrillPart(state)) {
                continue;
            }

            boolean belongsToMaster = IroriGrillPartHolder.masterPosition(upperPos, state).equals(masterPos)
                    || (component != null && component.contains(lowerPos));
            if (!belongsToMaster) {
                continue;
            }

            dropPartContents(level, upperPos, state, dropCompositeTeapots);
            BlockState replacement = state.getValue(IroriGrillBlock.WATERLOGGED)
                    ? Fluids.WATER.defaultFluidState().createLegacyBlock()
                    : Blocks.AIR.defaultBlockState();
            level.setBlock(upperPos, replacement, Block.UPDATE_ALL);
        }
    }

    static void dropPartContents(
            Level level,
            BlockPos upperPos,
            BlockState state,
            boolean dropCompositeTeapot
    ) {
        if (!(state.getBlock() instanceof IroriGrillCopperTeapotBlock) || !dropCompositeTeapot) {
            return;
        }
        // Teapot slot contents are dropped once by CopperTeapotBlock.onRemove when replaced.
        IroriBlockEntity.dropItemStack(level, upperPos, new ItemStack(ModBlocks.COPPER_TEAPOT.get()));
    }

    private static void applyParts(Level level, Map<BlockPos, IroriGrillPart> parts) {
        for (Map.Entry<BlockPos, IroriGrillPart> entry : parts.entrySet()) {
            BlockPos upperPos = entry.getKey().above();
            BlockState current = level.getBlockState(upperPos);
            boolean waterlogged = current.hasProperty(IroriGrillBlock.WATERLOGGED)
                    ? current.getValue(IroriGrillBlock.WATERLOGGED)
                    : level.getFluidState(upperPos).getType() == Fluids.WATER;

            if (IroriGrillPartHolder.isGrillPart(current)) {
                BlockState updated = current
                        .setValue(IroriGrillBlock.GRILL_PART, entry.getValue())
                        .setValue(IroriGrillBlock.WATERLOGGED, waterlogged);
                if (!current.equals(updated)) {
                    level.setBlock(upperPos, updated, Block.UPDATE_ALL);
                }
            } else if (current.canBeReplaced()) {
                BlockState expected = ModBlocks.IRORI_GRILL.get()
                        .defaultBlockState()
                        .setValue(IroriGrillBlock.GRILL_PART, entry.getValue())
                        .setValue(IroriGrillBlock.WATERLOGGED, waterlogged);
                level.setBlock(upperPos, expected, Block.UPDATE_ALL);
            }
        }
    }
}
