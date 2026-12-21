package com.sshakusora.shadowsandpetals.common.blockentity.box;

import com.sshakusora.shadowsandpetals.common.block.box.BoxContents;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.ItemStackHandler;

import java.util.Collections;

/**
 * Stable physical inventory for both halves of a Box.
 *
 * <p>Slots 0-7 belong to the lower half and slots 8-15 belong to the upper half.
 * Each slot holds one item so non-stackable items are supported without oversized stacks.</p>
 */
public final class BoxItemHandler extends ItemStackHandler {
    private final BoxBlockEntity owner;

    public BoxItemHandler(BoxBlockEntity owner) {
        super(BoxContents.TOTAL_SLOT_COUNT);
        this.owner = owner;
    }

    @Override
    public int getSlotLimit(int slot) {
        this.validateSlotIndex(slot);
        return 1;
    }

    @Override
    public ItemStack getStackInSlot(int slot) {
        this.validateSlotIndex(slot);
        return this.owner.isSlotActive(slot) ? super.getStackInSlot(slot) : ItemStack.EMPTY;
    }

    @Override
    public ItemStack extractItem(int slot, int amount, boolean simulate) {
        this.validateSlotIndex(slot);
        return this.owner.isSlotActive(slot) ? super.extractItem(slot, amount, simulate) : ItemStack.EMPTY;
    }

    @Override
    public boolean isItemValid(int slot, ItemStack stack) {
        this.validateSlotIndex(slot);
        if (!this.owner.isSlotActive(slot) || !BoxContents.isValidContent(stack, ModBlocks.BOX.get().asItem())) {
            return false;
        }

        // Automation can empty the first slot while the rest of the half is still occupied.
        int start = slot - slot % BoxContents.SLOTS_PER_HALF;
        for (int i = start; i < start + BoxContents.SLOTS_PER_HALF; i++) {
            ItemStack existing = this.stacks.get(i);
            if (!existing.isEmpty() && !ItemStack.isSameItemSameComponents(existing, stack)) {
                return false;
            }
        }
        return true;
    }

    @Override
    protected void onContentsChanged(int slot) {
        this.owner.onInventoryChanged();
    }

    void setSilently(int slot, ItemStack stack) {
        this.validateSlotIndex(slot);
        this.stacks.set(slot, stack.isEmpty() ? ItemStack.EMPTY : stack.copyWithCount(1));
    }

    void clearSilently() {
        Collections.fill(this.stacks, ItemStack.EMPTY);
    }
}
