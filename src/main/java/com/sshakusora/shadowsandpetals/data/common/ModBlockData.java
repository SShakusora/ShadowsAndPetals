package com.sshakusora.shadowsandpetals.data.common;

import com.sshakusora.registration.datagen.DatagenRegistries;
import com.sshakusora.shadowsandpetals.common.block.WoodFamily;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.registries.DeferredBlock;

public final class ModBlockData {
    private ModBlockData() {
    }

    public static void register(DatagenRegistries datagen) {
        for (WoodFamily family : ModBlocks.WOOD_FAMILIES) {
            datagen.blockStates().add(family.log(), provider -> generateModels(provider, family));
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

    private static void addTags(DatagenRegistries datagen, DeferredBlock<? extends Block> block,
                                TagKey<Block> blockTag, TagKey<Item> itemTag) {
        datagen.blockTags().add(blockTag, block);
        datagen.itemTags().add(itemTag, () -> block.get().asItem());
    }

    private static void generateModels(BlockStateProvider provider, WoodFamily family) {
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
