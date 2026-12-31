package com.sshakusora.shadowsandpetals.data.client.model;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.SamonBlock;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;

public final class SamonModels {
    private SamonModels() {
    }

    public static void generate(BlockStateProvider provider, SamonBlock block) {
        ModelFile straight = provider.models().getExistingFile(ShadowsAndPetals.asResource("block/samon/straight"));
        ModelFile corner = provider.models().getExistingFile(ShadowsAndPetals.asResource("block/samon/corner"));
        ModelFile plain = provider.models().getExistingFile(ShadowsAndPetals.asResource("block/samon/plain"));
        provider.getVariantBuilder(block).forAllStates(state -> {
            SamonBlock.Shape shape = state.getValue(SamonBlock.SHAPE);
            ModelFile model = switch (shape) {
                case PLAIN -> plain;
                case CORNER_NORTH, CORNER_EAST, CORNER_SOUTH, CORNER_WEST -> corner;
                case STRAIGHT_X, STRAIGHT_Z -> straight;
            };
            return ConfiguredModel.builder()
                    .modelFile(model)
                    .rotationY(shape.rotationY())
                    .build();
        });
        provider.simpleBlockItem(block, straight);
    }
}
