package com.sshakusora.shadowsandpetals.data.common;

import com.sshakusora.registration.datagen.DatagenRegistries;
import com.sshakusora.shadowsandpetals.common.block.family.TreeFamily;
import com.sshakusora.shadowsandpetals.common.block.family.WoodFamily;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.registries.DeferredBlock;

public final class ModBlockData {
    private ModBlockData() {
    }

    public static void register(DatagenRegistries datagen) {
        for (TreeFamily family : ModBlocks.TREE_FAMILIES) {
            datagen.blockStates().add(family.sapling(), provider -> generateTreeModels(provider, family));
            datagen.blockLoot().dropSelf(family.sapling());
            datagen.blockLoot().add(family.leaves(), provider ->
                    provider.dropLeaves(family.leaves().get(), family.sapling().get()));
            addTags(datagen, family.sapling(), BlockTags.SAPLINGS, ItemTags.SAPLINGS);
            addTags(datagen, family.leaves(), BlockTags.LEAVES, ItemTags.LEAVES);
            datagen.blockTags().add(BlockTags.MINEABLE_WITH_HOE, family.leaves());
        }
        for (WoodFamily family : ModBlocks.WOOD_FAMILIES) {
            datagen.blockStates().add(family.log(), provider -> generateWoodModels(provider, family));
            family.getBlocks().forEach(block -> {
                if (block == family.slab()) {
                    datagen.blockLoot().add(block, provider -> provider.dropSlab(block.get()));
                } else {
                    datagen.blockLoot().dropSelf(block);
                }
                datagen.blockTags().add(BlockTags.MINEABLE_WITH_AXE, block);
            });
            family.getLogs().forEach(log -> addTags(datagen, log, BlockTags.LOGS_THAT_BURN, ItemTags.LOGS_THAT_BURN));
            addTags(datagen, family.planks(), BlockTags.PLANKS, ItemTags.PLANKS);
            addTags(datagen, family.slab(), BlockTags.WOODEN_SLABS, ItemTags.WOODEN_SLABS);
            addTags(datagen, family.stairs(), BlockTags.WOODEN_STAIRS, ItemTags.WOODEN_STAIRS);
            addTags(datagen, family.fence(), BlockTags.WOODEN_FENCES, ItemTags.WOODEN_FENCES);
            addTags(datagen, family.fenceGate(), BlockTags.FENCE_GATES, ItemTags.FENCE_GATES);
            addTags(datagen, family.pressurePlate(), BlockTags.WOODEN_PRESSURE_PLATES, ItemTags.WOODEN_PRESSURE_PLATES);
            addTags(datagen, family.button(), BlockTags.WOODEN_BUTTONS, ItemTags.WOODEN_BUTTONS);
        }
    }

    private static void generateTreeModels(BlockStateProvider provider, TreeFamily family) {
        ResourceLocation saplingTexture = provider.blockTexture(family.sapling().get());
        provider.simpleBlock(family.sapling().get(), provider.models()
                .cross(family.name() + "_sapling", saplingTexture).renderType("cutout"));
        provider.itemModels().withExistingParent(family.name() + "_sapling", "minecraft:item/generated")
                .texture("layer0", saplingTexture);

        ConfiguredModel[] variants = new ConfiguredModel[4];
        ModelFile firstModel = null;
        for (int i = 0; i < variants.length; i++) {
            // The vanilla leaves parent adds a tint index; these textures already contain their colors.
            ModelFile model = provider.models().cubeAll(family.name() + "_leaves_" + i,
                            provider.blockTexture(family.leaves().get()).withSuffix("_" + i))
                    .renderType("cutout_mipped");
            variants[i] = new ConfiguredModel(model);
            if (i == 0) {
                firstModel = model;
            }
        }
        provider.getVariantBuilder(family.leaves().get()).partialState()
                .with(LeavesBlock.PERSISTENT, false).addModels(variants)
                .partialState().with(LeavesBlock.PERSISTENT, true).modelForState()
                .modelFile(firstModel).addModel();
        provider.simpleBlockItem(family.leaves().get(), firstModel);
    }

    private static void addTags(DatagenRegistries datagen, DeferredBlock<? extends Block> block,
                                TagKey<Block> blockTag, TagKey<Item> itemTag) {
        datagen.blockTags().add(blockTag, block);
        datagen.itemTags().add(itemTag, () -> block.get().asItem());
    }

    private static void generateWoodModels(BlockStateProvider provider, WoodFamily family) {
        ResourceLocation bark = provider.blockTexture(family.log().get());
        ResourceLocation strippedBark = provider.blockTexture(family.strippedLog().get());
        ResourceLocation planks = provider.blockTexture(family.planks().get());
        provider.logBlock(family.log().get());
        provider.logBlock(family.strippedLog().get());
        provider.axisBlock(family.wood().get(), bark, bark);
        provider.axisBlock(family.strippedWood().get(), strippedBark, strippedBark);
        provider.simpleBlock(family.planks().get());
        provider.slabBlock(family.slab().get(), family.planks().getId().withPrefix("block/"), planks);
        provider.stairsBlock(family.stairs().get(), planks);
        provider.fenceBlock(family.fence().get(), planks);
        provider.fenceGateBlock(family.fenceGate().get(), planks);
        provider.pressurePlateBlock(family.pressurePlate().get(), planks);
        provider.buttonBlock(family.button().get(), planks);

        family.getBlocks().forEach(block -> {
            String name = block.getId().getPath();
            if (block == family.fence()) {
                provider.simpleBlockItem(block.get(), provider.models().fenceInventory(name + "_inventory", planks));
            } else if (block == family.button()) {
                provider.simpleBlockItem(block.get(), provider.models().buttonInventory(name + "_inventory", planks));
            } else {
                provider.simpleBlockItem(block.get(), provider.models().getExistingFile(block.getId().withPrefix("block/")));
            }
        });
    }
}
