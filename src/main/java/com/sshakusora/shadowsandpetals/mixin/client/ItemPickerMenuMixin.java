package com.sshakusora.shadowsandpetals.mixin.client;

import com.sshakusora.shadowsandpetals.client.creativetab.CreativeTabLayout;
import com.sshakusora.shadowsandpetals.client.creativetab.CreativeTabMenu;
import com.sshakusora.shadowsandpetals.client.creativetab.CreativeTabMenuState;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(CreativeModeInventoryScreen.ItemPickerMenu.class)
public abstract class ItemPickerMenuMixin implements CreativeTabMenu {
    @Unique
    private CreativeTabMenuState shadowsandpetals$state;

    @Override
    public @NotNull CreativeTabMenuState shadowsandpetals$bannerState() {
        // scrollTo is also called inside the original constructor.
        if (shadowsandpetals$state == null) {
            shadowsandpetals$state = new CreativeTabMenuState();
        }
        return shadowsandpetals$state;
    }

    @Unique
    private void shadowsandpetals$prepare() {
        shadowsandpetals$bannerState().prepare(
                CreativeModeInventoryScreen.selectedTab,
                ((CreativeModeInventoryScreen.ItemPickerMenu) (Object) this).items);
    }

    @Inject(method = "scrollTo", at = @At("HEAD"))
    private void shadowsandpetals$scroll(float scroll, CallbackInfo callback) {
        shadowsandpetals$prepare();
        shadowsandpetals$bannerState().setScrollRow(
                ((CreativeModeInventoryScreen.ItemPickerMenu) (Object) this).getRowIndexForScroll(scroll));
    }

    @Inject(method = "scrollTo", at = @At("TAIL"))
    private void shadowsandpetals$reserveBannerRow(float scroll, CallbackInfo callback) {
        if (shadowsandpetals$bannerState().hasPinnedBanner()) {
            CreativeModeInventoryScreen.ItemPickerMenu menu =
                    (CreativeModeInventoryScreen.ItemPickerMenu) (Object) this;
            // Only clear the display container; retain the complete source layout and snapshots.
            for (int column = 0; column < CreativeTabLayout.COLUMNS; column++) {
                menu.getSlot(column).set(ItemStack.EMPTY);
            }
        }
    }

    @Inject(method = "calculateRowCount", at = @At("HEAD"))
    private void shadowsandpetals$rows(CallbackInfoReturnable<Integer> callback) {
        shadowsandpetals$prepare();
    }

    @Inject(method = "canScroll", at = @At("HEAD"))
    private void shadowsandpetals$canScroll(CallbackInfoReturnable<Boolean> callback) {
        shadowsandpetals$prepare();
    }
}
