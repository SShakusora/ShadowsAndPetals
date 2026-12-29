package com.sshakusora.shadowsandpetals.common.blockentity;

import com.sshakusora.shadowsandpetals.client.model.casementwindow.CasementWindowModelData;
import com.sshakusora.shadowsandpetals.common.block.casementwindow.CasementWindowBlock;
import com.sshakusora.shadowsandpetals.common.util.ToggleTransitionAnimation;
import com.sshakusora.shadowsandpetals.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

public final class CasementWindowBlockEntity extends BlockEntity {
    private static final String OPEN_KEY = "Open";
    private static final String TRANSITION_TICK_KEY = "TransitionTick";
    private final ToggleTransitionAnimation clientAnimation;
    private boolean targetOpen;
    private long transitionStartTick = Long.MIN_VALUE;
    private boolean closingSoundPending;
    private boolean renderAnimation;
    private boolean initialClientTag;
    private boolean clientUpdatePending;

    public CasementWindowBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CASEMENT_WINDOW.get(), pos, state);
        targetOpen = state.getValue(CasementWindowBlock.OPEN);
        clientAnimation = new ToggleTransitionAnimation(CasementWindowBlock.ANIMATION_TICKS, targetOpen);
        renderAnimation = state.getValue(CasementWindowBlock.ANIMATING);
    }

    public void recordTransition(long gameTime, boolean open) {
        closingSoundPending = false;
        targetOpen = open;
        transitionStartTick = gameTime;
        setChanged();
    }

    public void armClosingSound() {
        closingSoundPending = !targetOpen;
    }

    public boolean consumeClosingSound() {
        boolean pending = closingSoundPending;
        closingSoundPending = false;
        return pending && !targetOpen;
    }

    @Override
    public void onChunkUnloaded() {
        closingSoundPending = false;
        super.onChunkUnloaded();
    }

    public int remainingTicks(long gameTime) {
        if (transitionStartTick == Long.MIN_VALUE) {
            return 0;
        }
        return Math.clamp(CasementWindowBlock.ANIMATION_TICKS - (gameTime - transitionStartTick),
                0, CasementWindowBlock.ANIMATION_TICKS);
    }

    public float openProgress(float partialTick) {
        return clientAnimation.value(partialTick);
    }

    @Override
    public void setBlockState(BlockState state) {
        if (level != null && level.isClientSide && clientAnimation != null) {
            BlockState previous = getBlockState();
            clientUpdatePending |= previous.getValue(CasementWindowBlock.OPEN) != state.getValue(CasementWindowBlock.OPEN)
                    || previous.getValue(CasementWindowBlock.ANIMATING) != state.getValue(CasementWindowBlock.ANIMATING);
            clientAnimation.target(state.getValue(CasementWindowBlock.OPEN));
        }
        super.setBlockState(state);
        if (level != null && level.isClientSide && clientAnimation != null) {
            updateClientModel();
        }
    }

    public void clientTick() {
        if (!clientUpdatePending) {
            return;
        }
        clientAnimation.tick();
        updateClientModel();
        // settled() also waits for previous == current, preserving the final interpolated frame.
        clientUpdatePending = !clientAnimation.settled();
    }

    public boolean shouldRenderAnimation() {
        return renderAnimation;
    }

    @Override
    public ModelData getModelData() {
        return renderAnimation ? CasementWindowModelData.DYNAMIC : CasementWindowModelData.STATIC;
    }

    private void updateClientModel() {
        boolean animated = getBlockState().getValue(CasementWindowBlock.ANIMATING) || !clientAnimation.settled();
        if (renderAnimation == animated) {
            return;
        }
        renderAnimation = animated;
        requestModelDataUpdate();
        // Refresh the chunk snapshot at both ownership changes. Never alter the server's state.
        BlockState state = getBlockState();
        level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS | Block.UPDATE_IMMEDIATE);
    }

    @Override
    public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet, HolderLookup.Provider registries) {
        long start = packet.getTag().getLong(TRANSITION_TICK_KEY);
        if (start > clientAnimation.receivedStartTick()) {
            // Live packets only identify a transition. They never reset visible progress.
            clientAnimation.receive(start);
            targetOpen = packet.getTag().getBoolean(OPEN_KEY);
            transitionStartTick = start;
        }
    }

    @Override
    public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
        if (!initialClientTag) {
            initialClientTag = true;
            clientAnimation.initialize(getBlockState().getValue(CasementWindowBlock.OPEN),
                    getBlockState().getValue(CasementWindowBlock.ANIMATING), tag.getBoolean(OPEN_KEY),
                    tag.getLong(TRANSITION_TICK_KEY), level.getGameTime());
            clientUpdatePending = !clientAnimation.settled();
            updateClientModel();
        }
    }

    @Override
    public void onLoad() {
        closingSoundPending = false;
        super.onLoad();
        if (level != null && !level.isClientSide && getBlockState().getValue(CasementWindowBlock.ANIMATING)) {
            // Scheduled ticks normally persist, but recover command-created and old states too.
            level.scheduleTick(worldPosition, getBlockState().getBlock(), Math.max(1, remainingTicks(level.getGameTime())));
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putBoolean(OPEN_KEY, targetOpen);
        tag.putLong(TRANSITION_TICK_KEY, transitionStartTick);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        closingSoundPending = false;
        targetOpen = tag.getBoolean(OPEN_KEY);
        transitionStartTick = tag.contains(TRANSITION_TICK_KEY) ? tag.getLong(TRANSITION_TICK_KEY) : Long.MIN_VALUE;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }
}
