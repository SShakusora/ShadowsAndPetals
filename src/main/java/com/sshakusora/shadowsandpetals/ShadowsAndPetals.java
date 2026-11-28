package com.sshakusora.shadowsandpetals;

import com.sshakusora.registration.RegistryHub;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import com.sshakusora.shadowsandpetals.init.ModCreativeTabs;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(ShadowsAndPetals.MOD_ID)
public class ShadowsAndPetals {
    public static final String MOD_ID = "shadowsandpetals";
    private static final RegistryHub REGISTRIES = RegistryHub.create(MOD_ID);

    public ShadowsAndPetals(IEventBus modBus) {
        REGISTRIES.attach(modBus);
        ModBlocks.init();
        ModCreativeTabs.init();
    }

    public static RegistryHub getRegistries() {
        return REGISTRIES;
    }

    public static ResourceLocation asResource(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
