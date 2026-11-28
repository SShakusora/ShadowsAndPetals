package com.sshakusora.shadowsandpetals.data.server;

import com.sshakusora.shadowsandpetals.init.ModBlocks;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.world.item.crafting.Ingredient;

import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider extends RecipeProvider {
    public ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
        super(output, lookup);
    }

    @Override
    protected void buildRecipes(RecipeOutput output) {
        ModBlocks.WOOD_FAMILIES.forEach(family -> {
            var planks = family.planks().get();
            Ingredient ingredient = Ingredient.of(planks);
            Ingredient logs = Ingredient.of(family.log().get(), family.strippedLog().get(),
                    family.wood().get(), family.strippedWood().get());
            ShapelessRecipeBuilder.shapeless(RecipeCategory.BUILDING_BLOCKS, planks, 4)
                    .requires(logs).group("planks")
                    .unlockedBy("has_log", has(family.log().get()))
                    .unlockedBy("has_stripped_log", has(family.strippedLog().get()))
                    .unlockedBy("has_wood", has(family.wood().get()))
                    .unlockedBy("has_stripped_wood", has(family.strippedWood().get()))
                    .save(output);
            woodFromLogs(output, family.wood().get(), family.log().get());
            woodFromLogs(output, family.strippedWood().get(), family.strippedLog().get());
            slab(output, RecipeCategory.BUILDING_BLOCKS, family.slab().get(), planks);
            stairBuilder(family.stairs().get(), ingredient).group("wooden_stairs")
                    .unlockedBy("has_planks", has(planks)).save(output);
            fenceBuilder(family.fence().get(), ingredient).group("wooden_fence")
                    .unlockedBy("has_planks", has(planks)).save(output);
            fenceGateBuilder(family.fenceGate().get(), ingredient).group("wooden_fence_gate")
                    .unlockedBy("has_planks", has(planks)).save(output);
            pressurePlate(output, family.pressurePlate().get(), planks);
            ShapelessRecipeBuilder.shapeless(RecipeCategory.REDSTONE, family.button().get())
                    .requires(planks).group("wooden_button")
                    .unlockedBy("has_planks", has(planks)).save(output);
        });
    }
}
