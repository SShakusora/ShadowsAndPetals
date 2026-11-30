package com.sshakusora.shadowsandpetals.worldgen;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.worldgen.feature.PrefabTreeFeature;
import com.sshakusora.shadowsandpetals.worldgen.feature.config.PrefabTreeConfiguration;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModFeatures {
    public static final DeferredRegister<Feature<?>> FEATURES =
            DeferredRegister.create(Registries.FEATURE, ShadowsAndPetals.MOD_ID);

    public static final DeferredHolder<Feature<?>, Feature<PrefabTreeConfiguration>> PREFAB_TREE =
            FEATURES.register(
                    "prefab_tree",
                    () -> new PrefabTreeFeature(PrefabTreeConfiguration.CODEC)
            );

    private ModFeatures() {
    }

    public static void init(IEventBus modBus) {
        FEATURES.register(modBus);
    }
}
