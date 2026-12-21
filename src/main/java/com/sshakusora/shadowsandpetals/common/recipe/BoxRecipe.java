package com.sshakusora.shadowsandpetals.common.recipe;

import com.sshakusora.shadowsandpetals.common.block.box.BoxContents;
import com.sshakusora.shadowsandpetals.init.ModBlockEntities;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import com.sshakusora.shadowsandpetals.init.ModRecipeSerializers;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/**
 * One empty box and eight identical items, in any order.
 */
public final class BoxRecipe extends CustomRecipe {
    public static final RecipeSerializer<BoxRecipe> SERIALIZER = new SimpleCraftingRecipeSerializer<>(BoxRecipe::new);

    public BoxRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return findContent(input, level.registryAccess()) != null;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        ItemStack content = findContent(input, registries);
        return content == null ? ItemStack.EMPTY
                : BoxContents.createFilledBox(
                ModBlocks.BOX.get().asItem(), content, ModBlockEntities.BOX.get(), registries);
    }

    @Override
    public NonNullList<ItemStack> getRemainingItems(CraftingInput input) {
        // The box stores each item intact, including its container.
        return NonNullList.withSize(input.size(), ItemStack.EMPTY);
    }

    private static @Nullable ItemStack findContent(CraftingInput input, HolderLookup.Provider registries) {
        if (input.ingredientCount() != 9) {
            return null;
        }

        Item box = ModBlocks.BOX.get().asItem();
        boolean hasBox = false;
        ItemStack content = ItemStack.EMPTY;
        for (ItemStack stack : input.items()) {
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.is(box)) {
                if (hasBox || !BoxContents.isEmptyBox(stack, registries)) {
                    return null;
                }
                hasBox = true;
            } else if (content.isEmpty()) {
                if (!BoxContents.isValidContent(stack, box)) {
                    return null;
                }
                content = stack.copyWithCount(1);
            } else if (!ItemStack.isSameItemSameComponents(stack, content)) {
                return null;
            }
        }
        return hasBox && !content.isEmpty() ? content : null;
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width * height >= 9;
    }

    @Override
    public RecipeSerializer<BoxRecipe> getSerializer() {
        return ModRecipeSerializers.BOX_CRAFTING.get();
    }
}
