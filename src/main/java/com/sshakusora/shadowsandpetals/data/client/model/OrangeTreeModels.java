package com.sshakusora.shadowsandpetals.data.client.model;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.OrangeTreeBlock;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;

public final class OrangeTreeModels {
    private OrangeTreeModels() {
    }

    public static void generate(BlockStateProvider provider, OrangeTreeBlock block) {
        provider.getVariantBuilder(block).forAllStates(state -> {
            int age = state.getValue(OrangeTreeBlock.AGE);
            String modelName = age < OrangeTreeBlock.DOUBLE_HEIGHT_AGE
                    ? "tree_" + age
                    : "tree_" + age + "_" + state.getValue(OrangeTreeBlock.HALF).getSerializedName();
            int rotation = switch (state.getValue(OrangeTreeBlock.FACING)) {
                case EAST -> 90;
                case SOUTH -> 180;
                case WEST -> 270;
                default -> 0;
            };
            return ConfiguredModel.builder()
                    .modelFile(provider.models().getExistingFile(
                            ShadowsAndPetals.asResource("block/orange/" + modelName)))
                    .rotationY(rotation)
                    .build();
        });
    }
}
