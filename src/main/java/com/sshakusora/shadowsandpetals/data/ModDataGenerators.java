package com.sshakusora.shadowsandpetals.data;

import com.sshakusora.registration.datagen.*;
import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.data.client.CreativeTabSectionsProvider;
import com.sshakusora.shadowsandpetals.data.server.ModRecipeProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.data.event.GatherDataEvent;

import java.util.List;
import java.util.Set;

@EventBusSubscriber(modid = ShadowsAndPetals.MOD_ID)
public final class ModDataGenerators {
    private ModDataGenerators() {
    }

    @SubscribeEvent
    public static void gatherData(GatherDataEvent event) {
        var registries = ShadowsAndPetals.getRegistries();
        var datagen = new DatagenRegistries(registries.context());
        var generator = event.getGenerator();
        var output = generator.getPackOutput();
        var lookup = event.getLookupProvider();
        var existingFiles = event.getExistingFileHelper();
        var blockTags = new RegistrationBlockTagsProvider(
                output, lookup, ShadowsAndPetals.MOD_ID, existingFiles, datagen.blockTags());

        ModBlockData.register(datagen);
        ModLanguageData.register(registries, datagen.languages());

        generator.addProvider(event.includeClient(), new RegistrationLanguageProvider(
                output, ShadowsAndPetals.MOD_ID, DatagenLangRegistry.DEFAULT_LOCALE, datagen.languages()));
        generator.addProvider(event.includeClient(), new RegistrationBlockStateProvider(
                output, ShadowsAndPetals.MOD_ID, existingFiles, datagen.blockStates()));
        generator.addProvider(event.includeServer(), blockTags);
        generator.addProvider(event.includeServer(),
                new RegistrationItemTagsProvider(output, lookup, blockTags.contentsGetter(),
                        ShadowsAndPetals.MOD_ID, existingFiles, datagen.itemTags()));
        generator.addProvider(event.includeServer(), new ModRecipeProvider(output, lookup));
        generator.addProvider(event.includeServer(), new LootTableProvider(output, Set.of(),
                List.of(new LootTableProvider.SubProviderEntry(
                        provider -> new RegistrationBlockLootProvider(provider, registries, datagen.blockLoot()),
                        LootContextParamSets.BLOCK)), lookup));
        generator.addProvider(event.includeClient(), new CreativeTabSectionsProvider(output));
    }
}
