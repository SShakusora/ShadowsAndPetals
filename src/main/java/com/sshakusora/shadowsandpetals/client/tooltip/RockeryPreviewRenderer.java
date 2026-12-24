package com.sshakusora.shadowsandpetals.client.tooltip;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sshakusora.shadowsandpetals.common.block.rockery.RockeryDimensions;
import com.sshakusora.shadowsandpetals.common.block.rockery.RockeryPart;
import com.sshakusora.shadowsandpetals.common.blockentity.RockeryBlockEntity;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;

/**
 * Draws a rockery, or the stone it is carved from, inside a square of the GUI.
 */
public final class RockeryPreviewRenderer {
    // Positive because the vertical axis is mirrored for the GUI's downward Y.
    private static final float PITCH = 30.0F;
    private static final float BASE_YAW = -45.0F;
    private static final float FILL = 0.78F;
    private static final double OUTLINE_OFFSET = 0.0025D;

    private RockeryPreviewRenderer() {
    }

    public static void renderRockery(GuiGraphics graphics, RockeryDimensions dimensions, int x, int y, int size,
                                     float yaw) {
        render(graphics, dimensions, x, y, size, yaw, ModBlocks.ROCKERY.get().defaultBlockState(), -1);
    }

    /**
     * @param selectedPart the block to outline, or -1 for none
     */
    public static void renderStone(GuiGraphics graphics, RockeryDimensions dimensions, int x, int y, int size,
                                   float yaw, int selectedPart) {
        render(graphics, dimensions, x, y, size, yaw, Blocks.STONE.defaultBlockState(), selectedPart);
    }

    private static void render(GuiGraphics graphics, RockeryDimensions dimensions, int x, int y, int size,
                               float yaw, BlockState state, int selectedPart) {
        float scale = scale(dimensions, size);
        PoseStack pose = graphics.pose();
        pose.pushPose();
        pose.translate(x + size / 2.0F, y + size / 2.0F, 100.0F);
        pose.scale(scale, -scale, scale);
        pose.mulPose(rotation(yaw));
        pose.translate(-dimensions.width() / 2.0F, -dimensions.height() / 2.0F, -dimensions.depth() / 2.0F);
        for (int part = 0; part < dimensions.partCount(); part++) {
            Vec3i position = dimensions.localPos(part);
            pose.pushPose();
            pose.translate(position.getX(), position.getY(), position.getZ());
            Minecraft.getInstance().getBlockRenderer().renderSingleBlock(state, pose,
                    graphics.bufferSource(), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY,
                    RockeryBlockEntity.modelData(new RockeryPart(dimensions, part)), null);
            pose.popPose();
        }
        if (selectedPart >= 0) {
            AABB box = AABB.unitCubeFromLowerCorner(Vec3.atLowerCornerOf(
                    dimensions.localPos(selectedPart))).inflate(OUTLINE_OFFSET);
            LevelRenderer.renderLineBox(pose, graphics.bufferSource().getBuffer(RenderType.lines()), box,
                    1.0F, 1.0F, 1.0F, 1.0F);
        }
        pose.popPose();
        graphics.flush();
    }

    /**
     * Returns the block whose projected center is nearest to the pointer, or -1 when none is close.
     */
    public static int partAt(RockeryDimensions dimensions, int x, int y, int size, float yaw,
                             double mouseX, double mouseY) {
        Matrix4f rotation = rotation(yaw);
        float scale = scale(dimensions, size);
        double nearest = Mth.square(scale * 0.72F);
        int result = -1;
        for (int part = 0; part < dimensions.partCount(); part++) {
            Vec3i position = dimensions.localPos(part);
            Vector3f center = rotation.transformPosition(new Vector3f(
                    position.getX() + 0.5F - dimensions.width() / 2.0F,
                    position.getY() + 0.5F - dimensions.height() / 2.0F,
                    position.getZ() + 0.5F - dimensions.depth() / 2.0F));
            double distance = Mth.square(mouseX - (x + size / 2.0F + center.x * scale))
                    + Mth.square(mouseY - (y + size / 2.0F - center.y * scale));
            if (distance < nearest) {
                nearest = distance;
                result = part;
            }
        }
        return result;
    }

    private static Matrix4f rotation(float yaw) {
        return new Matrix4f().rotateX(PITCH * Mth.DEG_TO_RAD).rotateY((BASE_YAW + yaw) * Mth.DEG_TO_RAD);
    }

    /**
     * The largest scale at which the structure stays inside the square at every yaw.
     */
    private static float scale(RockeryDimensions dimensions, int size) {
        float diagonal = Mth.sqrt(Mth.square(dimensions.width()) + Mth.square(dimensions.depth()));
        float height = dimensions.height() * Mth.cos(PITCH * Mth.DEG_TO_RAD)
                + diagonal * Mth.sin(PITCH * Mth.DEG_TO_RAD);
        return size * FILL / Math.max(diagonal, height);
    }
}
