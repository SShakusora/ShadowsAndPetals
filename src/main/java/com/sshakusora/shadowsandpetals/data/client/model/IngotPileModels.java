package com.sshakusora.shadowsandpetals.data.client.model;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.IngotPileBlock;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;

public final class IngotPileModels {
    private IngotPileModels() {
    }

    public static void generate(BlockStateProvider provider, IngotPileBlock block) {
        String name = BuiltInRegistries.BLOCK.getKey(block).getPath();
        String metal = name.substring(0, name.length() - "_ingot_pile".length());
        var bottom = provider.models().getExistingFile(ShadowsAndPetals.asResource("block/ingot_pile/" + metal + "_bottom"));
        var full = provider.models().getExistingFile(ShadowsAndPetals.asResource("block/ingot_pile/" + metal + "_double"));
        provider.getVariantBuilder(block).forAllStatesExcept(state -> ConfiguredModel.builder()
                .modelFile(state.getValue(IngotPileBlock.TYPE) == SlabType.DOUBLE ? full : bottom)
                .rotationY(state.getValue(IngotPileBlock.HORIZONTAL_AXIS) == Direction.Axis.Z ? 90 : 0)
                .build(), IngotPileBlock.WATERLOGGED);
        provider.simpleBlockItem(block, bottom);
    }
}
