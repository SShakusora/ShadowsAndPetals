package com.sshakusora.shadowsandpetals.data.server;

import com.sshakusora.registration.datagen.DatagenRecipeRegistry;
import com.sshakusora.registration.datagen.RegistrationRecipeProvider;
import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.IngotPileBlock;
import com.sshakusora.shadowsandpetals.common.block.family.BaleFamily;
import com.sshakusora.shadowsandpetals.common.item.barrel.WoodenBarrelBlockItem;
import com.sshakusora.shadowsandpetals.common.recipe.HedgeRecipe;
import com.sshakusora.shadowsandpetals.common.recipe.WindChimeDyeRecipe;
import com.sshakusora.shadowsandpetals.common.recipe.teapot.TeapotRecipe;
import com.sshakusora.shadowsandpetals.common.util.WoolUtils;
import com.sshakusora.shadowsandpetals.data.common.ModBlockData;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import com.sshakusora.shadowsandpetals.init.ModFluids;
import com.sshakusora.shadowsandpetals.init.ModItems;
import net.minecraft.core.component.DataComponentPredicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.SimpleCookingRecipeBuilder;
import net.minecraft.data.recipes.SingleItemRecipeBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.common.crafting.DataComponentIngredient;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.Map;
import java.util.function.Supplier;

public final class ModRecipeData {
    private ModRecipeData() {
    }

