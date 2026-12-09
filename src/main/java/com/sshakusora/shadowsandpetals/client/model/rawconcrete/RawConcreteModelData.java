package com.sshakusora.shadowsandpetals.client.model.rawconcrete;

import net.minecraft.core.Direction;
import net.neoforged.neoforge.client.model.data.ModelProperty;

import java.util.Map;

public class RawConcreteModelData {
    static final ModelProperty<Map<Direction, Integer>> TILES = new ModelProperty<>();

    public RawConcreteModelData() {
    }
}
