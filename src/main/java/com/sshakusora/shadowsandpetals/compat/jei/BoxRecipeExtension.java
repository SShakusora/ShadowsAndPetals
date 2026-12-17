package com.sshakusora.shadowsandpetals.compat.jei;

import com.sshakusora.shadowsandpetals.common.recipe.BoxRecipe;
import com.sshakusora.shadowsandpetals.common.util.BoxContents;
import com.sshakusora.shadowsandpetals.init.ModBlockEntities;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.ingredient.ICraftingGridHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.extensions.vanilla.crafting.ICraftingCategoryExtension;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

final class BoxRecipeExtension implements ICraftingCategoryExtension<BoxRecipe> {
    static final BoxRecipeExtension INSTANCE = new BoxRecipeExtension();

    private BoxRecipeExtension() {
    }

    @Override
    public void setRecipe(RecipeHolder<BoxRecipe> holder, IRecipeLayoutBuilder builder,
                          ICraftingGridHelper craftingGridHelper, IFocusGroup focuses) {
        Item box = ModBlocks.BOX.get().asItem();
        List<Item> contents = BoxContents.taggedContentItems(item -> item != box);
        List<ItemStack> ingredients = contents.stream().map(ItemStack::new).toList();
        List<ItemStack> outputs = contents.stream()
                .map(item -> BoxContents.createContentBox(box, item, ModBlockEntities.BOX.get()))
                .toList();

        List<List<ItemStack>> inputs = new ArrayList<>(Collections.nCopies(9, ingredients));
        inputs.set(4, List.of(new ItemStack(box)));
        List<IRecipeSlotBuilder> slots = craftingGridHelper.createAndSetInputs(builder, inputs, 3, 3);
        IRecipeSlotBuilder output = craftingGridHelper.createAndSetOutputs(builder, outputs);
        // Cycle the eight identical ingredients together with the corresponding filled box.
        builder.createFocusLink(slots.get(0), slots.get(1), slots.get(2), slots.get(3),
                slots.get(5), slots.get(6), slots.get(7), slots.get(8), output);
    }
}
