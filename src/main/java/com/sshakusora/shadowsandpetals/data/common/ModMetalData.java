package com.sshakusora.shadowsandpetals.data.common;

import com.sshakusora.registration.datagen.DatagenRecipeRegistry;
import com.sshakusora.registration.datagen.DatagenRegistries;
import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.IngotPileBlock;
import com.sshakusora.shadowsandpetals.data.client.model.IngotPileModels;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import com.sshakusora.shadowsandpetals.init.ModItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.List;
import java.util.function.Supplier;

public final class ModMetalData {
    private ModMetalData() {
    }

    public static void register(DatagenRegistries datagen) {
        for (DeferredItem<Item> item : List.of(ModItems.RAW_BAUXITE, ModItems.ALUMINUM_INGOT)) {
            datagen.itemModels().add(item, provider -> provider.basicItem(item.get()));
        }
        ModBlocks.METAL_BLOCKS.forEach(block -> {
            boolean ore = block == ModBlocks.BAUXITE_ORE || block == ModBlocks.DEEPSLATE_BAUXITE_ORE;
            datagen.blockStates().add(block, provider -> provider.simpleBlockWithItem(block.get(),
                    provider.models().cubeAll(block.getId().getPath(), ShadowsAndPetals.asResource(
                            "block/" + (ore ? "bauxite_ore/" : "") + block.getId().getPath()))));
            datagen.blockTags().add(BlockTags.MINEABLE_WITH_PICKAXE, block);
            datagen.blockTags().add(ore ? BlockTags.NEEDS_IRON_TOOL : BlockTags.NEEDS_STONE_TOOL, block);
            if (ore) {
                datagen.blockLoot().add(block, provider -> provider.dropOre(block.get(), ModItems.RAW_BAUXITE.get()));
                datagen.blockTags().add(Tags.Blocks.ORE_RATES_SINGULAR, block);
                datagen.itemTags().add(Tags.Items.ORE_RATES_SINGULAR, () -> block.get().asItem());
            } else {
                datagen.blockLoot().dropSelf(block);
            }
        });
        blockTag(datagen, "ores/bauxite", Tags.Blocks.ORES, Tags.Items.ORES,
                List.of(ModBlocks.BAUXITE_ORE, ModBlocks.DEEPSLATE_BAUXITE_ORE));
        blockTag(datagen, "storage_blocks/raw_bauxite", Tags.Blocks.STORAGE_BLOCKS, Tags.Items.STORAGE_BLOCKS,
                List.of(ModBlocks.RAW_BAUXITE_BLOCK));
        blockTag(datagen, "storage_blocks/aluminum", Tags.Blocks.STORAGE_BLOCKS, Tags.Items.STORAGE_BLOCKS,
                List.of(ModBlocks.ALUMINUM_BLOCK));
        datagen.blockTags().add(Tags.Blocks.ORES_IN_GROUND_STONE, ModBlocks.BAUXITE_ORE);
        datagen.blockTags().add(Tags.Blocks.ORES_IN_GROUND_DEEPSLATE, ModBlocks.DEEPSLATE_BAUXITE_ORE);
        datagen.itemTags().add(Tags.Items.ORES_IN_GROUND_STONE, () -> ModBlocks.BAUXITE_ORE.get().asItem());
        datagen.itemTags().add(Tags.Items.ORES_IN_GROUND_DEEPSLATE, () -> ModBlocks.DEEPSLATE_BAUXITE_ORE.get().asItem());
        itemTag(datagen, ModItems.RAW_BAUXITE, "raw_materials/bauxite", Tags.Items.RAW_MATERIALS);
        itemTag(datagen, ModItems.ALUMINUM_INGOT, "ingots/aluminum", Tags.Items.INGOTS);

        DatagenRecipeRegistry recipes = datagen.recipes();
        recipes.add(ShadowsAndPetals.asResource("aluminum_smelting"), provider -> {
            var raw = ModItems.RAW_BAUXITE.get();
            SimpleCookingRecipeBuilder.smelting(Ingredient.of(raw), RecipeCategory.MISC,
                            ModItems.ALUMINUM_INGOT.get(), 0.7F, 200)
                    .unlockedBy("has_raw_bauxite", provider.hasItem(raw))
                    .save(provider.output(), ShadowsAndPetals.asResource("aluminum_ingot_from_smelting"));
            SimpleCookingRecipeBuilder.blasting(Ingredient.of(raw), RecipeCategory.MISC,
                            ModItems.ALUMINUM_INGOT.get(), 0.7F, 100)
                    .unlockedBy("has_raw_bauxite", provider.hasItem(raw))
                    .save(provider.output(), ShadowsAndPetals.asResource("aluminum_ingot_from_blasting"));
        });
        storageRecipes(recipes, ModBlocks.RAW_BAUXITE_BLOCK, ModItems.RAW_BAUXITE);
        storageRecipes(recipes, ModBlocks.ALUMINUM_BLOCK, ModItems.ALUMINUM_INGOT);
        ingotPile(datagen, ModBlocks.ALUMINUM_INGOT_PILE, ModItems.ALUMINUM_INGOT);
        ingotPile(datagen, ModBlocks.IRON_INGOT_PILE, () -> Items.IRON_INGOT);
        ingotPile(datagen, ModBlocks.COPPER_INGOT_PILE, () -> Items.COPPER_INGOT);
        ingotPile(datagen, ModBlocks.GOLD_INGOT_PILE, () -> Items.GOLD_INGOT);
        ingotPile(datagen, ModBlocks.NETHERITE_INGOT_PILE, () -> Items.NETHERITE_INGOT);
    }

