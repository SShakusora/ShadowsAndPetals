package com.sshakusora.shadowsandpetals.compat.jei.box;

import com.sshakusora.shadowsandpetals.common.block.box.BoxContents;
import com.sshakusora.shadowsandpetals.common.recipe.BoxRecipe;
import com.sshakusora.shadowsandpetals.init.ModBlockEntities;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.ingredient.ICraftingGridHelper;
import mezz.jei.api.recipe.IFocus;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.extensions.vanilla.crafting.ICraftingCategoryExtension;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Optional;

public final class BoxRecipeExtension implements ICraftingCategoryExtension<BoxRecipe> {
    public static final BoxRecipeExtension INSTANCE = new BoxRecipeExtension();

    private BoxRecipeExtension() {
    }

    @Override
    public void setRecipe(RecipeHolder<BoxRecipe> holder, IRecipeLayoutBuilder builder,
                          ICraftingGridHelper craftingGridHelper, IFocusGroup focuses) {
        Item box = ModBlocks.BOX.get().asItem();
        Item content = focusedContent(focuses);
        List<ItemStack> example = List.of(new ItemStack(content));
        List<List<ItemStack>> inputs = new ArrayList<>(Collections.nCopies(9, example));
        inputs.set(4, List.of(new ItemStack(box)));
        List<IRecipeSlotBuilder> slots = craftingGridHelper.createAndSetInputs(builder, inputs, 3, 3);
        for (int i = 0; i < slots.size(); i++) {
            if (i != 4) {
                slots.get(i).addRichTooltipCallback((view, tooltip) ->
                        tooltip.add(Component.translatable("jei.shadowsandpetals.box.any_matching_item")));
            }
        }

        craftingGridHelper.createAndSetOutputs(builder,
                List.of(BoxContents.createContentBox(box, content, ModBlockEntities.BOX.get())));
    }

    private static Item focusedContent(IFocusGroup focuses) {
        List<Item> contents = focuses.getAllFocuses().stream()
                .map(BoxRecipeExtension::contentForFocus)
                .flatMap(Optional::stream)
                .distinct()
                .limit(2)
                .toList();
        return contents.size() == 1 ? contents.getFirst() : Items.STONE;
    }

    static Optional<Item> contentForFocus(IFocus<?> focus) {
        Item box = ModBlocks.BOX.get().asItem();
        ItemStack stack = focus.getTypedValue().getItemStack().orElse(ItemStack.EMPTY);
        if (focus.getRole() == RecipeIngredientRole.OUTPUT && stack.is(box) && !BoxContents.isDoubleBox(stack)) {
            stack = BoxContents.contentStack(stack);
        } else if (focus.getRole() != RecipeIngredientRole.INPUT) {
            return Optional.empty();
        }
        return BoxContents.isValidContent(stack, box) ? Optional.of(stack.getItem()) : Optional.empty();
    }
}
