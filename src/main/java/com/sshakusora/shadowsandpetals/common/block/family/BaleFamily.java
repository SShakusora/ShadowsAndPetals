package com.sshakusora.shadowsandpetals.common.block.family;

import com.sshakusora.shadowsandpetals.common.block.bale.BaleSlabBlock;
import com.sshakusora.shadowsandpetals.common.block.bale.BaleStairBlock;
import com.sshakusora.shadowsandpetals.common.block.bale.BaleVerticalSlabBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HayBlock;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.List;

public record BaleFamily(String name, DeferredBlock<HayBlock> block,
                         DeferredBlock<BaleStairBlock> stairs, DeferredBlock<BaleSlabBlock> slab,
                         DeferredBlock<BaleVerticalSlabBlock> verticalSlab) {
    public List<DeferredBlock<? extends Block>> getBlocks() {
        return List.of(block, stairs, slab, verticalSlab);
    }
}
