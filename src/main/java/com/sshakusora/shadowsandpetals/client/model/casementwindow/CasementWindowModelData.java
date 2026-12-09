package com.sshakusora.shadowsandpetals.client.model.casementwindow;

import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;

public final class CasementWindowModelData {
    public static final ModelProperty<Boolean> ANIMATED = new ModelProperty<>();
    public static final ModelData STATIC = ModelData.builder().with(ANIMATED, false).build();
    public static final ModelData DYNAMIC = ModelData.builder().with(ANIMATED, true).build();

    private CasementWindowModelData() {
    }
}
