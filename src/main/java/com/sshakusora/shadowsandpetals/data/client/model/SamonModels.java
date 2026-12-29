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
        provider.getVariantBuilder(block).forAllStates(state -> {
            SamonBlock.Shape shape = state.getValue(SamonBlock.SHAPE);
            return ConfiguredModel.builder()
                    .modelFile(shape.isCorner() ? corner : straight)
                    .rotationY(shape.rotationY())
                    .build();
        });
        provider.simpleBlockItem(block, straight);
    }
}
