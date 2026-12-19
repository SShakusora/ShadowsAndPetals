package com.sshakusora.shadowsandpetals.client.renderer.box;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Classifies content before it is submitted to either rendering path.
 */
public final class BoxContentResolver {
    public enum RenderPath {EMPTY, STATIC, DYNAMIC}

    private BoxContentResolver() {
    }

    public static RenderPath path(ItemStack stack) {
        if (stack.isEmpty()) {
            return RenderPath.EMPTY;
        }
        BakedModel model = Minecraft.getInstance().getItemRenderer().getModel(stack, null, null, 0);
        if (model.isCustomRenderer() || stack.hasFoil()
                || stack.is(Items.CLOCK) || stack.is(Items.COMPASS)
                || stack.is(Items.RECOVERY_COMPASS)) {
            return RenderPath.DYNAMIC;
        }
        return RenderPath.STATIC;
    }
}
