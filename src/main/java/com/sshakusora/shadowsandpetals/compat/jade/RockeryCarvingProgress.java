package com.sshakusora.shadowsandpetals.compat.jade;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.item.hammer.HammerItem;
import com.sshakusora.shadowsandpetals.common.item.hammer.RockeryCarving;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import snownee.jade.api.Accessor;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IServerDataProvider;
import snownee.jade.api.JadeIds;
import snownee.jade.api.config.IWailaConfig;
import snownee.jade.api.ui.IBoxElement;
import snownee.jade.api.ui.MessageType;

/**
 * Shows carving progress in the bar Jade uses for mining, following the same setting.
 */
public final class RockeryCarvingProgress implements IServerDataProvider<BlockAccessor> {
    public static final RockeryCarvingProgress INSTANCE = new RockeryCarvingProgress();
    private static final String PROGRESS_KEY = "RockeryCarvingProgress";

    private RockeryCarvingProgress() {
    }

    private static boolean isCarving(Accessor<?> accessor) {
        return accessor.getPlayer().getUseItem().getItem() instanceof HammerItem;
    }

    /**
     * Jade draws its own mining progress only when no progress was set here.
     */
    public static void onTooltipCollected(IBoxElement root, Accessor<?> accessor) {
        if (accessor instanceof BlockAccessor && isCarving(accessor)
                && accessor.getServerData().contains(PROGRESS_KEY)
                && IWailaConfig.get().getPlugin().get(JadeIds.MC_BREAKING_PROGRESS)) {
            root.setBoxProgress(MessageType.NORMAL, accessor.getServerData().getFloat(PROGRESS_KEY));
        }
    }

    @Override
    public void appendServerData(CompoundTag data, BlockAccessor accessor) {
        if (accessor.getPlayer() instanceof ServerPlayer player) {
            float progress = RockeryCarving.progress(player, accessor.getPosition());
            if (progress >= 0.0F) {
                data.putFloat(PROGRESS_KEY, progress);
            }
        }
    }

    @Override
    public boolean shouldRequestData(BlockAccessor accessor) {
        return isCarving(accessor);
    }

    @Override
    public ResourceLocation getUid() {
        return ShadowsAndPetals.asResource("jade.rockery_carving_progress");
    }
}
