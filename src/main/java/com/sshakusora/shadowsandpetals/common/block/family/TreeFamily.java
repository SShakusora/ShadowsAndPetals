package com.sshakusora.shadowsandpetals.common.block.family;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.SaplingBlock;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.List;

public record TreeFamily(String name, DeferredBlock<SaplingBlock> sapling, DeferredBlock<LeavesBlock> leaves) {
    public List<DeferredBlock<? extends Block>> getBlocks() {
        return List.of(sapling, leaves);
    }
}
