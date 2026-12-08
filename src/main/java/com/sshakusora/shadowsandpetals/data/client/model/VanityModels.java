package com.sshakusora.shadowsandpetals.data.client.model;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.family.VanityFamily;
import com.sshakusora.shadowsandpetals.common.block.vanity.VanityBlock;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;

public final class VanityModels {
    private VanityModels() {
    }

    public static void generate(BlockStateProvider provider, VanityFamily family) {
        provider.getVariantBuilder(family.vanity().get()).forAllStatesExcept(state -> {
            String half = state.getValue(VanityBlock.HALF) == DoubleBlockHalf.LOWER ? "lower" : "upper";
            int rotation = switch (state.getValue(VanityBlock.FACING)) {
                case NORTH -> 0;
                case EAST -> 90;
                case SOUTH -> 180;
                case WEST -> 270;
                default -> throw new IllegalStateException("Non-horizontal vanity");
            };
            return ConfiguredModel.builder().modelFile(provider.models().getExistingFile(
                            ShadowsAndPetals.asResource("block/vanity/" + family.name() + "_" + half)))
                    .rotationY(rotation).build();
        }, VanityBlock.WATERLOGGED);
        provider.simpleBlockItem(family.vanity().get(), provider.models().getExistingFile(
                ShadowsAndPetals.asResource("item/vanity/" + family.name())));
    }
}
