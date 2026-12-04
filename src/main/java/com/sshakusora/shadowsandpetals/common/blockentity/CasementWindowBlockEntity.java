package com.sshakusora.shadowsandpetals.common.blockentity;

import com.sshakusora.shadowsandpetals.common.block.window.CasementWindowBlock;
import com.sshakusora.shadowsandpetals.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class CasementWindowBlockEntity extends BlockEntity {
    private static final String OPEN_KEY = "Open";
    private static final String TRANSITION_TICK_KEY = "TransitionTick";

    private boolean targetOpen;
    private long transitionStartTick = Long.MIN_VALUE;

    public CasementWindowBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CASEMENT_WINDOW.get(), pos, state);
        targetOpen = state.getValue(CasementWindowBlock.OPEN);
    }

    public void recordTransition(long gameTime, boolean open) {
        targetOpen = open;
        transitionStartTick = gameTime;
        setChanged();
    }

    public int remainingTicks(long gameTime) {
        if (transitionStartTick == Long.MIN_VALUE) {
            return 0;
        }
        return Math.clamp(CasementWindowBlock.ANIMATION_TICKS - (gameTime - transitionStartTick),
                0, CasementWindowBlock.ANIMATION_TICKS);
    }

    public float openProgress(long gameTime, float partialTick) {
        boolean open = getBlockState().getValue(CasementWindowBlock.OPEN);
        float progress = 1.0F;
        if (targetOpen == open && transitionStartTick != Long.MIN_VALUE) {
            progress = Math.clamp((gameTime - transitionStartTick + partialTick)
                    / CasementWindowBlock.ANIMATION_TICKS, 0.0F, 1.0F);
        }
        // A missing or stale clock displays the target endpoint until data arrives.
        // This also makes a late chunk update settle instead of replaying an old animation.
        float remaining = 1.0F - progress;
        float eased = 1.0F - remaining * remaining * remaining;
        return open ? eased : 1.0F - eased;
    }

    @Override
    public void onLoad() {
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
