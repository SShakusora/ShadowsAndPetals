package com.sshakusora.shadowsandpetals.data.common;

import com.sshakusora.registration.datagen.DatagenRegistries;
import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.SandExcavationBlock;
import com.sshakusora.shadowsandpetals.common.block.VerticalSlabBlock;
import com.sshakusora.shadowsandpetals.common.block.curtain.AbstractCurtainBlock;
import com.sshakusora.shadowsandpetals.common.block.curtain.LargeCurtainBlock;
import com.sshakusora.shadowsandpetals.common.block.curtain.LongCurtainBlock;
import com.sshakusora.shadowsandpetals.common.block.family.TreeFamily;
import com.sshakusora.shadowsandpetals.common.block.family.WoodFamily;
import com.sshakusora.shadowsandpetals.common.block.hedge.TallHedgeBlock;
import com.sshakusora.shadowsandpetals.common.block.plaster.PlasterLoopholeBlock;
import com.sshakusora.shadowsandpetals.common.block.vanity.VanityBlock;
import com.sshakusora.shadowsandpetals.data.client.model.*;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import com.sshakusora.shadowsandpetals.init.ModItems;
import com.sshakusora.shadowsandpetals.init.ModTags;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.ApplyExplosionDecay;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemBlockStatePropertyCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.registries.DeferredBlock;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

public final class ModBlockData {
    public static final TagKey<Item> STRIPPED_WOOD_PILLARS = TagKey.create(Registries.ITEM,
            ShadowsAndPetals.asResource("stripped_wood_pillars"));

    private ModBlockData() {
    }

