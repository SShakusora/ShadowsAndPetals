package com.sshakusora.shadowsandpetals.data.client.model;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.casementwindow.CasementWindowBlock;
import com.sshakusora.shadowsandpetals.common.block.family.CasementWindowFamily;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;

public final class CasementWindowModels {
    private CasementWindowModels() {
    }

    public static void generate(BlockStateProvider provider, CasementWindowFamily family) {
        var block = family.window().get();
        provider.getVariantBuilder(block).forAllStatesExcept(state -> {
            String side = state.getValue(CasementWindowBlock.SIDE).getSerializedName();
            int rotation = switch (state.getValue(CasementWindowBlock.FACING)) {
                case NORTH -> 0;
                case EAST -> 90;
                case SOUTH -> 180;
                case WEST -> 270;
                default -> throw new IllegalStateException("Non-horizontal window facing");
            };
            return ConfiguredModel.builder().modelFile(provider.models().getExistingFile(
                            ShadowsAndPetals.asResource("block/casement_window/" + family.name() + "_" + side)))
                    .rotationY(rotation).build();
        }, CasementWindowBlock.WATERLOGGED, CasementWindowBlock.ANIMATING);
        provider.simpleBlockItem(block, provider.models().getExistingFile(
                ShadowsAndPetals.asResource("block/casement_window/" + family.name() + "_left")));
    }
}
