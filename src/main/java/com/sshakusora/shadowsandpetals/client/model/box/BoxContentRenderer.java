package com.sshakusora.shadowsandpetals.client.model.box;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sshakusora.shadowsandpetals.common.block.box.BoxBlock;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;

public final class BoxContentRenderer {
    private BoxContentRenderer() {
    }

    public static void renderShell(PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay,
                                   boolean doubleBox) {
        BlockState state = ModBlocks.BOX.get().defaultBlockState();
        if (doubleBox) {
            state = state.setValue(BoxBlock.TYPE, SlabType.DOUBLE);
        }
        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(
                state,
                poseStack,
                buffer,
                packedLight,
                packedOverlay
        );
    }

    public static void renderContents(
            ItemStack content,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            int packedOverlay
    ) {
        renderContents(content, BlockPos.ZERO, false, 0.0F, poseStack, buffer, packedLight, packedOverlay);
    }

    public static void renderContents(
            ItemStack content,
            float yOffset,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            int packedOverlay
    ) {
        if (content.isEmpty()) {
            return;
        }

        renderContents(content, BlockPos.ZERO, yOffset != 0, yOffset, poseStack, buffer, packedLight, packedOverlay);
    }

    public static void renderContents(ItemStack content, BlockPos pos, boolean topHalf, float yOffset,
                                      PoseStack poseStack, MultiBufferSource buffer, int packedLight, int packedOverlay) {
        ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();
        BakedModel model = itemRenderer.getModel(content, null, null, 0);
        float scale = BoxContentGeometry.scale(model.isGui3d());

        for (int layer = 0; layer < BoxContentGeometry.LAYER_COUNT; layer++) {
            poseStack.pushPose();
            BoxContentGeometry.applyLayer(poseStack, pos, topHalf, layer, yOffset, scale, model.isGui3d());
            itemRenderer.render(content, ItemDisplayContext.NONE, false, poseStack, buffer, packedLight, packedOverlay, model);
            poseStack.popPose();
        }
    }
}
