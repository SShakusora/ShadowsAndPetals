package com.sshakusora.shadowsandpetals.data.client.model;

import com.sshakusora.shadowsandpetals.common.block.LeafWallBlock;
import com.sshakusora.shadowsandpetals.common.block.VerticalSlabBlock;
import com.sshakusora.shadowsandpetals.common.block.family.TreeFamily;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;

import java.util.EnumSet;
import java.util.Set;

public final class LeafDecorationModels {
    private LeafDecorationModels() {
    }

    public static void generate(BlockStateProvider provider, TreeFamily family) {
        ResourceLocation texture = provider.blockTexture(family.leaves().get()).withSuffix("_0");
        ModelFile full = provider.models().getExistingFile(family.leaves().getId().withPrefix("block/").withSuffix("_0"));
        String carpetName = family.leavesCarpet().getId().getPath();
        var carpet = provider.models().withExistingParent(carpetName, "minecraft:block/carpet")
                .texture("wool", texture).renderType("cutout_mipped");
        provider.simpleBlockWithItem(family.leavesCarpet().get(), carpet);

        String slabName = family.leavesSlab().getId().getPath();
        var bottom = provider.models().slab(slabName, texture, texture, texture).renderType("cutout_mipped");
        var top = provider.models().slabTop(slabName + "_top", texture, texture, texture).renderType("cutout_mipped");
        provider.slabBlock(family.leavesSlab().get(), bottom, top, full);
        provider.simpleBlockItem(family.leavesSlab().get(), bottom);

        String stairsName = family.leavesStairs().getId().getPath();
        var straight = provider.models().stairs(stairsName, texture, texture, texture).renderType("cutout_mipped");
        var inner = provider.models().stairsInner(stairsName + "_inner", texture, texture, texture).renderType("cutout_mipped");
        var outer = provider.models().stairsOuter(stairsName + "_outer", texture, texture, texture).renderType("cutout_mipped");
        provider.stairsBlock(family.leavesStairs().get(), straight, inner, outer);
        provider.simpleBlockItem(family.leavesStairs().get(), straight);

        String verticalName = family.leavesVerticalSlab().getId().getPath();
        var vertical = provider.models().getBuilder(verticalName)
                .parent(provider.models().getExistingFile(ResourceLocation.withDefaultNamespace("block/block")))
                .texture("all", texture).texture("particle", texture).renderType("cutout_mipped");
        addCuboid(vertical, 0, 0, 8, 16, 16, 16, Set.of(), Set.of(Direction.DOWN, Direction.UP,
                Direction.SOUTH, Direction.WEST, Direction.EAST));
        provider.getVariantBuilder(family.leavesVerticalSlab().get()).forAllStatesExcept(state -> {
            var type = state.getValue(VerticalSlabBlock.TYPE);
            int rotation = switch (type) {
                case NORTH, DOUBLE -> 0;
                case EAST -> 90;
                case SOUTH -> 180;
                case WEST -> 270;
            };
            return ConfiguredModel.builder().modelFile(type == VerticalSlabBlock.VerticalSlabType.DOUBLE ? full : vertical)
                    .rotationY(rotation).uvLock(true).build();
        }, VerticalSlabBlock.WATERLOGGED);
        provider.simpleBlockItem(family.leavesVerticalSlab().get(), vertical);
        generateLeafWall(provider, family, texture);
    }

    private static void generateLeafWall(BlockStateProvider provider, TreeFamily family, ResourceLocation texture) {
        ModelFile[] models = new ModelFile[16];
        Direction[] directions = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};
        float[][] arms = {
                {4, 0, 0, 12, 16, 4}, {12, 0, 4, 16, 16, 12},
                {4, 0, 12, 12, 16, 16}, {0, 0, 4, 4, 16, 12}
        };
        for (int mask = 0; mask < models.length; mask++) {
            var model = provider.models().getBuilder(family.leafWall().getId().getPath() + "_" + mask)
                    .parent(provider.models().getExistingFile(ResourceLocation.withDefaultNamespace("block/block")))
                    .texture("all", texture).texture("particle", texture).renderType("cutout_mipped");
            Set<Direction> connections = EnumSet.noneOf(Direction.class);
            for (int i = 0; i < directions.length; i++) {
                if ((mask & (1 << i)) != 0) {
                    connections.add(directions[i]);
                    float[] box = arms[i];
                    addCuboid(model, box[0], box[1], box[2], box[3], box[4], box[5],
                            Set.of(directions[i].getOpposite()), Set.of(directions[i]));
                }
            }
            addCuboid(model, 4, 0, 4, 12, 16, 12, connections, Set.of());
            models[mask] = model;
        }
        provider.getVariantBuilder(family.leafWall().get()).forAllStatesExcept(state -> {
            int mask = (state.getValue(LeafWallBlock.NORTH) ? 1 : 0)
                    | (state.getValue(LeafWallBlock.EAST) ? 2 : 0)
                    | (state.getValue(LeafWallBlock.SOUTH) ? 4 : 0)
                    | (state.getValue(LeafWallBlock.WEST) ? 8 : 0);
            return ConfiguredModel.builder().modelFile(models[mask]).build();
        }, LeafWallBlock.WATERLOGGED);
        provider.simpleBlockItem(family.leafWall().get(), models[5]);
    }

    private static void addCuboid(BlockModelBuilder model, float x1, float y1, float z1,
                                  float x2, float y2, float z2, Set<Direction> omitted, Set<Direction> culled) {
        var element = model.element().from(x1, y1, z1).to(x2, y2, z2);
        for (Direction direction : Direction.values()) {
            if (!omitted.contains(direction)) {
                var face = element.face(direction).texture("#all");
                if (culled.contains(direction)) {
                    face.cullface(direction);
                }
            }
        }
        element.end();
    }
}
