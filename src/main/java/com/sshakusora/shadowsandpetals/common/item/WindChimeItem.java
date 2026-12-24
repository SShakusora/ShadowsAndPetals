package com.sshakusora.shadowsandpetals.common.item;

import com.sshakusora.shadowsandpetals.common.block.windchime.WindChimeColors;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.block.Block;

import java.util.List;

public final class WindChimeItem extends BlockItem {
    public static final String RIBBON_KEY = "tooltip.shadowsandpetals.wind_chime.ribbon_color";
    public static final String VANE_KEY = "tooltip.shadowsandpetals.wind_chime.vane_color";

    public WindChimeItem(Block block, Properties properties) {
        super(block, properties);
    }

    private static Component colorLine(String key, DyeColor color) {
        return Component.translatable(key, Component.translatable("color.minecraft." + color.getName())
                .withStyle(ChatFormatting.WHITE)).withStyle(ChatFormatting.GRAY);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        super.appendHoverText(stack, context, tooltip, flag);
        WindChimeColors colors = WindChimeColors.fromStack(stack);
        tooltip.add(colorLine(RIBBON_KEY, colors.ribbon()));
        tooltip.add(colorLine(VANE_KEY, colors.vane()));
    }
}
