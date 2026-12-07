package com.sshakusora.shadowsandpetals.common.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.sshakusora.shadowsandpetals.common.block.hedge.HedgeContents;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import com.sshakusora.shadowsandpetals.init.ModRecipeSerializers;
import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CustomRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import org.jetbrains.annotations.Nullable;

public class HedgeRecipe extends CustomRecipe {
    public static final MapCodec<HedgeRecipe> MAP_CODEC = Codec.BOOL
            .optionalFieldOf("tall", false)
            .xmap(HedgeRecipe::new, HedgeRecipe::tall);
    public static final StreamCodec<RegistryFriendlyByteBuf, HedgeRecipe> STREAM_CODEC = StreamCodec.of(
            (buffer, recipe) -> buffer.writeBoolean(recipe.tall),
            buffer -> new HedgeRecipe(buffer.readBoolean())
    );
    public static final RecipeSerializer<HedgeRecipe> SERIALIZER = new RecipeSerializer<>() {
        @Override
        public MapCodec<HedgeRecipe> codec() {
            return MAP_CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, HedgeRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    };

    private final boolean tall;

    public HedgeRecipe(boolean tall) {
        super(CraftingBookCategory.BUILDING);
        this.tall = tall;
    }

    private static boolean isLeafBlock(Block block) {
        return (block instanceof LeavesBlock || block.defaultBlockState().is(BlockTags.LEAVES))
                && block.asItem() instanceof BlockItem;
    }

    public boolean tall() {
        return tall;
    }

    @Override
    public boolean matches(CraftingInput input, Level level) {
        return parse(input) != null;
    }

    @Override
    public ItemStack assemble(CraftingInput input, HolderLookup.Provider registries) {
        Block leaves = parse(input);
        if (leaves == null) {
            return ItemStack.EMPTY;
        }
        return HedgeContents.create(tall ? ModBlocks.TALL_HEDGE.get() : ModBlocks.HEDGE.get(), leaves);
    }

    @Override
    public boolean canCraftInDimensions(int width, int height) {
        return width >= 1 && height >= (tall ? 3 : 2);
    }

    @Override
    public RecipeSerializer<HedgeRecipe> getSerializer() {
        return ModRecipeSerializers.HEDGE_CRAFTING.get();
    }

    private @Nullable Block parse(CraftingInput input) {
        int requiredLeaves = tall ? 2 : 1;
        if (input.ingredientCount() != requiredLeaves + 1) {
            return null;
        }

        Block leaves = null;
        int leafX = -1;
        int firstLeafY = -1;
        int leafCount = 0;
        int stickX = -1;
        int stickY = -1;

        for (int y = 0; y < input.height(); y++) {
            for (int x = 0; x < input.width(); x++) {
                ItemStack stack = input.getItem(x, y);
                if (stack.isEmpty()) {
                    continue;
                }
                if (stack.is(Items.STICK)) {
                    if (stickX >= 0) {
                        return null;
                    }
                    stickX = x;
                    stickY = y;
                    continue;
                }

                if (!(stack.getItem() instanceof BlockItem blockItem)) {
                    return null;
                }
                Block candidate = blockItem.getBlock();
                if (!isLeafBlock(candidate) || leaves != null && leaves != candidate) {
                    return null;
                }
                leaves = candidate;
                if (leafCount == 0) {
                    leafX = x;
                    firstLeafY = y;
                } else if (x != leafX || y != firstLeafY + leafCount) {
                    return null;
                }
                leafCount++;
            }
        }

        if (leafCount != requiredLeaves || leaves == null || stickX != leafX || stickY != firstLeafY + requiredLeaves) {
            return null;
        }
        return leaves;
    }
}
