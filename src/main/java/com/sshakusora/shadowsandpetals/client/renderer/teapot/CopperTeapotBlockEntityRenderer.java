package com.sshakusora.shadowsandpetals.client.renderer.teapot;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sshakusora.shadowsandpetals.client.model.teapot.CopperTeapotModels;
import com.sshakusora.shadowsandpetals.common.block.irori.IroriGrillCopperTeapotBlock;
import com.sshakusora.shadowsandpetals.common.block.teapot.CopperTeapotBlock;
import com.sshakusora.shadowsandpetals.common.blockentity.CopperTeapotBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.RenderTypeHelper;
import net.neoforged.neoforge.client.model.data.ModelData;

public class CopperTeapotBlockEntityRenderer implements BlockEntityRenderer<CopperTeapotBlockEntity> {
    private final BlockRenderDispatcher dispatcher;

    public CopperTeapotBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.dispatcher = context.getBlockRenderDispatcher();
    }

    private static float easeOutCubic(float progress) {
        float inverse = 1.0F - progress;
        return 1.0F - inverse * inverse * inverse;
    }

    @Override
    public AABB getRenderBoundingBox(CopperTeapotBlockEntity blockEntity) {
        BlockPos pos = blockEntity.getBlockPos();
        return new AABB(
                pos.getX(), pos.getY(), pos.getZ(),
                pos.getX() + 1.0D, pos.getY() + 2.0D, pos.getZ() + 1.0D
        );
    }

    @Override
    public void render(CopperTeapotBlockEntity blockEntity, float partialTick, PoseStack poses,
                       MultiBufferSource buffers, int light, int overlay) {
        if (!blockEntity.shouldRenderDynamicLid()) {
            return;
        }
        BlockState state = blockEntity.getBlockState();
        float progress = easeOutCubic(blockEntity.getLidProgress(partialTick));
        var model = CopperTeapotModels.lid();

        poses.pushPose();
        poses.translate(0.5D, 0.0D, 0.5D);
        poses.mulPose(Axis.YP.rotationDegrees(-state.getValue(CopperTeapotBlock.FACING).toYRot() + 180.0F));
        poses.translate(-0.5D, 0.0D, -0.5D);
        poses.translate(0.0D, getBaseLidOffset(state) + progress * CopperTeapotBlockEntity.MAX_LID_LIFT, 0.0D);
        for (var type : model.getRenderTypes(state, RandomSource.create(42), ModelData.EMPTY)) {
            dispatcher.getModelRenderer().renderModel(
                    poses.last(),
                    buffers.getBuffer(RenderTypeHelper.getEntityRenderType(type, false)),
                    state,
                    model,
                    1.0F, 1.0F, 1.0F,
                    light,
                    overlay,
                    ModelData.EMPTY,
                    type
            );
        }
        poses.popPose();
    }

    protected double getBaseLidOffset(BlockState state) {
        return state.getBlock() instanceof IroriGrillCopperTeapotBlock
                ? CopperTeapotBlock.IRORI_RENDER_OFFSET
                : 0.0D;
    }
}
