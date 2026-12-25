package com.sshakusora.shadowsandpetals.data.client.model;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.family.PlasterFamily;
import com.sshakusora.shadowsandpetals.common.block.plaster.PlasterBlock;
import com.sshakusora.shadowsandpetals.common.block.plaster.PlasterSlabBlock;
import com.sshakusora.shadowsandpetals.common.block.plaster.PlasterStairBlock;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;

public final class PlasterModels {
    private PlasterModels() {
    }

    public static void generate(BlockStateProvider provider, PlasterFamily family) {
        String name = family.block().getId().getPath();
        String stairsName = family.stairs().getId().getPath();
        String slabName = family.slab().getId().getPath();
        ModelFile[] cubes = new ModelFile[2];
        ModelFile[][] stairs = new ModelFile[2][3];
        ModelFile[][] slabs = new ModelFile[2][2];
        for (int i = 0; i < 2; i++) {
            String suffix = i == 0 ? "" : "_cracked";
            ResourceLocation texture = ShadowsAndPetals.asResource("block/plaster/" + family.color().getName()
                    + (i == 0 ? "" : "_crack"));
            cubes[i] = provider.models().cubeAll(name + suffix, texture);
            stairs[i][0] = provider.models().stairs(stairsName + suffix, texture, texture, texture);
            stairs[i][1] = provider.models().stairsInner(stairsName + suffix + "_inner", texture, texture, texture);
            stairs[i][2] = provider.models().stairsOuter(stairsName + suffix + "_outer", texture, texture, texture);
            slabs[i][0] = provider.models().slab(slabName + suffix, texture, texture, texture);
            slabs[i][1] = provider.models().slabTop(slabName + suffix + "_top", texture, texture, texture);
        }
        provider.getVariantBuilder(family.block().get()).partialState()
                .with(PlasterBlock.CRACKED, false).modelForState().modelFile(cubes[0]).addModel()
                .partialState().with(PlasterBlock.CRACKED, true).modelForState().modelFile(cubes[1]).addModel();
        provider.getVariantBuilder(family.slab().get()).forAllStatesExcept(state -> {
            int variant = state.getValue(PlasterSlabBlock.CRACKED) ? 1 : 0;
            ModelFile model = switch (state.getValue(SlabBlock.TYPE)) {
                case BOTTOM -> slabs[variant][0];
                case TOP -> slabs[variant][1];
                case DOUBLE -> cubes[variant];
            };
            return ConfiguredModel.builder().modelFile(model).build();
        }, SlabBlock.WATERLOGGED);
        provider.getVariantBuilder(family.stairs().get()).forAllStatesExcept(state -> {
            int variant = state.getValue(PlasterStairBlock.CRACKED) ? 1 : 0;
            Half half = state.getValue(StairBlock.HALF);
            StairsShape shape = state.getValue(StairBlock.SHAPE);
            int yRotation = (int) state.getValue(StairBlock.FACING).getClockWise().toYRot();
            if (shape == StairsShape.INNER_LEFT || shape == StairsShape.OUTER_LEFT) {
                yRotation += 270;
            }
            if (shape != StairsShape.STRAIGHT && half == Half.TOP) {
                yRotation += 90;
            }
            yRotation %= 360;
            int modelIndex = switch (shape) {
                case STRAIGHT -> 0;
                case INNER_LEFT, INNER_RIGHT -> 1;
                case OUTER_LEFT, OUTER_RIGHT -> 2;
            };
            return ConfiguredModel.builder().modelFile(stairs[variant][modelIndex])
                    .rotationX(half == Half.BOTTOM ? 0 : 180).rotationY(yRotation)
                    .uvLock(yRotation != 0 || half == Half.TOP).build();
        }, StairBlock.WATERLOGGED);
        provider.simpleBlockItem(family.block().get(), cubes[0]);
        provider.simpleBlockItem(family.stairs().get(), stairs[0][0]);
        provider.simpleBlockItem(family.slab().get(), slabs[0][0]);
        PlasterDecorationModels.generate(provider, family);
    }
}
