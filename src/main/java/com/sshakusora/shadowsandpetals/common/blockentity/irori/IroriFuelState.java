package com.sshakusora.shadowsandpetals.common.blockentity.irori;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.util.RandomSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeType;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public final class IroriFuelState {
    static final int CONTAINER_SIZE = 1;

    private static final String FIREWOOD_MODEL_KEY = "FirewoodModel";
    private static final String FUEL_STACK_KEY = "FuelStack";
    private static final String BURN_TIME_KEY = "BurnTime";
    private static final String BURN_TIME_TOTAL_KEY = "BurnTimeTotal";
    private static final String ASH_STATE_KEY = "AshState";
    private static final int SMALL_MODEL_THRESHOLD = 32;

    private NonNullList<ItemStack> items = emptyItems();
    private @Nullable FirewoodModel firewoodModel;
    private int burnTime;
    private int burnTimeTotal;
    private boolean ashState;

    private static int getFuelBurnTime(ItemStack stack) {
        return stack.getBurnTime(RecipeType.SMELTING);
    }

    private static @Nullable FirewoodModelStage selectModelStage(int fuelCount, boolean lit, boolean ashState) {
        if (ashState && fuelCount <= 0) {
            return FirewoodModelStage.ASH;
        }
        if (fuelCount <= 0) {
            return null;
        }
        boolean small = fuelCount <= SMALL_MODEL_THRESHOLD;
        if (lit) {
            return small ? FirewoodModelStage.SMALL_LIT : FirewoodModelStage.LIT;
        }
        return small ? FirewoodModelStage.SMALL_UNLIT : FirewoodModelStage.UNLIT;
    }

    private static Optional<FirewoodModel> parseFirewoodModel(String name) {
        try {
            return Optional.of(FirewoodModel.valueOf(name));
        } catch (IllegalArgumentException ignored) {
            return Optional.empty();
        }
    }

    private static NonNullList<ItemStack> emptyItems() {
        return NonNullList.withSize(CONTAINER_SIZE, ItemStack.EMPTY);
    }

    public ItemStack getFuelStack() {
        return items.getFirst();
    }

    public @Nullable FirewoodModel getFirewoodModel() {
        return firewoodModel;
    }

    public int getBurnTime() {
        return burnTime;
    }

    void setBurnTime(int burnTime) {
        this.burnTime = burnTime;
    }

    public int getBurnTimeTotal() {
        return burnTimeTotal;
    }

    void setBurnTimeTotal(int burnTimeTotal) {
        this.burnTimeTotal = burnTimeTotal;
    }

    boolean isBurning() {
        return burnTime > 0;
    }

    boolean isFuelEmpty() {
        return getFuelStack().isEmpty();
    }

    boolean isEmptyState() {
        return isFuelEmpty() && !isBurning() && burnTimeTotal <= 0 && firewoodModel == null && !ashState;
    }

    boolean isAsh() {
        return firewoodModel != null && firewoodModel.isAsh();
    }

    boolean canIgnite() {
        ItemStack fuelStack = getFuelStack();
        return burnTime <= 0 && !fuelStack.isEmpty() && getFuelBurnTime(fuelStack) > 0;
    }

    boolean canAcceptFuel(ItemStack stack) {
        return !stack.isEmpty() && getFuelBurnTime(stack) > 0;
    }

    int insertFuel(ItemStack incoming, int maxStackSize) {
        if (!canAcceptFuel(incoming)) {
            return 0;
        }
        int limit = Math.min(maxStackSize, incoming.getMaxStackSize());
        if (limit <= 0) {
            return 0;
        }

        ItemStack current = getFuelStack();
        if (current.isEmpty()) {
            int inserted = Math.min(incoming.getCount(), limit);
            items.set(0, incoming.copyWithCount(inserted));
            return inserted;
        }
        if (!ItemStack.isSameItemSameComponents(current, incoming)) {
            return 0;
        }

        int space = limit - current.getCount();
        if (space <= 0) {
            return 0;
        }

        int inserted = Math.min(incoming.getCount(), space);
        current.grow(inserted);
        return inserted;
    }

    boolean setFuelStack(ItemStack stack, int maxStackSize) {
        ItemStack normalized = stack.isEmpty() ? ItemStack.EMPTY : stack.copy();
        if (!normalized.isEmpty() && normalized.getCount() > maxStackSize) {
            normalized.setCount(maxStackSize);
        }
        if (ItemStack.matches(getFuelStack(), normalized)) {
            return false;
        }

        items.set(0, normalized);
        return true;
    }

    ItemStack removeFuel(int amount) {
        return amount > 0 ? ContainerHelper.removeItem(items, 0, amount) : ItemStack.EMPTY;
    }

    ItemStack takeFuel() {
        return ContainerHelper.takeItem(items, 0);
    }

    boolean clearFuel() {
        if (isFuelEmpty()) {
            return false;
        }
        items.set(0, ItemStack.EMPTY);
        return true;
    }

    void onFuelChanged(RandomSource random) {
        if (!isFuelEmpty()) {
            ashState = false;
        }
        updateFirewoodModel(random);
    }

    boolean startBurning(RandomSource random) {
        ItemStack fuelStack = getFuelStack();
        if (fuelStack.isEmpty()) {
            return false;
        }

        int nextBurnTime = getFuelBurnTime(fuelStack);
        if (nextBurnTime <= 0) {
            return false;
        }

        burnTime = nextBurnTime;
        burnTimeTotal = nextBurnTime;
        ashState = false;
        consumeFuel();
        updateFirewoodModel(random);
        return true;
    }

    boolean tickBurnTime() {
        if (burnTime <= 0) {
            return false;
        }
        burnTime--;
        return burnTime == 0;
    }

    void extinguish(RandomSource random) {
        burnTime = 0;
        burnTimeTotal = 0;
        ashState = false;
        updateFirewoodModel(random);
    }

    void burnOut(RandomSource random) {
        ashState = true;
        burnTimeTotal = 0;
        updateFirewoodModel(random);
    }

    void clearAsh() {
        if (!isAsh()) {
            return;
        }
        ashState = false;
        firewoodModel = null;
    }

    void reset() {
        items = emptyItems();
        firewoodModel = null;
        burnTime = 0;
        burnTimeTotal = 0;
        ashState = false;
    }

    void save(CompoundTag output, HolderLookup.Provider registries) {
        if (firewoodModel != null) {
            output.putString(FIREWOOD_MODEL_KEY, firewoodModel.name());
        }
        if (burnTime > 0) {
            output.putInt(BURN_TIME_KEY, burnTime);
        }
        if (burnTimeTotal > 0) {
            output.putInt(BURN_TIME_TOTAL_KEY, burnTimeTotal);
        }
        if (ashState) {
            output.putBoolean(ASH_STATE_KEY, true);
        }
        ContainerHelper.saveAllItems(output, items, registries);
    }

    void load(CompoundTag input, HolderLookup.Provider registries) {
        firewoodModel = parseFirewoodModel(input.getString(FIREWOOD_MODEL_KEY)).orElse(null);
        burnTime = input.getInt(BURN_TIME_KEY);
        burnTimeTotal = input.contains(BURN_TIME_TOTAL_KEY) ? input.getInt(BURN_TIME_TOTAL_KEY) : burnTime;
        ashState = input.getBoolean(ASH_STATE_KEY);
        items = emptyItems();
        ContainerHelper.loadAllItems(input, items, registries);
        if (items.getFirst().isEmpty() && input.contains(FUEL_STACK_KEY, 10)) {
            ItemStack.parse(registries, input.getCompound(FUEL_STACK_KEY)).ifPresent(stack -> items.set(0, stack));
        }
    }

    private void consumeFuel() {
        ItemStack fuelStack = getFuelStack();
        if (fuelStack.isEmpty()) {
            return;
        }

        ItemStack remainder = fuelStack.hasCraftingRemainingItem()
                ? fuelStack.getCraftingRemainingItem()
                : ItemStack.EMPTY;
        fuelStack.shrink(1);
        if (fuelStack.isEmpty()) {
            items.set(0, remainder);
        }
    }

    private void updateFirewoodModel(RandomSource random) {
        FirewoodModelStage stage = selectModelStage(getRenderableFuelCount(), burnTime > 0, ashState);
        firewoodModel = stage == null ? null : FirewoodModel.select(random, stage, firewoodModel);
    }

    private int getRenderableFuelCount() {
        int fuelCount = burnTime > 0 ? 1 : 0;
        ItemStack fuelStack = getFuelStack();
        if (!fuelStack.isEmpty() && getFuelBurnTime(fuelStack) > 0) {
            fuelCount += fuelStack.getCount();
        }
        return fuelCount;
    }

    public enum FirewoodModelStage {
        UNLIT,
        SMALL_UNLIT,
        LIT,
        SMALL_LIT,
        ASH;

        private static final int VARIANT_COUNT = 3;
    }

    public enum FirewoodModel {
        UNLIT_1(FirewoodModelStage.UNLIT, "unlit_1", 0),
        UNLIT_2(FirewoodModelStage.UNLIT, "unlit_2", 1),
        UNLIT_3(FirewoodModelStage.UNLIT, "unlit_3", 2),
        SMALL_UNLIT_1(FirewoodModelStage.SMALL_UNLIT, "small_unlit_1", 0),
        SMALL_UNLIT_2(FirewoodModelStage.SMALL_UNLIT, "small_unlit_2", 1),
        SMALL_UNLIT_3(FirewoodModelStage.SMALL_UNLIT, "small_unlit_3", 2),
        LIT_1(FirewoodModelStage.LIT, "lit_1", 0),
        LIT_2(FirewoodModelStage.LIT, "lit_2", 1),
        LIT_3(FirewoodModelStage.LIT, "lit_3", 2),
        SMALL_LIT_1(FirewoodModelStage.SMALL_LIT, "small_lit_1", 0),
        SMALL_LIT_2(FirewoodModelStage.SMALL_LIT, "small_lit_2", 1),
        SMALL_LIT_3(FirewoodModelStage.SMALL_LIT, "small_lit_3", 2),
        ASH_1(FirewoodModelStage.ASH, "ash_1", 0),
        ASH_2(FirewoodModelStage.ASH, "ash_2", 1),
        ASH_3(FirewoodModelStage.ASH, "ash_3", 2);

        private final FirewoodModelStage stage;
        private final String modelName;
        private final int variantIndex;

        FirewoodModel(FirewoodModelStage stage, String modelName, int variantIndex) {
            this.stage = stage;
            this.modelName = modelName;
            this.variantIndex = variantIndex;
        }

        private static FirewoodModel select(
                RandomSource random,
                FirewoodModelStage stage,
                @Nullable FirewoodModel currentModel
        ) {
            if (currentModel != null && currentModel.stage == stage) {
                return currentModel;
            }
            int variantIndex = currentModel != null
                    ? currentModel.variantIndex
                    : random.nextInt(FirewoodModelStage.VARIANT_COUNT);
            return byStageAndVariant(stage, variantIndex);
        }

        private static FirewoodModel byStageAndVariant(FirewoodModelStage stage, int variantIndex) {
            for (FirewoodModel model : values()) {
                if (model.stage == stage && model.variantIndex == variantIndex) {
                    return model;
                }
            }
            throw new IllegalStateException("Missing firewood model for stage " + stage + " variant " + variantIndex);
        }

        public String modelName() {
            return modelName;
        }

        boolean isAsh() {
            return stage == FirewoodModelStage.ASH;
        }

        public FirewoodModelStage stage() {
            return stage;
        }
    }
}
