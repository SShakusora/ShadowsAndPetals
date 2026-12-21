package com.sshakusora.shadowsandpetals.common.blockentity;

import com.sshakusora.shadowsandpetals.client.model.bonsai.BonsaiModelData;
import com.sshakusora.shadowsandpetals.common.block.bonsai.BonsaiTreeResolver;
import com.sshakusora.shadowsandpetals.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SaplingBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.Nullable;

public final class BonsaiBlockEntity extends BlockEntity {
    private static final String TRUNK_KEY = "BonsaiTrunk";
    private static final String LEAVES_KEY = "BonsaiLeaves";
    private static final String SHAPE_KEY = "BonsaiShape";
    private static final String DEAD_KEY = "BonsaiDead";
    private static final String PLANT_SLOT_KEY = "BonsaiPlant";
    private static final int PLANT_SLOT = 0;
    private static final int PLANT_CAPACITY = 1;
    private final BonsaiPlantStorage plantStorage = new BonsaiPlantStorage();
    private boolean dead = false;
    private @Nullable ResourceLocation trunkBlockId;
    private @Nullable ResourceLocation leavesBlockId;
    private Shape shape = Shape.SEMI_CASCADE;

    public BonsaiBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.BONSAI.get(), pos, blockState);
    }

    private static boolean isSupportedPlant(ItemStack stack) {
        return stack.is(Items.DEAD_BUSH) || Block.byItem(stack.getItem()) instanceof SaplingBlock;
    }

    private static @Nullable BlockState getStoredBlockState(@Nullable ResourceLocation id) {
        if (id == null) {
            return null;
        }
        Block block = BuiltInRegistries.BLOCK.get(id);
        return block == Blocks.AIR ? null : block.defaultBlockState();
    }

    private static boolean isRegisteredBlock(ResourceLocation id) {
        return BuiltInRegistries.BLOCK.get(id) != Blocks.AIR;
    }

    public boolean isPlanted() {
        return !plantStorage.getStoredStack().isEmpty();
    }

    public boolean isDead() {
        return dead;
    }

    public Shape getShape() {
        return shape;
    }

    public @Nullable ResourceLocation getTrunkBlockId() {
        return trunkBlockId;
    }

    public @Nullable ResourceLocation getLeavesBlockId() {
        return leavesBlockId;
    }

    public @Nullable BlockState getTrunkBlockState() {
        return getStoredBlockState(trunkBlockId);
    }

    public @Nullable BlockState getLeavesBlockState() {
        return getStoredBlockState(leavesBlockId);
    }

    public ItemStack getPlantedItemStack() {
        return plantStorage.getStoredStack();
    }

    public IItemHandler getPlantStorage() {
        return plantStorage;
    }

    public void plant(Block trunkBlock, Block leavesBlock, ItemStack plantedItem, boolean dead) {
        if (!isSupportedPlant(plantedItem)) {
            return;
        }
        this.dead = dead;
        this.trunkBlockId = BuiltInRegistries.BLOCK.getKey(trunkBlock);
        this.leavesBlockId = BuiltInRegistries.BLOCK.getKey(leavesBlock);
        this.plantStorage.setStoredStack(plantedItem);
        this.shape = Shape.SEMI_CASCADE;
        setChangedAndSync();
    }

    public void cycleShape() {
        if (!isPlanted()) {
            return;
        }
        this.shape = this.shape.next();
        setChangedAndSync();
    }

    public void makeDead() {
        if (!isPlanted() || dead) {
            return;
        }
        this.dead = true;
        setChangedAndSync();
    }

    public void clear() {
        this.dead = false;
        this.trunkBlockId = null;
        this.leavesBlockId = null;
        this.plantStorage.setStoredStack(ItemStack.EMPTY);
        this.shape = Shape.SEMI_CASCADE;
        setChangedAndSync();
    }

    private void setChangedAndSync() {
        setChanged();
        requestModelDataUpdate();
        if (level != null && !level.isClientSide()) {
            BlockState state = getBlockState();
            level.sendBlockUpdated(getBlockPos(), state, state, Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag input, HolderLookup.Provider registries) {
        super.loadAdditional(input, registries);
        this.dead = input.getBoolean(DEAD_KEY);
        this.shape = Shape.fromName(input.contains(SHAPE_KEY) ? input.getString(SHAPE_KEY) : Shape.SEMI_CASCADE.getSerializedName());
        ResourceLocation trunk = ResourceLocation.tryParse(input.getString(TRUNK_KEY));
        ResourceLocation leaves = ResourceLocation.tryParse(input.getString(LEAVES_KEY));
        this.trunkBlockId = trunk != null && isRegisteredBlock(trunk) ? trunk : null;
        this.leavesBlockId = leaves != null && isRegisteredBlock(leaves) ? leaves : null;
        this.plantStorage.setStoredStack(input.contains(PLANT_SLOT_KEY, 10) ? ItemStack.parse(registries, input.getCompound(PLANT_SLOT_KEY)).orElse(ItemStack.EMPTY).copyWithCount(1) : ItemStack.EMPTY);

        if (isPlanted() && (trunkBlockId == null || leavesBlockId == null || !isSupportedPlant(plantStorage.getStoredStack()))) {
            dead = false;
            trunkBlockId = null;
            leavesBlockId = null;
            plantStorage.setStoredStack(ItemStack.EMPTY);
            shape = Shape.SEMI_CASCADE;
        } else if (!isPlanted()) {
            dead = false;
            trunkBlockId = null;
            leavesBlockId = null;
            shape = Shape.SEMI_CASCADE;
        }
        requestModelDataUpdate();
    }

    @Override
    protected void saveAdditional(CompoundTag output, HolderLookup.Provider registries) {
        super.saveAdditional(output, registries);
        output.putBoolean(DEAD_KEY, dead);
        output.putString(SHAPE_KEY, shape.getSerializedName());
        if (trunkBlockId != null) {
            output.putString(TRUNK_KEY, trunkBlockId.toString());
        }
        if (leavesBlockId != null) {
            output.putString(LEAVES_KEY, leavesBlockId.toString());
        }
        ItemStack storedPlant = plantStorage.getStoredStack();
        if (!storedPlant.isEmpty()) {
            output.put(PLANT_SLOT_KEY, storedPlant.save(registries));
        }
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet, HolderLookup.Provider registries) {
        loadWithComponents(packet.getTag(), registries);

        if (level != null && level.isClientSide()) {
            requestModelDataUpdate();
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
        }
    }

    @Override
    public ModelData getModelData() {
        return isPlanted() ? ModelData.of(BonsaiModelData.RENDER_DATA, new RenderData(true, dead, shape, trunkBlockId, leavesBlockId)) : ModelData.EMPTY;
    }

    private @Nullable BonsaiTreeResolver.Result resolvePlant(ItemStack stack) {
        if (stack.is(Items.DEAD_BUSH)) {
            return new BonsaiTreeResolver.Result(Blocks.OAK_LOG, Blocks.OAK_LEAVES);
        }
        Block block = Block.byItem(stack.getItem());
        if (!(block instanceof SaplingBlock)) {
            return null;
        }
        return level instanceof ServerLevel serverLevel ? BonsaiTreeResolver.resolve(serverLevel, worldPosition, block) : BonsaiTreeResolver.resolve(block);
    }

    public enum Shape implements StringRepresentable {
        SEMI_CASCADE("semi_cascade"), SLANTING("slanting"), TWIN("twin"), WINDSWEPT("windswept");

        public static final StringRepresentable.EnumCodec<Shape> CODEC = StringRepresentable.fromEnum(Shape::values);
        private final String serializedName;

        Shape(String serializedName) {
            this.serializedName = serializedName;
        }

        public static Shape fromName(String name) {
            for (Shape shape : values()) {
                if (shape.serializedName.equals(name)) {
                    return shape;
                }
            }
            return SEMI_CASCADE;
        }

        public String getSerializedName() {
            return serializedName;
        }

        public Shape next() {
            Shape[] values = values();
            return values[(this.ordinal() + 1) % values.length];
        }
    }

    public record RenderData(boolean planted, boolean dead, Shape shape, @Nullable ResourceLocation trunkBlockId,
                             @Nullable ResourceLocation leavesBlockId) {
        public RenderData {
            if (!planted) {
                dead = false;
                trunkBlockId = null;
                leavesBlockId = null;
                shape = Shape.SEMI_CASCADE;
            } else if (dead) {
                leavesBlockId = null;
            }
        }
    }

    private final class BonsaiPlantStorage extends ItemStackHandler {
        private boolean internalMutation;

        private ItemStack getStoredStack() {
            return getStackInSlot(PLANT_SLOT).copy();
        }

        private void setStoredStack(ItemStack stack) {
            internalMutation = true;
            try {
                setStackInSlot(PLANT_SLOT, stack.isEmpty() ? ItemStack.EMPTY : stack.copyWithCount(PLANT_CAPACITY));
            } finally {
                internalMutation = false;
            }
        }

        @Override
        public int getSlotLimit(int slot) {
            return slot == PLANT_SLOT ? PLANT_CAPACITY : 0;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return slot == PLANT_SLOT && isSupportedPlant(stack);
        }

        @Override
        public ItemStack insertItem(int slot, ItemStack stack, boolean simulate) {
            if (slot != PLANT_SLOT || stack.isEmpty() || !isSupportedPlant(stack)) {
                return stack;
            }
            if (resolvePlant(stack) == null) {
                return stack;
            }
            return super.insertItem(slot, stack, simulate);
        }

        @Override
        protected void onContentsChanged(int slot) {
            if (!internalMutation) {
                onPlantStorageChanged();
            }
        }

        private void onPlantStorageChanged() {
            ItemStack stored = getStoredStack();
            if (stored.isEmpty()) {
                dead = false;
                trunkBlockId = null;
                leavesBlockId = null;
                shape = Shape.SEMI_CASCADE;
            } else {
                BonsaiTreeResolver.Result resolved = isSupportedPlant(stored) ? resolvePlant(stored) : null;
                if (resolved == null) {
                    setStoredStack(ItemStack.EMPTY);
                    dead = false;
                    trunkBlockId = null;
                    leavesBlockId = null;
                    shape = Shape.SEMI_CASCADE;
                } else {
                    trunkBlockId = BuiltInRegistries.BLOCK.getKey(resolved.trunkBlock());
                    leavesBlockId = BuiltInRegistries.BLOCK.getKey(resolved.leavesBlock());
                    dead = stored.is(Items.DEAD_BUSH);
                    shape = Shape.SEMI_CASCADE;
                }
            }
            setChangedAndSync();
        }
    }

}
