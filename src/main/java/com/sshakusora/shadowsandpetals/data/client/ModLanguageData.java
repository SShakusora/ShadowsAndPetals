package com.sshakusora.shadowsandpetals.data.client;

import com.sshakusora.registration.RegistryHub;
import com.sshakusora.registration.datagen.DatagenLangRegistry;
import net.minecraft.world.item.BlockItem;

public final class ModLanguageData {
    private ModLanguageData() {
    }

    public static void register(RegistryHub registries, DatagenLangRegistry languages) {
        registries.blocks().getEntries().forEach(block ->
                languages.addFallback(block.get().getDescriptionId(), block.getId().getPath()));
        registries.items().getEntries().forEach(item -> {
            // Block items share their block's translation key.
            if (!(item.get() instanceof BlockItem)) {
                languages.addFallback(item.get().getDescriptionId(), item.getId().getPath());
            }
        });
        registries.entities().getEntries().forEach(entity ->
                languages.addFallback(entity.get().getDescriptionId(), entity.getId().getPath()));

        // Explicit names take precedence over names derived from registry paths.
        languages.add("shadowsandpetals.creative_tab.nature", "Nature");
        languages.add("shadowsandpetals.creative_tab.architecture", "Architecture");
        languages.add("shadowsandpetals.creative_tab.furnishing", "Furnishing");
        languages.add("shadowsandpetals.creative_tab.food", "Food");
        languages.add("shadowsandpetals.creative_tab.other", "Other");
        languages.add("item.shadowsandpetals.box.content_name", "%s Box");
        languages.add("item.shadowsandpetals.box.double_name", "%s and %s Box");
        languages.add("item.shadowsandpetals.box.empty_name", "Empty Box");
        languages.add("jei.shadowsandpetals.box.any_matching_item", "Use the same item in all eight slots");
        languages.add("item.shadowsandpetals.hedge.variant", "%s Hedge");
        languages.add("item.shadowsandpetals.tall_hedge.variant", "%s Tall Hedge");
        languages.add("container.shadowsandpetals.vanity", "Vanity");
        languages.add("block.shadowsandpetals.recessed_lamp_composite", "Recessed Lamp");
        languages.add("config.jade.plugin_shadowsandpetals.jade.recessed_lamp_harvest", "Show recessed lamp harvest tool");
    }
}
