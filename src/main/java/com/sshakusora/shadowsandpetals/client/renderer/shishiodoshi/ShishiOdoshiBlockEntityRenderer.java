package com.sshakusora.shadowsandpetals.client.renderer.shishiodoshi;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sshakusora.shadowsandpetals.client.model.shishiodoshi.ShishiOdoshiModels;
import com.sshakusora.shadowsandpetals.common.block.shishiodoshi.ShishiOdoshiBlock;
import com.sshakusora.shadowsandpetals.common.blockentity.ShishiOdoshiBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.RenderTypeHelper;
import net.neoforged.neoforge.client.model.data.ModelData;

public final class ShishiOdoshiBlockEntityRenderer implements BlockEntityRenderer<ShishiOdoshiBlockEntity> {
    private static final float POUR_X = 0.5F;
    private static final float POUR_BOTTOM_Y = 3.02F / 16.0F;
    private static final float POUR_STRIP_LENGTH = 3.5F / 16.0F;
    /**
     * Ticks the head of the pour takes to travel from the cavity to the lip of the tube.
     */
    private static final float TUBE_EXIT_DURATION =
            ShishiOdoshiBlockEntity.TIPPING_DURATION - ShishiOdoshiBlockEntity.POUR_START_TICK;

    private final BlockRenderDispatcher dispatcher;

    public ShishiOdoshiBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        dispatcher = context.getBlockRenderDispatcher();
    }

    /**
     * Draws a short strip of fluid sliding out of the tube and then falling onto the rock.
     */
    private static void renderPour(ShishiOdoshiBlockEntity shishiOdoshi, float tipAngle, float progress,
                                   PoseStack poses, MultiBufferSource buffers, int light) {
        var level = shishiOdoshi.getLevel();
        if (level == null || progress < 0.0F || progress >= 1.0F) {
            return;
        }

        float elapsedTicks = progress * ShishiOdoshiBlockEntity.POUR_DURATION;
        // The tube swings back while the last of the fluid is still falling from its lowest point.
        float pathAngle = elapsedTicks > TUBE_EXIT_DURATION ? ShishiOdoshiBlockEntity.MAX_TIP_ANGLE : tipAngle;
        var inside = ShishiOdoshiGeometry.INSIDE.tilted(pathAngle);
        var outlet = ShishiOdoshiGeometry.OUTLET.tilted(pathAngle);
        float tubeLength = Mth.sqrt(Mth.square(outlet.y() - inside.y()) + Mth.square(outlet.z() - inside.z()));
        float totalLength = tubeLength + outlet.y() - POUR_BOTTOM_Y;
        float tail = elapsedTicks * tubeLength / TUBE_EXIT_DURATION;
        float head = Math.min(totalLength, tail + POUR_STRIP_LENGTH);

        var info = ShishiOdoshiFluidRenderInfo.of(shishiOdoshi.getFluid(), level, shishiOdoshi.getBlockPos());
        int streamLight = info.applyLightEmission(light);
        var stream = new FluidStreamRenderer(buffers, poses.last(), info, y -> streamLight);
        if (tail < tubeLength) {
            float start = tail / tubeLength;
            float end = Math.min(1.0F, head / tubeLength);
            stream.draw(POUR_X,
                    Mth.lerp(start, inside.y(), outlet.y()), Mth.lerp(start, inside.z(), outlet.z()),
                    Mth.lerp(end, inside.y(), outlet.y()), Mth.lerp(end, inside.z(), outlet.z()),
                    0.0F, 0.0F);
        }
        float fallStart = Math.max(tubeLength, tail);
        if (head > fallStart) {
            stream.draw(POUR_X,
                    outlet.y() - (fallStart - tubeLength), outlet.z(),
                    outlet.y() - (head - tubeLength), outlet.z(),
                    (fallStart - tail) * FluidStreamRenderer.V_PER_BLOCK, 0.0F);
        }
    }

    @Override
    public void render(ShishiOdoshiBlockEntity shishiOdoshi, float partialTick, PoseStack poses,
                       MultiBufferSource buffers, int light, int overlay) {
        var state = shishiOdoshi.getBlockState();
        float tipAngle = shishiOdoshi.getTipAngle(partialTick);
        poses.pushPose();
        ShishiOdoshiGeometry.rotateToFacing(poses, state.getValue(ShishiOdoshiBlock.FACING));
        renderTube(state, tipAngle, poses, buffers, light, overlay);
        renderPour(shishiOdoshi, tipAngle, shishiOdoshi.getPourProgress(partialTick), poses, buffers, light);
        poses.popPose();
    }

    private void renderTube(BlockState state, float tipAngle, PoseStack poses,
                            MultiBufferSource buffers, int light, int overlay) {
        var model = ShishiOdoshiModels.tube();
        poses.pushPose();
        ShishiOdoshiGeometry.tilt(poses, tipAngle);
        for (var type : model.getRenderTypes(state, RandomSource.create(42), ModelData.EMPTY)) {
            dispatcher.getModelRenderer().renderModel(poses.last(),
                    buffers.getBuffer(RenderTypeHelper.getEntityRenderType(type, false)),
                    state, model, 1, 1, 1, light, overlay, ModelData.EMPTY, type);
        }
        poses.popPose();
    }
}
