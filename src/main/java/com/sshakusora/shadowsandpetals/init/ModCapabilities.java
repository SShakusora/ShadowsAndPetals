package com.sshakusora.shadowsandpetals.init;

import com.sshakusora.shadowsandpetals.common.blockentity.ShishiOdoshiBlockEntity;
import com.sshakusora.shadowsandpetals.common.item.barrel.WoodenBarrelItemFluidHandler;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.wrapper.InvWrapper;

public final class ModCapabilities {
    private ModCapabilities() {
    }

    public static void register(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.BONSAI.get(),
                (bonsai, direction) -> bonsai.getPlantStorage()
        );
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                ModBlockEntities.SHISHI_ODOSHI.get(),
                (shishiOdoshi, direction) -> new ShishiOdoshiBlockEntity.FluidHandler(shishiOdoshi)
        );
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                ModBlockEntities.COPPER_TEAPOT.get(),
                (teapot, direction) -> teapot.getFluidTank()
        );
        event.registerBlockEntity(
                Capabilities.FluidHandler.BLOCK,
                ModBlockEntities.WOODEN_BARREL.get(),
                (barrel, direction) -> barrel.getFluidTank()
        );
        event.registerItem(
                Capabilities.FluidHandler.ITEM,
                (stack, ignored) -> new WoodenBarrelItemFluidHandler(stack),
                ModBlocks.WOODEN_BARREL.get()
        );
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.IRORI.get(),
                (irori, direction) -> new InvWrapper(irori.getMaster())
        );
    }
}
