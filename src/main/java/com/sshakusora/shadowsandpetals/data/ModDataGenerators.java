package com.sshakusora.shadowsandpetals.data;

import com.sshakusora.registration.datagen.RegistrationDataGen;
import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.data.client.CreativeTabSectionsProvider;
import com.sshakusora.shadowsandpetals.data.client.ModLanguageData;
import com.sshakusora.shadowsandpetals.data.client.RawConcreteTextureProvider;
import com.sshakusora.shadowsandpetals.data.common.ModBlockData;
import com.sshakusora.shadowsandpetals.data.common.ModCuisineData;
import com.sshakusora.shadowsandpetals.data.common.ModMetalData;
import com.sshakusora.shadowsandpetals.data.server.ModBonsaiTreeProvider;
import com.sshakusora.shadowsandpetals.data.server.ModDataMapProvider;
import com.sshakusora.shadowsandpetals.data.server.ModRecipeData;
import com.sshakusora.shadowsandpetals.data.server.ModWorldgenData;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

@EventBusSubscriber(modid = ShadowsAndPetals.MOD_ID)
public final class ModDataGenerators {
    private ModDataGenerators() {
    }

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        var registries = ShadowsAndPetals.getRegistries();
        var datagen = ShadowsAndPetals.getDatagen();

        // Track the generated sprites before the block model provider validates its texture references.
        event.getGenerator().addProvider(event.includeClient(),
                new RawConcreteTextureProvider(event.getGenerator().getPackOutput(), event.getExistingFileHelper()));
        event.getGenerator().addProvider(event.includeServer(),
                new ModWorldgenData(event.getGenerator().getPackOutput(), event.getLookupProvider()));
        event.getGenerator().addProvider(event.includeServer(),
                new ModDataMapProvider(event.getGenerator().getPackOutput(), event.getLookupProvider()));
        event.getGenerator().addProvider(event.includeServer(),
                new ModBonsaiTreeProvider(event.getGenerator().getPackOutput()));

        ModBlockData.register(datagen);
        ModMetalData.register(datagen);
        ModCuisineData.register(datagen);
        ModLanguageData.register(registries, datagen.languages());
        ModRecipeData.register(datagen.recipes());

        datagen.addClientProvider(context -> new CreativeTabSectionsProvider(context.output()));
        new RegistrationDataGen(registries, datagen).gatherData(event);
    }
}
