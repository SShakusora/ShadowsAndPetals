package com.sshakusora.shadowsandpetals.client.renderer.curtain;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.sshakusora.shadowsandpetals.client.model.curtain.CurtainBakedModel;
import com.sshakusora.shadowsandpetals.common.block.curtain.AbstractCurtainBlock;
import com.sshakusora.shadowsandpetals.common.block.curtain.CurtainKinematics;
import com.sshakusora.shadowsandpetals.common.block.curtain.CurtainSide;
import com.sshakusora.shadowsandpetals.common.blockentity.curtain.CurtainBlockEntity;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.RenderTypeHelper;
import net.neoforged.neoforge.client.model.data.ModelData;

/**
 * Unified block-entity renderer for 1x1, 1x2, and 2x2 curtains. Runs solely on
 * each curtain's single anchor BlockEntity while static cells hide via ModelData.
 */
public final class CurtainBlockEntityRenderer implements BlockEntityRenderer<CurtainBlockEntity> {
    private static final float PIXELS_PER_BLOCK = 16.0F;

    private final BlockRenderDispatcher blockRenderer;

    public CurtainBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.blockRenderer = context.getBlockRenderDispatcher();
    }

    private static void rotateAroundPivotY(PoseStack poseStack, CurtainKinematics.PanelSpec panel, float degrees) {
        if (degrees == 0.0F) {
            return;
        }
        float pivotX = (float) (panel.pivotX() / PIXELS_PER_BLOCK);
        float pivotY = (float) (panel.pivotY() / PIXELS_PER_BLOCK);
        float pivotZ = (float) (panel.pivotZ() / PIXELS_PER_BLOCK);
        poseStack.translate(pivotX, pivotY, pivotZ);
        poseStack.mulPose(Axis.YP.rotationDegrees(degrees));
        poseStack.translate(-pivotX, -pivotY, -pivotZ);
    }

    @Override
    public AABB getRenderBoundingBox(CurtainBlockEntity blockEntity) {
        BlockState state = blockEntity.getBlockState();
        if (state.getBlock() instanceof AbstractCurtainBlock curtain) {
            return switch (curtain.size()) {
                case CURTAIN -> new AABB(blockEntity.getBlockPos()).inflate(0.25D);
                case LONG -> new AABB(blockEntity.getBlockPos()).expandTowards(0.0D, 1.0D, 0.0D).inflate(0.25D);
                case LARGE -> new AABB(blockEntity.getBlockPos()).inflate(1.5D);
            };
        }
        return new AABB(blockEntity.getBlockPos()).inflate(0.25D);
    }

    @Override
    public void render(CurtainBlockEntity blockEntity, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        Level level = blockEntity.getLevel();
        if (!blockEntity.shouldRenderAnimation() || level == null) {
            return;
        }
        BlockState state = blockEntity.getBlockState();
        if (!(state.getBlock() instanceof AbstractCurtainBlock curtainBlock)) {
            return;
        }
        if (!(blockRenderer.getBlockModel(state) instanceof CurtainBakedModel curtainModel)) {
            return;
        }

        AbstractCurtainBlock.Size size = curtainBlock.size();
        boolean left = state.getValue(AbstractCurtainBlock.SIDE) == CurtainSide.LEFT;
        CurtainBakedModel.CurtainRig rig = curtainModel.rig(left);
        float progress = blockEntity.openProgress(partialTick);
        Direction facing = state.getValue(AbstractCurtainBlock.FACING);

        RenderType renderType = RenderType.cutout();
        VertexConsumer consumer = buffer.getBuffer(RenderTypeHelper.getEntityRenderType(renderType, false));

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(-facing.toYRot() + 180.0F));
        poseStack.translate(-0.5D, 0.0D, -0.5D);
        if (size == AbstractCurtainBlock.Size.LARGE && left) {
            // Align the authored left model so OUTER sits at the anchor cell.
            poseStack.translate(1.0D, 0.0D, 0.0D);
        }

        if (size == AbstractCurtainBlock.Size.LONG) {
            for (CurtainBakedModel.CurtainRig.PanelModels panel : rig.panels()) {
                if (panel.lowerFabric() != null) {
                    renderFoldedPanel(poseStack, consumer, state, panel.spec(), panel.lowerFabric(),
                            progress, packedLight, packedOverlay, renderType);
                }
            }
            int upperLight = LevelRenderer.getLightColor(level, blockEntity.getBlockPos().above());
            poseStack.translate(0.0D, 1.0D, 0.0D);
            renderUpperRig(poseStack, consumer, state, rig, progress, upperLight, packedOverlay, renderType);
        } else {
            renderUpperRig(poseStack, consumer, state, rig, progress, packedLight, packedOverlay, renderType);
        }

        poseStack.popPose();
    }

    private void renderUpperRig(
            PoseStack poseStack,
            VertexConsumer consumer,
            BlockState state,
            CurtainBakedModel.CurtainRig rig,
            float progress,
            int packedLight,
            int packedOverlay,
            RenderType renderType
    ) {
        renderBone(poseStack, consumer, state, rig.rail(), packedLight, packedOverlay, renderType);
        for (CurtainBakedModel.CurtainRig.PanelModels panel : rig.panels()) {
            CurtainKinematics.PanelSpec spec = panel.spec();
            float tx = (float) (spec.openTx() * progress / PIXELS_PER_BLOCK);

            poseStack.pushPose();
            poseStack.translate(tx, 0.0F, 0.0F);
            renderBone(poseStack, consumer, state, panel.anchor(), packedLight, packedOverlay, renderType);
            poseStack.popPose();

            renderFoldedPanel(poseStack, consumer, state, spec, panel.fabric(),
                    progress, packedLight, packedOverlay, renderType);
        }
    }

    private void renderFoldedPanel(
            PoseStack poseStack,
            VertexConsumer consumer,
            BlockState state,
            CurtainKinematics.PanelSpec spec,
            BakedModel model,
            float progress,
            int packedLight,
            int packedOverlay,
            RenderType renderType
    ) {
        float tx = (float) (spec.openTx() * progress / PIXELS_PER_BLOCK);
        float ry = (float) (spec.openRy() * progress);

        poseStack.pushPose();
        poseStack.translate(tx, 0.0F, 0.0F);
        rotateAroundPivotY(poseStack, spec, ry);
        renderBone(poseStack, consumer, state, model, packedLight, packedOverlay, renderType);
        poseStack.popPose();
    }

    private void renderBone(PoseStack poseStack, VertexConsumer consumer, BlockState state,
                            BakedModel model, int light, int overlay, RenderType renderType) {
        blockRenderer.getModelRenderer().renderModel(
                poseStack.last(), consumer, state, model,
                1.0F, 1.0F, 1.0F, light, overlay, ModelData.EMPTY, renderType);
    }
}
