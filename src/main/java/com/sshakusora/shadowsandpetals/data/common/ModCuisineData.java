package com.sshakusora.shadowsandpetals.data.common;

import com.sshakusora.registration.datagen.DatagenRegistries;
import com.sshakusora.shadowsandpetals.data.client.model.OrangeTreeModels;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import com.sshakusora.shadowsandpetals.init.ModItems;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.List;

public final class ModCuisineData {
    private ModCuisineData() {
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

        tag(datagen, Tags.Items.FOODS_FRUIT,
                ModItems.ORANGE, ModItems.CHERRY, ModItems.GRAPE);
        tag(datagen, Tags.Items.FOODS_VEGETABLE,
                ModItems.BEAN_POD, ModItems.CABBAGE, ModItems.CHILI_PEPPER,
                ModItems.CHINESE_CABBAGE, ModItems.CORN, ModItems.ONION,
                ModItems.SPINACH, ModItems.TOMATO);

        datagen.blockStates().add(ModBlocks.ORANGE_TREE,
                provider -> OrangeTreeModels.generate(provider, ModBlocks.ORANGE_TREE.get()));
        datagen.blockLoot().add(ModBlocks.ORANGE_TREE, provider -> provider.addTable(
                ModBlocks.ORANGE_TREE.get(),
                LootTable.lootTable().withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(ModItems.ORANGE_SEED.get())))));

        datagen.recipes().add(ModItems.ORANGE_SEED.getId(), provider ->
                provider.shapeless(RecipeCategory.FOOD, ModItems.ORANGE_SEED.get())
                        .requires(Ingredient.of(ModItems.ORANGE.get()))
                        .unlockedBy("has_orange", provider.hasItem(ModItems.ORANGE.get()))
                        .save(provider.output()));
    }

    @SafeVarargs
    private static void tag(DatagenRegistries datagen, TagKey<Item> tag,
                            DeferredItem<? extends Item>... items) {
        for (DeferredItem<? extends Item> item : items) {
            datagen.itemTags().add(tag, item);
        }
    }
}
