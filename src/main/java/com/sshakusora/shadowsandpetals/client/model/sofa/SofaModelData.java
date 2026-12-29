package com.sshakusora.shadowsandpetals.client.model.sofa;

import net.minecraft.core.Direction;
import net.neoforged.neoforge.client.model.data.ModelProperty;

import java.util.Set;

public final class SofaModelData {
    /**
     * World-space sides whose armrest meets an armrest of the neighbouring sofa.
     */
    static final ModelProperty<Set<Direction>> CLIPPED_ARMS = new ModelProperty<>();

    private SofaModelData() {
    }
}
