package com.sshakusora.shadowsandpetals.client.renderer.shishiodoshi;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sshakusora.shadowsandpetals.common.block.shishiodoshi.ShishiOdoshiFluids;
import com.sshakusora.shadowsandpetals.common.block.shishiodoshi.ShishiOdoshiPipeBlock;
import com.sshakusora.shadowsandpetals.common.blockentity.ShishiOdoshiPipeBlockEntity;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public final class ShishiOdoshiPipeBlockEntityRenderer implements BlockEntityRenderer<ShishiOdoshiPipeBlockEntity> {
    private static final float CHANNEL_Y = 1.02F / 16.0F;
    private static final float SOURCE_Z = 15.98F / 16.0F;
    /**
     * Keeps the falling stream just clear of the pipe's mouth.
     */
    private static final float MOUTH_OFFSET = 0.02F / 16.0F;
    private static final float FADE_LENGTH = 2.0F / 16.0F;
    private static final double V_PER_TICK = 1.0D / 40.0D;
    /**
     * Used when nothing below stops the stream.
     */
    private static final float DEFAULT_BOTTOM_Y = ShishiOdoshiGeometry.OPENING.y() - 1.0F;

    public ShishiOdoshiPipeBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    /**
     * The height at which the stream ends, relative to the pipe.
     */
    private static float bottomY(ShishiOdoshiPipeBlockEntity pipe, float partialTick) {
        int pipeY = pipe.getBlockPos().getY();
        var shishiOdoshi = pipe.getConnectedShishiOdoshi();
        if (shishiOdoshi != null) {
            return ShishiOdoshiGeometry.OPENING.tilted(shishiOdoshi.getTipAngle(partialTick)).y()
                    + shishiOdoshi.getBlockPos().getY() - pipeY;
        }
        var impact = pipe.getImpactPosition();
        return impact == null ? DEFAULT_BOTTOM_Y : (float) (impact.y - pipeY);
    }

    @Override
    public AABB getRenderBoundingBox(ShishiOdoshiPipeBlockEntity pipe) {
        var box = new AABB(pipe.getBlockPos());
        return pipe.getSourceFluid() == null
                ? box
                : box.expandTowards(0.0D, Math.min(-1.0D, bottomY(pipe, 0.0F)), 0.0D);
    }

    @Override
    public boolean shouldRender(ShishiOdoshiPipeBlockEntity pipe, Vec3 camera) {
        // Measured to the whole stream, so a long drop stays visible from its lower end.
        double viewDistance = getViewDistance();
        return pipe.getSourceFluid() != null
                && getRenderBoundingBox(pipe).distanceToSqr(camera) < viewDistance * viewDistance;
    }

    @Override
    public boolean shouldRenderOffScreen(ShishiOdoshiPipeBlockEntity pipe) {
        return true;
    }

    @Override
    public void render(ShishiOdoshiPipeBlockEntity pipe, float partialTick, PoseStack poses,
                       MultiBufferSource buffers, int light, int overlay) {
        var level = pipe.getLevel();
        var fluid = pipe.getSourceFluid();
        if (level == null || fluid == null) {
            return;
        }

        var state = pipe.getBlockState();
        var length = state.getValue(ShishiOdoshiPipeBlock.LENGTH);
        var info = ShishiOdoshiFluidRenderInfo.of(fluid, level, pipe.getBlockPos());
        float bottomY = bottomY(pipe, partialTick);
        float mouthZ = length.outletZ() - MOUTH_OFFSET;
        double scroll = (level.getGameTime() + (double) partialTick)
                * ShishiOdoshiFluids.properties(fluid).animationSpeed() * V_PER_TICK;
        float startV = (float) (Math.floor(scroll) - scroll);

        poses.pushPose();
        ShishiOdoshiGeometry.rotateToFacing(poses, state.getValue(ShishiOdoshiPipeBlock.FACING));
        var stream = new FluidStreamRenderer(buffers, poses.last(), info,
                StreamLight.alongDrop(level, pipe.getBlockPos(), bottomY, info));
        stream.draw(length.outletX(), CHANNEL_Y, SOURCE_Z, CHANNEL_Y, mouthZ, startV, 0.0F);
        stream.draw(length.outletX(), CHANNEL_Y, mouthZ, bottomY, mouthZ,
                startV + (SOURCE_Z - mouthZ) * FluidStreamRenderer.V_PER_BLOCK, FADE_LENGTH);
        poses.popPose();
    }
}
