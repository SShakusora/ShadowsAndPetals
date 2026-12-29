package com.sshakusora.shadowsandpetals.common.blockentity.irori;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.*;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.*;

/**
 * Master-owned items and cooking progress for the physical center cells of an Irori component.
 */
public final class IroriCookingState {
    private static final String SLOTS_KEY = "CookingSlots";
    private static final String POSITION_KEY = "Offset";
    private static final String ITEM_KEY = "Item";
    private static final String RESULT_KEY = "Result";
    private static final String PROGRESS_KEY = "Progress";
    private static final String TOTAL_TIME_KEY = "TotalTime";
    private static final String COMPLETED_KEY = "Completed";
    private static final Comparator<BlockPos> POSITION_ORDER = Comparator
            .comparingInt((BlockPos pos) -> pos.getX())
            .thenComparingInt(BlockPos::getZ)
            .thenComparingInt(BlockPos::getY);

    private final Map<BlockPos, Slot> slots = new LinkedHashMap<>();
    private final RecipeManager.CachedCheck<SingleRecipeInput, CampfireCookingRecipe> campfireCheck =
            RecipeManager.createCheck(RecipeType.CAMPFIRE_COOKING);
    private final RecipeManager.CachedCheck<SingleRecipeInput, SmokingRecipe> smokingCheck =
            RecipeManager.createCheck(RecipeType.SMOKING);

    private @Nullable BlockPos cachedRenderOrigin;
    private List<IroriBlockEntity.CookingRenderItem> cachedRenderItems = List.of();
    private boolean renderCacheDirty = true;

    public static boolean hasCookingRecipe(Level level, ItemStack stack) {
        if (stack.isEmpty()) {
            return false;
        }
        SingleRecipeInput input = new SingleRecipeInput(stack);
        return level.getRecipeManager().getRecipeFor(RecipeType.CAMPFIRE_COOKING, input, level).isPresent()
                || level.getRecipeManager().getRecipeFor(RecipeType.SMOKING, input, level).isPresent();
    }

    boolean isEmpty() {
        return slots.isEmpty();
    }

    boolean contains(BlockPos cookingPos) {
        return slots.containsKey(cookingPos);
    }

    boolean placeIfCookable(ServerLevel level, BlockPos cookingPos, ItemStack input) {
        if (input.isEmpty() || slots.containsKey(cookingPos)) {
            return false;
        }

        SingleRecipeInput recipeInput = new SingleRecipeInput(input);
        Optional<? extends AbstractCookingRecipe> recipe = campfireCheck.getRecipeFor(recipeInput, level)
                .map(RecipeHolder::value)
                .map(r -> (AbstractCookingRecipe) r)
                .or(() -> smokingCheck.getRecipeFor(recipeInput, level).map(RecipeHolder::value));
        if (recipe.isEmpty()) {
            return false;
        }

        AbstractCookingRecipe cookingRecipe = recipe.get();
        ItemStack result = cookingRecipe.assemble(recipeInput, level.registryAccess());
        int cookingTime = cookingRecipe.getCookingTime();
        if (result.isEmpty() || cookingTime <= 0 || !result.isItemEnabled(level.enabledFeatures())) {
            return false;
        }

        slots.put(
                cookingPos.immutable(),
                new Slot(input.copyWithCount(1), result.copy(), 0, cookingTime, false)
        );
        invalidateRenderCache();
        return true;
    }

    ItemStack take(BlockPos cookingPos) {
        Slot removed = slots.remove(cookingPos);
        if (removed == null) {
            return ItemStack.EMPTY;
        }
        invalidateRenderCache();
        return removed.item.copy();
    }

    TickResult tick() {
        boolean changed = false;
        List<BlockPos> completedPositions = List.of();
        for (Map.Entry<BlockPos, Slot> entry : slots.entrySet()) {
            Slot slot = entry.getValue();
            if (slot.completed) {
                continue;
            }

            changed = true;
            slot.progress++;
            if (slot.progress < slot.totalTime) {
                continue;
            }

            slot.item = slot.result.copy();
            slot.result = ItemStack.EMPTY;
            slot.progress = slot.totalTime;
            slot.completed = true;
            if (completedPositions.isEmpty()) {
                completedPositions = new ArrayList<>();
            }
            completedPositions.add(entry.getKey());
        }
        if (!completedPositions.isEmpty()) {
            invalidateRenderCache();
        }
        return new TickResult(changed, completedPositions);
    }

    List<IroriBlockEntity.CookingRenderItem> renderItems(BlockPos masterPos) {
        if (slots.isEmpty()) {
            return List.of();
        }
        if (!renderCacheDirty && masterPos.equals(cachedRenderOrigin)) {
            return cachedRenderItems;
        }

        cachedRenderOrigin = masterPos.immutable();
        cachedRenderItems = slots.entrySet().stream()
                .sorted(Map.Entry.comparingByKey(POSITION_ORDER))
                .map(entry -> {
                    BlockPos pos = entry.getKey();
                    Slot slot = entry.getValue();
                    return new IroriBlockEntity.CookingRenderItem(
                            slot.item,
                            pos.getX() - masterPos.getX(),
                            pos.getZ() - masterPos.getZ(),
                            pos.asLong(),
                            !slot.completed
                    );
                })
                .toList();
        renderCacheDirty = false;
        return cachedRenderItems;
    }

