package com.sshakusora.shadowsandpetals.data.client;

import com.sshakusora.registration.RegistryHub;
import com.sshakusora.registration.datagen.DatagenLangRegistry;

public final class ModLanguageData {
    private ModLanguageData() {
    }

    public static void register(RegistryHub registries, DatagenLangRegistry languages) {
        registries.blocks().getEntries().forEach(block ->
                languages.addFallback(block.get().getDescriptionId(), block.getId().getPath()));
        registries.items().getEntries().forEach(item ->
                languages.addFallback(item.get().getDescriptionId(), item.getId().getPath()));
        registries.entities().getEntries().forEach(entity ->
                languages.addFallback(entity.get().getDescriptionId(), entity.getId().getPath()));

        // Explicit names take precedence over names derived from registry paths.
        languages.add("shadowsandpetals.creative_tab.nature", "Nature");
        languages.add("shadowsandpetals.creative_tab.architecture", "Architecture");
        languages.add("shadowsandpetals.creative_tab.furnishing", "Furnishing");
        languages.add("shadowsandpetals.creative_tab.tradition", "Tradition");
        languages.add("shadowsandpetals.creative_tab.cuisine", "Cuisine");
        languages.add("shadowsandpetals.creative_tab.other", "Other");
        languages.add("item.shadowsandpetals.hedge.variant", "%s Hedge");
        languages.add("item.shadowsandpetals.tall_hedge.variant", "%s Tall Hedge");
        languages.add("container.shadowsandpetals.vanity", "Vanity");
        languages.add("container.shadowsandpetals.copper_teapot", "Copper Teapot");
        languages.add("container.shadowsandpetals.irori", "Irori");
        languages.add("fluid_type.shadowsandpetals.tea", "Tea");
        languages.add("tooltip.shadowsandpetals.rockery.size", "Size: %s×%s×%s");
        languages.add("tooltip.shadowsandpetals.rockery.preview", "Hold [%s] for Preview");
        languages.add("tooltip.shadowsandpetals.wind_chime.ribbon_color", "Ribbon: %s");
        languages.add("tooltip.shadowsandpetals.wind_chime.vane_color", "Vane: %s");
        languages.add("tooltip.shadowsandpetals.wooden_barrel.fluid_header", "Current fluid:");
        languages.add("tooltip.shadowsandpetals.wooden_barrel.fluid", "%s %s");
        languages.add("jei.shadowsandpetals.rockery_carving", "Rockery Carving");
        languages.add("jei.shadowsandpetals.rockery_carving.time", "Time: %s s");
        languages.add("block.shadowsandpetals.recessed_lamp_composite", "Recessed Lamp");
        languages.add("block.shadowsandpetals.irori_grill_copper_teapot", "Copper Teapot");
        languages.add("block.shadowsandpetals.sun_dried_tatami", "Sun-Dried Tatami");
        languages.add("config.jade.plugin_shadowsandpetals.jade.recessed_lamp_harvest", "Show recessed lamp harvest tool");
        languages.add("config.jade.plugin_shadowsandpetals.jade.sand_excavation_cooldown", "Show sand excavation cooldown");
        languages.add("config.jade.plugin_shadowsandpetals.jade.irori_burn_time", "Show irori burn time");
        languages.add("jade.shadowsandpetals.sand_excavation.cooldown", "Sand recovering");
        languages.add("jade.shadowsandpetals.irori.burning", "Burning");
        languages.add("jade.shadowsandpetals.irori.burned_out", "Burned out");
        languages.add("message.shadowsandpetals.harrow.sand_excavation.cooldown", "This sand has already been dug. %s s until recovery");
        languages.add("message.shadowsandpetals.harrow.sand_excavation.environment_required", "Only beach sand near water can be excavated");
    }
}
