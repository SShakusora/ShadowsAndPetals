package com.sshakusora.shadowsandpetals.client.model.box;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;

public final class BoxContentGeometry {
    public static final int LAYER_COUNT = 8;
    public static final float TOP_Y_OFFSET = 0.5F;
    private static final float MAX_MODEL_PROTRUSION = 1.0F / 16.0F;
    private static final float[][] LAYER_TRANSLATIONS = {
            {0.06878F, 0.0625F, 0.01436F},
            {-0.02615F, 0.1000F, -0.03102F},
            {0.0785F, 0.1375F, 0.03709F},
            {-0.02078F, 0.1750F, -0.02095F},
            {0.11643F, 0.2125F, 0.00902F},
            {-0.03524F, 0.2500F, -0.08755F},
            {0.04715F, 0.2875F, 0.11614F},
            {-0.06111F, 0.3250F, -0.01407F}
    };

    private static final long POSITION_X_SALT = 0xA24BAED4963EE407L;
    private static final long POSITION_Z_SALT = 0x9FB21C651E98DF25L;

    private BoxContentGeometry() {
    }

    public static float scale(boolean gui3d) {
        return gui3d ? 0.24F : 0.65F;
    }

    public static float blockModelScale(BoxModelBounds bounds) {
        float largestExtent = Math.max(bounds.maxX() - bounds.minX(),
                Math.max(bounds.maxY() - bounds.minY(), bounds.maxZ() - bounds.minZ()));
        if (largestExtent <= 1.0E-4F) {
            return scale(true);
        }

        return Math.min(scale(true), (0.5F + MAX_MODEL_PROTRUSION) / largestExtent);
    }

    public static float rotation(BlockPos pos, boolean topHalf, int layer) {
        return randomUnit(pos, topHalf, layer, 0xD1B54A32D192ED03L) * 360.0F;
    }

    private static float randomUnit(BlockPos pos, boolean topHalf, int layer, long salt) {
        long seed = pos.asLong() ^ (topHalf ? 0x9E3779B97F4A7C15L : 0L)
                ^ (salt * (layer + 1L));
        seed = (seed ^ (seed >>> 30)) * 0xBF58476D1CE4E5B9L;
        seed = (seed ^ (seed >>> 27)) * 0x94D049BB133111EBL;
        seed ^= seed >>> 31;
        return (float) ((seed >>> 40) * (1.0 / 16777216.0));
    }

    public static void applyLayer(PoseStack poseStack, BlockPos pos, boolean topHalf, int layer,
                                  float yOffset, float scale, boolean gui3d) {
        float[] translation = LAYER_TRANSLATIONS[layer];
        if (gui3d) {
            float y = yOffset + (layer / 4 == 0 ? 0.18F : 0.38F);
            translateCell(poseStack, pos, topHalf, layer, y);
            poseStack.mulPose(Axis.YP.rotationDegrees(rotation(pos, topHalf, layer)));
        } else {
            poseStack.translate(0.5D + translation[0], 0.5D + yOffset + translation[1], 0.5D + translation[2]);
            poseStack.translate(0.025D, -0.475D, 0.025D);
            poseStack.mulPose(Axis.YP.rotationDegrees(rotation(pos, topHalf, layer)));
            poseStack.mulPose(Axis.XN.rotationDegrees(90.0F));
        }
        poseStack.scale(scale, scale, scale);
    }

    /**
     * Places a block model by its measured geometry, anchoring half-facing layers at the seam.
     */
    public static void applyBlockModelLayer(PoseStack poseStack, BlockPos pos, boolean topHalf, int layer,
                                            float scale, BoxModelBounds bounds) {
        float modelHeight = (bounds.maxY() - bounds.minY()) * scale;
        float groupBase = topHalf ? 0.5F : 0.0F;
        float centerY = groupBase + 1 / 16F + (bounds.centerY() - bounds.minY()) * scale
                + (layer < 4 ? 0.0F : modelHeight);

        int cell = layer % 4;
        translateCell(poseStack, pos, false, cell, centerY);
        poseStack.mulPose(Axis.YP.rotationDegrees(rotation(pos, topHalf, layer)));
        poseStack.scale(scale, scale, scale);
        poseStack.translate(-bounds.centerX(), -bounds.centerY(), -bounds.centerZ());
    }

    private static void translateCell(PoseStack poseStack, BlockPos pos, boolean topHalf, int layer, float y) {
        int cell = layer % 4;
        float x = cell % 2 == 0 ? 0.30F : 0.70F;
        float z = cell < 2 ? 0.30F : 0.70F;
        x += (randomUnit(pos, topHalf, layer, POSITION_X_SALT) - 0.5F) * 0.12F;
        z += (randomUnit(pos, topHalf, layer, POSITION_Z_SALT) - 0.5F) * 0.12F;
        poseStack.translate(x, y, z);
    }

    public static void applyFacing(PoseStack poseStack, Direction facing) {
        float rotationDegree = switch (facing) {
            case EAST -> 90.0F;
            case SOUTH -> 180.0F;
            case WEST -> 270.0F;
            default -> 0.0F;
        };

        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(-rotationDegree));
        poseStack.translate(-0.5D, 0.0D, -0.5D);
    }

}
