package com.sshakusora.shadowsandpetals.common.block.bonsai;

import net.minecraft.world.level.block.state.properties.RotationSegment;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

public final class BonsaiModelTransform {

    public static final float MODEL_AUTHORING_ROTATION_DEGREES = 90.0F;

    private BonsaiModelTransform() {
    }

    public static float rotationDegrees(int rotationSegment) {
        return -RotationSegment.convertToDegrees(rotationSegment)
                + MODEL_AUTHORING_ROTATION_DEGREES;
    }

    public static Matrix4f aroundBlockCenter(int rotationSegment) {
        return new Matrix4f()
                .translate(0.5F, 0.0F, 0.5F)
                .rotateY((float) Math.toRadians(rotationDegrees(rotationSegment)))
                .translate(-0.5F, 0.0F, -0.5F);
    }

    public static Vec3 transformModelPoint(Vec3 point, int rotationSegment) {
        double angle = Math.toRadians(rotationDegrees(rotationSegment));
        double sin = Math.sin(angle);
        double cos = Math.cos(angle);
        double relativeX = point.x - 8.0D;
        double relativeZ = point.z - 8.0D;
        return new Vec3(
                relativeX * cos + relativeZ * sin + 8.0D,
                point.y,
                -relativeX * sin + relativeZ * cos + 8.0D
        );
    }
}
