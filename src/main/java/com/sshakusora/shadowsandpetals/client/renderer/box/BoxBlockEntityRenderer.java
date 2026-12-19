package com.sshakusora.shadowsandpetals.client.renderer.box;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sshakusora.shadowsandpetals.client.model.box.BoxContentGeometry;
import com.sshakusora.shadowsandpetals.common.blockentity.BoxBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.properties.SlabType;

/**
 * Renders only content that cannot be safely baked into a chunk section.
 */
public final class BoxBlockEntityRenderer implements BlockEntityRenderer<BoxBlockEntity> {
    private final ItemRenderer itemRenderer;

    public BoxBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public void render(BoxBlockEntity box, float partialTick, PoseStack poses,
                       MultiBufferSource buffers, int light, int overlay) {
        SlabType type = box.getBlockState().getValue(com.sshakusora.shadowsandpetals.common.block.BoxBlock.TYPE);
        if (type == SlabType.DOUBLE) {
            renderHalf(box, box.contentStack(), false, 0.0F, poses, buffers, light, overlay);
            renderHalf(box, box.topContentStack(), true, 0.5F, poses, buffers, light, overlay);
        } else {
            renderHalf(box, box.contentStack(), type == SlabType.TOP, type == SlabType.TOP ? 0.5F : 0.0F,
                    poses, buffers, light, overlay);
        }
    }

    private void renderHalf(BoxBlockEntity box, ItemStack stack, boolean topHalf, float yOffset,
                            PoseStack poses, MultiBufferSource buffers, int light, int overlay) {
        if (BoxContentResolver.path(stack) != BoxContentResolver.RenderPath.DYNAMIC) {
            return;
        }
        BakedModel model = itemRenderer.getModel(stack, box.getLevel(), null, 0);
        float scale = BoxContentGeometry.scale(model.isGui3d());
        BlockPos pos = box.getBlockPos();
        for (int layer = 0; layer < BoxContentGeometry.LAYER_COUNT; layer++) {
            poses.pushPose();
            BoxContentGeometry.applyFacing(poses, box.getBlockState().getValue(
                    com.sshakusora.shadowsandpetals.common.block.BoxBlock.FACING));
            BoxContentGeometry.applyLayer(poses, pos, topHalf, layer, yOffset, scale, model.isGui3d());
            itemRenderer.render(stack, ItemDisplayContext.NONE, false, poses, buffers, light, overlay, model);
            poses.popPose();
        }
    }
}
