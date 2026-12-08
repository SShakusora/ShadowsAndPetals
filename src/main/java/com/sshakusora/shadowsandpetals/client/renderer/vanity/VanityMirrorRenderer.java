package com.sshakusora.shadowsandpetals.client.renderer.vanity;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.vanity.VanityBlock;
import com.sshakusora.shadowsandpetals.common.blockentity.VanityBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;

final class VanityMirrorRenderer {
    private static final float MIRROR_Z = 12.5F / 16;
    private static final float SURFACE_Z = MIRROR_Z - 0.0005F;
    private static final RenderType RENDER_TYPE = RenderType.entitySolid(
            ShadowsAndPetals.asResource("textures/block/vanity/mirror_white.png"));

    private VanityMirrorRenderer() {
    }

    static void render(VanityBlockEntity vanity, PoseStack poses, MultiBufferSource buffers) {
        var level = vanity.getLevel();
        var state = vanity.getBlockState();
        if (level == null || state.getValue(VanityBlock.HALF) != DoubleBlockHalf.LOWER) {
            return;
        }
        var upperPos = vanity.getBlockPos().above();
        var upper = level.getBlockState(upperPos);
        var facing = state.getValue(VanityBlock.FACING);
        if (!upper.is(state.getBlock()) || upper.getValue(VanityBlock.HALF) != DoubleBlockHalf.UPPER
                || upper.getValue(VanityBlock.FACING) != facing) {
            return;
        }

        // Invert the furniture's Y rotation for the actual camera, including third person.
        var renderCamera = Minecraft.getInstance().gameRenderer.getMainCamera();
        var camera = renderCamera.getPosition();
        double dx = camera.x - (upperPos.getX() + 0.5);
        double dz = camera.z - (upperPos.getZ() + 0.5);
        double viewX = -facing.getStepZ() * dx + facing.getStepX() * dz;
        double viewY = camera.y - (upperPos.getY() + 7.0 / 16);
        double viewZ = 0.5 - facing.getStepX() * dx - facing.getStepZ() * dz - MIRROR_Z;
        if (viewZ >= 0) {
            return;
        }
        var look = renderCamera.getLookVector();
        double lookX = -facing.getStepZ() * look.x() + facing.getStepX() * look.z();
        double lookZ = -facing.getStepX() * look.x() - facing.getStepZ() * look.z();
        var view = VanityMirrorAppearance.view(viewX, viewY, viewZ, lookX, look.y(), lookZ);
        int light = LevelRenderer.getLightColor(level, upperPos.relative(facing));

        poses.pushPose();
        poses.translate(0.5, 1, 0.5);
        poses.mulPose(Axis.YP.rotationDegrees(-facing.toYRot() - 180));
        poses.translate(-0.5, 0, -0.5);
        var consumer = buffers.getBuffer(RENDER_TYPE);
        // Exactly the two named mirror north faces in vanity_upper.json. The 9 texels
        // in the top strip span 8.5 model units, not 9 model units.
        renderGrid(poses.last(), consumer, view, light, 2.5F, 1, 13.5F, 12, 11, 11);
        renderGrid(poses.last(), consumer, view, light, 3.75F, 12, 12.25F, 13, 9, 1);
        poses.popPose();
    }

    private static void renderGrid(PoseStack.Pose pose, VertexConsumer consumer,
                                   VanityMirrorAppearance.View view, int light,
                                   float minX, float minY, float maxX, float maxY,
                                   int columns, int rows) {
        for (int row = 0; row < rows; row++) {
            float y0 = (minY + (maxY - minY) * row / rows) / 16;
            float y1 = (minY + (maxY - minY) * (row + 1) / rows) / 16;
            for (int column = 0; column < columns; column++) {
                float x0 = (minX + (maxX - minX) * column / columns) / 16;
                float x1 = (minX + (maxX - minX) * (column + 1) / columns) / 16;
                int color = VanityMirrorAppearance.color((x0 + x1) * 0.5F, (y0 + y1) * 0.5F, view);
                // Clockwise from +Z: the front of this quad faces local north (-Z).
                vertex(pose, consumer, x0, y0, color, light);
                vertex(pose, consumer, x0, y1, color, light);
                vertex(pose, consumer, x1, y1, color, light);
                vertex(pose, consumer, x1, y0, color, light);
            }
        }
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer consumer,
                               float x, float y, int color, int light) {
        consumer.addVertex(pose, x, y, SURFACE_Z)
                .setColor(color)
                .setUv(0.5F, 0.5F)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(pose, 0, 0, -1);
    }
}
