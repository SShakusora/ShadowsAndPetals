package com.sshakusora.shadowsandpetals.data.client.model;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.TatamiSlabBlock;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;

public final class TatamiModels {
    private TatamiModels() {
    }

    public static void generate(BlockStateProvider generator, TatamiSlabBlock block) {
        String name = BuiltInRegistries.BLOCK.getKey(block).getPath();
        String modelPath = "block/tatami/" + name;
        var baseModelLocation = ShadowsAndPetals.asResource(modelPath + "_bottom");
        ModelFile bottom = generator.models().getExistingFile(baseModelLocation);
        ModelFile top = generator.models().getExistingFile(ShadowsAndPetals.asResource(modelPath + "_top"));
        ModelFile full = generator.models().getExistingFile(ShadowsAndPetals.asResource(modelPath + "_double"));

        generator.getVariantBuilder(block).forAllStatesExcept(state -> {
            SlabType type = state.getValue(TatamiSlabBlock.TYPE);
            ModelFile model = switch (type) {
                case BOTTOM -> bottom;
                case TOP -> top;
                case DOUBLE -> full;
            };
            return ConfiguredModel.builder().modelFile(model)
                    .rotationY(facingRotation(state.getValue(TatamiSlabBlock.FACING)))
                    .build();
        }, TatamiSlabBlock.WATERLOGGED);
        generator.simpleBlockItem(block, bottom);
    }

    private static int facingRotation(Direction facing) {
        return switch (facing) {
            case NORTH -> 0;
            case EAST -> 90;
            case SOUTH -> 180;
            case WEST -> 270;
            default -> throw new IllegalArgumentException("Tatami facing must be horizontal: " + facing);
        };
    }
}
