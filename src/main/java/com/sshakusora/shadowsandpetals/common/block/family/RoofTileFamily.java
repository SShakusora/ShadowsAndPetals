package com.sshakusora.shadowsandpetals.common.block.family;

import com.sshakusora.shadowsandpetals.common.block.RoofTileBlock;
import com.sshakusora.shadowsandpetals.common.block.RoofTileSlabBlock;
import com.sshakusora.shadowsandpetals.common.block.RoofTileVerticalSlabBlock;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.StairBlock;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.List;

public record RoofTileFamily(DyeColor color, DeferredBlock<RoofTileBlock> block,
                             DeferredBlock<StairBlock> stairs, DeferredBlock<RoofTileSlabBlock> slab,
                             DeferredBlock<RoofTileVerticalSlabBlock> verticalSlab) {
    public List<DeferredBlock<? extends Block>> getBlocks() {
        return List.of(block, stairs, slab, verticalSlab);
    }
}
