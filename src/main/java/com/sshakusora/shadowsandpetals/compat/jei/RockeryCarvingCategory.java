package com.sshakusora.shadowsandpetals.compat.jei;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.client.tooltip.RockeryPreviewRenderer;
import com.sshakusora.shadowsandpetals.common.block.rockery.RockeryDimensions;
import com.sshakusora.shadowsandpetals.common.item.RockeryBlockItem;
import com.sshakusora.shadowsandpetals.common.item.hammer.RockeryCarving;
import com.sshakusora.shadowsandpetals.init.ModItems;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.inputs.IJeiGuiEventListener;
import mezz.jei.api.gui.widgets.IRecipeExtrasBuilder;
import mezz.jei.api.gui.widgets.IRecipeWidget;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.minecraft.ChatFormatting;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.navigation.ScreenPosition;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;

import java.util.Locale;

/**
 * Shows the stone to place on the left and the rockery carved from it on the right.
 * Dragging either one turns both, and hovering a stone outlines it.
 */
public final class RockeryCarvingCategory implements IRecipeCategory<RockeryDimensions> {
    public static final RecipeType<RockeryDimensions> TYPE =
            RecipeType.create(ShadowsAndPetals.MOD_ID, "rockery_carving", RockeryDimensions.class);
    public static final String TITLE_KEY = "jei.shadowsandpetals.rockery_carving";
    public static final String TIME_KEY = "jei.shadowsandpetals.rockery_carving.time";

    private static final int WIDTH = 184;
    private static final int HEIGHT = 60;
    private static final int CENTER_X = WIDTH / 2;
    private static final int PREVIEW_SIZE = 52;
    private static final int PREVIEW_Y = (HEIGHT - PREVIEW_SIZE) / 2;
    private static final int INPUT_X = 2;
    private static final int OUTPUT_X = WIDTH - PREVIEW_SIZE - 2;
    private static final int ARROW_Y = 27;
    private static final int ARROW_COLOR = 0xFFAAAAAA;
    private static final int ARROW_PROGRESS_COLOR = 0xFF666666;

    private final IDrawable icon;

    public RockeryCarvingCategory(IGuiHelper helper) {
        icon = helper.createDrawableItemStack(new ItemStack(ModItems.HAMMER.get()));
    }

    @Override
    public RecipeType<RockeryDimensions> getRecipeType() {
        return TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable(TITLE_KEY);
    }

    @Override
    public int getWidth() {
        return WIDTH;
    }

    @Override
    public int getHeight() {
        return HEIGHT;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, RockeryDimensions recipe, IFocusGroup focuses) {
        builder.addInvisibleIngredients(RecipeIngredientRole.INPUT)
                .addItemStack(new ItemStack(Blocks.STONE, recipe.partCount()));
        builder.addInvisibleIngredients(RecipeIngredientRole.OUTPUT).addItemStack(RockeryBlockItem.create(recipe));
        builder.addSlot(RecipeIngredientRole.CATALYST, CENTER_X - 17, 3)
                .setStandardSlotBackground().addItemStack(new ItemStack(ModItems.HAMMER.get()));
        builder.addSlot(RecipeIngredientRole.CATALYST, CENTER_X + 1, 3)
                .setStandardSlotBackground().addItemStack(new ItemStack(ModItems.CHISEL.get()));
    }

    @Override
    public void createRecipeExtras(IRecipeExtrasBuilder builder, RockeryDimensions recipe, IFocusGroup focuses) {
        PreviewWidget widget = new PreviewWidget(recipe);
        builder.addWidget(widget);
        builder.addGuiEventListener(widget);
    }

    private static final class PreviewWidget implements IRecipeWidget, IJeiGuiEventListener {
        private static final float DEGREES_PER_PIXEL = 1.5F;

        private final RockeryDimensions dimensions;
        private float yaw;

        private PreviewWidget(RockeryDimensions dimensions) {
            this.dimensions = dimensions;
        }

        private static boolean isOver(int previewX, double mouseX, double mouseY) {
            return mouseX >= previewX && mouseX < previewX + PREVIEW_SIZE
                    && mouseY >= PREVIEW_Y && mouseY < PREVIEW_Y + PREVIEW_SIZE;
        }

        private static void drawCentered(GuiGraphics graphics, Component text, int y) {
            var font = Minecraft.getInstance().font;
            graphics.drawString(font, text, CENTER_X - font.width(text) / 2, y, 0xFFFFFFFF, false);
        }

        /**
         * Draws the part of the arrow left of {@code clip}.
         */
        private static void drawArrow(GuiGraphics graphics, int start, int end, int clip, int color) {
            fill(graphics, start, end - 6, 1, clip, color);
            fill(graphics, end - 6, end - 4, 5, clip, color);
            fill(graphics, end - 4, end - 2, 3, clip, color);
            fill(graphics, end - 2, end, 1, clip, color);
        }

        private static void fill(GuiGraphics graphics, int left, int right, int halfHeight, int clip, int color) {
            if (left < clip) {
                graphics.fill(left, ARROW_Y - halfHeight, Math.min(right, clip), ARROW_Y + halfHeight, color);
            }
        }

        @Override
        public ScreenPosition getPosition() {
            return new ScreenPosition(0, 0);
        }

        @Override
        public ScreenRectangle getArea() {
            return new ScreenRectangle(0, 0, WIDTH, HEIGHT);
        }

        @Override
        public boolean mouseClicked(double mouseX, double mouseY, int button) {
            return button == 0 && (isOver(INPUT_X, mouseX, mouseY) || isOver(OUTPUT_X, mouseX, mouseY));
        }

        @Override
        public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
            if (button != 0) {
                return false;
            }
            yaw = (yaw + (float) dragX * DEGREES_PER_PIXEL) % 360.0F;
            return true;
        }

        @Override
        public void drawWidget(GuiGraphics graphics, double mouseX, double mouseY) {
            int hovered = isOver(INPUT_X, mouseX, mouseY) ? RockeryPreviewRenderer.partAt(dimensions,
                    INPUT_X, PREVIEW_Y, PREVIEW_SIZE, yaw, mouseX, mouseY) : -1;
            RockeryPreviewRenderer.renderStone(graphics, dimensions, INPUT_X, PREVIEW_Y, PREVIEW_SIZE, yaw, hovered);
            RockeryPreviewRenderer.renderRockery(graphics, dimensions, OUTPUT_X, PREVIEW_Y, PREVIEW_SIZE, yaw);

            int ticks = RockeryCarving.duration(dimensions);
            int start = INPUT_X + PREVIEW_SIZE + 4;
            int end = OUTPUT_X - 4;
            float progress = Util.getMillis() % (ticks * 50L) / (ticks * 50.0F);
            drawArrow(graphics, start, end, end, ARROW_COLOR);
            drawArrow(graphics, start, end, start + Math.round((end - start) * progress), ARROW_PROGRESS_COLOR);

            drawCentered(graphics, Component.translatable(TIME_KEY, String.format(Locale.ROOT, "%.2f", ticks / 20.0F))
                    .withStyle(ChatFormatting.BLACK), ARROW_Y + 9);
            drawCentered(graphics, RockeryBlockItem.sizeText(dimensions).withStyle(ChatFormatting.BLACK), HEIGHT - 11);
        }
    }
}
