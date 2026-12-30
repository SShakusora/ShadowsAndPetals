package com.sshakusora.shadowsandpetals;

import com.sshakusora.registration.RegistryHub;
import com.sshakusora.registration.datagen.DatagenRegistries;
import com.sshakusora.shadowsandpetals.compat.create.CreateCompat;
import com.sshakusora.shadowsandpetals.init.*;
import com.sshakusora.shadowsandpetals.worldgen.ModFeatures;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForgeMod;

@Mod(ShadowsAndPetals.MOD_ID)
public class ShadowsAndPetals {
    public static final String MOD_ID = "shadowsandpetals";
    private static final RegistryHub REGISTRIES = RegistryHub.create(MOD_ID);
    private static final DatagenRegistries DATAGEN = new DatagenRegistries(REGISTRIES.context());

    public ShadowsAndPetals(IEventBus modBus) {
        NeoForgeMod.enableMilkFluid();
        REGISTRIES.attach(modBus);
        ModFeatures.init(modBus);
        ModItemUseAnimations.init(modBus);
        ModRecipeSerializers.init();
        ModSounds.init();
        ModFluids.init();
        ModMenus.init();
        ModAttachments.init();
        ModItems.init();
        ModBlocks.init();
        ModBlockEntities.init();
        ModEntities.init();
        ModCreativeTabs.init();
        modBus.addListener(ModCapabilities::register);
        modBus.addListener(ModDataMaps::register);
        if (ModList.get().isLoaded("create")) {
            CreateCompat.init(modBus);
        }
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
