package com.sshakusora.shadowsandpetals.data.client.model;

import com.sshakusora.shadowsandpetals.common.block.family.WoodFamily;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;

public final class WoodModels {
    private WoodModels() {
    }

    public static void generate(BlockStateProvider provider, WoodFamily family) {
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
        WoodPostModels.generate(provider, family);
        DoorModels.generate(provider, family);

        family.getBlocks().stream()
                .filter(block -> !family.getPosts().contains(block) && block != family.door()).forEach(block -> {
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
