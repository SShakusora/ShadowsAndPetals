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
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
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
        List<ItemStack> example = List.of(new ItemStack(Items.STONE));
        List<List<ItemStack>> inputs = new ArrayList<>(Collections.nCopies(9, example));
        inputs.set(4, List.of(new ItemStack(box)));
        List<IRecipeSlotBuilder> slots = craftingGridHelper.createAndSetInputs(builder, inputs, 3, 3);
        for (int i = 0; i < slots.size(); i++) {
            if (i != 4) {
                slots.get(i).addRichTooltipCallback((view, tooltip) ->
                        tooltip.add(Component.translatable("jei.shadowsandpetals.box.any_matching_item")));
            }
        }

        IRecipeSlotBuilder output = craftingGridHelper.createAndSetOutputs(builder,
                List.of(BoxContents.createContentBox(box, Items.STONE, ModBlockEntities.BOX.get())));
        builder.createFocusLink(slots.get(0), slots.get(1), slots.get(2), slots.get(3),
                slots.get(5), slots.get(6), slots.get(7), slots.get(8), output);
    }
}
