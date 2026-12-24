package com.sshakusora.shadowsandpetals.client.renderer.shishiodoshi;

import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.BlockAndTintGetter;

/**
 * Packed light at a height relative to the rendered block.
 */
@FunctionalInterface
interface StreamLight {
    /**
     * Samples the light of every block between {@code pos} and the stream's end, blending linearly
     * between block centres. The block below the end is never sampled, as it may be solid and dark.
     */
    static StreamLight alongDrop(BlockAndTintGetter level, BlockPos pos, float bottomY, ShishiOdoshiFluidRenderInfo info) {
        int depth = Math.max(0, -Mth.floor(bottomY + 1.0E-3F));
        int[] samples = new int[depth + 1];
        var cursor = pos.mutable();
        for (int i = 0; i <= depth; i++) {
            samples[i] = info.applyLightEmission(LevelRenderer.getLightColor(level, cursor));
            cursor.move(0, -1, 0);
        }
        return y -> {
            float position = Mth.clamp(0.5F - y, 0.0F, depth);
            int index = Math.clamp(depth - 1, 0, (int) position);
            return blend(samples[index], samples[Math.min(index + 1, depth)], position - index);
        };
    }

    private static int blend(int from, int to, float progress) {
        int block = Mth.lerpInt(progress, from & 0xFFFF, to & 0xFFFF);
        int sky = Mth.lerpInt(progress, from >>> 16, to >>> 16);
        return sky << 16 | block;
    }

    int at(float y);
}
