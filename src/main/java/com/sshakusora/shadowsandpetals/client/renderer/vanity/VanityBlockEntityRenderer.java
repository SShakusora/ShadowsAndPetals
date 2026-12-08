package com.sshakusora.shadowsandpetals.client.renderer.vanity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sshakusora.shadowsandpetals.client.model.vanity.VanityModels;
import com.sshakusora.shadowsandpetals.common.block.vanity.VanityBlock;
import com.sshakusora.shadowsandpetals.common.blockentity.VanityBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.RenderTypeHelper;
import net.neoforged.neoforge.client.model.data.ModelData;

public final class VanityBlockEntityRenderer implements BlockEntityRenderer<VanityBlockEntity> {
    private final BlockRenderDispatcher dispatcher;

    public VanityBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        dispatcher = context.getBlockRenderDispatcher();
    }

    @Override
    public AABB getRenderBoundingBox(VanityBlockEntity vanity) {
        return new AABB(vanity.getBlockPos()).inflate(1);
    }

    @Override
    public void render(VanityBlockEntity vanity, float partialTick, PoseStack poses,
                       MultiBufferSource buffers, int light, int overlay) {
        VanityMirrorRenderer.render(vanity, poses, buffers);
        var state = vanity.getBlockState();
        var model = VanityModels.drawer(state.getBlock());
        poses.pushPose();
        poses.translate(0.5, 0, 0.5);
        poses.mulPose(Axis.YP.rotationDegrees(-state.getValue(VanityBlock.FACING).toYRot() - 180));
        poses.translate(-0.5, 0, -0.5);
        poses.translate(0, 0, -vanity.drawerDistance(partialTick));
        for (var type : model.getRenderTypes(state, RandomSource.create(42), ModelData.EMPTY)) {
            dispatcher.getModelRenderer().renderModel(poses.last(),
                    buffers.getBuffer(RenderTypeHelper.getEntityRenderType(type, false)),
                    state, model, 1, 1, 1, light, overlay, ModelData.EMPTY, type);
        }
        poses.popPose();
    }
}
