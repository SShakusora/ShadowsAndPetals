package com.sshakusora.shadowsandpetals.common.blockentity;

import com.sshakusora.shadowsandpetals.common.block.vanity.VanityAnimation;
import com.sshakusora.shadowsandpetals.common.block.vanity.VanityGeometry;
import com.sshakusora.shadowsandpetals.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.ContainerOpenersCounter;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class VanityBlockEntity extends RandomizableContainerBlockEntity {
    public static final int CONTAINER_SIZE = 9;
    private static final String LIMIT_KEY = "drawer_travel_limit";
    private NonNullList<ItemStack> items = NonNullList.withSize(CONTAINER_SIZE, ItemStack.EMPTY);
    private int openCount;
    private int openCycle;
    private float travelScale = 1;
    private float travelLimit = VanityGeometry.MAX_DRAWER_TRAVEL_DISTANCE;
    private float transitionFrom;
    private float target;
    private long transitionTick;
    private int duration;

    private final ContainerOpenersCounter openers = new ContainerOpenersCounter() {
        @Override
        protected void onOpen(Level level, BlockPos pos, BlockState state) {
            openCycle++;
            setChanged();
            travelScale = 0.84F + level.random.nextFloat() * 0.32F;
            moveTo(Math.min(fullTravel(), travelLimit));
            playSound(SoundEvents.BARREL_OPEN);
        }

        @Override
        protected void onClose(Level level, BlockPos pos, BlockState state) {
            moveTo(0);
            playSound(SoundEvents.BARREL_CLOSE);
        }

        @Override
        protected void openerCountChanged(Level level, BlockPos pos, BlockState state, int previous, int current) {
            openCount = current;
            if (previous != current) {
                sync();
            }
        }

        @Override
        protected boolean isOwnContainer(Player player) {
            return player.containerMenu instanceof ChestMenu menu && menu.getContainer() == VanityBlockEntity.this;
        }
    };

    public VanityBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.VANITY.get(), pos, state);
    }

    public float drawerDistance(float partialTick) {
        return level == null ? target : VanityAnimation.sample(transitionFrom, target, transitionTick,
                duration, level.getGameTime() + partialTick);
    }

    public float drawerTravelLimit() {
        return travelLimit;
    }

    public int openerCount() {
        return openCount;
    }

    public int openCycle() {
        return openCycle;
    }

    private float fullTravel() {
        return VanityGeometry.BASE_DRAWER_TRAVEL_DISTANCE * travelScale;
    }

    private void moveTo(float distance) {
        transitionFrom = drawerDistance(0);
        target = distance;
        transitionTick = level.getGameTime();
        duration = VanityAnimation.duration(transitionFrom, target, fullTravel());
    }

    public void updateDrawerTravelLimit(float limit) {
        if (level == null || level.isClientSide) {
            return;
        }
        float clamped = clampLimit(limit);
        if (Math.abs(travelLimit - clamped) < 0.0001F) {
            return;
        }
        travelLimit = clamped;
        if (openCount > 0) {
            moveTo(Math.min(fullTravel(), travelLimit));
        }
        setChanged();
        sync();
    }

    private static float clampLimit(float limit) {
        return Float.isFinite(limit) ? Mth.clamp(limit, 0, VanityGeometry.MAX_DRAWER_TRAVEL_DISTANCE)
                : VanityGeometry.MAX_DRAWER_TRAVEL_DISTANCE;
    }

    public void recheckOpen() {
        if (!isRemoved() && level != null && !level.isClientSide) {
            openers.recheckOpeners(level, worldPosition, getBlockState());
        }
    }

    @Override
    public void startOpen(Player player) {
        if (!isRemoved() && !player.isSpectator() && level != null && !level.isClientSide) {
            openers.incrementOpeners(player, level, worldPosition, getBlockState());
        }
    }

    @Override
    public void stopOpen(Player player) {
        if (!isRemoved() && !player.isSpectator() && level != null && !level.isClientSide && openCount > 0) {
            openers.decrementOpeners(player, level, worldPosition, getBlockState());
        }
    }

    private void sync() {
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        // Display data only. Inventories and loot tables are synchronized through the menu.
        CompoundTag tag = new CompoundTag();
        tag.putBoolean("Open", openCount > 0);
        tag.putInt("OpenCount", openCount);
        tag.putInt("OpenCycle", openCycle);
        tag.putFloat("TravelScale", travelScale);
        tag.putFloat(LIMIT_KEY, travelLimit);
        tag.putFloat("From", transitionFrom);
        tag.putFloat("Target", target);
        tag.putLong("TransitionTick", transitionTick);
        tag.putInt("Duration", duration);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
        openCount = Math.max(0, tag.getInt("OpenCount"));
        openCycle = tag.getInt("OpenCycle");
        travelScale = Mth.clamp(tag.getFloat("TravelScale"), 0.84F, 1.16F);
        travelLimit = clampLimit(tag.getFloat(LIMIT_KEY));
        transitionFrom = clampLimit(tag.getFloat("From"));
        target = clampLimit(tag.getFloat("Target"));
        transitionTick = tag.getLong("TransitionTick");
        duration = Mth.clamp(tag.getInt("Duration"), 0, 12);
    }

    @Override
    public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet, HolderLookup.Provider registries) {
        handleUpdateTag(packet.getTag(), registries);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items = NonNullList.withSize(CONTAINER_SIZE, ItemStack.EMPTY);
        if (!tryLoadLootTable(tag)) {
            ContainerHelper.loadAllItems(tag, items, registries);
        }
        travelLimit = tag.contains(LIMIT_KEY) ? clampLimit(tag.getFloat(LIMIT_KEY))
                : VanityGeometry.MAX_DRAWER_TRAVEL_DISTANCE;
        openCycle = tag.getInt("OpenCycle");
        // Viewers do not survive a world/chunk reload. Do not persist an open drawer.
        openCount = 0;
        transitionFrom = target = 0;
        duration = 0;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        if (!trySaveLootTable(tag)) {
            ContainerHelper.saveAllItems(tag, items, registries);
        }
        tag.putFloat(LIMIT_KEY, travelLimit);
        tag.putInt("OpenCycle", openCycle);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level != null && !level.isClientSide) {
            level.scheduleTick(worldPosition, getBlockState().getBlock(), 1);
        }
    }

    @Override
    public void setChanged() {
        super.setChanged();
        if (level != null && !level.isClientSide) {
            level.updateNeighbourForOutputSignal(worldPosition.above(), getBlockState().getBlock());
        }
    }

    @Override
    public int getContainerSize() {
        return CONTAINER_SIZE;
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return items;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.items = items;
    }

    @Override
    protected Component getDefaultName() {
        return Component.translatable("container.shadowsandpetals.vanity");
    }

    @Override
    protected AbstractContainerMenu createMenu(int id, Inventory inventory) {
        return new ChestMenu(MenuType.GENERIC_9x1, id, inventory, this, 1);
    }

    private void playSound(SoundEvent sound) {
        level.playSound(null, worldPosition, sound, SoundSource.BLOCKS, 0.5F, 0.9F + level.random.nextFloat() * 0.1F);
    }
}
