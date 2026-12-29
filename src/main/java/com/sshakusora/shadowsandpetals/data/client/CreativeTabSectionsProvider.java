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
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

public class CreativeTabSectionsProvider implements DataProvider {
    private final PackOutput.PathProvider paths;

    public CreativeTabSectionsProvider(PackOutput output) {
        paths = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "creative_tab_sections");
    }

    private static void addBlockIds(List<ResourceLocation> target,
                                    Stream<? extends DeferredBlock<? extends Block>> blocks) {
        blocks.map(DeferredBlock::getId).forEach(target::add);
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
        List<ResourceLocation> natureItems = new ArrayList<>();
        addBlockIds(natureItems, ModBlocks.METAL_BLOCKS.stream());
        natureItems.add(ModItems.RAW_BAUXITE.getId());
        natureItems.add(ModItems.ALUMINUM_INGOT.getId());
        addBlockIds(natureItems, ModBlocks.TREE_FAMILIES.stream()
                .flatMap(family -> family.getBlocks().stream()));
        addBlockIds(natureItems, ModBlocks.WOOD_FAMILIES.stream()
                .flatMap(family -> family.getBlocks().stream()
                        .filter(block -> !family.getPosts().contains(block))));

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
                .itemIds(natureItems.toArray(ResourceLocation[]::new))
                .items(ModBlocks.HEDGE.get(), ModBlocks.TALL_HEDGE.get())
                .build());

        List<ResourceLocation> architectureItems = new ArrayList<>();
        addBlockIds(architectureItems, ModBlocks.WOOD_FAMILIES.stream()
                .flatMap(family -> family.getPosts().stream()));
        addBlockIds(architectureItems, ModBlocks.CASEMENT_WINDOW_FAMILIES.stream()
                .map(family -> family.window()));
        addBlockIds(architectureItems, ModBlocks.WINDOW_PANE_FAMILIES.stream()
                .map(family -> family.pane()));
        addBlockIds(architectureItems, ModBlocks.WOOD_PILLAR_FAMILIES.stream()
                .map(family -> family.pillar()));
        addBlockIds(architectureItems, List.of(
                ModBlocks.RED_LACQUERED_WOOD_PILLAR,
                ModBlocks.RED_LACQUERED_WINDOW_PANE,
                ModBlocks.RAW_CONCRETE,
                ModBlocks.ISOLATED_RAW_CONCRETE).stream());
        addBlockIds(architectureItems, ModBlocks.PLASTER_FAMILIES.stream()
                .flatMap(family -> family.getBlocks().stream()));
        addBlockIds(architectureItems, ModBlocks.ROOF_TILE_FAMILIES.stream()
                .flatMap(family -> family.getBlocks().stream()));
        addBlockIds(architectureItems, ModBlocks.BALE_FAMILIES.stream()
                .flatMap(family -> family.getBlocks().stream()));
        addBlockIds(architectureItems, List.of(
                ModBlocks.TATAMI,
                ModBlocks.SUN_DRIED_TATAMI).stream());

        output.accept(CreativeTabSection.builder()
                .id(ShadowsAndPetals.asResource("architecture"))
                .tab(ModCreativeTabs.MAIN.getId())
                .priority(1)
                .title(Component.translatable("shadowsandpetals.creative_tab.architecture"))
                .solidFill(0xFFDCC8A8)
                .color(0xFFFFFFFF)
                .secondaryColor(0xFFFFFFFF)
                .background(0xCC594728)
                .itemIds(architectureItems.toArray(ResourceLocation[]::new))
                .build());

        List<ResourceLocation> furnishingItems = new ArrayList<>();
        addBlockIds(furnishingItems, ModBlocks.VANITY_FAMILIES.stream()
                .map(family -> family.vanity()));
        addBlockIds(furnishingItems, ModBlocks.CAFE_CHAIRS.values().stream());
        addBlockIds(furnishingItems, ModBlocks.SOFAS.values().stream());
        addBlockIds(furnishingItems, ModBlocks.LAMPS.stream());
        addBlockIds(furnishingItems, ModBlocks.INGOT_PILES.stream());

        output.accept(CreativeTabSection.builder()
                .id(ShadowsAndPetals.asResource("furnishing"))
                .tab(ModCreativeTabs.MAIN.getId())
                .priority(2)
                .title(Component.translatable("shadowsandpetals.creative_tab.furnishing"))
                .solidFill(0xFFB89A82)
                .color(0xFFFFFFFF)
                .secondaryColor(0xFFFFFFFF)
                .background(0xCC594738)
                .itemIds(furnishingItems.toArray(ResourceLocation[]::new))
                .items(ModBlocks.BENCH.get())
                .build());

        output.accept(CreativeTabSection.builder()
                .id(ShadowsAndPetals.asResource("tradition"))
                .tab(ModCreativeTabs.MAIN.getId())
                .priority(3)
                .title(Component.translatable("shadowsandpetals.creative_tab.tradition"))
                .solidFill(0xFF8C6B4F)
                .color(0xFFFFFFFF)
                .secondaryColor(0xFFFFE2B8)
                .background(0xCC4A2E1D)
                .items(
                        ModItems.HAMMER.get(),
                        ModItems.CHISEL.get(),
                        ModBlocks.ROCKERY.get(),
                        ModBlocks.BONSAI.get(),
                        ModBlocks.SHISHI_ODOSHI.get(),
                        ModBlocks.SHISHI_ODOSHI_PIPE.get(),
                        ModBlocks.WIND_CHIME.get())
                .build());

        output.accept(CreativeTabSection.builder()
                .id(ShadowsAndPetals.asResource("cuisine"))
                .tab(ModCreativeTabs.MAIN.getId())
                .priority(4)
                .title(Component.translatable("shadowsandpetals.creative_tab.cuisine"))
                .solidFill(0xFFE3A15F)
                .color(0xFFFFFFFF)
                .secondaryColor(0xFFFFF3D6)
                .background(0xCC4A2419)
                .items(
                        ModBlocks.COPPER_TEAPOT.get(),
                        ModItems.ORANGE_SEED.get(),
                        ModItems.ORANGE.get(),
                        ModItems.BEAN_POD.get(),
                        ModItems.CABBAGE.get(),
                        ModItems.CHERRY.get(),
                        ModItems.CHESTNUT.get(),
                        ModItems.CHILI_PEPPER.get(),
                        ModItems.CHINESE_CABBAGE.get(),
                        ModItems.CORN.get(),
                        ModItems.DRIED_RICE.get(),
                        ModItems.GRAPE.get(),
                        ModItems.ONION.get(),
                        ModItems.RICE.get(),
                        ModItems.SPINACH.get(),
                        ModItems.STRAW.get(),
                        ModItems.TOMATO.get(),
                        ModItems.PICKLED_CHINESE_CABBAGE.get(),
                        ModItems.RICE_BALL.get(),
                        ModItems.CLAM.get())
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
