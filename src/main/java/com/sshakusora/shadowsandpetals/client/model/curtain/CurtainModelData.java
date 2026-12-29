package com.sshakusora.shadowsandpetals.client.model.curtain;

import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;

public class CurtainModelData {
    public static final ModelProperty<Boolean> ANIMATED = new ModelProperty<>();
    public static final ModelData STATIC_MODEL_DATA = ModelData.builder().with(ANIMATED, false).build();
    public static final ModelData DYNAMIC_MODEL_DATA = ModelData.builder().with(ANIMATED, true).build();
}
