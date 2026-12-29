package com.sshakusora.shadowsandpetals.compat.jade;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.blockentity.irori.IroriBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.Vec2;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;
import snownee.jade.api.ui.BoxStyle;
import snownee.jade.api.ui.IElementHelper;

public final class IroriBurnTimeComponentProvider implements IBlockComponentProvider {
    public static final IroriBurnTimeComponentProvider INSTANCE = new IroriBurnTimeComponentProvider();
    static final String BURN_TIME_KEY = "IroriBurnTime";
    static final String BURN_TIME_TOTAL_KEY = "IroriBurnTimeTotal";
    static final String BURN_CYCLE_KEY = "IroriBurnCycle";
    private static final int BAR_WIDTH = 100;
    private static final int BAR_HEIGHT = 6;
    private static final String BURNING_KEY = "jade.shadowsandpetals.irori.burning";
    private static final String BURNED_OUT_KEY = "jade.shadowsandpetals.irori.burned_out";
    private static final ResourceLocation UID = ShadowsAndPetals.asResource("jade.irori_burn_time");
    private static final ResourceLocation PROGRESS_UID =
            ShadowsAndPetals.asResource("jade.irori_burn_time.progress");

    private IroriBurnTimeComponentProvider() {
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        BlockEntity blockEntity = accessor.getBlockEntity();
        if (!(blockEntity instanceof IroriBlockEntity irori)) {
            return;
        }

        CompoundTag data = accessor.getServerData();
        int burnTime = data.contains(BURN_TIME_KEY) ? data.getInt(BURN_TIME_KEY) : irori.getBurnTime();
        int burnTimeTotal = data.contains(BURN_TIME_TOTAL_KEY)
                ? data.getInt(BURN_TIME_TOTAL_KEY)
                : irori.getBurnTimeTotal();
        if (burnTime <= 0 || burnTimeTotal <= 0) {
            if (irori.hasAsh()) {
                tooltip.add(Component.translatable(BURNED_OUT_KEY)
                        .withStyle(ChatFormatting.GRAY));
            }
            return;
        }

        float progress = Math.clamp(burnTime / (float) burnTimeTotal, 0.0F, 1.0F);
        tooltip.add(Component.translatable(BURNING_KEY)
                .withStyle(ChatFormatting.GRAY));
        tooltip.add(IElementHelper.get().progress(
                progress,
                null,
                IElementHelper.get().progressStyle().color(0xFFE0E0E0),
                BoxStyle.getNestedBox(),
                true
        ).size(new Vec2(BAR_WIDTH, BAR_HEIGHT)).tag(PROGRESS_UID));
    }

    @Override
    public ResourceLocation getUid() {
        return UID;
    }
}
