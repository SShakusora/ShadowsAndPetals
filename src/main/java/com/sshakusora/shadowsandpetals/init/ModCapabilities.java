package com.sshakusora.shadowsandpetals.init;

import com.sshakusora.shadowsandpetals.common.blockentity.ShishiOdoshiBlockEntity;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;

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
    }
}
