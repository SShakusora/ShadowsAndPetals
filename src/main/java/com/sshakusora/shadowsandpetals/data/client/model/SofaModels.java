package com.sshakusora.shadowsandpetals.data.client.model;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.seat.sofa.SofaBlock;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;

public final class SofaModels {
    private SofaModels() {
    }

    public static void generate(BlockStateProvider provider, SofaBlock block) {
        String color = block.getColor().getName();
        provider.getVariantBuilder(block).forAllStatesExcept(state -> {
            SofaBlock.SofaShape shape = state.getValue(SofaBlock.SHAPE);
            String suffix = shape.modelSuffix().isEmpty() ? "" : "_" + shape.modelSuffix();
            return ConfiguredModel.builder()
                    .modelFile(provider.models().getExistingFile(
                            ShadowsAndPetals.asResource("block/sofa/" + color + suffix)))
                    .rotationY(Math.floorMod(shape.modelRotationDegrees(state.getValue(SofaBlock.FACING)), 360))
                    .build();
        }, SofaBlock.WATERLOGGED);
        provider.simpleBlockItem(block, provider.models().getExistingFile(
                ShadowsAndPetals.asResource("block/sofa/" + color)));
    }
}
