package com.sshakusora.shadowsandpetals.common.recipe;

import com.sshakusora.shadowsandpetals.common.util.BoxContents;
import com.sshakusora.shadowsandpetals.init.ModBlockEntities;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import com.sshakusora.shadowsandpetals.init.ModRecipeSerializers;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.SimpleCraftingRecipeSerializer;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

/** One empty box and eight matching contents, in any order. */
public final class BoxRecipe extends CustomRecipe {
    public static final RecipeSerializer<BoxRecipe> SERIALIZER = new SimpleCraftingRecipeSerializer<>(BoxRecipe::new);

    public BoxRecipe(CraftingBookCategory category) {
        super(category);
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return findContent(input) != null;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        Item content = findContent(input);
        return content == null ? ItemStack.EMPTY
                : BoxContents.createContentBox(ModBlocks.BOX.get().asItem(), content, ModBlockEntities.BOX.get());
    }

    private static @Nullable Item findContent(CraftingInput input) {
        if (input.ingredientCount() != 9) {
            return null;
        }

        Item box = ModBlocks.BOX.get().asItem();
        boolean hasBox = false;
        Item content = null;
        for (ItemStack stack : input.items()) {
            if (stack.isEmpty()) {
                continue;
            }
            if (stack.is(box)) {
                if (hasBox || BoxContents.contentId(stack) != null || BoxContents.isDoubleItem(stack)) {
                    return null;
                }
                hasBox = true;
            } else if (content == null) {
                if (!BoxContents.isValidContent(stack)) {
                    return null;
                }
                content = stack.getItem();
            } else if (!stack.is(content)) {
                return null;
            }
        }
        return hasBox ? content : null;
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
