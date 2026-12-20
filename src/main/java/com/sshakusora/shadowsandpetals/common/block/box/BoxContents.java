package com.sshakusora.shadowsandpetals.common.block.box;

import com.sshakusora.shadowsandpetals.init.ModBlocks;
import net.minecraft.core.HolderLookup;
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
import net.minecraft.world.level.block.entity.BlockEntityType;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Serialization and validation for the physical slots carried by Box items.
 */
public final class BoxContents {
    public static final int SLOTS_PER_HALF = 8;
    public static final int TOTAL_SLOT_COUNT = SLOTS_PER_HALF * 2;

    public static final String INVENTORY_TAG = "Inventory";
    public static final String LOWER_INVENTORY_TAG = "LowerInventory";
    public static final String UPPER_INVENTORY_TAG = "UpperInventory";
    public static final String DOUBLE_BOX_TAG = "DoubleBox";

    private BoxContents() {
    }

    public static boolean isValidContent(ItemStack stack, Item boxItem) {
        return !stack.isEmpty() && stack.getItem() != Items.AIR && !stack.is(boxItem);
    }

    public static List<ItemStack> creativeTabStacks(Item boxItem, BlockEntityType<?> boxType,
                                                    HolderLookup.Provider registries) {
        List<ItemStack> stacks = new ArrayList<>(4);
        stacks.add(new ItemStack(boxItem));
        stacks.add(createContentBox(boxItem, Items.APPLE, boxType, registries));
        stacks.add(createContentBox(boxItem, Items.BEEF, boxType, registries));
        stacks.add(createContentBox(boxItem, Items.BEETROOT, boxType, registries));
        return List.copyOf(stacks);
    }

    public static boolean isDoubleBox(ItemStack boxStack) {
        CompoundTag tag = blockEntityTag(boxStack);
        return tag != null && tag.getBoolean(DOUBLE_BOX_TAG);
    }

    public static boolean isEmptyBox(ItemStack boxStack, HolderLookup.Provider registries) {
        if (isDoubleBox(boxStack)) {
            return false;
        }
        return readSingleHalf(boxStack, registries).stream().allMatch(ItemStack::isEmpty);
    }

    public static List<ItemStack> readHalf(ItemStack boxStack, boolean topHalf,
                                           HolderLookup.Provider registries) {
        CompoundTag tag = blockEntityTag(boxStack);
        if (tag == null) {
            return emptyHalf();
        }
        if (tag.getBoolean(DOUBLE_BOX_TAG)) {
            String key = topHalf ? UPPER_INVENTORY_TAG : LOWER_INVENTORY_TAG;
            return readHalfTag(tag.getCompound(key), registries);
        }
        return readSingleHalf(boxStack, registries);
    }

    public static List<ItemStack> readSingleHalf(ItemStack boxStack, HolderLookup.Provider registries) {
        CompoundTag tag = blockEntityTag(boxStack);
        return tag == null ? emptyHalf() : readHalfTag(tag.getCompound(INVENTORY_TAG), registries);
    }

    public static List<ItemStack> readHalfTag(CompoundTag tag, HolderLookup.Provider registries) {
        return readInventory(tag, SLOTS_PER_HALF, registries);
    }

    public static List<ItemStack> readInventoryTag(CompoundTag tag, HolderLookup.Provider registries) {
        return readInventory(tag, TOTAL_SLOT_COUNT, registries);
    }

    private static List<ItemStack> readInventory(CompoundTag tag, int size,
                                                 HolderLookup.Provider registries) {
        if (tag.isEmpty() || tag.getInt("Size") != size) {
            return emptySlots(size);
        }
        net.neoforged.neoforge.items.ItemStackHandler handler =
                new net.neoforged.neoforge.items.ItemStackHandler(size);
        handler.deserializeNBT(registries, tag);
        List<ItemStack> result = new ArrayList<>(size);
        Item box = ModBlocks.BOX.get().asItem();
        for (int i = 0; i < size; i++) {
            ItemStack stack = handler.getStackInSlot(i);
            result.add(isValidContent(stack, box) ? stack.copyWithCount(1) : ItemStack.EMPTY);
        }
        return List.copyOf(result);
    }

    public static List<ItemStack> emptyHalf() {
        return emptySlots(SLOTS_PER_HALF);
    }

    private static List<ItemStack> emptySlots(int size) {
        return java.util.Collections.nCopies(size, ItemStack.EMPTY);
    }

