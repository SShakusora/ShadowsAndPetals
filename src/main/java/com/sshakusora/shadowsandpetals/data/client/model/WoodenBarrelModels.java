package com.sshakusora.shadowsandpetals.data.client.model;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.WoodenBarrelBlock;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;

public final class WoodenBarrelModels {
    private WoodenBarrelModels() {
    }

    public static void generate(BlockStateProvider provider, WoodenBarrelBlock block) {
        var model = provider.models().getExistingFile(ShadowsAndPetals.asResource("block/wooden_barrel/wooden_barrel"));
        provider.getVariantBuilder(block).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(model)
                .rotationY(state.getValue(WoodenBarrelBlock.AXIS) == Direction.Axis.X ? 90 : 0)
                .build());
    }
}