    public static void register(DatagenRecipeRegistry recipes) {
        recipes.add(ModBlocks.TATAMI.getId(), provider -> provider
                .shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.TATAMI.get(), 4)
                .define('W', ModItems.STRAW)
                .define('S', ItemTags.WOODEN_SLABS)
                .pattern("WWW")
                .pattern("WSW")
                .pattern("WWW")
                .unlockedBy("has_wooden_slab", provider.hasTag(ItemTags.WOODEN_SLABS))
                .unlockedBy("has_straw", provider.hasItem(ModItems.STRAW))
                .save(provider.output()));
        recipes.add(ModBlocks.SUN_DRIED_TATAMI.getId(), provider ->
                SimpleCookingRecipeBuilder.smelting(Ingredient.of(ModBlocks.TATAMI.get()),
                                RecipeCategory.BUILDING_BLOCKS, ModBlocks.SUN_DRIED_TATAMI.get(), 0.1F, 200)
                        .unlockedBy("has_tatami", provider.hasItem(ModBlocks.TATAMI.get()))
                        .save(provider.output()));
        baleRecipes(recipes, ModBlocks.GRASS_BALE, () -> Items.SHORT_GRASS);
        baleRecipes(recipes, ModBlocks.STRAW_BALE, ModItems.STRAW);
        baleRecipes(recipes, ModBlocks.THATCH_BALE, () -> Items.SUGAR_CANE);
        recipes.add(ModBlocks.BENCH.getId(), provider -> provider
                .shaped(RecipeCategory.DECORATIONS, ModBlocks.BENCH.get(), 4)
                .define('S', ItemTags.WOODEN_SLABS)
                .define('A', ModItems.ALUMINUM_INGOT.get())
                .pattern("S  ")
                .pattern("ASA")
                .unlockedBy("has_wooden_slab", provider.hasTag(ItemTags.WOODEN_SLABS))
                .save(provider.output()));
        recipes.add(ModBlocks.SHISHI_ODOSHI.getId(), provider -> provider
                .shaped(RecipeCategory.DECORATIONS, ModBlocks.SHISHI_ODOSHI.get())
                .define('B', Items.BAMBOO)
                .define('S', Items.COBBLESTONE)
                .pattern("BBB")
                .pattern("SSS")
                .unlockedBy("has_bamboo", provider.hasItem(Items.BAMBOO))
                .save(provider.output()));
        recipes.add(ModBlocks.SHISHI_ODOSHI_PIPE.getId(), provider -> provider
                .shaped(RecipeCategory.DECORATIONS, ModBlocks.SHISHI_ODOSHI_PIPE.get())
                .define('B', Items.BAMBOO)
                .pattern("B")
                .pattern("B")
                .unlockedBy("has_bamboo", provider.hasItem(Items.BAMBOO))
                .save(provider.output()));
        recipes.add(ModBlocks.COPPER_TEAPOT.getId(), provider -> provider
                .shaped(RecipeCategory.DECORATIONS, ModBlocks.COPPER_TEAPOT.get())
                .define('C', Items.COPPER_INGOT)
                .pattern("C C")
                .pattern("C C")
                .pattern(" C ")
                .unlockedBy("has_copper_ingot", provider.hasItem(Items.COPPER_INGOT))
                .save(provider.output()));
        recipes.add(ModBlocks.WOODEN_BARREL.getId(), provider -> {
            provider.shaped(RecipeCategory.DECORATIONS, ModBlocks.WOODEN_BARREL.get())
                    .define('S', ItemTags.WOODEN_SLABS)
                    .pattern(" S ")
                    .pattern("SSS")
                    .pattern(" S ")
                    .unlockedBy(provider.hasName(Items.OAK_PLANKS), provider.hasItem(Items.OAK_PLANKS))
                    .save(provider.output());
            woodenBarrelFluidRecipe(provider, Fluids.WATER, Tags.Items.BUCKETS_WATER,
                    "wooden_barrel_from_water_bucket");
            woodenBarrelFluidRecipe(provider, NeoForgeMod.MILK.value(), Tags.Items.BUCKETS_MILK,
                    "wooden_barrel_from_milk_bucket");
        });
        recipes.add(ModBlocks.IRORI.getId(), provider -> provider
                .shaped(RecipeCategory.DECORATIONS, ModBlocks.IRORI.get())
                .define('L', ItemTags.LOGS)
                .define('B', Items.STONE_BRICKS)
                .define('G', Items.GRAVEL)
                .pattern("LLL")
                .pattern("BGB")
                .pattern("BBB")
                .unlockedBy("has_stone_bricks", provider.hasItem(Items.STONE_BRICKS))
                .save(provider.output()));
        var teaRecipeId = ShadowsAndPetals.asResource("tea");
        recipes.add(teaRecipeId, provider -> provider.output().accept(
                teaRecipeId,
                new TeapotRecipe(
                        provider.fluidIngredient(ResourceLocation.withDefaultNamespace("water"), FluidType.BUCKET_VOLUME),
                        provider.ingredient(ItemTags.LEAVES),
                        provider.fluidResult(ModFluids.TEA.getId(), FluidType.BUCKET_VOLUME),
                        200
                ),
                null
        ));
        recipes.add(ModBlocks.WIND_CHIME.getId(), provider -> provider
                .shaped(RecipeCategory.DECORATIONS, ModBlocks.WIND_CHIME.get())
                .define('S', Items.STRING)
                .define('G', Items.GLASS_PANE)
                .define('A', Items.AMETHYST_SHARD)
                .define('P', Items.PAPER)
                .pattern(" S ")
                .pattern("GAG")
                .pattern(" P ")
                .unlockedBy("has_amethyst_shard", provider.hasItem(Items.AMETHYST_SHARD))
                .save(provider.output()));
        Map.of("ribbon", WindChimeDyeRecipe.Target.RIBBON,
                "vane", WindChimeDyeRecipe.Target.VANE,
                "dual", WindChimeDyeRecipe.Target.BOTH).forEach((name, target) -> {
            var id = ShadowsAndPetals.asResource("wind_chime_" + name + "_dyeing");
            recipes.add(id, provider -> provider.output().accept(id, new WindChimeDyeRecipe(target), null));
        });
        recipes.add(ModItems.HAMMER.getId(), provider -> provider
                .shaped(RecipeCategory.TOOLS, ModItems.HAMMER.get())
                .define('A', ModItems.ALUMINUM_INGOT.get())
                .define('S', Items.STICK)
                .pattern("AAA")
                .pattern("ASA")
                .pattern(" S ")
                .unlockedBy("has_aluminum_ingot", provider.hasItem(ModItems.ALUMINUM_INGOT.get()))
                .save(provider.output()));
        recipes.add(ModItems.CHISEL.getId(), provider -> provider
                .shaped(RecipeCategory.TOOLS, ModItems.CHISEL.get())
                .define('A', ModItems.ALUMINUM_INGOT.get())
                .pattern("A")
                .pattern("A")
                .unlockedBy("has_aluminum_ingot", provider.hasItem(ModItems.ALUMINUM_INGOT.get()))
                .save(provider.output()));
        recipes.add(ModItems.HARROW.getId(), provider -> provider
                .shaped(RecipeCategory.TOOLS, ModItems.HARROW.get())
                .define('B', Items.BAMBOO)
                .pattern("BBB")
                .pattern(" B ")
                .pattern(" B ")
                .unlockedBy("has_bamboo", provider.hasItem(Items.BAMBOO))
                .save(provider.output()));
        ModBlocks.VANITY_FAMILIES.forEach(family -> recipes.add(family.vanity().getId(), provider -> provider
                .shaped(RecipeCategory.DECORATIONS, family.vanity().get())
                .define('S', family.slab().get())
                .define('G', Items.GLASS_PANE)
                .pattern("S  ")
                .pattern("G  ")
                .pattern("SSS")
                .unlockedBy("has_planks", provider.hasItem(family.planks().get())).save(provider.output())));
        ModBlocks.SOFAS.forEach((color, sofa) -> recipes.add(sofa.getId(), provider -> provider
                .shaped(RecipeCategory.DECORATIONS, sofa.get(), 4)
                .define('P', ItemTags.PLANKS)
                .define('W', WoolUtils.getWool(color))
                .pattern("PW ")
                .pattern("PWW")
                .pattern("PPW")
                .unlockedBy("has_wool", provider.hasItem(WoolUtils.getWool(color)))
                .save(provider.output())));
        ModBlocks.CAFE_CHAIRS.forEach((color, chair) -> recipes.add(chair.getId(), provider -> provider
                .shaped(RecipeCategory.DECORATIONS, chair.get())
                .define('W', WoolUtils.getWool(color))
                .define('S', Items.STICK)
                .pattern(" W ")
                .pattern(" S ")
                .pattern("SSS")
                .unlockedBy("has_wool", provider.hasItem(WoolUtils.getWool(color)))
                .save(provider.output())));
        recipes.add(ModBlocks.RAW_CONCRETE.getId(), provider -> {
            provider.shaped(RecipeCategory.BUILDING_BLOCKS, ModBlocks.RAW_CONCRETE.get(), 8)
                    .define('P', ItemTags.PLANKS)
                    .define('C', Tags.Items.CONCRETE_POWDERS)
                    .pattern("PPP").pattern("PCP").pattern("PPP")
                    .unlockedBy("has_concrete_powder", provider.hasTag(Tags.Items.CONCRETE_POWDERS))
                    .save(provider.output());
            SingleItemRecipeBuilder.stonecutting(Ingredient.of(Blocks.WHITE_CONCRETE),
                            RecipeCategory.BUILDING_BLOCKS, ModBlocks.RAW_CONCRETE.get())
                    .unlockedBy("has_white_concrete", provider.hasItem(Blocks.WHITE_CONCRETE))
                    .save(provider.output(), ShadowsAndPetals.asResource("raw_concrete_from_stonecutting"));
            provider.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.RAW_CONCRETE.get())
                    .requires(ModBlocks.ISOLATED_RAW_CONCRETE.get())
                    .unlockedBy("has_isolated_raw_concrete", provider.hasItem(ModBlocks.ISOLATED_RAW_CONCRETE.get()))
                    .save(provider.output(), ShadowsAndPetals.asResource("raw_concrete_from_isolated_raw_concrete"));
            provider.shapeless(RecipeCategory.BUILDING_BLOCKS, ModBlocks.ISOLATED_RAW_CONCRETE.get())
                    .requires(ModBlocks.RAW_CONCRETE.get())
                    .unlockedBy("has_raw_concrete", provider.hasItem(ModBlocks.RAW_CONCRETE.get()))
                    .save(provider.output(), ShadowsAndPetals.asResource("isolated_raw_concrete_from_raw_concrete"));
        });
        recipes.add(ModBlocks.RED_LACQUERED_WOOD_PILLAR.getId(), provider -> provider
                .shapeless(RecipeCategory.DECORATIONS, ModBlocks.RED_LACQUERED_WOOD_PILLAR.get())
                .requires(Ingredient.of(ModBlockData.STRIPPED_WOOD_PILLARS))
                .requires(Items.RED_DYE)
                .unlockedBy("has_stripped_wood_pillar", provider.hasTag(ModBlockData.STRIPPED_WOOD_PILLARS))
                .save(provider.output()));
        ModBlocks.CASEMENT_WINDOW_FAMILIES.forEach(family -> recipes.add(family.window().getId(), provider -> provider
                .shaped(RecipeCategory.DECORATIONS, family.window().get(), 8)
                .define('G', Tags.Items.GLASS_BLOCKS_COLORLESS)
                .define('P', family.planks().get())
                .pattern("GP").group("casement_window")
                .unlockedBy("has_planks", provider.hasItem(family.planks().get())).save(provider.output())));
        ModBlocks.TREE_FAMILIES.forEach(family -> {
            recipes.add(family.leavesCarpet().getId(), provider -> provider
                    .shaped(RecipeCategory.DECORATIONS, family.leavesCarpet().get(), 3)
                    .define('L', family.leaves().get())
                    .pattern("LL")
                    .unlockedBy("has_leaves", provider.hasItem(family.leaves().get())).save(provider.output()));
            recipes.add(family.leavesSlab().getId(), provider -> provider
                    .shaped(RecipeCategory.BUILDING_BLOCKS, family.leavesSlab().get(), 6)
                    .define('L', family.leaves().get())
                    .pattern("LLL")
                    .unlockedBy("has_leaves", provider.hasItem(family.leaves().get())).save(provider.output()));
            recipes.add(family.leavesVerticalSlab().getId(), provider -> {
                provider.shaped(RecipeCategory.BUILDING_BLOCKS, family.leavesVerticalSlab().get(), 3)
                        .define('S', family.leavesSlab().get())
                        .pattern("S")
                        .pattern("S")
                        .pattern("S")
                        .unlockedBy("has_slab", provider.hasItem(family.leavesSlab().get())).save(provider.output());
                provider.shapeless(RecipeCategory.BUILDING_BLOCKS, family.leavesSlab().get())
                        .requires(family.leavesVerticalSlab().get())
                        .unlockedBy("has_vertical_slab", provider.hasItem(family.leavesVerticalSlab().get()))
                        .save(provider.output(), family.leavesVerticalSlab().getId().withSuffix("_revert"));
            });
            recipes.add(family.leavesStairs().getId(), provider -> provider
                    .shaped(RecipeCategory.BUILDING_BLOCKS, family.leavesStairs().get(), 4)
                    .define('L', family.leaves().get())
                    .pattern("L  ")
                    .pattern("LL ")
                    .pattern("LLL")
                    .unlockedBy("has_leaves", provider.hasItem(family.leaves().get())).save(provider.output()));
            recipes.add(family.leafWall().getId(), provider -> provider
                    .shaped(RecipeCategory.DECORATIONS, family.leafWall().get(), 6)
                    .define('L', family.leaves().get())
                    .pattern("LLL")
                    .pattern("LLL")
                    .unlockedBy("has_leaves", provider.hasItem(family.leaves().get())).save(provider.output()));
        });
        recipes.add(ModBlocks.HEDGE.getId(), provider ->
                provider.output().accept(ModBlocks.HEDGE.getId(), new HedgeRecipe(false), null));
        recipes.add(ModBlocks.TALL_HEDGE.getId(), provider ->
                provider.output().accept(ModBlocks.TALL_HEDGE.getId(), new HedgeRecipe(true), null));
        recipes.add(ModBlocks.BONSAI.getId(), provider -> provider
                .shaped(RecipeCategory.DECORATIONS, ModBlocks.BONSAI.get(), 3)
                .define('A', ModItems.ALUMINUM_INGOT.get())
                .define('D', ItemTags.DIRT)
                .pattern("ADA")
                .pattern(" A ")
                .unlockedBy("has_aluminum_ingot", provider.hasItem(ModItems.ALUMINUM_INGOT.get()))
                .save(provider.output()));
        ModBlocks.WOOD_FAMILIES.forEach(family -> {
            recipes.add(family.planks().getId(), provider -> {
                Ingredient logs = Ingredient.of(family.log().get(), family.strippedLog().get(),
                        family.wood().get(), family.strippedWood().get());
                provider.shapeless(RecipeCategory.BUILDING_BLOCKS, family.planks().get(), 4)
                        .requires(logs).group("planks")
                        .unlockedBy("has_log", provider.hasItem(family.log().get()))
                        .unlockedBy("has_stripped_log", provider.hasItem(family.strippedLog().get()))
                        .unlockedBy("has_wood", provider.hasItem(family.wood().get()))
                        .unlockedBy("has_stripped_wood", provider.hasItem(family.strippedWood().get()))
                        .save(provider.output());
            });
            postFromWood(recipes, family.post(), family.log());
            postFromWood(recipes, family.strippedPost(), family.strippedLog());
            postFromWood(recipes, family.woodPost(), family.wood());
            postFromWood(recipes, family.strippedWoodPost(), family.strippedWood());
            woodFromLogs(recipes, family.wood(), family.log());
            woodFromLogs(recipes, family.strippedWood(), family.strippedLog());
            recipes.add(family.slab().getId(), provider -> {
                var planks = family.planks().get();
                provider.shaped(RecipeCategory.BUILDING_BLOCKS, family.slab().get(), 6)
                        .define('#', planks)
                        .pattern("###")
                        .unlockedBy(provider.hasName(planks), provider.hasItem(planks)).save(provider.output());
            });
            recipes.add(family.stairs().getId(), provider -> {
                var planks = family.planks().get();
                provider.shaped(RecipeCategory.BUILDING_BLOCKS, family.stairs().get(), 4)
                        .define('#', planks)
                        .pattern("#  ")
                        .pattern("## ")
                        .pattern("###")
                        .group("wooden_stairs")
                        .unlockedBy("has_planks", provider.hasItem(planks)).save(provider.output());
            });
            recipes.add(family.fence().getId(), provider -> {
                var planks = family.planks().get();
                provider.shaped(RecipeCategory.DECORATIONS, family.fence().get(), 3)
                        .define('W', planks)
                        .define('#', Items.STICK)
                        .pattern("W#W")
                        .pattern("W#W")
                        .group("wooden_fence")
                        .unlockedBy("has_planks", provider.hasItem(planks)).save(provider.output());
            });
            recipes.add(family.fenceGate().getId(), provider -> {
                var planks = family.planks().get();
                provider.shaped(RecipeCategory.REDSTONE, family.fenceGate().get())
                        .define('W', planks)
                        .define('#', Items.STICK)
                        .pattern("#W#")
                        .pattern("#W#")
                        .group("wooden_fence_gate")
                        .unlockedBy("has_planks", provider.hasItem(planks)).save(provider.output());
            });
            recipes.add(family.pressurePlate().getId(), provider -> {
                var planks = family.planks().get();
                provider.shaped(RecipeCategory.REDSTONE, family.pressurePlate().get())
                        .define('#', planks)
                        .pattern("##")
                        .unlockedBy(provider.hasName(planks), provider.hasItem(planks)).save(provider.output());
            });
            recipes.add(family.door().getId(), provider -> provider
                    .shaped(RecipeCategory.REDSTONE, family.door().get(), 3)
                    .define('#', family.planks().get())
                    .pattern("##")
                    .pattern("##")
                    .pattern("##")
                    .group("wooden_door")
                    .unlockedBy("has_planks", provider.hasItem(family.planks().get())).save(provider.output()));
            recipes.add(family.button().getId(), provider -> {
                var planks = family.planks().get();
                provider.shapeless(RecipeCategory.REDSTONE, family.button().get())
                        .requires(planks).group("wooden_button")
                        .unlockedBy("has_planks", provider.hasItem(planks)).save(provider.output());
            });
        });
        ModBlocks.ROOF_TILE_FAMILIES.forEach(family -> {
            recipes.add(family.block().getId(), provider -> provider
                    .shaped(RecipeCategory.BUILDING_BLOCKS, family.block().get(), 8)
                    .define('S', Items.STONE_BRICKS).define('D', family.color().getTag())
                    .pattern("SSS")
                    .pattern("SDS")
                    .pattern("SSS")
                    .unlockedBy("has_stone_bricks", provider.hasItem(Items.STONE_BRICKS)).save(provider.output()));
            recipes.add(family.slab().getId(), provider -> provider
                    .shaped(RecipeCategory.BUILDING_BLOCKS, family.slab().get(), 6)
                    .define('#', family.block().get())
                    .pattern("###")
                    .unlockedBy("has_roof_tile", provider.hasItem(family.block().get())).save(provider.output()));
            recipes.add(family.stairs().getId(), provider -> provider
                    .shaped(RecipeCategory.BUILDING_BLOCKS, family.stairs().get(), 4)
                    .define('#', family.block().get())
                    .pattern("#  ")
                    .pattern("## ")
                    .pattern("###")
                    .unlockedBy("has_roof_tile", provider.hasItem(family.block().get())).save(provider.output()));
            recipes.add(family.verticalSlab().getId(), provider -> {
                provider.shaped(RecipeCategory.BUILDING_BLOCKS, family.verticalSlab().get(), 3)
                        .define('S', family.slab().get())
                        .pattern("S")
                        .pattern("S")
                        .pattern("S")
                        .unlockedBy("has_slab", provider.hasItem(family.slab().get())).save(provider.output());
                provider.shapeless(RecipeCategory.BUILDING_BLOCKS, family.slab().get())
                        .requires(family.verticalSlab().get())
                        .unlockedBy("has_vertical_slab", provider.hasItem(family.verticalSlab().get()))
                        .save(provider.output(), family.verticalSlab().getId().withSuffix("_revert"));
            });
            roofTileStonecutting(recipes, family.slab(), family.block(), 2);
            roofTileStonecutting(recipes, family.verticalSlab(), family.block(), 2);
            roofTileStonecutting(recipes, family.stairs(), family.block(), 1);
        });
        ModBlocks.PLASTER_FAMILIES.forEach(family -> {
            recipes.add(family.block().getId(), provider -> provider
                    .shaped(RecipeCategory.BUILDING_BLOCKS, family.block().get(), 8)
                    .define('#', Items.CLAY)
                    .define('D', family.color().getTag())
                    .pattern("###")
                    .pattern("#D#")
                    .pattern("###")
                    .group("plaster")
                    .unlockedBy("has_clay", provider.hasItem(Items.CLAY)).save(provider.output()));
            recipes.add(family.stairs().getId(), provider -> provider
                    .shaped(RecipeCategory.BUILDING_BLOCKS, family.stairs().get(), 4)
                    .define('#', family.block().get())
                    .pattern("#  ")
                    .pattern("## ")
                    .pattern("###")
                    .group("plaster_stairs")
                    .unlockedBy("has_plaster", provider.hasItem(family.block().get())).save(provider.output()));
            recipes.add(family.slab().getId(), provider -> provider
                    .shaped(RecipeCategory.BUILDING_BLOCKS, family.slab().get(), 6)
                    .define('#', family.block().get())
                    .pattern("###")
                    .group("plaster_slabs")
                    .unlockedBy("has_plaster", provider.hasItem(family.block().get())).save(provider.output()));
            plasterStonecutting(recipes, family.stairs(), family.block(), 1);
            plasterStonecutting(recipes, family.slab(), family.block(), 2);
            recipes.add(family.wall().getId(), provider -> provider
                    .shaped(RecipeCategory.BUILDING_BLOCKS, family.wall().get(), 6)
                    .define('#', family.block().get())
                    .pattern("###")
                    .pattern("###")
                    .group("plaster_walls")
                    .unlockedBy("has_plaster", provider.hasItem(family.block().get())).save(provider.output()));
            plasterStonecutting(recipes, family.wall(), family.block(), 1);
            recipes.add(family.loophole().getId(), provider -> provider
                    .shaped(RecipeCategory.BUILDING_BLOCKS, family.loophole().get(), 8)
                    .define('#', family.block().get())
                    .pattern("###")
                    .pattern("# #")
                    .pattern("###")
                    .group("plaster_loopholes")
                    .unlockedBy("has_plaster", provider.hasItem(family.block().get())).save(provider.output()));
            plasterStonecutting(recipes, family.loophole(), family.wall(), 1);
        });
        recipes.add(ModBlocks.BEDROOM_LAMP.getId(), provider ->
                provider.shapeless(RecipeCategory.DECORATIONS, ModBlocks.BEDROOM_LAMP.get(), 2)
                        .requires(Ingredient.of(Tags.Items.DUSTS_REDSTONE), 2)
                        .requires(Items.GLOWSTONE)
                        .requires(Tags.Items.INGOTS_IRON)
                        .unlockedBy("has_glowstone", provider.hasItem(Items.GLOWSTONE))
                        .save(provider.output()));
        recipes.add(ModBlocks.DESK_LAMP.getId(), provider ->
                provider.shapeless(RecipeCategory.DECORATIONS, ModBlocks.DESK_LAMP.get(), 2)
                        .requires(Ingredient.of(Tags.Items.DUSTS_REDSTONE), 2)
                        .requires(Items.GLOWSTONE)
                        .requires(ModItems.ALUMINUM_INGOT.get(), 2)
                        .unlockedBy("has_glowstone", provider.hasItem(Items.GLOWSTONE))
                        .save(provider.output()));
        recipes.add(ModBlocks.WALL_LAMP.getId(), provider ->
                provider.shapeless(RecipeCategory.DECORATIONS, ModBlocks.WALL_LAMP.get(), 2)
                        .requires(Ingredient.of(Tags.Items.DUSTS_REDSTONE), 2)
                        .requires(Items.GLOWSTONE)
                        .requires(ModItems.ALUMINUM_INGOT.get())
                        .unlockedBy("has_glowstone", provider.hasItem(Items.GLOWSTONE))
                        .save(provider.output()));
        recipes.add(ModBlocks.RECESSED_LAMP.getId(), provider ->
                provider.shaped(RecipeCategory.DECORATIONS, ModBlocks.RECESSED_LAMP.get(), 4)
                        .define('I', Tags.Items.INGOTS_IRON)
                        .define('L', Items.GLOWSTONE)
                        .define('G', Tags.Items.GLASS_PANES_COLORLESS)
                        .pattern("GIG")
                        .pattern("ILI")
                        .pattern("GIG")
                        .unlockedBy("has_iron_ingot", provider.hasTag(Tags.Items.INGOTS_IRON))
                        .save(provider.output()));
        recipes.add(ShadowsAndPetals.asResource("emergency_lamp_from_iron"), provider ->
                provider.shapeless(RecipeCategory.DECORATIONS,
                                ModBlocks.EMERGENCY_LAMP.get(), 2)
                        .requires(Ingredient.of(Tags.Items.DUSTS_REDSTONE), 2)
                        .requires(Items.WHITE_STAINED_GLASS)
                        .requires(Items.GLOWSTONE)
                        .requires(Tags.Items.INGOTS_IRON)
                        .unlockedBy("has_glowstone", provider.hasItem(Items.GLOWSTONE))
                        .save(provider.output()));
        recipes.add(ShadowsAndPetals.asResource("emergency_lamp_from_aluminum"), provider ->
                provider.shapeless(RecipeCategory.DECORATIONS, ModBlocks.EMERGENCY_LAMP.get(), 2)
                        .requires(Ingredient.of(Tags.Items.DUSTS_REDSTONE), 2)
                        .requires(Items.WHITE_STAINED_GLASS)
                        .requires(Items.GLOWSTONE)
                        .requires(ModItems.ALUMINUM_INGOT.get())
                        .unlockedBy("has_glowstone", provider.hasItem(Items.GLOWSTONE))
                        .save(provider.output(), ShadowsAndPetals.asResource("emergency_lamp_from_aluminum")));
        recipes.add(ShadowsAndPetals.asResource("recessed_lamp_from_aluminum"), provider ->
                provider.shaped(RecipeCategory.DECORATIONS, ModBlocks.RECESSED_LAMP.get(), 4)
                        .define('I', ModItems.ALUMINUM_INGOT.get())
                        .define('L', Items.GLOWSTONE)
                        .define('G', Tags.Items.GLASS_PANES_COLORLESS)
                        .pattern("GIG")
                        .pattern("ILI")
                        .pattern("GIG")
                        .unlockedBy("has_aluminum_ingot", provider.hasItem(ModItems.ALUMINUM_INGOT.get()))
                        .save(provider.output(), ShadowsAndPetals.asResource("recessed_lamp_from_aluminum")));

        recipes.add(ModItems.ORANGE_SEED.getId(), provider ->
                provider.shapeless(RecipeCategory.FOOD, ModItems.ORANGE_SEED.get())
                        .requires(Ingredient.of(ModItems.ORANGE.get()))
                        .unlockedBy("has_orange", provider.hasItem(ModItems.ORANGE.get()))
                        .save(provider.output()));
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
        ingotPileRecipes(recipes, ModBlocks.ALUMINUM_INGOT_PILE, ModItems.ALUMINUM_INGOT);
        ingotPileRecipes(recipes, ModBlocks.IRON_INGOT_PILE, () -> Items.IRON_INGOT);
        ingotPileRecipes(recipes, ModBlocks.COPPER_INGOT_PILE, () -> Items.COPPER_INGOT);
        ingotPileRecipes(recipes, ModBlocks.GOLD_INGOT_PILE, () -> Items.GOLD_INGOT);
        ingotPileRecipes(recipes, ModBlocks.NETHERITE_INGOT_PILE, () -> Items.NETHERITE_INGOT);
    }

    private static void ingotPileRecipes(DatagenRecipeRegistry recipes, DeferredBlock<IngotPileBlock> pile,
                                         Supplier<? extends ItemLike> ingot) {
        recipes.add(pile.getId(), provider -> {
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

    private static void storageRecipes(DatagenRecipeRegistry recipes, DeferredBlock<Block> block,
                                       DeferredItem<Item> material) {
        recipes.add(block.getId(), provider -> {
            provider.shaped(RecipeCategory.BUILDING_BLOCKS, block.get())
                    .define('#', material.get())
                    .pattern("###")
                    .pattern("###")
                    .pattern("###")
                    .unlockedBy("has_material", provider.hasItem(material.get())).save(provider.output());
            provider.shapeless(RecipeCategory.MISC, material.get(), 9).requires(block.get())
                    .unlockedBy("has_storage_block", provider.hasItem(block.get()))
                    .save(provider.output(), material.getId().withSuffix("_from_block"));
        });
    }

    private static void roofTileStonecutting(DatagenRecipeRegistry recipes, DeferredBlock<? extends Block> result,
                                             DeferredBlock<? extends Block> material, int count) {
        var id = result.getId().withSuffix("_from_stonecutting");
        recipes.add(id, provider -> SingleItemRecipeBuilder
                .stonecutting(Ingredient.of(material.get()), RecipeCategory.BUILDING_BLOCKS, result.get(), count)
                .unlockedBy("has_roof_tile", provider.hasItem(material.get())).save(provider.output(), id));
    }

    private static void postFromWood(DatagenRecipeRegistry recipes, DeferredBlock<? extends Block> post,
                                     DeferredBlock<? extends Block> wood) {
        recipes.add(post.getId(), provider -> provider.shaped(RecipeCategory.DECORATIONS, post.get(), 8)
                .define('W', wood.get())
                .pattern("W")
                .pattern("W")
                .pattern("W")
                .unlockedBy("has_wood", provider.hasItem(wood.get())).save(provider.output()));
    }

    private static void woodFromLogs(DatagenRecipeRegistry recipes, DeferredBlock<? extends Block> wood,
                                     DeferredBlock<? extends Block> log) {
        recipes.add(wood.getId(), provider -> provider.shaped(RecipeCategory.BUILDING_BLOCKS, wood.get(), 3)
                .define('#', log.get())
                .pattern("##")
                .pattern("##")
                .group("bark")
                .unlockedBy("has_log", provider.hasItem(log.get())).save(provider.output()));
    }

    private static void plasterStonecutting(DatagenRecipeRegistry recipes, DeferredBlock<? extends Block> result,
                                            DeferredBlock<? extends Block> material, int count) {
        var id = result.getId().withSuffix("_from_stonecutting");
        recipes.add(id, provider -> SingleItemRecipeBuilder
                .stonecutting(Ingredient.of(material.get()), RecipeCategory.BUILDING_BLOCKS, result.get(), count)
                .unlockedBy("has_plaster", provider.hasItem(material.get())).save(provider.output(), id));
    }

    private static void baleRecipes(DatagenRecipeRegistry recipes, BaleFamily family,
                                    Supplier<? extends ItemLike> material) {
        recipes.add(family.block().getId(), provider -> {
            ItemLike item = material.get();
            provider.shaped(RecipeCategory.BUILDING_BLOCKS, family.block().get())
                    .define('#', item)
                    .pattern("###")
                    .pattern("# #")
                    .pattern("###")
                    .unlockedBy(provider.hasName(item), provider.hasItem(item))
                    .save(provider.output());
            String materialName = BuiltInRegistries.ITEM.getKey(item.asItem()).getPath();
            provider.shapeless(RecipeCategory.MISC, item, 8)
                    .requires(family.block().get())
                    .unlockedBy("has_" + family.name(), provider.hasItem(family.block().get()))
                    .save(provider.output(), ShadowsAndPetals.asResource(materialName + "_from_" + family.name()));
        });
        recipes.add(family.slab().getId(), provider -> provider
                .shaped(RecipeCategory.BUILDING_BLOCKS, family.slab().get(), 6)
                .define('#', family.block().get())
                .pattern("###")
                .unlockedBy("has_" + family.name(), provider.hasItem(family.block().get()))
                .save(provider.output()));
        recipes.add(family.stairs().getId(), provider -> provider
                .shaped(RecipeCategory.BUILDING_BLOCKS, family.stairs().get(), 4)
                .define('#', family.block().get())
                .pattern("#  ")
                .pattern("## ")
                .pattern("###")
                .unlockedBy("has_" + family.name(), provider.hasItem(family.block().get()))
                .save(provider.output()));
        recipes.add(family.verticalSlab().getId(), provider -> {
            provider.shaped(RecipeCategory.BUILDING_BLOCKS, family.verticalSlab().get(), 3)
                    .define('S', family.slab().get())
                    .pattern("S")
                    .pattern("S")
                    .pattern("S")
                    .unlockedBy("has_" + family.slab().getId().getPath(), provider.hasItem(family.slab().get()))
                    .save(provider.output());
            provider.shapeless(RecipeCategory.BUILDING_BLOCKS, family.slab().get())
                    .requires(family.verticalSlab().get())
                    .unlockedBy("has_" + family.verticalSlab().getId().getPath(),
                            provider.hasItem(family.verticalSlab().get()))
                    .save(provider.output(), family.verticalSlab().getId().withSuffix("_revert"));
        });
    }

    private static void woodenBarrelFluidRecipe(
            RegistrationRecipeProvider provider,
            Fluid fluid,
            TagKey<Item> fluidBucket,
            String recipeId
    ) {
        ItemStack result = WoodenBarrelBlockItem.filledWoodenBarrel(fluid);
        Ingredient emptyBarrel = DataComponentIngredient.of(
                true, DataComponentPredicate.EMPTY, ModBlocks.WOODEN_BARREL.get());
        provider.shapeless(RecipeCategory.MISC, result)
                .requires(emptyBarrel)
                .requires(fluidBucket)
                .unlockedBy(provider.hasName(ModBlocks.WOODEN_BARREL.get()),
                        provider.hasItem(ModBlocks.WOODEN_BARREL.get()))
                .save(provider.output(), ShadowsAndPetals.asResource(recipeId));
    }
}
