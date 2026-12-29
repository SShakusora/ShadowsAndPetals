package com.sshakusora.shadowsandpetals.data.client.model;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.seat.BenchBlock;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;

import java.util.EnumMap;
import java.util.Map;

public final class BenchModels {
    private BenchModels() {
    }

    public static void generate(BlockStateProvider provider, BenchBlock block) {
        Map<BenchBlock.BenchShape, ModelFile> models = new EnumMap<>(BenchBlock.BenchShape.class);
        for (BenchBlock.BenchShape shape : BenchBlock.BenchShape.values()) {
            String modelName = shape.getSerializedName();
            ModelFile model = new ModelFile.UncheckedModelFile(ShadowsAndPetals.asResource("block/bench/" + modelName));
            models.put(shape, model);
        }

        provider.getVariantBuilder(block).forAllStatesExcept(state -> {
            BenchBlock.BenchShape shape = state.getValue(BenchBlock.SHAPE);
            int rotation = switch (state.getValue(BenchBlock.FACING)) {
                case NORTH -> 0;
                case EAST -> 90;
                case SOUTH -> 180;
                case WEST -> 270;
                default -> throw new IllegalArgumentException("Bench facing must be horizontal");
            };
            return ConfiguredModel.builder()
                    .modelFile(models.get(shape))
                    .rotationY(rotation)
                    .build();
        }, BenchBlock.WATERLOGGED);
        provider.simpleBlockItem(block, models.get(BenchBlock.BenchShape.SINGLE));
    }
}
