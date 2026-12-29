package com.sshakusora.shadowsandpetals.init;

import com.sshakusora.registration.RegistryHub;
import com.sshakusora.registration.datagen.DatagenRegistries;
import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.item.hammer.HammerItem;
import com.sshakusora.shadowsandpetals.common.seed.SeedBuilder;
import com.sshakusora.shadowsandpetals.common.seed.SeedItem;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.List;

public final class ModItems {
    private static final RegistryHub REGISTRIES = ShadowsAndPetals.getRegistries();
    private static final DatagenRegistries DATAGEN = ShadowsAndPetals.getDatagen();

    public static final DeferredItem<Item> RAW_BAUXITE = REGISTRIES.item("raw_bauxite").register();
    public static final DeferredItem<Item> ALUMINUM_INGOT = REGISTRIES.item("aluminum_ingot").register();
    public static final DeferredItem<HammerItem> HAMMER = REGISTRIES.item("hammer", HammerItem::new).register();
    public static final DeferredItem<Item> CHISEL = REGISTRIES.item("chisel").register();

    public static final DeferredItem<Item> ORANGE = REGISTRIES.item("orange")
            .properties(properties -> properties.food(food(4, 0.3F))).register();
    public static final DeferredItem<Item> BEAN_POD = REGISTRIES.item("bean_pod")
            .properties(properties -> properties.food(food(2, 0.3F))).register();
    public static final DeferredItem<Item> CABBAGE = REGISTRIES.item("cabbage")
            .properties(properties -> properties.food(food(3, 0.3F))).register();
    public static final DeferredItem<Item> CHERRY = REGISTRIES.item("cherry")
            .properties(properties -> properties.food(food(2, 0.2F))).register();
    public static final DeferredItem<Item> CHESTNUT = REGISTRIES.item("chestnut")
            .properties(properties -> properties.food(food(3, 0.3F))).register();
    public static final DeferredItem<Item> CHILI_PEPPER = REGISTRIES.item("chili_pepper")
            .properties(properties -> properties.food(food(1, 0.2F))).register();
    public static final DeferredItem<Item> CHINESE_CABBAGE = REGISTRIES.item("chinese_cabbage")
            .properties(properties -> properties.food(food(3, 0.3F))).register();
    public static final DeferredItem<Item> CORN = REGISTRIES.item("corn")
            .properties(properties -> properties.food(food(3, 0.4F))).register();
    public static final DeferredItem<Item> DRIED_RICE = REGISTRIES.item("dried_rice").register();
    public static final DeferredItem<Item> GRAPE = REGISTRIES.item("grape")
            .properties(properties -> properties.food(food(2, 0.2F))).register();
    public static final DeferredItem<Item> ONION = REGISTRIES.item("onion")
            .properties(properties -> properties.food(food(2, 0.3F))).register();
    public static final DeferredItem<Item> RICE = REGISTRIES.item("rice").register();
    public static final DeferredItem<Item> SPINACH = REGISTRIES.item("spinach")
            .properties(properties -> properties.food(food(2, 0.3F))).register();
    public static final DeferredItem<Item> STRAW = REGISTRIES.item("straw").register();
    public static final DeferredItem<Item> TOMATO = REGISTRIES.item("tomato")
            .properties(properties -> properties.food(food(2, 0.3F))).register();
    public static final DeferredItem<Item> PICKLED_CHINESE_CABBAGE = REGISTRIES.item("pickled_chinese_cabbage")
            .properties(properties -> properties.food(food(5, 0.6F))).register();
    public static final DeferredItem<Item> RICE_BALL = REGISTRIES.item("rice_ball")
            .properties(properties -> properties.food(food(5, 0.6F))).register();
    public static final DeferredItem<Item> CLAM = REGISTRIES.item("clam").register();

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
    public static final DeferredItem<SeedItem> ORANGE_SEED = seedBuilder("orange_seed")
            .crop(ModBlocks.ORANGE_TREE)
            .soil(BlockTags.DIRT)
            .register();

    public static final List<DeferredItem<SeedItem>> ALL_SEEDS = List.of(
            CABBAGE_SEED, CHINESE_CABBAGE_SEED, CORN_SEED, SCALLION_SEED, ONION_SEED, RICE_SEED, SOYBEAN_SEED,
            SPINACH_SEED, TOMATO_SEED, CHERRY_SEED, CUMIN_SEED, GINGER_SEED, CHILI_SEED, ORANGE_SEED);

    private ModItems() {
    }

    public static void init() {
    }

    public static SeedBuilder seedBuilder(String name) {
        return new SeedBuilder(REGISTRIES, DATAGEN, name);
    }

    private static FoodProperties food(int nutrition, float saturationModifier) {
        return new FoodProperties.Builder()
                .nutrition(nutrition)
                .saturationModifier(saturationModifier)
                .build();
    }
}
