package com.sshakusora.shadowsandpetals.client.renderer.shishiodoshi;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;

/**
 * Measurements of the bamboo tube model at rest, facing north, in blocks.
 */
final class ShishiOdoshiGeometry {
    /**
     * Where the pipe's stream enters the tube.
     */
    static final TubePoint OPENING = new TubePoint(10.863334F / 16.0F, 4.377651F / 16.0F);
    /**
     * The lip of the tube, where the fluid pours out.
     */
    static final TubePoint OUTLET = new TubePoint(10.881578F / 16.0F, 3.259766F / 16.0F);
    /**
     * The bottom of the tube's cavity, where the pour starts.
     */
    static final TubePoint INSIDE = new TubePoint(8.111086F / 16.0F, 8.581831F / 16.0F);
    private static final float PIVOT_X = 8.0F / 16.0F;
    private static final float PIVOT_Y = 9.0F / 16.0F;
    private static final float PIVOT_Z = 9.0F / 16.0F;

    private ShishiOdoshiGeometry() {
    }

    /**
     * Turns the pose from the north-facing model space to the block's facing.
     */
    static void rotateToFacing(PoseStack poses, Direction facing) {
        poses.rotateAround(Axis.YP.rotationDegrees(180.0F - facing.toYRot()), 0.5F, 0.0F, 0.5F);
    }

    static void tilt(PoseStack poses, float degrees) {
        poses.rotateAround(Axis.XP.rotationDegrees(degrees), PIVOT_X, PIVOT_Y, PIVOT_Z);
    }

    /**
     * A point on the tube, on the plane it tilts in.
     */
    record TubePoint(float y, float z) {
        TubePoint tilted(float degrees) {
            float cos = Mth.cos(degrees * Mth.DEG_TO_RAD);
            float sin = Mth.sin(degrees * Mth.DEG_TO_RAD);
            float relativeY = y - PIVOT_Y;
            float relativeZ = z - PIVOT_Z;
            return new TubePoint(
                    PIVOT_Y + cos * relativeY - sin * relativeZ,
                    PIVOT_Z + sin * relativeY + cos * relativeZ
            );
        }
    }
}