    ItemStack itemAt(BlockPos cookingPos) {
        Slot slot = slots.get(cookingPos);
        return slot == null ? ItemStack.EMPTY : slot.item.copy();
    }

    List<PlacedItem> removeOutside(Set<BlockPos> validPositions) {
        if (slots.isEmpty()) {
            return List.of();
        }
        List<PlacedItem> removed = new ArrayList<>();
        slots.entrySet().removeIf(entry -> {
            if (validPositions.contains(entry.getKey())) {
                return false;
            }
            removed.add(new PlacedItem(entry.getKey(), entry.getValue().item.copy()));
            return true;
        });
        if (!removed.isEmpty()) {
            invalidateRenderCache();
        }
        return removed;
    }

    List<PlacedItem> takeAll() {
        if (slots.isEmpty()) {
            return List.of();
        }
        List<PlacedItem> removed = slots.entrySet().stream()
                .sorted(Map.Entry.comparingByKey(POSITION_ORDER))
                .map(entry -> new PlacedItem(entry.getKey(), entry.getValue().item.copy()))
                .toList();
        reset();
        return removed;
    }

    void reset() {
        slots.clear();
        invalidateRenderCache();
    }

    void save(CompoundTag output, BlockPos masterPos, HolderLookup.Provider registries) {
        if (slots.isEmpty()) {
            return;
        }

        ListTag slotList = new ListTag();
        for (Map.Entry<BlockPos, Slot> entry : slots.entrySet()) {
            Slot slot = entry.getValue();
            CompoundTag slotOutput = new CompoundTag();
            BlockPos relativePos = entry.getKey().subtract(masterPos);
            slotOutput.putLong(POSITION_KEY, relativePos.asLong());
            slotOutput.put(ITEM_KEY, slot.item.save(registries));
            if (!slot.result.isEmpty()) {
                slotOutput.put(RESULT_KEY, slot.result.save(registries));
            }
            slotOutput.putInt(PROGRESS_KEY, slot.progress);
            slotOutput.putInt(TOTAL_TIME_KEY, slot.totalTime);
            if (slot.completed) {
                slotOutput.putBoolean(COMPLETED_KEY, true);
            }
            slotList.add(slotOutput);
        }
        output.put(SLOTS_KEY, slotList);
    }

    void load(CompoundTag input, BlockPos masterPos, HolderLookup.Provider registries) {
        slots.clear();
        ListTag slotList = input.getList(SLOTS_KEY, 10);
        for (int i = 0; i < slotList.size(); i++) {
            CompoundTag slotInput = slotList.getCompound(i);
            ItemStack item = slotInput.contains(ITEM_KEY, 10)
                    ? ItemStack.parse(registries, slotInput.getCompound(ITEM_KEY)).orElse(ItemStack.EMPTY)
                    : ItemStack.EMPTY;
            if (item.isEmpty()) {
                continue;
            }

            BlockPos relativePos = BlockPos.of(slotInput.getLong(POSITION_KEY));
            BlockPos position = masterPos.offset(relativePos.getX(), relativePos.getY(), relativePos.getZ());
            ItemStack result = slotInput.contains(RESULT_KEY, 10)
                    ? ItemStack.parse(registries, slotInput.getCompound(RESULT_KEY)).orElse(ItemStack.EMPTY)
                    : ItemStack.EMPTY;
            int totalTime = Math.max(1, slotInput.contains(TOTAL_TIME_KEY) ? slotInput.getInt(TOTAL_TIME_KEY) : 1);
            int progress = Math.clamp(slotInput.contains(PROGRESS_KEY) ? slotInput.getInt(PROGRESS_KEY) : 0, 0, totalTime);
            boolean completed = slotInput.getBoolean(COMPLETED_KEY) || result.isEmpty();
            slots.putIfAbsent(
                    position.immutable(),
                    new Slot(item.copy(), result.copy(), progress, totalTime, completed)
            );
        }
        invalidateRenderCache();
    }

    private void invalidateRenderCache() {
        renderCacheDirty = true;
        cachedRenderItems = List.of();
        cachedRenderOrigin = null;
    }

    record PlacedItem(BlockPos position, ItemStack stack) {
    }

    record TickResult(boolean changed, List<BlockPos> completedPositions) {
    }

    private static final class Slot {
        private final int totalTime;
        private ItemStack item;
        private ItemStack result;
        private int progress;
        private boolean completed;

        private Slot(ItemStack item, ItemStack result, int progress, int totalTime, boolean completed) {
            this.item = item;
            this.result = result;
            this.progress = progress;
            this.totalTime = totalTime;
            this.completed = completed;
        }
    }
}
