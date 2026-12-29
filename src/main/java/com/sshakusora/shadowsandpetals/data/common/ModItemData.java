package com.sshakusora.shadowsandpetals.data.common;

import com.sshakusora.registration.datagen.DatagenRegistries;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import com.sshakusora.shadowsandpetals.init.ModItems;
import com.sshakusora.shadowsandpetals.init.ModTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.List;

public final class ModItemData {
    private ModItemData() {
    }

    public static void register(DatagenRegistries datagen) {
        List<DeferredItem<? extends Item>> cuisineItems = List.of(
                ModItems.ORANGE_SEED,
                ModItems.ORANGE,
                ModItems.BEAN_POD,
                ModItems.CABBAGE,
                ModItems.CHERRY,
                ModItems.CHESTNUT,
                ModItems.CHILI_PEPPER,
                ModItems.CHINESE_CABBAGE,
                ModItems.CORN,
                ModItems.DRIED_RICE,
                ModItems.GRAPE,
                ModItems.ONION,
                ModItems.RICE,
                ModItems.SPINACH,
                ModItems.STRAW,
                ModItems.TOMATO,
                ModItems.PICKLED_CHINESE_CABBAGE,
                ModItems.RICE_BALL,
                ModItems.CLAM
        );
        cuisineItems.forEach(item -> datagen.itemModels().add(item,
                provider -> provider.basicItem(item.get())));

        for (DeferredItem<Item> item : List.of(ModItems.RAW_BAUXITE, ModItems.ALUMINUM_INGOT)) {
            datagen.itemModels().add(item, provider -> provider.basicItem(item.get()));
        }

        itemTag(datagen, Tags.Items.FOODS_FRUIT,
                ModItems.ORANGE, ModItems.CHERRY, ModItems.GRAPE);
        itemTag(datagen, Tags.Items.FOODS_VEGETABLE,
                ModItems.BEAN_POD, ModItems.CABBAGE, ModItems.CHILI_PEPPER,
                ModItems.CHINESE_CABBAGE, ModItems.CORN, ModItems.ONION,
                ModItems.SPINACH, ModItems.TOMATO);

        customBlockItemTag(datagen, ModTags.Items.ORES_BAUXITE, Tags.Items.ORES,
                List.of(ModBlocks.BAUXITE_ORE, ModBlocks.DEEPSLATE_BAUXITE_ORE));
        customBlockItemTag(datagen, ModTags.Items.STORAGE_BLOCKS_RAW_BAUXITE, Tags.Items.STORAGE_BLOCKS,
                List.of(ModBlocks.RAW_BAUXITE_BLOCK));
        customBlockItemTag(datagen, ModTags.Items.STORAGE_BLOCKS_ALUMINUM, Tags.Items.STORAGE_BLOCKS,
                List.of(ModBlocks.ALUMINUM_BLOCK));
        datagen.itemTags().add(Tags.Items.ORE_RATES_SINGULAR,
                () -> ModBlocks.BAUXITE_ORE.get().asItem());
        datagen.itemTags().add(Tags.Items.ORE_RATES_SINGULAR,
                () -> ModBlocks.DEEPSLATE_BAUXITE_ORE.get().asItem());
        datagen.itemTags().add(Tags.Items.ORES_IN_GROUND_STONE,
                () -> ModBlocks.BAUXITE_ORE.get().asItem());
        datagen.itemTags().add(Tags.Items.ORES_IN_GROUND_DEEPSLATE,
                () -> ModBlocks.DEEPSLATE_BAUXITE_ORE.get().asItem());
        itemTag(datagen, ModItems.RAW_BAUXITE, ModTags.Items.RAW_MATERIALS_BAUXITE, Tags.Items.RAW_MATERIALS);
        itemTag(datagen, ModItems.ALUMINUM_INGOT, ModTags.Items.INGOTS_ALUMINUM, Tags.Items.INGOTS);
    }

    @SafeVarargs
    private static void itemTag(DatagenRegistries datagen, TagKey<Item> tag,
                                DeferredItem<? extends Item>... items) {
        for (DeferredItem<? extends Item> item : items) {
            datagen.itemTags().add(tag, item);
        }
    }

    private static void itemTag(DatagenRegistries datagen, DeferredItem<Item> item,
                                TagKey<Item> tag, TagKey<Item> parent) {
        datagen.itemTags().add(tag, item);
        datagen.itemTags().addTag(parent, tag);
    }

    private static void customBlockItemTag(DatagenRegistries datagen, TagKey<Item> tag, TagKey<Item> parent,
                                           List<? extends DeferredBlock<?>> blocks) {
        blocks.forEach(block -> datagen.itemTags().add(tag, () -> block.get().asItem()));
        datagen.itemTags().addTag(parent, tag);
    }
}
