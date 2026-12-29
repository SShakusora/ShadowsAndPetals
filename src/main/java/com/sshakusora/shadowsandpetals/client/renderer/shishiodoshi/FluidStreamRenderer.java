package com.sshakusora.shadowsandpetals.client.renderer.shishiodoshi;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.FastColor;
import net.minecraft.util.Mth;

/**
 * Draws fluid streams as flat ribbons, one pixel wide and visible from both sides.
 */
final class FluidStreamRenderer {
    /**
     * Texture heights per block of stream.
     */
    static final float V_PER_BLOCK = 0.5F;
    private static final float HALF_WIDTH = 0.48F / 16.0F;
    private static final float MIN_U = 0.5F - HALF_WIDTH * V_PER_BLOCK;
    private static final float MAX_U = 0.5F + HALF_WIDTH * V_PER_BLOCK;
    private static final float EPSILON = 1.0E-4F;

    private final VertexConsumer buffer;
    private final PoseStack.Pose pose;
    private final TextureAtlasSprite sprite;
    private final int color;
    private final StreamLight light;

    FluidStreamRenderer(MultiBufferSource buffers, PoseStack.Pose pose, ShishiOdoshiFluidRenderInfo info, StreamLight light) {
        // RenderType.translucent() targets a buffer that Fabulous graphics clears after block entities are drawn.
        this.buffer = buffers.getBuffer(Sheets.translucentCullBlockSheet());
        this.pose = pose;
        this.sprite = info.sprite();
        this.color = info.color();
        this.light = light;
    }

    private static float wrap(float v) {
        float wrapped = v - Mth.floor(v);
        return wrapped > 1.0F - EPSILON ? 0.0F : wrapped;
    }

    /**
     * Draws a straight ribbon. It is split wherever the texture wraps, the fade begins or the light
     * gradient changes, because vertices can only interpolate linearly between those places.
     *
     * @param startV     texture position at the start, in texture heights
     * @param fadeLength distance over which the end of the ribbon fades out, or 0
     */
    void draw(float centerX, float startY, float startZ, float endY, float endZ, float startV, float fadeLength) {
        float length = Mth.sqrt(Mth.square(endY - startY) + Mth.square(endZ - startZ));
        float fade = Math.min(fadeLength, length);
        float distance = 0.0F;
        while (length - distance > EPSILON) {
            float v = wrap(startV + distance * V_PER_BLOCK);
            float next = Math.min(length, distance + (1.0F - v) / V_PER_BLOCK);
            float fadeStart = length - fade;
            if (fadeStart - distance > EPSILON) {
                next = Math.min(next, fadeStart);
            }
            float y = Mth.lerp(distance / length, startY, endY);
            if (endY < startY) {
                float blockCentre = Mth.ceil(y - 0.5F - EPSILON) - 0.5F;
                next = Math.min(next, distance + (y - blockCentre) * length / (startY - endY));
            }

            quad(centerX,
                    y, Mth.lerp(distance / length, startZ, endZ), v, fadedColor(length - distance, fade),
                    Mth.lerp(next / length, startY, endY), Mth.lerp(next / length, startZ, endZ),
                    v + (next - distance) * V_PER_BLOCK, fadedColor(length - next, fade));
            distance = next;
        }
    }

    private int fadedColor(float distanceToEnd, float fade) {
        if (distanceToEnd >= fade) {
            return color;
        }
        return FastColor.ARGB32.color(Math.round(FastColor.ARGB32.alpha(color) * distanceToEnd / fade), color);
    }

    private void quad(float centerX, float startY, float startZ, float startV, int startColor,
                      float endY, float endZ, float endV, int endColor) {
        float minX = centerX - HALF_WIDTH;
        float maxX = centerX + HALF_WIDTH;
        int startLight = light.at(startY);
        int endLight = light.at(endY);

        vertex(minX, startY, startZ, MIN_U, startV, startColor, startLight);
        vertex(minX, endY, endZ, MIN_U, endV, endColor, endLight);
        vertex(maxX, endY, endZ, MAX_U, endV, endColor, endLight);
        vertex(maxX, startY, startZ, MAX_U, startV, startColor, startLight);

        vertex(maxX, startY, startZ, MAX_U, startV, startColor, startLight);
        vertex(maxX, endY, endZ, MAX_U, endV, endColor, endLight);
        vertex(minX, endY, endZ, MIN_U, endV, endColor, endLight);
        vertex(minX, startY, startZ, MIN_U, startV, startColor, startLight);
    }

    private void vertex(float x, float y, float z, float u, float v, int vertexColor, int packedLight) {
        buffer.addVertex(pose, x, y, z)
                .setColor(vertexColor)
                .setUv(sprite.getU(u), sprite.getV(v))
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(packedLight)
                // Facing up keeps directional shading from darkening the stream.
                .setNormal(pose, 0.0F, 1.0F, 0.0F);
    }
}
