package com.sshakusora.shadowsandpetals.data.client.model;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.shishiodoshi.ShishiOdoshiBlock;
import com.sshakusora.shadowsandpetals.common.block.shishiodoshi.ShishiOdoshiPipeBlock;
import com.sshakusora.shadowsandpetals.common.block.shishiodoshi.ShishiOdoshiPipeBlock.PipeLength;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;

public final class ShishiOdoshiModels {
    private ShishiOdoshiModels() {
    }

    public static void generate(BlockStateProvider provider, ShishiOdoshiBlock block) {
        ModelFile model = provider.models().getExistingFile(ShadowsAndPetals.asResource("block/shishi_odoshi/block"));
        provider.getVariantBuilder(block).forAllStatesExcept(state -> ConfiguredModel.builder()
                .modelFile(model)
                .rotationY(rotation(state.getValue(ShishiOdoshiBlock.FACING)))
                .build(), ShishiOdoshiBlock.WATERLOGGED);
    }

    public static void generatePipe(BlockStateProvider provider, ShishiOdoshiPipeBlock block) {
        provider.getVariantBuilder(block).forAllStatesExcept(state -> ConfiguredModel.builder()
                .modelFile(pipeModel(provider, state.getValue(ShishiOdoshiPipeBlock.LENGTH)))
                .rotationY(rotation(state.getValue(ShishiOdoshiPipeBlock.FACING)))
                .build(), ShishiOdoshiPipeBlock.WATERLOGGED);
        provider.simpleBlockItem(block, pipeModel(provider, PipeLength.LONG));
    }

    private static ModelFile pipeModel(BlockStateProvider provider, PipeLength length) {
        return provider.models().getExistingFile(
                ShadowsAndPetals.asResource("block/shishi_odoshi/pipe/" + length.getSerializedName()));
    }

    private static int rotation(Direction facing) {
        return ((int) facing.toYRot() + 180) % 360;
    }
}
