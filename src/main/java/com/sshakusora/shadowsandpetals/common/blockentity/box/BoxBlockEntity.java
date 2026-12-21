package com.sshakusora.shadowsandpetals.common.blockentity.box;

import com.sshakusora.shadowsandpetals.common.block.box.BoxBlock;
import com.sshakusora.shadowsandpetals.common.block.box.BoxContents;
import com.sshakusora.shadowsandpetals.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.neoforged.neoforge.items.IItemHandler;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class BoxBlockEntity extends BlockEntity {
    private final BoxItemHandler itemHandler = new BoxItemHandler(this);

    /**
     * Set while an incoming single Box is being merged with the existing half.
     * The old half stays in its physical slots and the incoming half is applied afterward.
     */
    private boolean mergePending;
    private boolean existingHalfIsTop;

    public BoxBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.BOX.get(), pos, state);
    }

    public IItemHandler itemHandler() {
        return this.itemHandler;
    }

    public boolean isSlotActive(int slot) {
        if (slot < 0 || slot >= BoxContents.TOTAL_SLOT_COUNT) {
            return false;
        }
        SlabType type = this.slabType();
        return type == SlabType.DOUBLE
                || (slot >= BoxContents.SLOTS_PER_HALF) == (type == SlabType.TOP);
    }

    public List<ItemStack> halfContents(boolean topHalf) {
        int offset = topHalf ? BoxContents.SLOTS_PER_HALF : 0;
        List<ItemStack> contents = new ArrayList<>(BoxContents.SLOTS_PER_HALF);
        for (int i = 0; i < BoxContents.SLOTS_PER_HALF; i++) {
            contents.add(this.itemHandler.getStackInSlot(offset + i).copy());
        }
        return List.copyOf(contents);
    }

    private int exposedHalfStart() {
        // A double box can only be accessed from its upper half, regardless of the hit position.
        return this.slabType() == SlabType.BOTTOM ? 0 : BoxContents.SLOTS_PER_HALF;
    }

    public int insertIntoExposedHalf(ItemStack stack) {
        int start = this.exposedHalfStart();
        if (!this.itemHandler.isItemValid(start, stack)) {
            return 0;
        }

        int inserted = 0;
        for (int slot = start; slot < start + BoxContents.SLOTS_PER_HALF && inserted < stack.getCount(); slot++) {
            if (this.itemHandler.getStackInSlot(slot).isEmpty()) {
                this.itemHandler.setSilently(slot, stack);
                inserted++;
            }
        }
        if (inserted > 0) {
            this.onInventoryChanged();
        }
        return inserted;
    }

    public List<ItemStack> takeExposedContents() {
        int start = this.exposedHalfStart();
        List<ItemStack> taken = new ArrayList<>(BoxContents.SLOTS_PER_HALF);
        for (int slot = start; slot < start + BoxContents.SLOTS_PER_HALF; slot++) {
            ItemStack stack = this.itemHandler.getStackInSlot(slot);
            if (!stack.isEmpty()) {
                this.itemHandler.setSilently(slot, ItemStack.EMPTY);
                taken.add(stack);
            }
        }
        if (!taken.isEmpty()) {
            this.onInventoryChanged();
        }
        return taken;
    }

    @Override
    @SuppressWarnings("deprecation")
    public void setBlockState(BlockState state) {
        BlockState previous = this.getBlockState();
        if (previous.hasProperty(BoxBlock.TYPE) && state.hasProperty(BoxBlock.TYPE)) {
            SlabType previousType = previous.getValue(BoxBlock.TYPE);
            if (previousType != SlabType.DOUBLE && state.getValue(BoxBlock.TYPE) == SlabType.DOUBLE) {
                this.mergePending = true;
                this.existingHalfIsTop = previousType == SlabType.TOP;
            }
        }
        super.setBlockState(state);
        this.refreshModel();
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);

        int inventorySize = tag.getCompound(BoxContents.INVENTORY_TAG).getInt("Size");
        if (this.mergePending && !tag.getBoolean(BoxContents.DOUBLE_BOX_TAG)
                && inventorySize != BoxContents.TOTAL_SLOT_COUNT) {
            // BlockItem first loads the incoming item's custom tag. Keep the existing half here.
            return;
        }

        this.mergePending = false;
        this.itemHandler.clearSilently();
        if (tag.getBoolean(BoxContents.DOUBLE_BOX_TAG)) {
            this.setHalfSilently(false, BoxContents.readHalfTag(
                    tag.getCompound(BoxContents.LOWER_INVENTORY_TAG), registries));
            this.setHalfSilently(true, BoxContents.readHalfTag(
                    tag.getCompound(BoxContents.UPPER_INVENTORY_TAG), registries));
        } else if (inventorySize == BoxContents.TOTAL_SLOT_COUNT) {
            List<ItemStack> slots = BoxContents.readInventoryTag(
                    tag.getCompound(BoxContents.INVENTORY_TAG), registries);
            for (int i = 0; i < slots.size(); i++) {
                if (this.isSlotActive(i)) {
                    this.itemHandler.setSilently(i, slots.get(i));
                }
            }
        } else if (inventorySize == BoxContents.SLOTS_PER_HALF) {
            boolean topHalf = this.slabType() == SlabType.TOP;
            this.setHalfSilently(topHalf, BoxContents.readHalfTag(
                    tag.getCompound(BoxContents.INVENTORY_TAG), registries));
        }
        this.refreshModel();
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put(BoxContents.INVENTORY_TAG, this.itemHandler.serializeNBT(registries));
    }

    @Override
    protected void collectImplicitComponents(DataComponentMap.Builder builder) {
        super.collectImplicitComponents(builder);
        if (this.level == null) {
            return;
        }

        SlabType type = this.slabType();
        CompoundTag tag;
        if (type == SlabType.DOUBLE) {
            tag = BoxContents.createDoubleData(
                    this.halfContents(false), this.halfContents(true), this.level.registryAccess());
        } else {
            boolean topHalf = type == SlabType.TOP;
            List<ItemStack> contents = this.halfContents(topHalf);
            if (contents.stream().allMatch(ItemStack::isEmpty)) {
                return;
            }
            tag = BoxContents.createSingleData(contents, this.level.registryAccess());
        }

        addEntityType(tag, this.getType());
        builder.set(DataComponents.BLOCK_ENTITY_DATA, CustomData.of(tag));
    }

    @Override
    protected void applyImplicitComponents(BlockEntity.DataComponentInput input) {
        super.applyImplicitComponents(input);
        CustomData data = input.get(DataComponents.BLOCK_ENTITY_DATA);
        CompoundTag tag = data == null ? null : data.copyTag();
        HolderLookup.Provider registries = this.level != null ? this.level.registryAccess() : null;

        if (this.mergePending) {
            boolean newHalfIsTop = !this.existingHalfIsTop;
            List<ItemStack> incoming = tag == null || registries == null
                    ? BoxContents.emptyHalf()
                    : BoxContents.readHalfTag(tag.getCompound(BoxContents.INVENTORY_TAG), registries);
            this.setHalfSilently(newHalfIsTop, incoming);
            this.mergePending = false;
            this.setChanged();
            this.refreshModel();
            return;
        }

        this.itemHandler.clearSilently();
        if (tag != null && registries != null && tag.getBoolean(BoxContents.DOUBLE_BOX_TAG)) {
            this.setHalfSilently(false, BoxContents.readHalfTag(
                    tag.getCompound(BoxContents.LOWER_INVENTORY_TAG), registries));
            this.setHalfSilently(true, BoxContents.readHalfTag(
                    tag.getCompound(BoxContents.UPPER_INVENTORY_TAG), registries));
        } else if (tag != null && registries != null) {
            boolean topHalf = this.slabType() == SlabType.TOP;
            this.setHalfSilently(topHalf, BoxContents.readHalfTag(
                    tag.getCompound(BoxContents.INVENTORY_TAG), registries));
        }

        this.setChanged();
        this.refreshModel();
    }

    public void onInventoryChanged() {
        this.setChanged();
        this.refreshModel();
        if (this.level != null) {
            BlockState state = this.getBlockState();
            this.level.sendBlockUpdated(this.worldPosition, state, state, Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return this.saveWithoutMetadata(registries);
    }

    @Nullable
    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    private void refreshModel() {
        this.requestModelDataUpdate();
        if (this.level != null && this.level.isClientSide) {
            BlockState state = this.getBlockState();
            this.level.sendBlockUpdated(this.worldPosition, state, state, Block.UPDATE_CLIENTS);
        }
    }

    private void setHalfSilently(boolean topHalf, List<ItemStack> contents) {
        int offset = topHalf ? BoxContents.SLOTS_PER_HALF : 0;
        for (int i = 0; i < BoxContents.SLOTS_PER_HALF; i++) {
            this.itemHandler.setSilently(offset + i,
                    i < contents.size() ? contents.get(i) : ItemStack.EMPTY);
        }
    }

    @Nullable
    private SlabType slabType() {
        BlockState state = this.getBlockState();
        return state.hasProperty(BoxBlock.TYPE) ? state.getValue(BoxBlock.TYPE) : null;
    }
}