    public static CompoundTag serializeHalf(List<ItemStack> stacks, HolderLookup.Provider registries) {
        net.neoforged.neoforge.items.ItemStackHandler handler =
                new net.neoforged.neoforge.items.ItemStackHandler(SLOTS_PER_HALF);
        for (int i = 0; i < SLOTS_PER_HALF && i < stacks.size(); i++) {
            if (!stacks.get(i).isEmpty()) {
                handler.setStackInSlot(i, stacks.get(i).copyWithCount(1));
            }
        }
        return handler.serializeNBT(registries);
    }

    public static CompoundTag createSingleData(List<ItemStack> contents, HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.put(INVENTORY_TAG, serializeHalf(contents, registries));
        return tag;
    }

    public static CompoundTag createDoubleData(List<ItemStack> lower, List<ItemStack> upper,
                                               HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        tag.putBoolean(DOUBLE_BOX_TAG, true);
        tag.put(LOWER_INVENTORY_TAG, serializeHalf(lower, registries));
        tag.put(UPPER_INVENTORY_TAG, serializeHalf(upper, registries));
        return tag;
    }

    public static ItemStack createSingleBox(Item boxItem, List<ItemStack> contents,
                                            BlockEntityType<?> boxType, HolderLookup.Provider registries) {
        ItemStack stack = new ItemStack(boxItem);
        if (contents.stream().anyMatch(item -> !item.isEmpty())) {
            BlockItem.setBlockEntityData(stack, boxType, createSingleData(contents, registries));
        }
        return stack;
    }

    public static ItemStack createDoubleBox(Item boxItem, List<ItemStack> lower, List<ItemStack> upper,
                                            BlockEntityType<?> boxType, HolderLookup.Provider registries) {
        ItemStack stack = new ItemStack(boxItem);
        BlockItem.setBlockEntityData(stack, boxType, createDoubleData(lower, upper, registries));
        return stack;
    }

    public static ItemStack createContentBox(Item boxItem, Item content,
                                             BlockEntityType<?> boxType, HolderLookup.Provider registries) {
        return createFilledBox(boxItem, new ItemStack(content), boxType, registries);
    }

    public static ItemStack createFilledBox(Item boxItem, ItemStack prototype,
                                            BlockEntityType<?> boxType, HolderLookup.Provider registries) {
        List<ItemStack> contents = new ArrayList<>(SLOTS_PER_HALF);
        for (int i = 0; i < SLOTS_PER_HALF; i++) {
            contents.add(prototype.isEmpty() ? ItemStack.EMPTY : prototype.copyWithCount(1));
        }
        return createSingleBox(boxItem, contents, boxType, registries);
    }

    @Nullable
    public static ItemStack firstContentStack(ItemStack boxStack, boolean topHalf,
                                              HolderLookup.Provider registries) {
        return readHalf(boxStack, topHalf, registries).stream()
                .filter(stack -> !stack.isEmpty())
                .findFirst()
                .map(ItemStack::copy)
                .orElse(null);
    }

    /**
     * Returns the first serialized item id for the content-based item name and JEI focus lookup.
     */
    @Nullable
    public static Item firstContentItem(ItemStack boxStack, boolean topHalf) {
        CompoundTag tag = blockEntityTag(boxStack);
        if (tag == null) {
            return null;
        }
        CompoundTag half = tag.getBoolean(DOUBLE_BOX_TAG)
                ? tag.getCompound(topHalf ? UPPER_INVENTORY_TAG : LOWER_INVENTORY_TAG)
                : tag.getCompound(INVENTORY_TAG);
        var items = half.getList("Items", Tag.TAG_COMPOUND);
        if (items.isEmpty()) {
            return null;
        }
        for (int i = 0; i < items.size(); i++) {
            CompoundTag itemTag = items.getCompound(i);
            if (itemTag.contains("id", Tag.TAG_STRING)) {
                ResourceLocation id = ResourceLocation.tryParse(itemTag.getString("id"));
                if (id != null) {
                    Item item = BuiltInRegistries.ITEM.getOptional(id).orElse(Items.AIR);
                    if (item != Items.AIR) {
                        return item;
                    }
                }
            }
        }
        return null;
    }

    public static String subtypeKey(ItemStack boxStack) {
        CompoundTag tag = blockEntityTag(boxStack);
        return tag == null ? "empty" : tag.toString();
    }

    @Nullable
    public static CompoundTag blockEntityTag(ItemStack boxStack) {
        CustomData data = boxStack.get(DataComponents.BLOCK_ENTITY_DATA);
        return data == null ? null : data.copyTag();
    }
}
