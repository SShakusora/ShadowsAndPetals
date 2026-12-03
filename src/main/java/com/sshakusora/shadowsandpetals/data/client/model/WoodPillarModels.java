package com.sshakusora.shadowsandpetals.data.client.model;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.WoodPillarBlock;
import com.sshakusora.shadowsandpetals.common.block.family.WoodPillarFamily;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.client.model.generators.loaders.ObjModelBuilder;

public final class WoodPillarModels {
    private WoodPillarModels() {
    }

    public static void generate(BlockStateProvider provider, WoodPillarFamily family) {
        var side = provider.blockTexture(family.strippedLog().get());
        var model = provider.models().withExistingParent(family.pillar().getId().getPath(),
                        ShadowsAndPetals.asResource("block/template/wood_pillar"))
                .texture("side", side).texture("top", side.withSuffix("_top")).texture("particle", side)
                .customLoader(ObjModelBuilder::begin)
                .modelLocation(ShadowsAndPetals.asResource("models/block/wood_pillar/stripped_wood_pillar.obj"))
                .flipV(true).end();
        generateStates(provider, family.pillar().get(), model);
    }

    public static void generateRedLacquered(BlockStateProvider provider, WoodPillarBlock block) {
        generateStates(provider, block, provider.models().getExistingFile(
                ShadowsAndPetals.asResource("block/wood_pillar/red_lacquered_wood_pillar")));
    }

    private static void generateStates(BlockStateProvider provider, WoodPillarBlock block, ModelFile model) {
        provider.getVariantBuilder(block).forAllStatesExcept(state -> {
            Direction.Axis axis = state.getValue(WoodPillarBlock.AXIS);
            return ConfiguredModel.builder().modelFile(model)
                    .rotationX(axis == Direction.Axis.Y ? 0 : 90)
                    .rotationY(axis == Direction.Axis.X ? 90 : 0)
                    .uvLock(true)
                    .build();
        }, WoodPillarBlock.WATERLOGGED);
        provider.simpleBlockItem(block, model);
    }
}
