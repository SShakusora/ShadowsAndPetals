package com.sshakusora.shadowsandpetals.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sshakusora.shadowsandpetals.common.block.window.CasementWindowBlock;
import com.sshakusora.shadowsandpetals.common.block.window.CasementWindowGeometry;
import com.sshakusora.shadowsandpetals.common.blockentity.CasementWindowBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.RenderTypeHelper;
import net.neoforged.neoforge.client.model.data.ModelData;

public final class CasementWindowBlockEntityRenderer implements BlockEntityRenderer<CasementWindowBlockEntity> {
    private final BlockRenderDispatcher dispatcher;

    public CasementWindowBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        dispatcher = context.getBlockRenderDispatcher();
    }

    @Override
    public AABB getRenderBoundingBox(CasementWindowBlockEntity window) {
        return new AABB(window.getBlockPos()).inflate(1);
    }

    @Override
    public void render(CasementWindowBlockEntity window, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffers, int light, int overlay) {
        var state = window.getBlockState();
        if (!state.getValue(CasementWindowBlock.ANIMATING) || window.getLevel() == null) {
            return;
        }
        var side = state.getValue(CasementWindowBlock.SIDE);
        float angle = CasementWindowGeometry.targetAngle(side)
                * window.openProgress(window.getLevel().getGameTime(), partialTick);
        var pivot = CasementWindowGeometry.pivot(state.getValue(CasementWindowBlock.FACING), side);
        var closed = state.setValue(CasementWindowBlock.OPEN, false).setValue(CasementWindowBlock.ANIMATING, false);
        var model = dispatcher.getBlockModel(closed);
        poseStack.pushPose();
        poseStack.translate(pivot.x, pivot.y, pivot.z);
        poseStack.mulPose(Axis.YP.rotationDegrees(angle));
        poseStack.translate(-pivot.x, -pivot.y, -pivot.z);
        for (var type : model.getRenderTypes(closed, RandomSource.create(42), ModelData.EMPTY)) {
            dispatcher.getModelRenderer().renderModel(poseStack.last(),
                    buffers.getBuffer(RenderTypeHelper.getEntityRenderType(type, false)),
                    closed, model, 1, 1, 1, light, overlay, ModelData.EMPTY, type);
        }
        poseStack.popPose();
    }
}