    public static void register(DatagenRegistries datagen) {
        ModBlocks.VANITY_FAMILIES.forEach(family -> {
            var vanity = family.vanity();
            datagen.blockStates().add(vanity, provider -> VanityModels.generate(provider, family));
            datagen.blockLoot().add(vanity, provider -> provider.addTable(vanity.get(),
                    LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                            .add(LootItem.lootTableItem(vanity.get())
                                    .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(vanity.get())
                                            .setProperties(StatePropertiesPredicate.Builder.properties()
                                                    .hasProperty(VanityBlock.HALF, DoubleBlockHalf.LOWER)))
                                    .apply(ApplyExplosionDecay.explosionDecay())))));
            datagen.blockTags().add(BlockTags.MINEABLE_WITH_AXE, vanity);
            if (!family.flammable()) {
                datagen.itemTags().add(ItemTags.NON_FLAMMABLE_WOOD, () -> vanity.get().asItem());
            }
        });
        ModBlocks.SOFAS.forEach((color, sofa) -> {
            datagen.blockStates().add(sofa, provider -> SofaModels.generate(provider, sofa.get()));
            datagen.blockLoot().dropSelf(sofa);
            datagen.blockTags().add(BlockTags.MINEABLE_WITH_AXE, sofa);
        });
        registerCurtainData(datagen, ModBlocks.CURTAINS, null);
        registerCurtainData(datagen, ModBlocks.LONG_CURTAINS, StatePropertiesPredicate.Builder.properties()
                .hasProperty(LongCurtainBlock.HALF, DoubleBlockHalf.LOWER));
        registerCurtainData(datagen, ModBlocks.LARGE_CURTAINS, StatePropertiesPredicate.Builder.properties()
                .hasProperty(LargeCurtainBlock.HALF, DoubleBlockHalf.LOWER)
                .hasProperty(LargeCurtainBlock.COLUMN, LargeCurtainBlock.Column.OUTER));
        datagen.blockStates().add(ModBlocks.BENCH, provider -> BenchModels.generate(provider, ModBlocks.BENCH.get()));
        datagen.blockLoot().dropSelf(ModBlocks.BENCH);
        datagen.blockTags().add(BlockTags.MINEABLE_WITH_AXE, ModBlocks.BENCH);
        ModBlocks.CAFE_CHAIRS.forEach((color, chair) -> {
            datagen.blockStates().add(chair, provider -> {
                var model = provider.models().getExistingFile(
                        ShadowsAndPetals.asResource("block/cafe_chair/" + color.getName()));
                provider.simpleBlockWithItem(chair.get(), model);
            });
            datagen.blockLoot().dropSelf(chair);
            datagen.blockTags().add(BlockTags.MINEABLE_WITH_AXE, chair);
        });
        datagen.blockTags().add(ModTags.Blocks.WOOD_POST_HANGING_CONNECTIONS, Blocks.LANTERN);
        datagen.blockTags().add(ModTags.Blocks.WOOD_POST_HANGING_CONNECTIONS, Blocks.SOUL_LANTERN);
        datagen.blockTags().addTag(ModTags.Blocks.WOOD_POST_HANGING_CONNECTIONS, BlockTags.CEILING_HANGING_SIGNS);

        for (var block : List.of(ModBlocks.RAW_CONCRETE, ModBlocks.ISOLATED_RAW_CONCRETE)) {
            datagen.blockStates().add(block, provider -> RawConcreteModels.generate(provider,
                    block.get(), block.getId().getPath(), block == ModBlocks.ISOLATED_RAW_CONCRETE));
            datagen.blockLoot().dropSelf(block);
            datagen.blockTags().add(BlockTags.MINEABLE_WITH_PICKAXE, block);
            datagen.blockTags().add(BlockTags.NEEDS_STONE_TOOL, block);
        }
        ModBlocks.WINDOW_PANE_FAMILIES.forEach(family -> {
            datagen.blockStates().add(family.pane(), provider -> WindowPaneModels.generate(provider, family));
            datagen.blockLoot().dropSelf(family.pane());
            datagen.blockTags().add(BlockTags.MINEABLE_WITH_AXE, family.pane());
            if (!family.flammable()) {
                datagen.itemTags().add(ItemTags.NON_FLAMMABLE_WOOD, () -> family.pane().get().asItem());
            }
        });
        datagen.blockStates().add(ModBlocks.RED_LACQUERED_WINDOW_PANE, provider ->
                WindowPaneModels.generateRedLacquered(provider, ModBlocks.RED_LACQUERED_WINDOW_PANE.get()));
        datagen.blockLoot().dropSelf(ModBlocks.RED_LACQUERED_WINDOW_PANE);
        datagen.blockTags().add(BlockTags.MINEABLE_WITH_AXE, ModBlocks.RED_LACQUERED_WINDOW_PANE);
        ModBlocks.CASEMENT_WINDOW_FAMILIES.forEach(family -> {
            datagen.blockStates().add(family.window(), provider -> CasementWindowModels.generate(provider, family));
            datagen.blockLoot().dropSelf(family.window());
            datagen.blockTags().add(BlockTags.MINEABLE_WITH_AXE, family.window());
            if (!family.flammable()) {
                datagen.itemTags().add(ItemTags.NON_FLAMMABLE_WOOD, () -> family.window().get().asItem());
            }
        });
        ModBlocks.WOOD_PILLAR_FAMILIES.forEach(family -> {
            datagen.blockStates().add(family.pillar(), provider -> WoodPillarModels.generate(provider, family));
            datagen.blockLoot().dropSelf(family.pillar());
            datagen.blockTags().add(BlockTags.MINEABLE_WITH_AXE, family.pillar());
            datagen.itemTags().add(STRIPPED_WOOD_PILLARS, family.pillar().get().asItem());
            if (!family.flammable()) {
                datagen.itemTags().add(ItemTags.NON_FLAMMABLE_WOOD, () -> family.pillar().get().asItem());
            }
        });
        datagen.blockStates().add(ModBlocks.RED_LACQUERED_WOOD_PILLAR, provider ->
                WoodPillarModels.generateRedLacquered(provider, ModBlocks.RED_LACQUERED_WOOD_PILLAR.get()));
        datagen.blockLoot().dropSelf(ModBlocks.RED_LACQUERED_WOOD_PILLAR);
        datagen.blockTags().add(BlockTags.MINEABLE_WITH_AXE, ModBlocks.RED_LACQUERED_WOOD_PILLAR);

        for (TreeFamily family : ModBlocks.TREE_FAMILIES) {
            datagen.blockStates().add(family.sapling(), provider -> TreeModels.generate(provider, family));
            datagen.blockLoot().dropSelf(family.sapling());
            datagen.blockLoot().add(family.leaves(), provider ->
                    provider.dropLeaves(family.leaves().get(), family.sapling().get()));
            addTags(datagen, family.sapling(), BlockTags.SAPLINGS, ItemTags.SAPLINGS);
            addTags(datagen, family.leaves(), BlockTags.LEAVES, ItemTags.LEAVES);
            datagen.blockTags().add(BlockTags.MINEABLE_WITH_HOE, family.leaves());
            family.getLeafDecorations().forEach(block -> {
                datagen.blockTags().add(BlockTags.MINEABLE_WITH_HOE, block);
                addTags(datagen, block,
                        ModTags.Blocks.LEAF_DECORATIONS,
                        ModTags.Items.LEAF_DECORATIONS);
                if (block == family.leavesSlab()) {
                    datagen.blockLoot().add(block, provider -> provider.dropSlab(block.get()));
                } else if (block == family.leavesVerticalSlab()) {
                    datagen.blockLoot().add(block, provider -> provider.addTable(block.get(), verticalSlabLoot(block.get())));
                } else {
                    datagen.blockLoot().dropSelf(block);
                }
            });
            addTags(datagen, family.leavesSlab(), BlockTags.SLABS, ItemTags.SLABS);
            addTags(datagen, family.leavesStairs(), BlockTags.STAIRS, ItemTags.STAIRS);
        }
        datagen.blockStates().add(ModBlocks.HEDGE, HedgeModels::generateHedge);
        datagen.blockStates().add(ModBlocks.TALL_HEDGE, HedgeModels::generateTallHedge);
        datagen.blockStates().add(ModBlocks.BONSAI, BonsaiModels::generate);
        datagen.blockLoot().dropSelf(ModBlocks.BONSAI);
        datagen.blockTags().add(BlockTags.MINEABLE_WITH_PICKAXE, ModBlocks.BONSAI);
        datagen.blockStates().add(ModBlocks.SHISHI_ODOSHI, provider ->
                ShishiOdoshiModels.generate(provider, ModBlocks.SHISHI_ODOSHI.get()));
        datagen.blockStates().add(ModBlocks.SHISHI_ODOSHI_PIPE, provider ->
                ShishiOdoshiModels.generatePipe(provider, ModBlocks.SHISHI_ODOSHI_PIPE.get()));
        for (var block : List.of(ModBlocks.SHISHI_ODOSHI, ModBlocks.SHISHI_ODOSHI_PIPE)) {
            datagen.blockLoot().dropSelf(block);
            datagen.blockTags().add(BlockTags.MINEABLE_WITH_AXE, block);
        }
        datagen.blockStates().add(ModBlocks.COPPER_TEAPOT, provider ->
                CopperTeapotModels.generate(provider, ModBlocks.COPPER_TEAPOT.get()));
        datagen.blockLoot().dropSelf(ModBlocks.COPPER_TEAPOT);
        datagen.blockTags().add(BlockTags.MINEABLE_WITH_PICKAXE, ModBlocks.COPPER_TEAPOT);
        datagen.blockStates().add(ModBlocks.WOODEN_BARREL, provider ->
                WoodenBarrelModels.generate(provider, ModBlocks.WOODEN_BARREL.get()));
        datagen.blockLoot().dropSelf(ModBlocks.WOODEN_BARREL);
        datagen.blockTags().add(BlockTags.MINEABLE_WITH_AXE, ModBlocks.WOODEN_BARREL);
        datagen.blockStates().add(ModBlocks.IRORI, provider ->
                IroriModels.generateIrori(provider, ModBlocks.IRORI.get()));
        datagen.blockLoot().dropSelf(ModBlocks.IRORI);
        datagen.blockTags().add(BlockTags.MINEABLE_WITH_PICKAXE, ModBlocks.IRORI);
        datagen.blockStates().add(ModBlocks.IRORI_GRILL, provider ->
                IroriModels.generateIroriGrill(provider, ModBlocks.IRORI_GRILL.get()));
        datagen.blockLoot().add(ModBlocks.IRORI_GRILL, provider ->
                provider.addTable(ModBlocks.IRORI_GRILL.get(), provider.noDropTable()));
        datagen.blockTags().add(BlockTags.MINEABLE_WITH_PICKAXE, ModBlocks.IRORI_GRILL);
        datagen.blockStates().add(ModBlocks.IRORI_GRILL_COPPER_TEAPOT, provider ->
                CopperTeapotModels.generateOnGrill(provider, ModBlocks.IRORI_GRILL_COPPER_TEAPOT.get()));
        datagen.blockLoot().add(ModBlocks.IRORI_GRILL_COPPER_TEAPOT, provider ->
                provider.dropOther(ModBlocks.IRORI_GRILL_COPPER_TEAPOT.get(), ModBlocks.COPPER_TEAPOT.get()));
        datagen.blockTags().add(BlockTags.MINEABLE_WITH_PICKAXE, ModBlocks.IRORI_GRILL_COPPER_TEAPOT);
        datagen.blockTags().add(ModTags.Blocks.OCCUPIES_IRORI_GRILL_SURFACE, ModBlocks.IRORI_GRILL_COPPER_TEAPOT);
        datagen.blockStates().add(ModBlocks.WIND_CHIME,
                provider -> WindChimeModels.generate(provider, ModBlocks.WIND_CHIME.get()));
        datagen.blockLoot().dropSelf(ModBlocks.WIND_CHIME);
        datagen.blockTags().add(BlockTags.MINEABLE_WITH_PICKAXE, ModBlocks.WIND_CHIME);
        datagen.blockTags().add(ModTags.Blocks.WOOD_POST_HANGING_CONNECTIONS, ModBlocks.WIND_CHIME);
        datagen.blockStates().add(ModBlocks.ROCKERY,
                provider -> RockeryModels.generate(provider, ModBlocks.ROCKERY.get()));
        datagen.blockTags().add(BlockTags.MINEABLE_WITH_PICKAXE, ModBlocks.ROCKERY);
        datagen.blockLoot().add(ModBlocks.ROCKERY,
                provider -> provider.dropOther(ModBlocks.ROCKERY.get(), Blocks.STONE));
        datagen.blockStates().add(ModBlocks.SAMON,
                provider -> SamonModels.generate(provider, ModBlocks.SAMON.get()));
        datagen.blockLoot().dropSelf(ModBlocks.SAMON);
        datagen.blockTags().add(BlockTags.MINEABLE_WITH_PICKAXE, ModBlocks.SAMON);
        datagen.blockStates().add(ModBlocks.SAND_EXCAVATION, provider ->
                provider.getVariantBuilder(ModBlocks.SAND_EXCAVATION.get()).forAllStates(state -> {
                    int dusted = state.getValue(SandExcavationBlock.DUSTED);
                    return ConfiguredModel.builder()
                            .modelFile(new ModelFile.UncheckedModelFile(
                                    ResourceLocation.withDefaultNamespace("block/suspicious_sand_" + dusted)))
                            .build();
                }));
        datagen.blockLoot().add(ModBlocks.SAND_EXCAVATION,
                provider -> provider.dropOther(ModBlocks.SAND_EXCAVATION.get(), Blocks.SAND));
        datagen.blockTags().add(BlockTags.MINEABLE_WITH_SHOVEL, ModBlocks.SAND_EXCAVATION);
        datagen.blockLoot().dropSelf(ModBlocks.HEDGE);
        datagen.blockLoot().add(ModBlocks.TALL_HEDGE, provider -> provider.addTable(ModBlocks.TALL_HEDGE.get(),
                LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                        .add(LootItem.lootTableItem(ModBlocks.TALL_HEDGE.get()))
                        .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(ModBlocks.TALL_HEDGE.get())
                                .setProperties(StatePropertiesPredicate.Builder.properties()
                                        .hasProperty(TallHedgeBlock.HALF, DoubleBlockHalf.LOWER))))));
        for (var hedge : List.of(ModBlocks.HEDGE, ModBlocks.TALL_HEDGE)) {
            datagen.blockTags().add(BlockTags.MINEABLE_WITH_HOE, hedge);
            addTags(datagen, hedge,
                    ModTags.Blocks.LEAF_DECORATIONS,
                    ModTags.Items.LEAF_DECORATIONS);
        }
        for (WoodFamily family : ModBlocks.WOOD_FAMILIES) {
            datagen.blockStates().add(family.log(), provider -> {
                if (family == ModBlocks.WOOD_FAMILIES.getFirst()) {
                    WoodPostModels.generateConnections(provider);
                }
                WoodModels.generate(provider, family);
            });
            family.getBlocks().forEach(block -> {
                if (block == family.slab()) {
                    datagen.blockLoot().add(block, provider -> provider.dropSlab(block.get()));
                } else if (block == family.door()) {
                    datagen.blockLoot().add(block, provider -> provider.addTable(block.get(), doorLoot(block.get())));
                } else {
                    datagen.blockLoot().dropSelf(block);
                }
                datagen.blockTags().add(BlockTags.MINEABLE_WITH_AXE, block);
            });
            family.getLogs().forEach(log -> addTags(datagen, log, BlockTags.LOGS_THAT_BURN, ItemTags.LOGS_THAT_BURN));
            addTags(datagen, family.strippedLog(), Tags.Blocks.STRIPPED_LOGS, Tags.Items.STRIPPED_LOGS);
            addTags(datagen, family.strippedWood(), Tags.Blocks.STRIPPED_WOODS, Tags.Items.STRIPPED_WOODS);
            addTags(datagen, family.planks(), BlockTags.PLANKS, ItemTags.PLANKS);
            addTags(datagen, family.slab(), BlockTags.WOODEN_SLABS, ItemTags.WOODEN_SLABS);
            addTags(datagen, family.stairs(), BlockTags.WOODEN_STAIRS, ItemTags.WOODEN_STAIRS);
            addTags(datagen, family.fence(), BlockTags.WOODEN_FENCES, ItemTags.WOODEN_FENCES);
            addTags(datagen, family.fenceGate(), BlockTags.FENCE_GATES, ItemTags.FENCE_GATES);
            addTags(datagen, family.fenceGate(), Tags.Blocks.FENCE_GATES_WOODEN, Tags.Items.FENCE_GATES_WOODEN);
            addTags(datagen, family.pressurePlate(), BlockTags.WOODEN_PRESSURE_PLATES, ItemTags.WOODEN_PRESSURE_PLATES);
            addTags(datagen, family.button(), BlockTags.WOODEN_BUTTONS, ItemTags.WOODEN_BUTTONS);
            addTags(datagen, family.door(), BlockTags.WOODEN_DOORS, ItemTags.WOODEN_DOORS);
        }
        ModBlocks.ROOF_TILE_FAMILIES.forEach(family -> {
            datagen.blockStates().add(family.block(), provider -> RoofTileModels.generate(provider, family));
            family.getBlocks().forEach(block -> {
                if (block == family.slab()) {
                    datagen.blockLoot().add(block, provider -> provider.dropSlab(block.get()));
                } else if (block == family.verticalSlab()) {
                    datagen.blockLoot().add(block, provider -> provider.addTable(block.get(), verticalSlabLoot(block.get())));
                } else {
                    datagen.blockLoot().dropSelf(block);
                }
                datagen.blockTags().add(BlockTags.MINEABLE_WITH_PICKAXE, block);
                TagKey<Item> dyedColor = family.color().getDyedTag();
                addTags(datagen, block, TagKey.create(Registries.BLOCK, dyedColor.location()), dyedColor);
                addTags(datagen, block, Tags.Blocks.DYED, Tags.Items.DYED);
            });
            addTags(datagen, family.stairs(), BlockTags.STAIRS, ItemTags.STAIRS);
            addTags(datagen, family.slab(), BlockTags.SLABS, ItemTags.SLABS);
        });
        for (var block : List.of(ModBlocks.TATAMI, ModBlocks.SUN_DRIED_TATAMI)) {
            datagen.blockStates().add(block, provider -> TatamiModels.generate(provider, block.get()));
            datagen.blockLoot().add(block, provider -> provider.dropSlab(block.get()));
            datagen.blockTags().add(BlockTags.MINEABLE_WITH_AXE, block);
            addTags(datagen, block, BlockTags.SLABS, ItemTags.SLABS);
        }
        ModBlocks.BALE_FAMILIES.forEach(family -> {
            datagen.blockStates().add(family.block(), provider -> BaleModels.generate(provider, family));
            family.getBlocks().forEach(block -> {
                if (block == family.slab()) {
                    datagen.blockLoot().add(block, provider -> provider.dropSlab(block.get()));
                } else if (block == family.verticalSlab()) {
                    datagen.blockLoot().add(block, provider -> provider.addTable(block.get(), verticalSlabLoot(block.get())));
                } else {
                    datagen.blockLoot().dropSelf(block);
                }
                datagen.blockTags().add(BlockTags.MINEABLE_WITH_HOE, block);
            });
            addTags(datagen, family.slab(), BlockTags.SLABS, ItemTags.SLABS);
            addTags(datagen, family.stairs(), BlockTags.STAIRS, ItemTags.STAIRS);
        });
        ModBlocks.PLASTER_FAMILIES.forEach(family -> {
            datagen.blockStates().add(family.block(), provider -> PlasterModels.generate(provider, family));
            family.getBlocks().forEach(block -> {
                if (block == family.slab()) {
                    datagen.blockLoot().add(block, provider -> provider.dropSlab(block.get()));
                } else if (block == family.loophole()) {
                    datagen.blockLoot().add(block, provider -> provider.addTable(block.get(), loopholeLoot(block.get())));
                } else {
                    datagen.blockLoot().dropSelf(block);
                }
                datagen.blockTags().add(BlockTags.MINEABLE_WITH_PICKAXE, block);
                TagKey<Item> dyedColor = family.color().getDyedTag();
                addTags(datagen, block, TagKey.create(Registries.BLOCK, dyedColor.location()), dyedColor);
                addTags(datagen, block, Tags.Blocks.DYED, Tags.Items.DYED);
            });
            addTags(datagen, family.stairs(), BlockTags.STAIRS, ItemTags.STAIRS);
            addTags(datagen, family.slab(), BlockTags.SLABS, ItemTags.SLABS);
            addTags(datagen, family.wall(), BlockTags.WALLS, ItemTags.WALLS);
        });
        for (DeferredBlock<? extends Block> lamp : ModBlocks.LAMPS) {
            datagen.blockTags().add(BlockTags.MINEABLE_WITH_PICKAXE, lamp);
            datagen.blockTags().add(BlockTags.MINEABLE_WITH_AXE, lamp);
        }
        datagen.blockLoot().dropSelf(ModBlocks.BEDROOM_LAMP);
        datagen.blockLoot().dropSelf(ModBlocks.DESK_LAMP);
        datagen.blockLoot().dropSelf(ModBlocks.WALL_LAMP);
        datagen.blockLoot().dropSelf(ModBlocks.EMERGENCY_LAMP);
        datagen.blockLoot().dropSelf(ModBlocks.RECESSED_LAMP);
        datagen.blockLoot().add(ModBlocks.RECESSED_LAMP_COMPOSITE, provider -> provider.addTable(
                ModBlocks.RECESSED_LAMP_COMPOSITE.get(), LootTable.lootTable()));
        datagen.blockStates().add(ModBlocks.BEDROOM_LAMP, provider ->
                LampModels.generate(provider, ModBlocks.BEDROOM_LAMP.get(), "bedroom_lamp"));
        datagen.blockStates().add(ModBlocks.DESK_LAMP, provider ->
                LampModels.generate(provider, ModBlocks.DESK_LAMP.get(), "desk_lamp"));
        datagen.blockStates().add(ModBlocks.WALL_LAMP, provider ->
                LampModels.generate(provider, ModBlocks.WALL_LAMP.get(), "wall_lamp"));
        datagen.blockStates().add(ModBlocks.EMERGENCY_LAMP, provider ->
                LampModels.generate(provider, ModBlocks.EMERGENCY_LAMP.get(), "emergency_lamp"));
        datagen.blockStates().add(ModBlocks.RECESSED_LAMP, provider ->
                LampModels.generateRecessed(provider, ModBlocks.RECESSED_LAMP.get(), false));
        datagen.blockStates().add(ModBlocks.RECESSED_LAMP_COMPOSITE, provider ->
                LampModels.generateRecessed(provider, ModBlocks.RECESSED_LAMP_COMPOSITE.get(), true));
        ModBlocks.METAL_BLOCKS.forEach(block -> {
            boolean ore = block == ModBlocks.BAUXITE_ORE || block == ModBlocks.DEEPSLATE_BAUXITE_ORE;
            datagen.blockStates().add(block, provider1 -> provider1.simpleBlockWithItem(block.get(),
                    provider1.models().cubeAll(block.getId().getPath(), ShadowsAndPetals.asResource(
                            "block/" + (ore ? "bauxite_ore/" : "") + block.getId().getPath()))));
            datagen.blockTags().add(BlockTags.MINEABLE_WITH_PICKAXE, block);
            datagen.blockTags().add(ore ? BlockTags.NEEDS_IRON_TOOL : BlockTags.NEEDS_STONE_TOOL, block);
            if (ore) {
                datagen.blockLoot().add(block,
                        provider1 -> provider1.dropOre(block.get(), ModItems.RAW_BAUXITE.get()));
                datagen.blockTags().add(Tags.Blocks.ORE_RATES_SINGULAR, block);
            } else {
                datagen.blockLoot().dropSelf(block);
            }
        });
        customBlockTag(datagen, ModTags.Blocks.ORES_BAUXITE, Tags.Blocks.ORES,
                List.of(ModBlocks.BAUXITE_ORE, ModBlocks.DEEPSLATE_BAUXITE_ORE));
        customBlockTag(datagen, ModTags.Blocks.STORAGE_BLOCKS_RAW_BAUXITE, Tags.Blocks.STORAGE_BLOCKS,
                List.of(ModBlocks.RAW_BAUXITE_BLOCK));
        customBlockTag(datagen, ModTags.Blocks.STORAGE_BLOCKS_ALUMINUM, Tags.Blocks.STORAGE_BLOCKS,
                List.of(ModBlocks.ALUMINUM_BLOCK));
        datagen.blockTags().add(Tags.Blocks.ORES_IN_GROUND_STONE, ModBlocks.BAUXITE_ORE);
        datagen.blockTags().add(Tags.Blocks.ORES_IN_GROUND_DEEPSLATE, ModBlocks.DEEPSLATE_BAUXITE_ORE);
        ModBlocks.INGOT_PILES.forEach(pile -> {
            datagen.blockStates().add(pile, provider1 -> IngotPileModels.generate(provider1, pile.get()));
            datagen.blockTags().add(BlockTags.MINEABLE_WITH_PICKAXE, pile);
            datagen.blockLoot().add(pile, provider1 -> provider1.dropSlab(pile.get()));
        });
        datagen.blockStates().add(ModBlocks.ORANGE_TREE,
                provider -> OrangeTreeModels.generate(provider, ModBlocks.ORANGE_TREE.get()));
        datagen.blockLoot().add(ModBlocks.ORANGE_TREE, provider -> provider.addTable(
                ModBlocks.ORANGE_TREE.get(),
                LootTable.lootTable().withPool(LootPool.lootPool()
                        .setRolls(ConstantValue.exactly(1.0F))
                        .add(LootItem.lootTableItem(ModItems.ORANGE_SEED.get())))));
    }

    private static void customBlockTag(DatagenRegistries datagen, TagKey<Block> tag, TagKey<Block> parent,
                                       List<? extends DeferredBlock<? extends Block>> blocks) {
        blocks.forEach(block -> datagen.blockTags().add(tag, block));
        datagen.blockTags().addTag(parent, tag);
    }

    private static LootTable.Builder doorLoot(Block block) {
        return LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                .add(LootItem.lootTableItem(block)
                        .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                                .setProperties(StatePropertiesPredicate.Builder.properties()
                                        .hasProperty(DoorBlock.HALF, DoubleBlockHalf.LOWER)))
                        .apply(ApplyExplosionDecay.explosionDecay())));
    }

    private static LootTable.Builder loopholeLoot(Block block) {
        return LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                .add(LootItem.lootTableItem(block)
                        .apply(SetItemCountFunction.setCount(ConstantValue.exactly(2))
                                .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                                        .setProperties(StatePropertiesPredicate.Builder.properties()
                                                .hasProperty(PlasterLoopholeBlock.THICK, true))))
                        .apply(ApplyExplosionDecay.explosionDecay())));
    }

    private static LootTable.Builder verticalSlabLoot(Block block) {
        return LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                .add(LootItem.lootTableItem(block)
                        .apply(SetItemCountFunction.setCount(ConstantValue.exactly(2))
                                .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(block)
                                        .setProperties(StatePropertiesPredicate.Builder.properties()
                                                .hasProperty(VerticalSlabBlock.TYPE, VerticalSlabBlock.VerticalSlabType.DOUBLE))))
                        .apply(ApplyExplosionDecay.explosionDecay())));
    }

    private static <T extends AbstractCurtainBlock> void registerCurtainData(
            DatagenRegistries datagen,
            Map<DyeColor, DeferredBlock<T>> curtains,
            @Nullable StatePropertiesPredicate.Builder lootCondition
    ) {
        curtains.forEach((color, curtain) -> {
            datagen.blockStates().add(curtain, provider -> CurtainModels.generate(provider, curtain.get()));
            if (lootCondition == null) {
                datagen.blockLoot().dropSelf(curtain);
            } else {
                datagen.blockLoot().add(curtain, provider -> provider.addTable(curtain.get(),
                        LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1))
                                .add(LootItem.lootTableItem(curtain.get())
                                        .when(LootItemBlockStatePropertyCondition.hasBlockStateProperties(curtain.get())
                                                .setProperties(lootCondition))
                                        .apply(ApplyExplosionDecay.explosionDecay())))));
            }
            datagen.blockTags().add(BlockTags.WOOL, curtain);
            datagen.blockTags().add(BlockTags.MINEABLE_WITH_AXE, curtain);
            TagKey<Item> dyedColor = color.getDyedTag();
            addTags(datagen, curtain, TagKey.create(Registries.BLOCK, dyedColor.location()), dyedColor);
            addTags(datagen, curtain, Tags.Blocks.DYED, Tags.Items.DYED);
        });
    }

    private static void addTags(DatagenRegistries datagen, DeferredBlock<? extends Block> block,
                                TagKey<Block> blockTag, TagKey<Item> itemTag) {
        datagen.blockTags().add(blockTag, block);
        datagen.itemTags().add(itemTag, () -> block.get().asItem());
    }

}
