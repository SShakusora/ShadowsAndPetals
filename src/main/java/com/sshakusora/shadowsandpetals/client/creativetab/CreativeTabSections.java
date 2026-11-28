package com.sshakusora.shadowsandpetals.client.creativetab;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.mojang.logging.LogUtils;
import com.sshakusora.shadowsandpetals.common.creativetab.CreativeTabSection;
import com.sshakusora.shadowsandpetals.init.ModCreativeTabs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public final class CreativeTabSections extends SimpleJsonResourceReloadListener {
    public static final CreativeTabSections INSTANCE = new CreativeTabSections();
    private static final Logger LOGGER = LogUtils.getLogger();
    private List<CreativeTabSection> sections = List.of();
    private long revision;

    private CreativeTabSections() {
        super(new Gson(), "creative_tab_sections");
    }

    @Override
    protected void apply(Map<ResourceLocation, JsonElement> resources, ResourceManager manager, ProfilerFiller profiler) {
        List<CreativeTabSection> loaded = new ArrayList<>();
        resources.forEach((id, json) -> {
            try {
                loaded.add(CreativeTabSection.parse(id, json));
            } catch (RuntimeException exception) {
                LOGGER.error("Ignoring invalid creative tab section {}", id, exception);
            }
        });
        sections = loaded.stream().sorted(
                        Comparator.comparingInt(CreativeTabSection::priority)
                                .thenComparing(section -> section.id().toString())
                )
                .toList();
        revision++;
    }

    public long revision() {
        return revision;
    }

    public List<CreativeTabSection> forTab(ResourceLocation tab) {
        return sections.stream().filter(section -> section.tab().equals(tab)).toList();
    }

    public boolean supports(ResourceLocation tab) {
        return ModCreativeTabs.MAIN.getId().equals(tab) || sections.stream().anyMatch(section -> section.tab().equals(tab));
    }
}
