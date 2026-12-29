package com.sshakusora.shadowsandpetals.data.client;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.creativetab.CreativeTabSection;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import com.sshakusora.shadowsandpetals.init.ModCreativeTabs;
import com.sshakusora.shadowsandpetals.init.ModItems;
import com.sshakusora.shadowsandpetals.init.ModSeeds;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

public class CreativeTabSectionsProvider implements DataProvider {
    private final PackOutput.PathProvider paths;

    public CreativeTabSectionsProvider(PackOutput output) {
        paths = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "creative_tab_sections");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        Map<ResourceLocation, CreativeTabSection> sections = new LinkedHashMap<>();
        // Collect and validate all IDs before starting any writes.
        registerSections(section -> {
            Objects.requireNonNull(section, "section");
            ResourceLocation id = section.id();
            if (sections.putIfAbsent(id, section) != null) {
                throw new IllegalArgumentException("Duplicate creative tab section: " + id);
            }
        });
        return CompletableFuture.allOf(sections.entrySet().stream()
                .map(entry -> DataProvider.saveStable(cache, entry.getValue().toJson(), paths.json(entry.getKey())))
                .toArray(CompletableFuture[]::new));
    }

    protected void registerSections(SectionOutput output) {
        output.accept(CreativeTabSection.builder()
                .id(ShadowsAndPetals.asResource("nature"))
                .tab(ModCreativeTabs.MAIN.getId())
                .priority(0)
                .title(Component.translatable("shadowsandpetals.creative_tab.nature"))
                .sprite(ShadowsAndPetals.asResource("creative_tab_sections/nature"))
                .color(0xFF607275)
                .secondaryColor(0xFF374A54)
                .background(0x00000000)
                .shadowColor(0xFF859593)
                .itemIds(Stream.concat(
                                Stream.concat(ModBlocks.METAL_BLOCKS.stream().map(block -> block.getId()),
                                        Stream.of(ModItems.RAW_BAUXITE.getId(), ModItems.ALUMINUM_INGOT.getId())),
                                Stream.concat(
                                                ModBlocks.TREE_FAMILIES.stream().flatMap(family -> family.getBlocks().stream()),
                                                ModBlocks.WOOD_FAMILIES.stream().flatMap(family -> family.getBlocks().stream()
                                                        .filter(block -> !family.getPosts().contains(block))))
                                        .map(block -> block.getId()))
                        .toArray(ResourceLocation[]::new))
                .items(ModBlocks.HEDGE.get(), ModBlocks.TALL_HEDGE.get())
                .build());

        output.accept(CreativeTabSection.builder()
                .id(ShadowsAndPetals.asResource("architecture"))
                .tab(ModCreativeTabs.MAIN.getId())
                .priority(1)
                .title(Component.translatable("shadowsandpetals.creative_tab.architecture"))
                .solidFill(0xFFDCC8A8)
                .color(0xFFFFFFFF)
                .secondaryColor(0xFFFFFFFF)
                .background(0xCC594728)
                .itemIds(Stream.concat(
                                Stream.concat(Stream.concat(ModBlocks.WOOD_FAMILIES.stream().flatMap(family -> family.getPosts().stream()),
                                                Stream.concat(ModBlocks.CASEMENT_WINDOW_FAMILIES.stream().map(family -> family.window()),
                                                        ModBlocks.WINDOW_PANE_FAMILIES.stream().map(family -> family.pane()))),
                                        Stream.concat(ModBlocks.WOOD_PILLAR_FAMILIES.stream().map(family -> family.pillar()),
                                                Stream.of(ModBlocks.RED_LACQUERED_WOOD_PILLAR,
                                                        ModBlocks.RED_LACQUERED_WINDOW_PANE,
                                                        ModBlocks.RAW_CONCRETE, ModBlocks.ISOLATED_RAW_CONCRETE))),
                                Stream.concat(
                                        ModBlocks.PLASTER_FAMILIES.stream().flatMap(family -> family.getBlocks().stream()),
                                        ModBlocks.ROOF_TILE_FAMILIES.stream().flatMap(family -> family.getBlocks().stream())))
                        .map(block -> block.getId()).toArray(ResourceLocation[]::new))
                .build());

        output.accept(CreativeTabSection.builder()
                .id(ShadowsAndPetals.asResource("furnishing"))
                .tab(ModCreativeTabs.MAIN.getId())
                .priority(2)
                .title(Component.translatable("shadowsandpetals.creative_tab.furnishing"))
                .solidFill(0xFFB89A82)
                .color(0xFFFFFFFF)
                .secondaryColor(0xFFFFFFFF)
                .background(0xCC594738)
                .itemIds(Stream.concat(Stream.concat(ModBlocks.VANITY_FAMILIES.stream().map(family -> family.vanity().getId()),
                                        Stream.concat(ModBlocks.CAFE_CHAIRS.values().stream().map(block -> block.getId()),
                                                ModBlocks.SOFAS.values().stream().map(block -> block.getId()))),
                                Stream.concat(ModBlocks.LAMPS.stream(), ModBlocks.INGOT_PILES.stream())
                                        .map(block -> block.getId()))
                        .toArray(ResourceLocation[]::new))
                .build());

        output.accept(CreativeTabSection.builder()
                .id(ShadowsAndPetals.asResource("cuisine"))
                .tab(ModCreativeTabs.MAIN.getId())
                .priority(3)
                .title(Component.translatable("shadowsandpetals.creative_tab.cuisine"))
                .solidFill(0xFFDCC8A8)
                .color(0xFFFFFFFF)
                .secondaryColor(0xFFFFFFFF)
                .background(0xCC594738)
                .itemIds(ModSeeds.ALL_SEEDS.stream().map(DeferredHolder::getId).toArray(ResourceLocation[]::new))
                .build());
    }

    @Override
    public String getName() {
        return "Shadows and Petals creative tab sections";
    }

    @FunctionalInterface
    protected interface SectionOutput {
        void accept(CreativeTabSection section);
    }
}
