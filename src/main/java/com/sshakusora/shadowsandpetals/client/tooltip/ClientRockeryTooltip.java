package com.sshakusora.shadowsandpetals.client.tooltip;

import com.sshakusora.shadowsandpetals.common.block.rockery.RockeryDimensions;
import com.sshakusora.shadowsandpetals.common.item.RockeryBlockItem;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;

/**
 * Shows the size, followed by a turning preview of the whole rockery while Shift is held.
 * The size is drawn here because the game puts this component above all other lines.
 */
public final class ClientRockeryTooltip implements ClientTooltipComponent {
    public static final String HINT_KEY = "tooltip.shadowsandpetals.rockery.preview";

    private static final int LINE_HEIGHT = 10;
    private static final int PREVIEW_SIZE = 64;
    private static final float DEGREES_PER_MILLISECOND = 0.058F;

    private final RockeryDimensions dimensions;
    private int tooltipWidth;

    public ClientRockeryTooltip(RockeryBlockItem.Preview preview) {
        dimensions = preview.dimensions();
    }

    /**
     * Tells the preview how wide the whole tooltip is, since components are only given their left edge.
     */
    public static void updateWidth(RenderTooltipEvent.Pre event) {
        for (ClientTooltipComponent component : event.getComponents()) {
            if (component instanceof ClientRockeryTooltip rockery) {
                rockery.tooltipWidth = event.getComponents().stream()
                        .mapToInt(line -> line.getWidth(event.getFont())).max().orElse(0);
            }
        }
    }

    private static Component hint() {
        return Component.translatable(HINT_KEY, Component.literal("Shift").withStyle(ChatFormatting.GRAY))
                .withStyle(ChatFormatting.DARK_GRAY);
    }

    private Component size() {
        return RockeryBlockItem.sizeText(dimensions).withStyle(ChatFormatting.GRAY);
    }

    @Override
    public int getHeight() {
        return LINE_HEIGHT + (Screen.hasShiftDown() ? PREVIEW_SIZE : LINE_HEIGHT);
    }

    @Override
    public int getWidth(Font font) {
        return Math.max(font.width(size()), Screen.hasShiftDown() ? PREVIEW_SIZE : font.width(hint()));
    }

    @Override
    public void renderImage(Font font, int x, int y, GuiGraphics graphics) {
        graphics.drawString(font, size(), x, y, 0xFFFFFFFF);
        if (Screen.hasShiftDown()) {
            float yaw = Util.getMillis() % Math.round(360.0F / DEGREES_PER_MILLISECOND) * DEGREES_PER_MILLISECOND;
            int left = x + (Math.max(tooltipWidth, getWidth(font)) - PREVIEW_SIZE) / 2;
            RockeryPreviewRenderer.renderRockery(graphics, dimensions, left, y + LINE_HEIGHT, PREVIEW_SIZE, yaw);
        } else {
            graphics.drawString(font, hint(), x, y + LINE_HEIGHT, 0xFFFFFFFF);
        }
    }
}
