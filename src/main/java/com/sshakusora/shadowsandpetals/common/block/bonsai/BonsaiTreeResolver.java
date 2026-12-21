package com.sshakusora.shadowsandpetals.common.block.bonsai;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.logging.LogUtils;
import com.mojang.serialization.Codec;
import com.mojang.serialization.JsonOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.grower.TreeGrower;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.levelgen.feature.stateproviders.BlockStateProvider;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

public final class BonsaiTreeResolver extends SimpleJsonResourceReloadListener {
    public static final Codec<Definition> DEFINITION_CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ResourceLocation.CODEC.fieldOf("sapling").forGetter(Definition::sapling),
            ResourceLocation.CODEC.fieldOf("trunk").forGetter(Definition::trunk),
            ResourceLocation.CODEC.optionalFieldOf("leaves").forGetter(Definition::leaves)
    ).apply(instance, Definition::new));
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new Gson();
    private static final ResourceLocation DEFAULT_LEAVES = ResourceLocation.withDefaultNamespace("oak_leaves");
    private static final BonsaiTreeResolver INSTANCE = new BonsaiTreeResolver();
    private static final Set<ResourceLocation> WARNED_FALLBACKS = ConcurrentHashMap.newKeySet();
    private static final Set<ResourceLocation> WARNED_INFERENCE = ConcurrentHashMap.newKeySet();

    private static final int PROVIDER_SAMPLES = 32;
    private static final long TRUNK_SAMPLE_SEED = 0x5341505F5452554EL;
    private static final long LEAVES_SAMPLE_SEED = 0x5341505F4C454146L;

    private volatile Map<ResourceLocation, Definition> dataMappings = Map.of();

    private BonsaiTreeResolver() {
        super(GSON, "bonsai_trees");
    }

    public static void addReloadListener(AddReloadListenerEvent event) {
        event.addListener(INSTANCE);
    }

    public static @Nullable Result resolve(Block saplingBlock) {
        if (!(saplingBlock instanceof SaplingBlock)) {
            return null;
        }

        ResourceLocation saplingId = BuiltInRegistries.BLOCK.getKey(saplingBlock);
        Result resolved = resolveExplicit(saplingId);
        if (resolved != null) {
            return resolved;
        }

        return fallback(saplingId);
    }

    public static @Nullable Result resolve(ServerLevel level, BlockPos pos, Block saplingBlock) {
        if (!(saplingBlock instanceof SaplingBlock)) {
            return null;
        }

        ResourceLocation saplingId = BuiltInRegistries.BLOCK.getKey(saplingBlock);
        Result explicit = resolveExplicit(saplingId);
        if (explicit != null) {
            return explicit;
        }

        Result inferred = inferFromTreeGrower(level, pos, (SaplingBlock) saplingBlock);
        if (inferred != null) {
            return inferred;
        }

        return fallback(saplingId);
    }

    private static @Nullable Result resolveExplicit(ResourceLocation saplingId) {
        Definition definition = INSTANCE.dataMappings.get(saplingId);
        return definition == null ? null : definition.resolveBlocks();
    }

    private static Result fallback(ResourceLocation saplingId) {
        if (WARNED_FALLBACKS.add(saplingId)) {
            LOGGER.warn("No valid bonsai mapping or standard tree configuration for {}; falling back to oak", saplingId);
        }
        return new Result(Blocks.OAK_LOG, Blocks.OAK_LEAVES);
    }

    private static @Nullable Result inferFromTreeGrower(
            ServerLevel level,
            BlockPos pos,
            SaplingBlock sapling
    ) {
        TreeGrower grower = treeGrower(sapling);
        if (grower == null) {
            return null;
        }
        var configuredFeatures = level.registryAccess().lookupOrThrow(Registries.CONFIGURED_FEATURE);
        List<Result> candidates = new ArrayList<>();

        for (Optional<ResourceKey<ConfiguredFeature<?, ?>>> key : featureKeys(grower)) {
            if (key.isEmpty()) {
                continue;
            }

            var holder = configuredFeatures.get(key.get());
            if (holder.isEmpty() || !(holder.get().value().config() instanceof TreeConfiguration tree)) {
                continue;
            }

            Block trunk = sampleProvider(tree.trunkProvider, level, pos, TRUNK_SAMPLE_SEED);
            Block leaves = sampleProvider(tree.foliageProvider, level, pos, LEAVES_SAMPLE_SEED);
            if (isUsableBlock(trunk) && isUsableBlock(leaves)) {
                candidates.add(new Result(trunk, leaves));
            }
        }

        if (candidates.isEmpty()) {
            return null;
        }

        Result selected = candidates.getFirst();
        for (int i = 1; i < candidates.size(); i++) {
            Result candidate = candidates.get(i);
            if (!selected.equals(candidate)) {
                ResourceLocation saplingId = BuiltInRegistries.BLOCK.getKey(sapling);
                if (WARNED_INFERENCE.add(saplingId)) {
                    LOGGER.warn(
                            "TreeGrower for {} has differing trunk/foliage providers; using the first resolvable configuration",
                            saplingId
                    );
                }
                break;
            }
        }
        return selected;
    }

    private static List<Optional<ResourceKey<ConfiguredFeature<?, ?>>>> featureKeys(
            TreeGrower grower
    ) {
        return List.of(
                readFeatureKey(grower, "tree"),
                readFeatureKey(grower, "secondaryTree"),
                readFeatureKey(grower, "flowers"),
                readFeatureKey(grower, "secondaryFlowers"),
                readFeatureKey(grower, "megaTree"),
                readFeatureKey(grower, "secondaryMegaTree")
        );
    }

    private static @Nullable Block sampleProvider(
            BlockStateProvider provider,
            ServerLevel level,
            BlockPos pos,
            long seed
    ) {
        Map<Block, Integer> counts = new LinkedHashMap<>();
        for (int i = 0; i < PROVIDER_SAMPLES; i++) {
            try {
                BlockState state = provider.getState(RandomSource.create(seed + i), pos);
                if (!state.isAir()) {
                    counts.merge(state.getBlock(), 1, Integer::sum);
                }
            } catch (RuntimeException exception) {
                LOGGER.debug("Could not sample bonsai block-state provider", exception);
            }
        }
        return counts.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse(null);
    }

    private static boolean isUsableBlock(@Nullable Block block) {
        return block != null && block != Blocks.AIR;
    }

    private static @Nullable Block getRegisteredBlock(ResourceLocation id) {
        Block block = BuiltInRegistries.BLOCK.get(id);
        return block == Blocks.AIR ? null : block;
    }

    private static @Nullable TreeGrower treeGrower(SaplingBlock sapling) {
        try {
            var field = SaplingBlock.class.getDeclaredField("treeGrower");
            field.setAccessible(true);
            return (TreeGrower) field.get(sapling);
        } catch (ReflectiveOperationException | RuntimeException exception) {
            LOGGER.debug("Could not read sapling tree grower", exception);
            return null;
        }
    }

    @SuppressWarnings("unchecked")
    private static Optional<ResourceKey<ConfiguredFeature<?, ?>>> readFeatureKey(
            TreeGrower grower,
            String name
    ) {
        try {
            var field = TreeGrower.class.getDeclaredField(name);
            field.setAccessible(true);
            return (Optional<ResourceKey<ConfiguredFeature<?, ?>>>) field.get(grower);
        } catch (ReflectiveOperationException | RuntimeException exception) {
            LOGGER.debug("Could not read tree grower feature {}", name, exception);
            return Optional.empty();
        }
    }

    @Override
    protected void apply(
            Map<ResourceLocation, JsonElement> loaded,
            ResourceManager resourceManager,
            ProfilerFiller profiler
    ) {
        Map<ResourceLocation, Definition> bySapling = new HashMap<>();
        for (Map.Entry<ResourceLocation, JsonElement> entry : loaded.entrySet()) {
            Definition definition = DEFINITION_CODEC.parse(JsonOps.INSTANCE, entry.getValue())
                    .resultOrPartial(error -> LOGGER.error("Could not parse bonsai mapping {}: {}", entry.getKey(), error))
                    .orElse(null);
            if (definition == null) {
                continue;
            }
            Definition previous = bySapling.put(definition.sapling(), definition);
            if (previous != null) {
                LOGGER.warn(
                        "Multiple bonsai mappings target sapling {}; using the last loaded definition",
                        definition.sapling()
                );
            }
        }
        dataMappings = Map.copyOf(bySapling);
        WARNED_FALLBACKS.clear();
        WARNED_INFERENCE.clear();
        LOGGER.debug("Loaded {} bonsai tree mappings", dataMappings.size());
    }

    public record Definition(ResourceLocation sapling, ResourceLocation trunk, Optional<ResourceLocation> leaves) {
        public Definition {
            Objects.requireNonNull(sapling, "sapling");
            Objects.requireNonNull(trunk, "trunk");
            Objects.requireNonNull(leaves, "leaves");
        }

        private @Nullable Result resolveBlocks() {
            Block trunkBlock = getRegisteredBlock(trunk);
            Block leavesBlock = getRegisteredBlock(leaves.orElse(DEFAULT_LEAVES));
            return trunkBlock == null || leavesBlock == null
                    ? null
                    : new Result(trunkBlock, leavesBlock);
        }
    }

    public record Result(Block trunkBlock, Block leavesBlock) {
    }
}
