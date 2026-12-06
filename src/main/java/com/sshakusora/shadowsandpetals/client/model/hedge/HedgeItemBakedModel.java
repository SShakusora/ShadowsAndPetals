package com.sshakusora.shadowsandpetals.client.model.hedge;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.neoforge.client.model.BakedModelWrapper;

/**
 * Keeps the item's inherited display transforms while routing rendering through its BEWLR.
 */
public final class HedgeItemBakedModel extends BakedModelWrapper<BakedModel> {
    public HedgeItemBakedModel(BakedModel originalModel) {
        super(originalModel);
    }

    @Override
    public boolean isCustomRenderer() {
        return true;
    }

    @Override
    public BakedModel applyTransform(ItemDisplayContext context, PoseStack poseStack, boolean leftHand) {
        originalModel.applyTransform(context, poseStack, leftHand);
        return this;
    }
}
