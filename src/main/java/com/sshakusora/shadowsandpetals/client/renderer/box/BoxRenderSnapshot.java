package com.sshakusora.shadowsandpetals.client.renderer.box;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;

public record BoxRenderSnapshot(BlockPos pos, Direction facing, ItemStack content,
                                boolean topHalf, BakedModel model) {
    public BoxRenderSnapshot {
        pos = pos.immutable();
        content = content.copy();
    }
}
