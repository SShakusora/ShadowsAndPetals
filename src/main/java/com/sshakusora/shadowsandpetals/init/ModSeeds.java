package com.sshakusora.shadowsandpetals.init;

import com.sshakusora.registration.RegistryHub;
import com.sshakusora.registration.datagen.DatagenRegistries;
import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.seed.SeedBuilder;
import com.sshakusora.shadowsandpetals.common.seed.SeedItem;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.List;

public final class ModSeeds {
    private static final RegistryHub REGISTRIES = ShadowsAndPetals.getRegistries();
    private static final DatagenRegistries DATAGEN = ShadowsAndPetals.getDatagen();

    public static final DeferredItem<SeedItem> CABBAGE_SEED = seedBuilder("cabbage_seed").crop(Blocks.CARROTS).soil(Blocks.FARMLAND).register();
    public static final DeferredItem<SeedItem> CHINESE_CABBAGE_SEED = seedBuilder("chinese_cabbage_seed").crop(Blocks.CARROTS).soil(Blocks.FARMLAND).register();
    public static final DeferredItem<SeedItem> CORN_SEED = seedBuilder("corn_seed").crop(Blocks.CARROTS).soil(Blocks.FARMLAND).register();
    public static final DeferredItem<SeedItem> SCALLION_SEED = seedBuilder("scallion_seed").crop(Blocks.CARROTS).soil(Blocks.FARMLAND).register();
    public static final DeferredItem<SeedItem> ONION_SEED = seedBuilder("onion_seed").crop(Blocks.CARROTS).soil(Blocks.FARMLAND).register();
    public static final DeferredItem<SeedItem> RICE_SEED = seedBuilder("rice_seed").crop(Blocks.SEAGRASS).aquatic().register();
    public static final DeferredItem<SeedItem> SOYBEAN_SEED = seedBuilder("soybean_seed").crop(Blocks.CARROTS).soil(Blocks.FARMLAND).register();
    public static final DeferredItem<SeedItem> SPINACH_SEED = seedBuilder("spinach_seed").crop(Blocks.CARROTS).soil(Blocks.FARMLAND).register();
    public static final DeferredItem<SeedItem> TOMATO_SEED = seedBuilder("tomato_seed").crop(Blocks.CARROTS).soil(Blocks.FARMLAND).register();
    public static final DeferredItem<SeedItem> CHERRY_SEED = seedBuilder("cherry_seed").crop(Blocks.CARROTS).soil(Blocks.FARMLAND).register();
    public static final DeferredItem<SeedItem> CUMIN_SEED = seedBuilder("cumin_seed").crop(Blocks.CARROTS).soil(Blocks.FARMLAND).register();
    public static final DeferredItem<SeedItem> GINGER_SEED = seedBuilder("ginger_seed").crop(Blocks.CARROTS).soil(Blocks.FARMLAND).register();
    public static final DeferredItem<SeedItem> CHILI_SEED = seedBuilder("chili_seed").crop(Blocks.CARROTS).soil(Blocks.FARMLAND).register();
    public static final DeferredItem<SeedItem> ORANGE_SEED = seedBuilder("orange_seed").crop(ModBlocks.ORANGE_TREE).soil(BlockTags.DIRT).register();

    public static final List<DeferredItem<SeedItem>> ALL_SEEDS = List.of(
            CABBAGE_SEED, CHINESE_CABBAGE_SEED, CORN_SEED, SCALLION_SEED, ONION_SEED, RICE_SEED, SOYBEAN_SEED, SPINACH_SEED, TOMATO_SEED, CHERRY_SEED, CUMIN_SEED, GINGER_SEED, CHILI_SEED, ORANGE_SEED);

    private ModSeeds() {
    }

    public static SeedBuilder seedBuilder(String name) {
        return new SeedBuilder(REGISTRIES, DATAGEN, name);
    }

    public static void init() {
    }
}
