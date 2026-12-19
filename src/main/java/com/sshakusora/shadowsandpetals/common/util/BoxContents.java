package com.sshakusora.shadowsandpetals.common.util;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Shared content validation and serialization for boxes.
 */
public final class BoxContents {
    public static final String CONTENT_TAG = "Content";
    public static final String TOP_CONTENT_TAG = "TopContent";
    public static final String DOUBLE_BOX_TAG = "DoubleBox";
    public static final String PRIMARY_IS_TOP_TAG = "PrimaryIsTop";
    /**
     * Marker for an empty upper half in the block entity's saved and synced data.
     */
    public static final String EMPTY_CONTENT_ID = "minecraft:air";

    // Creative tab display order only. Add our own deferred items here as they become available.
    private static final List<ItemLike> CREATIVE_BOX_WHITELIST = List.of(
            Items.APPLE,
            Items.BEEF,
            Items.BEETROOT,
            Items.CARROT,
            Items.CHICKEN,
            Items.CHORUS_FRUIT,
            Items.COCOA_BEANS,
            Items.COD,
            Items.ENCHANTED_GOLDEN_APPLE,
            Items.GLOW_BERRIES,
            Items.GOLDEN_APPLE,
            Items.GOLDEN_CARROT,
            Items.MELON_SLICE,
            Items.MUTTON,
            Items.NETHER_WART,
            Items.PORKCHOP,
            Items.POTATO,
            Items.PUFFERFISH,
            Items.RABBIT,
            Items.SALMON,
            Items.SUGAR_CANE,
            Items.SWEET_BERRIES,
            Items.TROPICAL_FISH,
            Items.WHEAT
    );

    private BoxContents() {
    }

    /**
     * Resolves the content held by a box stack. A stack without stored data is an empty box;
     * an unreadable or missing item also resolves to an empty stack.
     */
    public static ItemStack contentStack(ItemStack boxStack) {
        return resolveContent(contentId(boxStack));
    }

    /**
     * Resolves the upper half content carried by a Ctrl-picked full box.
     */
    public static ItemStack topContentStack(ItemStack boxStack) {
        CustomData data = boxStack.get(DataComponents.BLOCK_ENTITY_DATA);
        CompoundTag tag = data == null ? null : data.copyTag();
        return resolveContent(tag != null && tag.contains(TOP_CONTENT_TAG, Tag.TAG_STRING)
                ? tag.getString(TOP_CONTENT_TAG)
                : null);
    }

    @Nullable
    public static String contentId(ItemStack boxStack) {
        CustomData data = boxStack.get(DataComponents.BLOCK_ENTITY_DATA);
        CompoundTag tag = data == null ? null : data.copyTag();
        return tag != null && tag.contains(CONTENT_TAG, Tag.TAG_STRING)
                ? tag.getString(CONTENT_TAG)
                : null;
    }

    /**
     * Ctrl-picked full boxes carry both content ids and this marker so they can be placed back
     * as a full block. Ordinary box drops and crafted items never receive the marker.
     */
    public static boolean isDoubleBox(ItemStack boxStack) {
        CustomData data = boxStack.get(DataComponents.BLOCK_ENTITY_DATA);
        CompoundTag tag = data == null ? null : data.copyTag();
        return tag != null && (tag.getBoolean(DOUBLE_BOX_TAG)
                || tag.contains(TOP_CONTENT_TAG, Tag.TAG_STRING));
    }

    /**
     * Resolves a stored content id. A {@code null} value means the box is empty; malformed or
     * missing items also resolve to an empty stack so rendering can safely skip them.
     */
    public static ItemStack resolveContent(@Nullable String rawContent) {
        if (rawContent == null) {
            return ItemStack.EMPTY;
        }

        ResourceLocation contentId = ResourceLocation.tryParse(rawContent);
        if (contentId == null) {
            return ItemStack.EMPTY;
        }

        Item item = BuiltInRegistries.ITEM.getOptional(contentId).orElse(Items.AIR);
        return item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
    }

    /**
     * Shows the empty box first, followed by the manually selected variants.
     */
    public static List<ItemStack> creativeTabStacks(Item boxItem, BlockEntityType<?> boxType) {
        if (boxItem == Items.AIR) {
            return List.of();
        }

        List<ItemStack> stacks = new ArrayList<>(CREATIVE_BOX_WHITELIST.size() + 1);
        stacks.add(new ItemStack(boxItem));
        for (ItemLike content : CREATIVE_BOX_WHITELIST) {
            stacks.add(createContentBox(boxItem, content.asItem(), boxType));
        }
        return stacks;
    }

    /**
     * Boxes store only the item type, so any registered item can be used except air and the
     * box item itself. Excluding the box also keeps recipe parsing unambiguous.
     */
    public static boolean isValidContent(ItemStack stack, Item boxItem) {
        return !stack.isEmpty() && stack.getItem() != Items.AIR && !stack.is(boxItem);
    }

    public static ItemStack createSingleBox(Item boxItem, ItemStack content, BlockEntityType<?> boxType) {
        return content.isEmpty() ? new ItemStack(boxItem) : createContentBox(boxItem, content.getItem(), boxType);
    }

    /**
     * Builds a box stack holding the given content item, matching the components written by the
     * creative-tab box stacks.
     */
    public static ItemStack createContentBox(Item boxItem, Item content, BlockEntityType<?> boxType) {
        ResourceLocation contentId = BuiltInRegistries.ITEM.getKey(content);
        if (contentId == null) {
            throw new IllegalArgumentException("Unregistered content item " + content);
        }
        return createBoxStack(boxItem, contentId, boxType);
    }

    private static ItemStack createBoxStack(Item boxItem, ResourceLocation contentId, BlockEntityType<?> boxType) {
        ItemStack stack = new ItemStack(boxItem);
        CompoundTag tag = new CompoundTag();
        tag.putString(CONTENT_TAG, contentId.toString());
        BlockItem.setBlockEntityData(stack, boxType, tag);
        return stack;
    }
}