    private static void ingotPile(DatagenRegistries datagen, DeferredBlock<IngotPileBlock> pile,
                                  Supplier<? extends ItemLike> ingot) {
        datagen.blockStates().add(pile, provider -> IngotPileModels.generate(provider, pile.get()));
        datagen.blockTags().add(BlockTags.MINEABLE_WITH_PICKAXE, pile);
        datagen.blockLoot().add(pile, provider -> provider.dropSlab(pile.get()));
        datagen.recipes().add(pile.getId(), provider -> {
            provider.shaped(RecipeCategory.DECORATIONS, pile.get(), 2)
                    .define('I', ingot.get())
                    .pattern("III")
                    .pattern("I I")
                    .pattern("III")
                    .unlockedBy("has_ingot", provider.hasItem(ingot.get()))
                    .save(provider.output());
            provider.shapeless(RecipeCategory.MISC, ingot.get(), 4).requires(pile.get())
                    .unlockedBy("has_ingot_pile", provider.hasItem(pile.get()))
                    .save(provider.output(), ShadowsAndPetals.asResource(
                            pile.getId().getPath().replace("_pile", "_from_pile")));
        });
    }

    private static void storageRecipes(DatagenRecipeRegistry recipes, DeferredBlock<Block> block, DeferredItem<Item> material) {
        recipes.add(block.getId(), provider -> {
            provider.shaped(RecipeCategory.BUILDING_BLOCKS, block.get())
                    .define('#', material.get()).pattern("###").pattern("###").pattern("###")
                    .unlockedBy("has_material", provider.hasItem(material.get())).save(provider.output());
            provider.shapeless(RecipeCategory.MISC, material.get(), 9).requires(block.get())
                    .unlockedBy("has_storage_block", provider.hasItem(block.get()))
                    .save(provider.output(), material.getId().withSuffix("_from_block"));
        });
    }

    private static void itemTag(DatagenRegistries datagen, DeferredItem<Item> item, String path, TagKey<Item> parent) {
        TagKey<Item> tag = TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", path));
        datagen.itemTags().add(tag, item);
        datagen.itemTags().addTag(parent, tag);
    }

    private static void blockTag(DatagenRegistries datagen, String path, TagKey<Block> blockParent,
                                 TagKey<Item> itemParent, List<? extends DeferredBlock<? extends Block>> blocks) {
        ResourceLocation id = ResourceLocation.fromNamespaceAndPath("c", path);
        TagKey<Block> blockTag = TagKey.create(Registries.BLOCK, id);
        TagKey<Item> itemTag = TagKey.create(Registries.ITEM, id);
        blocks.forEach(block -> {
            datagen.blockTags().add(blockTag, block);
            datagen.itemTags().add(itemTag, () -> block.get().asItem());
        });
        datagen.blockTags().addTag(blockParent, blockTag);
        datagen.itemTags().addTag(itemParent, itemTag);
    }
}
