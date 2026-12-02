package com.sshakusora.shadowsandpetals.common.block.family;

import com.sshakusora.shadowsandpetals.common.block.HedgeBlock;
import com.sshakusora.shadowsandpetals.common.block.VerticalSlabBlock;
import net.minecraft.world.level.block.*;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.List;

public record TreeFamily(String name, DeferredBlock<SaplingBlock> sapling, DeferredBlock<LeavesBlock> leaves,
                         DeferredBlock<CarpetBlock> leavesCarpet, DeferredBlock<SlabBlock> leavesSlab,
                         DeferredBlock<VerticalSlabBlock> leavesVerticalSlab, DeferredBlock<StairBlock> leavesStairs,
                         DeferredBlock<HedgeBlock> hedge) {
    public List<DeferredBlock<? extends Block>> getLeafDecorations() {
        return List.of(leavesCarpet, leavesSlab, leavesVerticalSlab, leavesStairs, hedge);
    }

    public List<DeferredBlock<? extends Block>> getBlocks() {
        return List.of(sapling, leaves, leavesCarpet, leavesSlab, leavesVerticalSlab, leavesStairs, hedge);
    }
}
