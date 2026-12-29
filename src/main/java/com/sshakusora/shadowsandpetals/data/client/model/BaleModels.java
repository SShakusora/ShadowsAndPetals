package com.sshakusora.shadowsandpetals.data.client.model;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.VerticalSlabBlock;
import com.sshakusora.shadowsandpetals.common.block.family.BaleFamily;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;

public final class BaleModels {
    private BaleModels() {
    }

    public static void generate(BlockStateProvider provider, BaleFamily family) {
        ResourceLocation side = ShadowsAndPetals.asResource("block/bale/" + family.name() + "_side");
        ResourceLocation top = ShadowsAndPetals.asResource("block/bale/" + family.name() + "_top");

        String blockName = family.block().getId().getPath();
        ModelFile vertical = provider.models().cubeColumn(blockName, side, top);
        ModelFile horizontal = provider.models().cubeColumnHorizontal(blockName + "_horizontal", side, top);
        provider.axisBlock(family.block().get(), vertical, horizontal);
        provider.simpleBlockItem(family.block().get(), vertical);

        String slabName = family.slab().getId().getPath();
        ModelFile bottom = provider.models().slab(slabName, side, top, top);
        ModelFile slabTop = provider.models().slabTop(slabName + "_top", side, top, top);
        provider.slabBlock(family.slab().get(), bottom, slabTop, vertical);
        provider.simpleBlockItem(family.slab().get(), bottom);

        String stairsName = family.stairs().getId().getPath();
        ModelFile straight = provider.models().stairs(stairsName, side, top, top);
        ModelFile inner = provider.models().stairsInner(stairsName + "_inner", side, top, top);
        ModelFile outer = provider.models().stairsOuter(stairsName + "_outer", side, top, top);
        provider.stairsBlock(family.stairs().get(), straight, inner, outer);
        provider.simpleBlockItem(family.stairs().get(), straight);

        String verticalName = family.verticalSlab().getId().getPath();
        BlockModelBuilder verticalSlabModel = provider.models().getBuilder(verticalName)
                .parent(provider.models().getExistingFile(ResourceLocation.withDefaultNamespace("block/block")))
                .texture("side", side)
                .texture("top", top)
                .texture("bottom", top)
                .texture("particle", side);
        verticalSlabModel.element()
                .from(0, 0, 8)
                .to(16, 16, 16)
                .face(Direction.NORTH).texture("#side").uvs(0, 0, 16, 16).end()
                .face(Direction.SOUTH).texture("#side").uvs(0, 0, 16, 16).cullface(Direction.SOUTH).end()
                .face(Direction.EAST).texture("#side").uvs(0, 0, 8, 16).cullface(Direction.EAST).end()
                .face(Direction.WEST).texture("#side").uvs(8, 0, 16, 16).cullface(Direction.WEST).end()
                .face(Direction.UP).texture("#top").uvs(0, 8, 16, 16).cullface(Direction.UP).end()
                .face(Direction.DOWN).texture("#bottom").uvs(0, 0, 16, 8).cullface(Direction.DOWN).end()
                .end();

        provider.getVariantBuilder(family.verticalSlab().get()).forAllStatesExcept(state -> {
            VerticalSlabBlock.VerticalSlabType type = state.getValue(VerticalSlabBlock.TYPE);
            if (type == VerticalSlabBlock.VerticalSlabType.DOUBLE) {
                return ConfiguredModel.builder().modelFile(vertical).build();
            }
            int rotation = switch (type) {
                case NORTH -> 0;
                case EAST -> 90;
                case SOUTH -> 180;
                case WEST -> 270;
                case DOUBLE -> throw new IllegalStateException("Handled above");
            };
            return ConfiguredModel.builder()
                    .modelFile(verticalSlabModel)
                    .rotationY(rotation)
                    .uvLock(true)
                    .build();
        }, VerticalSlabBlock.WATERLOGGED);
        provider.simpleBlockItem(family.verticalSlab().get(), verticalSlabModel);
    }
}
