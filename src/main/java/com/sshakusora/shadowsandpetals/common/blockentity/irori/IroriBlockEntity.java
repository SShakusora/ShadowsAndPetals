package com.sshakusora.shadowsandpetals.common.blockentity.irori;

import com.sshakusora.shadowsandpetals.common.block.irori.IroriBlock;
import com.sshakusora.shadowsandpetals.common.block.irori.IroriGrillBlock;
import com.sshakusora.shadowsandpetals.common.block.irori.IroriGrillPart;
import com.sshakusora.shadowsandpetals.common.blockentity.irori.IroriFuelState.FirewoodModel;
import com.sshakusora.shadowsandpetals.common.gameplay.irori.IroriPhantomRepellent;
import com.sshakusora.shadowsandpetals.common.menu.IroriMenu;
import com.sshakusora.shadowsandpetals.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class IroriBlockEntity extends BlockEntity implements Container, MenuProvider {
    private static final String MASTER_POS_KEY = "MasterPos";
    private static final String GRILL_INSTALLED_KEY = "GrillInstalled";
    private static final String EJECTED_FUEL_TAG = "shadowsandpetals:irori_ejected_fuel";
    private static final double FUEL_INSERT_EFFECT_Y = 11.0D / 16.0D;
    private static final int MIN_ASH_BONE_MEAL_DROPS = 1;
    private static final int MAX_ASH_BONE_MEAL_DROPS = 3;
    private static final FirewoodRenderOffset ZERO_RENDER_OFFSET = new FirewoodRenderOffset(0.0D, 0.0D);

    private final IroriFuelState fuelState = new IroriFuelState();
    private final IroriCookingState cookingState = new IroriCookingState();
    private final ContainerData dataAccess = new ContainerData() {
        @Override
        public int get(int index) {
            IroriBlockEntity master = getMaster();
            int burnTime = master.fuelState.getBurnTime();
            int burnTimeTotal = master.fuelState.getBurnTimeTotal();
            return switch (index) {
                case 0 -> {
                    if (burnTimeTotal > Short.MAX_VALUE) {
                        yield burnTime > 0
                                ? Math.max(1, Mth.floor(((double) burnTime / burnTimeTotal) * Short.MAX_VALUE))
                                : 0;
                    }
                    yield burnTime;
                }
                case 1 -> Math.min(burnTimeTotal, Short.MAX_VALUE);
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            IroriBlockEntity master = getMaster();
            switch (index) {
                case 0 -> master.fuelState.setBurnTime(value);
                case 1 -> master.fuelState.setBurnTimeTotal(value);
                default -> {
                }
            }
        }

        @Override
        public int getCount() {
            return 2;
        }
    };

    private @Nullable BlockPos masterPos;
    private boolean grillInstalled;
    private boolean mutatingGrillStructure;
    private boolean topologyEjectionInProgress;
    private boolean topologyChanged;
    private @Nullable IroriComponentTopology.ComponentSnapshot cachedTopology;
    private @Nullable IroriClientState clientState;

    public IroriBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.IRORI.get(), pos, blockState);
    }

    public static boolean isEjectedFuel(ItemEntity itemEntity) {
        return itemEntity.getPersistentData().getBoolean(EJECTED_FUEL_TAG);
    }

    /**
     * Removes one installed grill structure. Idempotent so removing several upper cells
     * during one block update still drops exactly one iron ingot.
     */
    public static void removeInstalledGrill(
            Level level,
            BlockPos lowerPos,
            @Nullable BlockPos brokenUpperPos,
            boolean dropGrill
    ) {
        if (level.isClientSide() || !(level.getBlockEntity(lowerPos) instanceof IroriBlockEntity irori)) {
            return;
        }

        IroriBlockEntity master = irori.resolveMaster();
        if (master.mutatingGrillStructure) {
            return;
        }
        if (!master.grillInstalled) {
            if (brokenUpperPos != null) {
                IroriGrillStructure.dropPartContents(
                        level,
                        brokenUpperPos,
                        level.getBlockState(brokenUpperPos),
                        dropGrill
                );
            }
            return;
        }

        BlockPos dropPos = brokenUpperPos != null ? brokenUpperPos : master.getBlockPos().above();
        master.grillInstalled = false;
        IroriComponentTopology.ComponentSnapshot topology = master.getTopology();
        IroriGrillStructure.clear(level, master, topology, dropGrill);
        master.setChanged();
        if (dropGrill) {
            dropItemStack(level, dropPos, new ItemStack(Items.IRON_INGOT));
        }
        master.syncMasterToClient();
    }

    public static void reconcileComponent(ServerLevel level, BlockPos origin) {
        if (!(level.getBlockState(origin).getBlock() instanceof IroriBlock)) {
            return;
        }

        Set<BlockPos> component = IroriComponentTopology.collectConnectedComponent(level, origin);
        boolean pendingTopologyChange = false;
        for (BlockPos componentPos : component) {
            if (!(level.getBlockEntity(componentPos) instanceof IroriBlockEntity irori)) {
                level.scheduleTick(origin, level.getBlockState(origin).getBlock(), 1);
                return;
            }
            if (irori.topologyChanged) {
                pendingTopologyChange = true;
            }
        }

        if (pendingTopologyChange) {
            Set<BlockPos> sourceMasters = new HashSet<>();
            for (BlockPos componentPos : component) {
                if (level.getBlockEntity(componentPos) instanceof IroriBlockEntity irori) {
                    irori.topologyChanged = false;
                    sourceMasters.add(irori.resolveMaster().getBlockPos());
                }
            }
            for (BlockPos sourceMasterPos : sourceMasters) {
                if (level.getBlockEntity(sourceMasterPos) instanceof IroriBlockEntity sourceMaster) {
                    sourceMaster.ejectContentsForTopologyChange(origin);
                }
            }
            component = IroriComponentTopology.collectConnectedComponent(level, origin);
        }

        BlockPos electedMasterPos = IroriComponentTopology.electMaster(component);
        if (!(level.getBlockEntity(electedMasterPos) instanceof IroriBlockEntity master)) {
            level.scheduleTick(electedMasterPos, level.getBlockState(electedMasterPos).getBlock(), 1);
            return;
        }

        IroriComponentTopology.ComponentSnapshot previousTopology = master.cachedTopology;
        boolean topologyUpdated = false;
        for (BlockPos pos : component) {
            if (!(level.getBlockEntity(pos) instanceof IroriBlockEntity irori)) {
                continue;
            }
            irori.invalidateTopologyCache();
            BlockPos expectedMaster = pos.equals(electedMasterPos) ? null : electedMasterPos;
            if (!pos.equals(electedMasterPos) && irori.hasStoredState()) {
                irori.ejectOwnStoredState(pos);
                topologyUpdated = true;
            }
            if (!Objects.equals(irori.masterPos, expectedMaster)) {
                irori.masterPos = expectedMaster;
                irori.setChanged();
                irori.invalidateCapabilities();
                topologyUpdated = true;
            }
        }

        IroriComponentTopology.ComponentSnapshot topology = master.getTopology();
        if (!Objects.equals(previousTopology, topology)) {
            topologyUpdated = true;
        }
        List<IroriCookingState.PlacedItem> outOfBoundsItems =
                master.cookingState.removeOutside(topology.centerPositions());
        if (!outOfBoundsItems.isEmpty()) {
            dropPlacedItems(level, outOfBoundsItems);
            master.setChanged();
            topologyUpdated = true;
        }

        IroriGrillStructure.refresh(level, master, topology, master.grillInstalled);
        syncLitState(level, topology, master.fuelState.isBurning());
        if (topologyUpdated) {
            syncComponentToClient(level, topology.positions());
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, IroriBlockEntity blockEntity) {
        if (!blockEntity.isValidMaster() || !blockEntity.getBlockPos().equals(pos)) {
            return;
        }

        IroriComponentTopology.ComponentSnapshot topology = blockEntity.getTopology();
        if (topology.hasWaterlogged(level)) {
            if (blockEntity.fuelState.isBurning()) {
                blockEntity.fuelState.extinguish(level.getRandom());
                syncLitState(level, topology, false);
                blockEntity.setChanged();
                blockEntity.syncMasterToClient();
            }
            return;
        }
        if (!blockEntity.fuelState.isBurning()) {
            return;
        }

        ServerLevel serverLevel = (ServerLevel) level;
        IroriPhantomRepellent.tick(serverLevel, blockEntity);

        IroriCookingState.TickResult cookingTick = blockEntity.cookingState.tick();
        if (cookingTick.changed()) {
            blockEntity.setChanged();
        }
        if (!cookingTick.completedPositions().isEmpty()) {
            blockEntity.finishCooking(serverLevel, cookingTick.completedPositions());
            blockEntity.syncMasterToClient();
        }

        if (!blockEntity.fuelState.tickBurnTime()) {
            return;
        }

        if (!blockEntity.startBurningFromFuel(level, level.getRandom())) {
            blockEntity.fuelState.burnOut(level.getRandom());
            syncLitState(level, topology, false);
        }
        blockEntity.setChanged();
        blockEntity.syncMasterToClient();
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, IroriBlockEntity blockEntity) {
        blockEntity.getOrCreateClientState().tick(blockEntity, level, state);
    }

    static void dropItemStack(Level level, BlockPos sourcePos, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }

        BlockState sourceState = level.getBlockState(sourcePos);
        BlockPos dropPos = sourceState.getBlock() instanceof IroriBlock
                ? sourcePos.above(sourceState.getValue(IroriBlock.HAS_GRILL) ? 2 : 1)
                : sourcePos;
        Containers.dropItemStack(level, dropPos.getX(), dropPos.getY(), dropPos.getZ(), stack);
    }

    private static void dropEjectedFuelStack(Level level, BlockPos sourcePos, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }

        BlockState sourceState = level.getBlockState(sourcePos);
        BlockPos dropPos = sourceState.getBlock() instanceof IroriBlock
                ? sourcePos.above(sourceState.getValue(IroriBlock.HAS_GRILL) ? 2 : 1)
                : sourcePos;
        ItemEntity itemEntity = new ItemEntity(
                level,
                dropPos.getX() + 0.5D,
                dropPos.getY() + 0.1D,
                dropPos.getZ() + 0.5D,
                stack.copy()
        );
        itemEntity.setDefaultPickUpDelay();
        itemEntity.getPersistentData().putBoolean(EJECTED_FUEL_TAG, true);
        level.addFreshEntity(itemEntity);
    }

    private static void dropPlacedItems(Level level, List<IroriCookingState.PlacedItem> items) {
        for (IroriCookingState.PlacedItem item : items) {
            dropItemStack(level, item.position(), item.stack());
        }
    }

    private static void syncComponentToClient(Level level, Set<BlockPos> component) {
        if (level.isClientSide()) {
            return;
        }
        for (BlockPos pos : component) {
            BlockState state = level.getBlockState(pos);
            level.sendBlockUpdated(pos, state, state, Block.UPDATE_ALL);
        }
    }

    private static void syncLitState(
            Level level,
            IroriComponentTopology.ComponentSnapshot topology,
            boolean lit
    ) {
        Set<BlockPos> litPositions = lit ? topology.centerPositions() : Set.of();
        for (BlockPos pos : topology.positions()) {
            BlockState state = level.getBlockState(pos);
            if (!state.hasProperty(IroriBlock.LIT)) {
                continue;
            }
            boolean shouldBeLit = litPositions.contains(pos)
                    && (!state.hasProperty(IroriBlock.WATERLOGGED) || !state.getValue(IroriBlock.WATERLOGGED));
            if (state.getValue(IroriBlock.LIT) != shouldBeLit) {
                level.setBlock(pos, state.setValue(IroriBlock.LIT, shouldBeLit), Block.UPDATE_ALL);
            }
        }
    }

    public ContainerData getDataAccess() {
        return dataAccess;
    }

    @Override
    public Component getDisplayName() {
        return Component.translatable("container.shadowsandpetals.irori");
    }

    @Override
    public AbstractContainerMenu createMenu(int id, Inventory playerInv, Player player) {
        IroriBlockEntity master = resolveMaster();
        return new IroriMenu(id, playerInv, master, master.getDataAccess());
    }

    public IroriBlockEntity getMaster() {
        if (masterPos == null || level == null) {
            return this;
        }
        if (level.getBlockEntity(masterPos) instanceof IroriBlockEntity master && master.isValidMaster()) {
            return master;
        }
        return this;
    }

    public IroriBlockEntity resolveMaster() {
        IroriBlockEntity master = getMaster();
        if (master != this || masterPos == null) {
            return master;
        }

        masterPos = null;
        invalidateTopologyCache();
        setChanged();
        return this;
    }

    public boolean isValidMaster() {
        return masterPos == null;
    }

    public void markTopologyChanged() {
        topologyChanged = true;
    }

    public void invalidateTopologyCache() {
        cachedTopology = null;
    }

    public boolean canIgnite() {
        return getMaster().fuelState.canIgnite();
    }

    public @Nullable FirewoodModel getFirewoodModel() {
        return getMaster().fuelState.getFirewoodModel();
    }

    public int getBurnTime() {
        return getMaster().fuelState.getBurnTime();
    }

    public int getBurnTimeTotal() {
        return getMaster().fuelState.getBurnTimeTotal();
    }

    public boolean hasInstalledGrill() {
        return getMaster().grillInstalled;
    }

    public boolean shouldRenderFirewood() {
        return getMaster() == this && fuelState.getFirewoodModel() != null;
    }

    public boolean hasAsh() {
        return getMaster().fuelState.isAsh();
    }

    public boolean hasCookingItem(BlockPos cookingPos) {
        return getMaster().cookingState.contains(cookingPos);
    }

    public boolean isSurfacePositionOccupied(BlockPos cookingPos) {
        IroriBlockEntity master = getMaster();
        if (master.cookingState.contains(cookingPos)) {
            return true;
        }
        if (master.level == null) {
            return false;
        }
        BlockState aboveState = master.level.getBlockState(cookingPos.above());
        return !aboveState.isAir() && !(aboveState.getBlock() instanceof IroriGrillBlock);
    }

    public int tryInsertFuel(ItemStack incoming) {
        if (!(level instanceof ServerLevel serverLevel) || incoming.isEmpty()) {
            return 0;
        }

        IroriBlockEntity master = resolveMaster();
        if (master.hasAsh() || master.getTopology().hasWaterlogged(serverLevel)) {
            return 0;
        }

        int inserted = master.fuelState.insertFuel(incoming, master.getMaxStackSize(incoming));
        if (inserted <= 0) {
            return 0;
        }

        master.afterFuelChanged(serverLevel.getRandom());
        FirewoodRenderOffset offset = master.getFirewoodRenderOffset();
        double x = master.getBlockPos().getX() + 0.5D + offset.x();
        double y = master.getBlockPos().getY() + FUEL_INSERT_EFFECT_Y;
        double z = master.getBlockPos().getZ() + 0.5D + offset.z();
        serverLevel.playSound(
                null, x, y, z, SoundEvents.WOOD_PLACE, SoundSource.BLOCKS,
                0.6F, 0.85F + serverLevel.getRandom().nextFloat() * 0.25F
        );
        if (master.fuelState.isBurning()) {
            serverLevel.playSound(
                    null, x, y, z, SoundEvents.CAMPFIRE_CRACKLE, SoundSource.BLOCKS,
                    0.35F, 0.85F + serverLevel.getRandom().nextFloat() * 0.25F
            );
            serverLevel.sendParticles(ParticleTypes.SMOKE, x, y + 0.08D, z, 3, 0.14D, 0.04D, 0.14D, 0.015D);
            serverLevel.sendParticles(ParticleTypes.ASH, x, y + 0.06D, z, 2, 0.12D, 0.04D, 0.12D, 0.01D);
        }
        serverLevel.gameEvent(GameEvent.BLOCK_CHANGE, master.getBlockPos(), GameEvent.Context.of(master.getBlockState()));
        return inserted;
    }

    public boolean tryIgnite(Level level, RandomSource random) {
        IroriBlockEntity master = resolveMaster();
        if (master.fuelState.isBurning() || !master.startBurningFromFuel(level, random)) {
            return false;
        }

        master.setChanged();
        master.syncMasterToClient();
        return true;
    }

    public boolean installGrill() {
        if (level == null || level.isClientSide()) {
            return false;
        }

        IroriBlockEntity master = resolveMaster();
        if (master.grillInstalled) {
            return false;
        }

        IroriComponentTopology.ComponentSnapshot topology = master.getTopology();
        Map<BlockPos, IroriGrillPart> parts = IroriGrillPart.forComponent(topology.layout(), master.getBlockPos());
        if (!IroriGrillStructure.canInstall(level, master.getBlockPos(), parts)) {
            return false;
        }

        master.grillInstalled = true;
        IroriGrillStructure.refresh(level, master, topology, true);
        master.setChanged();
        master.syncMasterToClient();
        return true;
    }

    public void ejectContentsForTopologyChange(BlockPos dropPos) {
        if (level == null || level.isClientSide()) {
            return;
        }

        IroriBlockEntity master = resolveMaster();
        if (master.topologyEjectionInProgress || !master.hasStoredState()) {
            return;
        }

        master.topologyEjectionInProgress = true;
        try {
            IroriComponentTopology.ComponentSnapshot topology = master.getTopology();
            master.ejectOwnStoredState(dropPos, topology);
            syncLitState(level, topology, false);
            master.setChanged();
            master.syncMasterToClient();
        } finally {
            master.topologyEjectionInProgress = false;
        }
    }

    public void clearAshAndDropResults() {
        if (level == null || level.isClientSide()) {
            return;
        }

        IroriBlockEntity master = resolveMaster();
        if (!master.fuelState.isAsh()) {
            return;
        }

        master.spawnAshDrops(master.getBlockPos());
        master.fuelState.clearAsh();
        master.setChanged();
        master.syncMasterToClient();
    }

    public boolean tryPlaceCookingItem(
            ServerLevel level,
            BlockPos cookingPos,
            Player player,
            ItemStack heldStack
    ) {
        IroriBlockEntity master = resolveMaster();
        if (!master.grillInstalled
                || heldStack.isEmpty()
                || master.isSurfacePositionOccupied(cookingPos)
                || !master.getTopology().centerPositions().contains(cookingPos)) {
            return false;
        }
        if (!master.cookingState.placeIfCookable(level, cookingPos, heldStack)) {
            return false;
        }

        heldStack.consume(1, player);
        level.gameEvent(player, GameEvent.BLOCK_CHANGE, cookingPos);
        master.setChanged();
        master.syncMasterToClient();
        return true;
    }

    public void takeCookingItem(BlockPos cookingPos, Player player) {
        IroriBlockEntity master = resolveMaster();
        ItemStack removed = master.cookingState.take(cookingPos);
        if (removed.isEmpty()) {
            return;
        }

        player.getInventory().placeItemBackInInventory(removed);
        if (master.level != null) {
            master.level.gameEvent(player, GameEvent.BLOCK_CHANGE, cookingPos);
        }
        master.setChanged();
        master.syncMasterToClient();
    }

    public List<CookingRenderItem> getCookingRenderItems() {
        return getMaster() == this ? cookingState.renderItems(worldPosition) : List.of();
    }

    public IroriComponentTopology.ComponentSnapshot getTopology() {
        if (level == null) {
            IroriComponentTopology.Bounds singleBounds = new IroriComponentTopology.Bounds(
                    worldPosition.getX(), worldPosition.getX(), worldPosition.getZ(), worldPosition.getZ());
            return new IroriComponentTopology.ComponentSnapshot(
                    Set.of(worldPosition),
                    Set.of(worldPosition),
                    singleBounds,
                    IroriComponentTopology.layout(1, 1),
                    new AABB(worldPosition)
            );
        }
        if (cachedTopology == null) {
            cachedTopology = IroriComponentTopology.snapshot(level, worldPosition);
        }
        return cachedTopology;
    }

    public FirewoodRenderOffset getFirewoodRenderOffset() {
        if (level == null) {
            return ZERO_RENDER_OFFSET;
        }
        IroriComponentTopology.Layout layout = getTopology().layout();
        return new FirewoodRenderOffset(layout.offsetX(), layout.offsetZ());
    }

    public IroriComponentTopology.Layout getComponentLayout() {
        return getTopology().layout();
    }

    public float getFirewoodAppearProgress(float partialTick) {
        return getOrCreateClientState().getFirewoodAppearProgress(partialTick);
    }

    public void onFuelSlotChanged() {
        IroriBlockEntity master = resolveMaster();
        master.afterFuelChanged(master.getLevelRandom());
    }

    void runWithGrillMutation(Runnable action) {
        mutatingGrillStructure = true;
        try {
            action.run();
        } finally {
            mutatingGrillStructure = false;
        }
    }

    @SuppressWarnings("deprecation")
    @Override
    public void setBlockState(BlockState blockState) {
        BlockState previous = getBlockState();
        super.setBlockState(blockState);
        if (IroriBlock.connectionMask(previous) != IroriBlock.connectionMask(blockState)) {
            invalidateTopologyCache();
        }
    }

    @Override
    protected void saveAdditional(CompoundTag output, HolderLookup.Provider registries) {
        super.saveAdditional(output, registries);
        if (masterPos != null) {
            output.putLong(MASTER_POS_KEY, masterPos.asLong());
        }
        if (isValidMaster()) {
            if (grillInstalled) {
                output.putBoolean(GRILL_INSTALLED_KEY, true);
            }
            fuelState.save(output, registries);
            cookingState.save(output, worldPosition, registries);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag input, HolderLookup.Provider registries) {
        super.loadAdditional(input, registries);
        masterPos = input.contains(MASTER_POS_KEY) ? BlockPos.of(input.getLong(MASTER_POS_KEY)) : null;
        grillInstalled = input.getBoolean(GRILL_INSTALLED_KEY);
        fuelState.load(input, registries);
        cookingState.load(input, worldPosition, registries);
        invalidateTopologyCache();
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    @Override
    public void onDataPacket(Connection net, ClientboundBlockEntityDataPacket packet, HolderLookup.Provider registries) {
        // Default NeoForge onDataPacket skips empty tags; load unconditionally so cleared state syncs.
        loadCustomOnly(packet.getTag(), registries);
    }

    @Override
    public int getContainerSize() {
        return IroriFuelState.CONTAINER_SIZE;
    }

    @Override
    public boolean isEmpty() {
        return getMaster().fuelState.isFuelEmpty();
    }

    @Override
    public ItemStack getItem(int slot) {
        return slot == 0 ? getMaster().fuelState.getFuelStack() : ItemStack.EMPTY;
    }

    @Override
    public ItemStack removeItem(int slot, int amount) {
        if (slot != 0 || amount <= 0) {
            return ItemStack.EMPTY;
        }
        IroriBlockEntity master = resolveMaster();
        ItemStack removed = master.fuelState.removeFuel(amount);
        if (!removed.isEmpty()) {
            master.afterFuelChanged(master.getLevelRandom());
        }
        return removed;
    }

    @Override
    public ItemStack removeItemNoUpdate(int slot) {
        if (slot != 0) {
            return ItemStack.EMPTY;
        }
        IroriBlockEntity master = resolveMaster();
        ItemStack removed = master.fuelState.takeFuel();
        if (!removed.isEmpty()) {
            master.afterFuelChanged(master.getLevelRandom());
        }
        return removed;
    }

    @Override
    public void setItem(int slot, ItemStack stack) {
        if (slot != 0) {
            return;
        }
        IroriBlockEntity master = resolveMaster();
        if (master.fuelState.setFuelStack(stack, master.getMaxStackSize(stack))) {
            master.afterFuelChanged(master.getLevelRandom());
        }
    }

    @Override
    public boolean stillValid(Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public void clearContent() {
        IroriBlockEntity master = resolveMaster();
        if (master.fuelState.clearFuel()) {
            master.afterFuelChanged(master.getLevelRandom());
        }
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        return slot == 0 && !stack.isEmpty() && getMaster().fuelState.canAcceptFuel(stack);
    }

    private boolean hasStoredState() {
        return !fuelState.isEmptyState() || !cookingState.isEmpty() || grillInstalled;
    }

    private void ejectOwnStoredState(BlockPos dropPos) {
        ejectOwnStoredState(dropPos, getTopology());
    }

    private void ejectOwnStoredState(BlockPos dropPos, IroriComponentTopology.ComponentSnapshot topology) {
        if (level == null) {
            return;
        }
        dropEjectedFuelStack(level, dropPos, fuelState.takeFuel());
        dropPlacedItems(level, cookingState.takeAll());

        if (grillInstalled) {
            grillInstalled = false;
            IroriGrillStructure.clear(level, this, topology, true);
            dropItemStack(level, dropPos, new ItemStack(Items.IRON_INGOT));
        }
        if (fuelState.isAsh()) {
            spawnAshDrops(dropPos);
        }

        fuelState.reset();
        cookingState.reset();
        invalidateTopologyCache();
    }

    private boolean startBurningFromFuel(Level level, RandomSource random) {
        if (!fuelState.startBurning(random)) {
            return false;
        }
        syncLitState(level, getTopology(), true);
        return true;
    }

    private void spawnAshDrops(BlockPos dropPos) {
        if (level == null) {
            return;
        }
        int count = MIN_ASH_BONE_MEAL_DROPS + level.getRandom().nextInt(
                MAX_ASH_BONE_MEAL_DROPS - MIN_ASH_BONE_MEAL_DROPS + 1
        );
        dropItemStack(level, dropPos, new ItemStack(Items.BONE_MEAL, count));
    }

    private void finishCooking(ServerLevel level, List<BlockPos> completedPositions) {
        for (BlockPos completedPos : completedPositions) {
            double x = completedPos.getX() + 0.5D;
            double y = completedPos.getY() + 1.35D;
            double z = completedPos.getZ() + 0.5D;
            ItemStack completedStack = cookingState.itemAt(completedPos);
            level.sendParticles(ParticleTypes.POOF, x, y, z, 5, 0.14D, 0.035D, 0.14D, 0.025D);
            level.sendParticles(ParticleTypes.SMOKE, x, y, z, 3, 0.13D, 0.03D, 0.13D, 0.012D);
            if (!completedStack.isEmpty()) {
                level.sendParticles(
                        new ItemParticleOption(ParticleTypes.ITEM, completedStack),
                        x, y, z, 9, 0.14D, 0.035D, 0.14D, 0.055D
                );
            }
            level.playSound(null, completedPos, SoundEvents.GENERIC_EXTINGUISH_FIRE, SoundSource.BLOCKS, 0.35F, 1.6F);
            level.gameEvent(GameEvent.BLOCK_CHANGE, completedPos, GameEvent.Context.of(getBlockState()));
        }
    }

    private void afterFuelChanged(RandomSource random) {
        fuelState.onFuelChanged(random);
        setChanged();
        syncMasterToClient();
    }

    private void syncMasterToClient() {
        if (level != null && !level.isClientSide()) {
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_ALL);
        }
    }

    private IroriClientState getOrCreateClientState() {
        if (clientState == null) {
            clientState = new IroriClientState();
        }
        return clientState;
    }

    private RandomSource getLevelRandom() {
        return level != null ? level.getRandom() : RandomSource.create(worldPosition.asLong());
    }

    public record FirewoodRenderOffset(double x, double z) {
    }

    public record CookingRenderItem(
            ItemStack stack,
            double offsetX,
            double offsetZ,
            long seed,
            boolean cooking
    ) {
    }
}
