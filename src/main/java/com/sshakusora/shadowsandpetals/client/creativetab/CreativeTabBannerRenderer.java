package com.sshakusora.shadowsandpetals.client.creativetab;

import com.mojang.blaze3d.font.GlyphInfo;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.creativetab.BannerFill;
import com.sshakusora.shadowsandpetals.common.creativetab.CreativeTabSection;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.font.glyphs.BakedGlyph;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ContainerScreenEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;

@EventBusSubscriber(modid = ShadowsAndPetals.MOD_ID, value = Dist.CLIENT)
public final class CreativeTabBannerRenderer {
    private CreativeTabBannerRenderer() {
    }

    @SubscribeEvent
    public static void beforeRender(ScreenEvent.Render.Pre event) {
        if (event.getScreen() instanceof CreativeModeInventoryScreen screen
                && screen.getMenu() instanceof CreativeTabMenu menu
                && menu.shadowsandpetals$bannerState().needsReload()) {
            screen.getMenu().scrollTo(screen.scrollOffs);
        }
    }

    @SubscribeEvent
    public static void render(ContainerScreenEvent.Render.Foreground event) {
        if (!(event.getContainerScreen() instanceof CreativeModeInventoryScreen screen)
                || !(screen.getMenu() instanceof CreativeTabMenu menu)) {
            return;
        }
        CreativeTabMenuState state = menu.shadowsandpetals$bannerState();
        GuiGraphics graphics = event.getGuiGraphics();
        Font font = Minecraft.getInstance().font;
        long now = Util.getMillis();
        for (CreativeTabLayout.Banner<CreativeTabSection> banner : state.layout().banners()) {
            CreativeTabSection section = banner.section();
            int displayRow = state.layout().displayRow(banner, state.scrollRow());
            int y = 17 + displayRow * CreativeTabLayout.ROW_HEIGHT;
            boolean visible = displayRow >= 0 && displayRow < CreativeTabLayout.VISIBLE_ROWS;
            boolean hovered = visible && event.getMouseX() >= screen.getGuiLeft() + 8
                    && event.getMouseX() < screen.getGuiLeft() + 170
                    && event.getMouseY() >= screen.getGuiTop() + y
                    && event.getMouseY() < screen.getGuiTop() + y + 18;
            int frame = section.frames().isEmpty() ? 0 : state.animation(section).frame(now,
                    visible && (!section.animateOnHover() || hovered), section.frames().size(), section.frameTime());
            if (!visible) {
                continue;
            }
            switch (section.fill().type()) {
                case NONE -> {
                }
                case SOLID -> graphics.fill(8, y, 170, y + 18, section.fill().topColor());
                case GRADIENT -> graphics.fillGradient(8, y, 170, y + 18,
                        section.fill().topColor(), section.fill().bottomColor());
            }
            if (!section.frames().isEmpty()) {
                // Fills are buffered while sprite blits are immediate. Preserve fill -> sprite ordering.
                if (section.fill().type() != BannerFill.Type.NONE) {
                    graphics.flush();
                }
                RenderSystem.enableBlend();
                RenderSystem.defaultBlendFunc();
                graphics.blitSprite(section.frames().get(frame), 8, y, 162, 18);
                RenderSystem.disableBlend();
            }
            FormattedText title = font.getSplitter().headByWidth(section.title(), 146, Style.EMPTY);
            FormattedCharSequence text = Language.getInstance().getVisualOrder(title);
            int width = font.width(text);
            if ((section.background() >>> 24) != 0) {
                graphics.fill(10, y + 2, 18 + width, y + 16, section.background());
            }
            graphics.pose().pushPose();
            if (section.shadowColor() != null) {
                int shadowColor = section.shadowColor();
                if ((shadowColor >>> 24) != 0) {
                    drawShadow(graphics, font, text, 13, y + 5, shadowColor);
                }
                // Keep the body in front of the manually drawn shadow, as vanilla does.
                graphics.flush();
                graphics.pose().translate(0.0F, 0.0F, 0.03F);
            }
            graphics.drawString(font, withColor(text, section.secondaryColor()), 13, y + 5,
                    section.secondaryColor(), section.shadowColor() == null);
            // Scissor is global GPU state: submit the complete body before clipping the top.
            graphics.flush();
            graphics.enableScissor(screen.getGuiLeft() + 13, screen.getGuiTop() + y + 5,
                    screen.getGuiLeft() + 13 + width, screen.getGuiTop() + y + 9);
            graphics.pose().translate(0.0F, 0.0F, 1.0F);
            graphics.drawString(font, withColor(text, section.color()), 13, y + 5, section.color(), false);
            graphics.flush();
            graphics.disableScissor();
            graphics.pose().popPose();
        }
    }

    private static void drawShadow(GuiGraphics graphics, Font font, FormattedCharSequence text,
                                   float x, float y, int color) {
        float[] cursor = {x};
        text.accept((index, style, codePoint) -> {
            GlyphInfo glyph = font.getFontSet(style.getFont()).getGlyphInfo(codePoint, font.filterFishyGlyphs);
            float offset = glyph.getShadowOffset();
            Style shadowStyle = style.withColor(color & 0xFFFFFF);
            FormattedCharSequence character = FormattedCharSequence.codepoint(codePoint,
                    shadowStyle.withUnderlined(false).withStrikethrough(false));
            // Vanilla offsets each glyph independently; Unihex uses 0.5 rather than 1 pixel.
            // Decorations use a fixed one-pixel shadow offset, even for Unihex glyphs.
            graphics.drawString(font, character, cursor[0] + offset, y + offset, color, false);
            float advance = glyph.getAdvance(style.isBold());
            if (style.isUnderlined() || style.isStrikethrough()) {
                BakedGlyph white = font.getFontSet(Style.DEFAULT_FONT).whiteGlyph();
                VertexConsumer buffer = graphics.bufferSource().getBuffer(white.renderType(Font.DisplayMode.NORMAL));
                float red = (color >> 16 & 0xFF) / 255.0F;
                float green = (color >> 8 & 0xFF) / 255.0F;
                float blue = (color & 0xFF) / 255.0F;
                float alpha = (color >>> 24) / 255.0F;
                if (style.isStrikethrough()) {
                    white.renderEffect(new BakedGlyph.Effect(cursor[0], y + 5.5F,
                                    cursor[0] + advance + 1.0F, y + 4.5F, 0.01F, red, green, blue, alpha),
                            graphics.pose().last().pose(), buffer, LightTexture.FULL_BRIGHT);
                }
                if (style.isUnderlined()) {
                    white.renderEffect(new BakedGlyph.Effect(cursor[0], y + 10.0F,
                                    cursor[0] + advance + 1.0F, y + 9.0F, 0.01F, red, green, blue, alpha),
                            graphics.pose().last().pose(), buffer, LightTexture.FULL_BRIGHT);
                }
            }
            cursor[0] += advance;
            return true;
        });
    }

    private static FormattedCharSequence withColor(FormattedCharSequence text, int color) {
        return sink -> text.accept((index, style, codePoint) ->
                sink.accept(index, style.withColor(color & 0xFFFFFF), codePoint));
    }
}
