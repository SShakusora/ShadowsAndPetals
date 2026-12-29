package com.sshakusora.shadowsandpetals.client.item.decorator;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.rockery.RockeryDimensions;
import com.sshakusora.shadowsandpetals.common.item.RockeryBlockItem;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.IItemDecorator;

public final class RockerySizeItemDecorator implements IItemDecorator {
    private static final ResourceLocation DIGITS_TEXTURE =
            ShadowsAndPetals.asResource("textures/gui/rockery_size_digits.png");
    private static final int DIGIT_WIDTH = 3;
    private static final int DIGIT_HEIGHT = 5;
    private static final int DIGIT_GAP = 1;
    private static final int TEXTURE_WIDTH = DIGIT_WIDTH * 9;
    private static final int TEXTURE_HEIGHT = DIGIT_HEIGHT * 3;
    private static final int BLIT_OFFSET = 200;

    @Override
    public boolean render(GuiGraphics guiGraphics, Font font, ItemStack stack, int xOffset, int yOffset) {
        RockeryDimensions dimensions = RockeryBlockItem.getSize(stack);
        blitDigit(guiGraphics, xOffset, yOffset, 0, dimensions.width());
        blitDigit(guiGraphics, xOffset + DIGIT_WIDTH + DIGIT_GAP, yOffset, 1, dimensions.height());
        blitDigit(guiGraphics, xOffset + (DIGIT_WIDTH + DIGIT_GAP) * 2, yOffset, 2, dimensions.depth());
        return false;
    }

    private static void blitDigit(GuiGraphics guiGraphics, int x, int y, int row, int digit) {
        if (digit < 1 || digit > 9) {
            return;
        }
        int u = (digit - 1) * DIGIT_WIDTH;
        int v = row * DIGIT_HEIGHT;
        guiGraphics.blit(DIGITS_TEXTURE, x, y, BLIT_OFFSET, u, v,
                DIGIT_WIDTH, DIGIT_HEIGHT, TEXTURE_WIDTH, TEXTURE_HEIGHT);
    }
}
