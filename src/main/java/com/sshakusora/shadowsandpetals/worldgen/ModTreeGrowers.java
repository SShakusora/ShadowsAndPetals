package com.sshakusora.shadowsandpetals.worldgen;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

import java.util.Optional;

public final class ModTreeGrowers {
    public static final TreeGrower SAKURA = create("sakura", ModConfiguredFeatures.SAKURA);
    public static final TreeGrower MAPLE = create("maple", ModConfiguredFeatures.MAPLE);
    public static final TreeGrower GINKGO = create("ginkgo", ModConfiguredFeatures.GINKGO);
    public static final TreeGrower AUTUMN_OAK = create("autumn_oak", ModConfiguredFeatures.AUTUMN_OAK);

    private ModTreeGrowers() {
    }

    private static TreeGrower create(String name, ResourceKey<ConfiguredFeature<?, ?>> feature) {
        return new TreeGrower(ShadowsAndPetals.asResource(name).toString(),
                Optional.empty(), Optional.of(feature), Optional.empty());
    }
}
