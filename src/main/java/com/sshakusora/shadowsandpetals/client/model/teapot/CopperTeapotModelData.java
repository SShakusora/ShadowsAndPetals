package com.sshakusora.shadowsandpetals.client.model.teapot;

import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;

public final class CopperTeapotModelData {
    public static final ModelProperty<LidPose> LID_POSE = new ModelProperty<>();
    public static final ModelData CLOSED = ModelData.builder().with(LID_POSE, LidPose.CLOSED).build();
    public static final ModelData OPEN = ModelData.builder().with(LID_POSE, LidPose.OPEN).build();
    public static final ModelData ANIMATING = ModelData.builder().with(LID_POSE, LidPose.ANIMATING).build();

    private CopperTeapotModelData() {
    }

    public static ModelData of(LidPose pose) {
        return switch (pose) {
            case CLOSED -> CLOSED;
            case OPEN -> OPEN;
            case ANIMATING -> ANIMATING;
        };
    }

    public enum LidPose {
        CLOSED,
        OPEN,
        ANIMATING
    }
}
