package com.sshakusora.shadowsandpetals.worldgen;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import com.sshakusora.shadowsandpetals.worldgen.feature.config.PrefabTreeConfiguration;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.OreConfiguration;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.foliageplacers.BlobFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.trunkplacers.StraightTrunkPlacer;
import net.minecraft.world.level.levelgen.structure.templatesystem.TagMatchTest;

import java.util.Arrays;
import java.util.List;

public final class ModConfiguredFeatures {
    public static final ResourceKey<ConfiguredFeature<?, ?>> SAKURA = key("sakura");
    public static final ResourceKey<ConfiguredFeature<?, ?>> SAKURA_LARGE = key("sakura_large");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MAPLE = key("maple");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MAPLE_LARGE = key("maple_large");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GINKGO = key("ginkgo");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GINKGO_LARGE = key("ginkgo_large");
    public static final ResourceKey<ConfiguredFeature<?, ?>> AUTUMN_OAK = key("autumn_oak");

    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_BAUXITE = key("ore_bauxite");
    public static final ResourceKey<ConfiguredFeature<?, ?>> ORE_BAUXITE_SMALL = key("ore_bauxite_small");

    private ModConfiguredFeatures() {
    }

    private static ResourceKey<ConfiguredFeature<?, ?>> key(String name) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, ShadowsAndPetals.asResource(name));
    }

    public static void bootstrap(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        context.register(SAKURA, new ConfiguredFeature<>(
                ModFeatures.PREFAB_TREE.get(),
                prefabTree(0.12F, 0.26F,
                        "sakura/small_1", "sakura/small_2", "sakura/small_3",
                        "sakura/middle_1", "sakura/middle_2")
        ));
        context.register(SAKURA_LARGE, new ConfiguredFeature<>(
                ModFeatures.PREFAB_TREE.get(),
                prefabTree(0.12F, 0.26F,
                        "sakura/large_1", "sakura/large_2", "sakura/large_3")
        ));

        context.register(MAPLE, new ConfiguredFeature<>(
                ModFeatures.PREFAB_TREE.get(),
                prefabTree(0.10F, 0.32F,
                        "maple/small_1", "maple/small_2", "maple/small_3",
                        "maple/middle_1", "maple/middle_2", "maple/middle_3")
        ));
        context.register(MAPLE_LARGE, new ConfiguredFeature<>(
                ModFeatures.PREFAB_TREE.get(),
                prefabTree(0.10F, 0.32F,
                        "maple/large_1", "maple/large_2")
        ));

        context.register(GINKGO, new ConfiguredFeature<>(
                ModFeatures.PREFAB_TREE.get(),
                prefabTree(0.08F, 0.24F,
                        "ginkgo/small_1", "ginkgo/small_2", "ginkgo/small_3",
                        "ginkgo/middle_1", "ginkgo/middle_2", "ginkgo/middle_3")
        ));
        context.register(GINKGO_LARGE, new ConfiguredFeature<>(
                ModFeatures.PREFAB_TREE.get(),
                prefabTree(0.08F, 0.24F,
                        "ginkgo/large_1", "ginkgo/large_2")
        ));

        context.register(AUTUMN_OAK, new ConfiguredFeature<>(
                Feature.TREE,
                autumnOakTree().ignoreVines().build()
        ));

        List<OreConfiguration.TargetBlockState> bauxiteOres = List.of(
                OreConfiguration.target(new TagMatchTest(BlockTags.STONE_ORE_REPLACEABLES),
                        ModBlocks.BAUXITE_ORE.get().defaultBlockState()),
                OreConfiguration.target(new TagMatchTest(BlockTags.DEEPSLATE_ORE_REPLACEABLES),
                        ModBlocks.DEEPSLATE_BAUXITE_ORE.get().defaultBlockState()));
        context.register(ORE_BAUXITE, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(bauxiteOres, 8)));
        context.register(ORE_BAUXITE_SMALL, new ConfiguredFeature<>(Feature.ORE, new OreConfiguration(bauxiteOres, 4)));

    }

    private static PrefabTreeConfiguration prefabTree(
            float leafSurfaceErosion,
            float leafNoiseScale,
            String... templates
    ) {
        return new PrefabTreeConfiguration(
                Arrays.stream(templates)
                        .map(ShadowsAndPetals::asResource)
                        .toList(),
                true,
                true,
                1,
                true,
                1,
                leafSurfaceErosion,
                leafNoiseScale
        );
    }

    private static TreeConfiguration.TreeConfigurationBuilder autumnOakTree() {
        return new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(Blocks.OAK_LOG),
                new StraightTrunkPlacer(4, 2, 0),
                BlockStateProvider.simple(ModBlocks.AUTUMN_OAK_LEAVES.get()),
                new BlobFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 3),
                new TwoLayersFeatureSize(1, 0, 1)
        );
    }
}
