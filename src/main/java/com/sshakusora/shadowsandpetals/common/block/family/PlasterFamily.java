package com.sshakusora.shadowsandpetals.common.block.family;

import com.sshakusora.shadowsandpetals.common.block.plaster.*;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.List;

public record PlasterFamily(DyeColor color, DeferredBlock<PlasterBlock> block,
                            DeferredBlock<PlasterStairBlock> stairs, DeferredBlock<PlasterSlabBlock> slab,
                            DeferredBlock<PlasterWallBlock> wall,
                            DeferredBlock<PlasterLoopholeBlock> loophole) {
    public List<DeferredBlock<? extends Block>> getBlocks() {
        return List.of(block, stairs, slab, wall, loophole);
    }
}
