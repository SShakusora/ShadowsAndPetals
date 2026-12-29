package com.sshakusora.shadowsandpetals.data.client.model;

import com.sshakusora.shadowsandpetals.common.block.family.TreeFamily;
import net.minecraft.world.level.block.LeavesBlock;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;

public final class TreeModels {
    private TreeModels() {
    }

    public static void generate(BlockStateProvider provider, TreeFamily family) {
        var saplingTexture = provider.blockTexture(family.sapling().get());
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
        LeafDecorationModels.generate(provider, family);
    }
}
