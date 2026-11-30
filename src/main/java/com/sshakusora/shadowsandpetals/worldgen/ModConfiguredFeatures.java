package com.sshakusora.shadowsandpetals.worldgen;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.BootstrapContext;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.random.SimpleWeightedRandomList;
import net.minecraft.util.valueproviders.ConstantInt;
import net.minecraft.util.valueproviders.IntProvider;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.util.valueproviders.WeightedListInt;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.featuresize.TwoLayersFeatureSize;
import net.minecraft.world.level.levelgen.feature.foliageplacers.BlobFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.CherryFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.foliageplacers.FancyFoliagePlacer;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.minecraft.world.level.levelgen.feature.trunkplacers.CherryTrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.FancyTrunkPlacer;
import net.minecraft.world.level.levelgen.feature.trunkplacers.StraightTrunkPlacer;

import java.util.OptionalInt;

public final class ModConfiguredFeatures {
    public static final ResourceKey<ConfiguredFeature<?, ?>> SAKURA = key("sakura");
    public static final ResourceKey<ConfiguredFeature<?, ?>> MAPLE = key("maple");
    public static final ResourceKey<ConfiguredFeature<?, ?>> GINKGO = key("ginkgo");
    public static final ResourceKey<ConfiguredFeature<?, ?>> AUTUMN_OAK = key("autumn_oak");

    private ModConfiguredFeatures() {
    }

    private static ResourceKey<ConfiguredFeature<?, ?>> key(String name) {
        return ResourceKey.create(Registries.CONFIGURED_FEATURE, ShadowsAndPetals.asResource(name));
    }

    public static void bootstrap(BootstrapContext<ConfiguredFeature<?, ?>> context) {
        // Vanilla cherry branching and a broad, hanging canopy.
        context.register(SAKURA, new ConfiguredFeature<>(Feature.TREE,
                new TreeConfiguration.TreeConfigurationBuilder(
                        BlockStateProvider.simple(ModBlocks.SAKURA_LOG.get()),
                        new CherryTrunkPlacer(7, 1, 0,
                                new WeightedListInt(SimpleWeightedRandomList.<IntProvider>builder()
                                        .add(ConstantInt.of(1), 1).add(ConstantInt.of(2), 1)
                                        .add(ConstantInt.of(3), 1).build()),
                                UniformInt.of(2, 4), UniformInt.of(-4, -3), UniformInt.of(-1, 0)),
                        BlockStateProvider.simple(ModBlocks.SAKURA_LEAVES.get()),
                        new CherryFoliagePlacer(ConstantInt.of(4), ConstantInt.of(0), ConstantInt.of(5),
                                0.25F, 0.5F, 0.16666667F, 0.33333334F),
                        new TwoLayersFeatureSize(1, 0, 2)).ignoreVines().build()));
        // A branching, rounded maple and a taller, straight-trunked ginkgo.
        context.register(MAPLE, new ConfiguredFeature<>(Feature.TREE,
                new TreeConfiguration.TreeConfigurationBuilder(
                        BlockStateProvider.simple(ModBlocks.MAPLE_LOG.get()), new FancyTrunkPlacer(3, 7, 0),
                        BlockStateProvider.simple(ModBlocks.MAPLE_LEAVES.get()),
                        new FancyFoliagePlacer(ConstantInt.of(2), ConstantInt.of(4), 4),
                        new TwoLayersFeatureSize(0, 0, 0, OptionalInt.of(4))).ignoreVines().build()));
        context.register(GINKGO, new ConfiguredFeature<>(Feature.TREE,
                straightTree(ModBlocks.GINKGO_LOG.get(), ModBlocks.GINKGO_LEAVES.get(), 6, 3)));
        context.register(AUTUMN_OAK, new ConfiguredFeature<>(Feature.TREE,
                straightTree(Blocks.OAK_LOG, ModBlocks.AUTUMN_OAK_LEAVES.get(), 4, 2)));
    }

    private static TreeConfiguration straightTree(Block log, Block leaves, int height, int extraHeight) {
        return new TreeConfiguration.TreeConfigurationBuilder(
                BlockStateProvider.simple(log), new StraightTrunkPlacer(height, extraHeight, 0),
                BlockStateProvider.simple(leaves),
                new BlobFoliagePlacer(ConstantInt.of(2), ConstantInt.of(0), 3),
                new TwoLayersFeatureSize(1, 0, 1)).ignoreVines().build();
    }
}
