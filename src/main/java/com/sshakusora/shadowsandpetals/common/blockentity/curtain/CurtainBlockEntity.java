package com.sshakusora.shadowsandpetals.common.blockentity.curtain;

import com.sshakusora.shadowsandpetals.client.model.curtain.CurtainModelData;
import com.sshakusora.shadowsandpetals.common.block.curtain.AbstractCurtainBlock;
import com.sshakusora.shadowsandpetals.common.util.ToggleTransitionAnimation;
import com.sshakusora.shadowsandpetals.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;

/**
 * Single anchor BlockEntity shared by all curtain sizes. Drives client animation
 * and exposes ModelData read by every cell of the curtain structure.
 */
public final class CurtainBlockEntity extends BlockEntity {
    private static final String OPEN_KEY = "Open";
    private static final String TRANSITION_TICK_KEY = "TransitionTick";

    private final ToggleTransitionAnimation clientAnimation;
    private boolean renderAnimation;
    private boolean targetOpen;
    private long transitionStartTick = Long.MIN_VALUE;
    private boolean initialClientTag;
    private boolean clientUpdatePending;

    public CurtainBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CURTAIN.get(), pos, state);
        targetOpen = state.hasProperty(AbstractCurtainBlock.OPEN)
                && state.getValue(AbstractCurtainBlock.OPEN);
        clientAnimation = new ToggleTransitionAnimation(AbstractCurtainBlock.ANIMATION_TICKS, targetOpen);
    }

    public void recordTransition(long gameTime, boolean open) {
        targetOpen = open;
        transitionStartTick = gameTime;
        setChanged();
    }

    public boolean isServerAnimating(long gameTime) {
        return transitionStartTick != Long.MIN_VALUE
                && gameTime >= transitionStartTick
                && gameTime - transitionStartTick < AbstractCurtainBlock.ANIMATION_TICKS;
    }

    public float openProgress(float partialTick) {
        return clientAnimation.value(partialTick);
    }

    public boolean shouldRenderAnimation() {
        return renderAnimation;
    }

    @Override
    public ModelData getModelData() {
        return renderAnimation ? CurtainModelData.DYNAMIC_MODEL_DATA : CurtainModelData.STATIC_MODEL_DATA;
    }

    @Override
    public void setBlockState(BlockState state) {
        BlockState previous = getBlockState();
        boolean visualChanged = false;
        if (level != null && level.isClientSide
                && previous.getBlock() instanceof AbstractCurtainBlock
                && state.getBlock() instanceof AbstractCurtainBlock) {
            boolean openChanged = previous.getValue(AbstractCurtainBlock.OPEN) != state.getValue(AbstractCurtainBlock.OPEN);
            visualChanged = openChanged
                    || previous.getValue(AbstractCurtainBlock.FACING) != state.getValue(AbstractCurtainBlock.FACING)
                    || previous.getValue(AbstractCurtainBlock.SIDE) != state.getValue(AbstractCurtainBlock.SIDE);
            if (openChanged) {
                clientAnimation.target(state.getValue(AbstractCurtainBlock.OPEN));
                clientUpdatePending = true;
            }
        }
        super.setBlockState(state);
        if (level != null && level.isClientSide) {
            updateClientModel(visualChanged);
        }
    }

    public void clientTick() {
        if (!clientUpdatePending) {
            return;
        }
        clientAnimation.tick();
        updateClientModel(false);
        clientUpdatePending = !clientAnimation.settled();
    }

    private void updateClientModel(boolean forceRefresh) {
        if (level == null) {
            return;
        }
        boolean animated = !clientAnimation.settled();
        boolean changed = renderAnimation != animated;
        if (changed) {
            renderAnimation = animated;
            requestModelDataUpdate();
        }
        if (changed || forceRefresh) {
            // LevelRenderer.blockChanged / Sodium LevelRendererMixin marks [anchor-1, anchor+1] dirty,
            // refreshing all cells of 1x1, 1x2, and 2x2 curtains atomically.
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS | Block.UPDATE_IMMEDIATE);
        }
    }

    @Override
    public void onDataPacket(Connection connection, ClientboundBlockEntityDataPacket packet, HolderLookup.Provider registries) {
        CompoundTag tag = packet.getTag();
        if (tag == null) {
            return;
        }
        long start = tag.getLong(TRANSITION_TICK_KEY);
        if (start > clientAnimation.receivedStartTick()) {
            clientAnimation.receive(start);
            targetOpen = tag.getBoolean(OPEN_KEY);
            transitionStartTick = start;
        }
    }

    @Override
    public void handleUpdateTag(CompoundTag tag, HolderLookup.Provider registries) {
        if (!initialClientTag) {
            initialClientTag = true;
            if (level != null) {
                boolean open = getBlockState().getValue(AbstractCurtainBlock.OPEN);
                boolean clockTarget = tag.getBoolean(OPEN_KEY);
                long startTick = tag.contains(TRANSITION_TICK_KEY)
                        ? tag.getLong(TRANSITION_TICK_KEY)
                        : Long.MIN_VALUE;
                long now = level.getGameTime();
                boolean animating = startTick != Long.MIN_VALUE
                        && clockTarget == open
                        && now >= startTick
                        && now - startTick < AbstractCurtainBlock.ANIMATION_TICKS;
                clientAnimation.initialize(open, animating, clockTarget, startTick, now);
                clientUpdatePending = !clientAnimation.settled();
                updateClientModel(false);
            }
        }
    }

    @Override
    protected void saveAdditional(CompoundTag output, HolderLookup.Provider registries) {
        super.saveAdditional(output, registries);
        output.putBoolean(OPEN_KEY, targetOpen);
        output.putLong(TRANSITION_TICK_KEY, transitionStartTick);
    }

    @Override
    protected void loadAdditional(CompoundTag input, HolderLookup.Provider registries) {
        super.loadAdditional(input, registries);
        targetOpen = input.getBoolean(OPEN_KEY);
        transitionStartTick = input.contains(TRANSITION_TICK_KEY)
                ? input.getLong(TRANSITION_TICK_KEY)
                : Long.MIN_VALUE;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }
}
