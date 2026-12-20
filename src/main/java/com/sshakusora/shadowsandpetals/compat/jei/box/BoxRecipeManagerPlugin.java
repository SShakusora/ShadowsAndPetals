package com.sshakusora.shadowsandpetals.compat.jei.box;

import com.sshakusora.shadowsandpetals.common.recipe.BoxRecipe;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.recipe.IFocus;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.advanced.IRecipeManagerPlugin;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.List;
import java.util.Optional;

public final class BoxRecipeManagerPlugin implements IRecipeManagerPlugin {
    public static final BoxRecipeManagerPlugin INSTANCE = new BoxRecipeManagerPlugin();

    private BoxRecipeManagerPlugin() {
    }

    @Override
    public <V> List<RecipeType<?>> getRecipeTypes(IFocus<V> focus) {
        return handles(focus) && boxRecipe().isPresent() ? List.of(RecipeTypes.CRAFTING) : List.of();
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T, V> List<T> getRecipes(IRecipeCategory<T> recipeCategory, IFocus<V> focus) {
        if (!recipeCategory.getRecipeType().equals(RecipeTypes.CRAFTING) || !handles(focus)) {
            return List.of();
        }
        return boxRecipe().stream().map(holder -> (T) holder).toList();
    }

    @Override
    public <T> List<T> getRecipes(IRecipeCategory<T> recipeCategory) {
        // The real BoxRecipe is already registered with the ordinary recipe manager and remains
        // the single default example shown while browsing the crafting category.
        return List.of();
    }

    private static boolean handles(IFocus<?> focus) {
        // JEI already indexes the Stone example with an empty focus.
        return BoxRecipeExtension.contentForFocus(focus)
                .filter(stack -> stack.getItem() != Items.STONE)
                .isPresent();
    }

    private static Optional<RecipeHolder<?>> boxRecipe() {
        var level = Minecraft.getInstance().level;
        if (level == null) {
            return Optional.empty();
        }
        return level.getRecipeManager().byKey(ModBlocks.BOX.getId())
                .filter(holder -> holder.value() instanceof BoxRecipe);
    }
}
