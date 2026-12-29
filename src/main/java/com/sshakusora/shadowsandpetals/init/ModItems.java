package com.sshakusora.shadowsandpetals.init;

import com.sshakusora.registration.RegistryHub;
import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.item.OrangeSeedItem;
import com.sshakusora.shadowsandpetals.common.item.hammer.HammerItem;
import com.sshakusora.shadowsandpetals.common.item.harrow.HarrowItem;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;

public final class ModItems {
    private static final RegistryHub REGISTRIES = ShadowsAndPetals.getRegistries();

    public static final DeferredItem<Item> RAW_BAUXITE = REGISTRIES.item("raw_bauxite").register();
    public static final DeferredItem<Item> ALUMINUM_INGOT = REGISTRIES.item("aluminum_ingot").register();
    public static final DeferredItem<HammerItem> HAMMER = REGISTRIES.item("hammer", HammerItem::new).register();
    public static final DeferredItem<Item> CHISEL = REGISTRIES.item("chisel").register();
    public static final DeferredItem<HarrowItem> HARROW = REGISTRIES
            .item("harrow", HarrowItem::new)
            .properties(properties -> properties.durability(256))
            .register();
    public static final DeferredItem<OrangeSeedItem> ORANGE_SEED = REGISTRIES
            .item("orange_seed", properties -> new OrangeSeedItem(ModBlocks.ORANGE_TREE.get(), properties))
            .register();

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

    private ModItems() {
    }

    public static void init() {
    }

    private static FoodProperties food(int nutrition, float saturationModifier) {
        return new FoodProperties.Builder()
                .nutrition(nutrition)
                .saturationModifier(saturationModifier)
                .build();
    }
}
