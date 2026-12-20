package com.sshakusora.shadowsandpetals.client.model.box;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.sshakusora.shadowsandpetals.client.renderer.box.BoxContentResolver;
import com.sshakusora.shadowsandpetals.common.block.box.BoxBlock;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.neoforged.neoforge.client.RenderTypeHelper;
import net.neoforged.neoforge.client.model.data.ModelData;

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
        BoxContentResolver.ResolvedContent resolved = BoxContentResolver.resolve(content, null);
        ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();
        BakedModel model = resolved.model();
        float scale = BoxContentGeometry.scale(model.isGui3d());

        for (int layer = 0; layer < BoxContentGeometry.LAYER_COUNT; layer++) {
            poseStack.pushPose();
            if (resolved.usesBlockGeometry()) {
                BoxModelBounds bounds = resolved.boundsOrThrow();
                BoxContentGeometry.applyBlockModelLayer(poseStack, pos, topHalf, layer,
                        BoxContentGeometry.blockModelScale(bounds), bounds);
                renderBlockModel(content, resolved, itemRenderer, poseStack, buffer, packedLight, packedOverlay);
            } else {
                BoxContentGeometry.applyLayer(poseStack, pos, topHalf, layer, yOffset, scale, model.isGui3d());
                itemRenderer.render(content, ItemDisplayContext.NONE, false, poseStack, buffer,
                        packedLight, packedOverlay, model);
            }
            poseStack.popPose();
        }
    }

    public static void renderBlockModel(ItemStack stack, BoxContentResolver.ResolvedContent resolved,
                                        ItemRenderer itemRenderer, PoseStack poses, MultiBufferSource buffers,
                                        int light, int overlay) {
        for (BakedModel pass : resolved.model().getRenderPasses(stack, false)) {
            BlockState state = resolved.blockStateOrThrow();
            for (RenderType chunkRenderType : pass.getRenderTypes(
                    state, RandomSource.create(42L), ModelData.EMPTY)) {
                RenderType renderType = RenderTypeHelper.getEntityRenderType(chunkRenderType, false);
                VertexConsumer consumer = ItemRenderer.getFoilBufferDirect(
                        buffers, renderType, true, stack.hasFoil());
                for (Direction direction : Direction.values()) {
                    itemRenderer.renderQuadList(poses, consumer,
                            pass.getQuads(state, direction, RandomSource.create(42L),
                                    ModelData.EMPTY, chunkRenderType), stack, light, overlay);
                }
                itemRenderer.renderQuadList(poses, consumer,
                        pass.getQuads(state, null, RandomSource.create(42L),
                                ModelData.EMPTY, chunkRenderType), stack, light, overlay);
            }
        }
    }
}
