package com.sshakusora.shadowsandpetals;

import com.sshakusora.registration.RegistryHub;
import com.sshakusora.registration.datagen.DatagenRegistries;
import com.sshakusora.shadowsandpetals.init.ModBlockEntities;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import com.sshakusora.shadowsandpetals.init.ModCreativeTabs;
import com.sshakusora.shadowsandpetals.init.ModItems;
import com.sshakusora.shadowsandpetals.init.ModRecipeSerializers;
import com.sshakusora.shadowsandpetals.worldgen.ModFeatures;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod(ShadowsAndPetals.MOD_ID)
public class ShadowsAndPetals {
    public static final String MOD_ID = "shadowsandpetals";
    private static final RegistryHub REGISTRIES = RegistryHub.create(MOD_ID);
    private static final DatagenRegistries DATAGEN = new DatagenRegistries(REGISTRIES.context());

    public ShadowsAndPetals(IEventBus modBus) {
        REGISTRIES.attach(modBus);
        ModFeatures.init(modBus);
        ModRecipeSerializers.init();
        ModItems.init();
        ModBlocks.init();
        ModBlockEntities.init();
        ModCreativeTabs.init();
    }

    public static RegistryHub getRegistries() {
        return REGISTRIES;
    }

    public static DatagenRegistries getDatagen() {
        return DATAGEN;
    }

    public static ResourceLocation asResource(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
