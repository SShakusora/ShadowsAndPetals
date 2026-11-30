package com.sshakusora.shadowsandpetals.worldgen;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;

import java.util.Optional;

public final class ModTreeGrowers {
    public static final TreeGrower SAKURA =
            create("sakura", 0.10F, ModConfiguredFeatures.SAKURA, ModConfiguredFeatures.SAKURA_LARGE);
    public static final TreeGrower MAPLE =
            create("maple", 0.05F, ModConfiguredFeatures.MAPLE, ModConfiguredFeatures.MAPLE_LARGE);
    public static final TreeGrower GINKGO =
            create("ginkgo", 0.10F, ModConfiguredFeatures.GINKGO, ModConfiguredFeatures.GINKGO_LARGE);
    public static final TreeGrower AUTUMN_OAK = create("autumn_oak", ModConfiguredFeatures.AUTUMN_OAK);

    private ModTreeGrowers() {
    }

    private static TreeGrower create(String name, ResourceKey<ConfiguredFeature<?, ?>> feature) {
        return new TreeGrower(
                ShadowsAndPetals.asResource(name).toString(),
                Optional.empty(),
                Optional.of(feature),
                Optional.empty()
        );
    }

    private static TreeGrower create(
            String name,
            float secondaryChance,
            ResourceKey<ConfiguredFeature<?, ?>> tree,
            ResourceKey<ConfiguredFeature<?, ?>> secondaryTree
    ) {
        return new TreeGrower(
                ShadowsAndPetals.asResource(name).toString(),
                secondaryChance,
                Optional.empty(),
                Optional.empty(),
                Optional.of(tree),
                Optional.of(secondaryTree),
                Optional.empty(),
                Optional.empty()
        );
    }
}
