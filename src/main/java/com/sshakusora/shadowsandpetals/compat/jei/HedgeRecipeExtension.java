package com.sshakusora.shadowsandpetals.compat.jei;

import com.sshakusora.shadowsandpetals.common.block.hedge.HedgeContents;
import com.sshakusora.shadowsandpetals.common.recipe.HedgeRecipe;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.ingredient.ICraftingGridHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.extensions.vanilla.crafting.ICraftingCategoryExtension;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Block;

import java.util.ArrayList;
import java.util.List;

final class HedgeRecipeExtension implements ICraftingCategoryExtension<HedgeRecipe> {
    static final HedgeRecipeExtension INSTANCE = new HedgeRecipeExtension();

    private HedgeRecipeExtension() {
    }

    @Override
    public void setRecipe(
            RecipeHolder<HedgeRecipe> holder,
            IRecipeLayoutBuilder builder,
            ICraftingGridHelper craftingGridHelper,
            IFocusGroup focuses
    ) {
        boolean tall = holder.value().tall();
        List<Block> leaves = HedgeContents.leafBlocks();
        List<ItemStack> leafStacks = leaves.stream().map(block -> new ItemStack(block.asItem())).toList();
        List<List<ItemStack>> inputs = new ArrayList<>();
        inputs.add(leafStacks);
        if (tall) {
            inputs.add(leafStacks);
        }
        inputs.add(List.of(new ItemStack(Items.STICK)));
        List<IRecipeSlotBuilder> inputSlots = craftingGridHelper.createAndSetInputs(
                builder, inputs, 1, tall ? 3 : 2);

        List<ItemStack> outputs = leaves.stream()
                .map(leaf -> HedgeContents.create(
                        tall ? ModBlocks.TALL_HEDGE.get() : ModBlocks.HEDGE.get(), leaf))
                .toList();
        IRecipeSlotBuilder outputSlot = craftingGridHelper.createAndSetOutputs(builder, outputs);
        // The helper returns all nine grid slots and centers a one-column recipe.
        if (tall) {
            builder.createFocusLink(inputSlots.get(1), inputSlots.get(4), outputSlot);
        } else {
            builder.createFocusLink(inputSlots.get(1), outputSlot);
        }
    }
}
