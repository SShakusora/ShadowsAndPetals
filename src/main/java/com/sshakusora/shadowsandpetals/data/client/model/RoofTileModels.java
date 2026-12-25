package com.sshakusora.shadowsandpetals.data.client.model;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.VerticalSlabBlock;
import com.sshakusora.shadowsandpetals.common.block.family.RoofTileFamily;
import com.sshakusora.shadowsandpetals.common.block.rooftile.RoofTileSlabBlock;
import com.sshakusora.shadowsandpetals.common.block.rooftile.RoofTileVerticalSlabBlock;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Half;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.StairsShape;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;

public final class RoofTileModels {
    private RoofTileModels() {
    }

    public static void generate(BlockStateProvider generator, RoofTileFamily family) {
        Block base = family.block().get();
        RoofTileSlabBlock slab = family.slab().get();
        RoofTileVerticalSlabBlock vertical = family.verticalSlab().get();
        StairBlock stairs = family.stairs().get();
        ResourceLocation texture = ShadowsAndPetals.asResource("block/roof_tile/" + family.color().getName());
        ModelFile full = generator.models().withExistingParent(name(base),
                generator.modLoc("block/template/roof_tile_block")).texture("all", texture);
        generator.getVariantBuilder(base).forAllStates(state -> ConfiguredModel.builder()
                .modelFile(full)
                .rotationY(facingRotation(state.getValue(BlockStateProperties.HORIZONTAL_FACING)))
                .build());
        generator.simpleBlockItem(base, full);

        ModelFile slabBottom = generatedModel(generator, slab, "block/template/roof_tile_slab", "", texture);
        ModelFile slabTop = generatedModel(generator, slab, "block/template/roof_tile_slab_top", "_top", texture);
        generator.getVariantBuilder(slab).forAllStatesExcept(state -> {
            SlabType type = state.getValue(BlockStateProperties.SLAB_TYPE);
            ModelFile model = type == SlabType.BOTTOM ? slabBottom : type == SlabType.TOP ? slabTop : full;
            return ConfiguredModel.builder().modelFile(model)
                    .rotationY(facingRotation(state.getValue(RoofTileSlabBlock.FACING)))
                    .build();
        }, RoofTileSlabBlock.WATERLOGGED);
        generator.simpleBlockItem(slab, slabBottom);

        ModelFile verticalNorth = generatedModel(generator, vertical, "block/template/roof_tile_vertical_slab", "", texture);
        ModelFile verticalSouth = generatedModel(generator, vertical, "block/template/roof_tile_vertical_slab_south", "_south", texture);
        ModelFile verticalWest = generatedModel(generator, vertical, "block/template/roof_tile_vertical_slab_west", "_west", texture);
        ModelFile verticalEast = generatedModel(generator, vertical, "block/template/roof_tile_vertical_slab_east", "_east", texture);
        generator.getVariantBuilder(vertical).forAllStatesExcept(state -> {
            Direction facing = state.getValue(RoofTileVerticalSlabBlock.FACING);
            VerticalSlabBlock.VerticalSlabType type = state.getValue(VerticalSlabBlock.TYPE);
            ModelFile model;
            if (type == VerticalSlabBlock.VerticalSlabType.DOUBLE) {
                model = full;
            } else {
                model = switch (relativeType(type, facing)) {
                    case NORTH -> verticalNorth;
                    case SOUTH -> verticalSouth;
                    case WEST -> verticalWest;
                    case EAST -> verticalEast;
                    case DOUBLE -> throw new IllegalStateException("A half slab cannot use the double model");
                };
            }
            return ConfiguredModel.builder().modelFile(model)
                    .rotationY(facingRotation(facing))
                    .build();
        }, VerticalSlabBlock.WATERLOGGED);
        generator.simpleBlockItem(vertical, verticalNorth);

        ModelFile inner = generatedModel(generator, stairs, "block/template/roof_tile_inner_stairs", "_inner", texture);
        ModelFile straight = generatedModel(generator, stairs, "block/template/roof_tile_stairs", "", texture);
        ModelFile outer = generatedModel(generator, stairs, "block/template/roof_tile_outer_stairs", "_outer", texture);
        generator.getVariantBuilder(stairs).forAllStatesExcept(state -> {
            Half half = state.getValue(StairBlock.HALF);
            StairsShape shape = state.getValue(StairBlock.SHAPE);
            ModelFile model = switch (shape) {
                case STRAIGHT -> straight;
                case INNER_LEFT, INNER_RIGHT -> inner;
                case OUTER_LEFT, OUTER_RIGHT -> outer;
            };
            int y = stairRotation(state.getValue(StairBlock.FACING));
            if (shape == StairsShape.INNER_LEFT || shape == StairsShape.OUTER_LEFT) {
                y = (y + 270) % 360;
            }
            if (shape != StairsShape.STRAIGHT && half == Half.TOP) {
                y = (y + 90) % 360;
            }
            return ConfiguredModel.builder().modelFile(model)
                    .rotationX(half == Half.TOP ? 180 : 0)
                    .rotationY(y)
                    .build();
        }, StairBlock.WATERLOGGED);
        generator.simpleBlockItem(stairs, straight);
    }

    private static ModelFile generatedModel(BlockStateProvider generator, Block block,
                                            String parentPath, String modelSuffix,
                                            ResourceLocation texture) {
        return generator.models().withExistingParent(name(block) + modelSuffix, generator.modLoc(parentPath))
                .texture("bottom", texture).texture("top", texture).texture("side", texture);
    }

    private static String name(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block).getPath();
    }

    private static int facingRotation(Direction facing) {
        return switch (facing) {
            case NORTH -> 0;
            case EAST -> 90;
            case SOUTH -> 180;
            case WEST -> 270;
            default -> throw new IllegalArgumentException("Roof tile facing must be horizontal: " + facing);
        };
    }

    private static int stairRotation(Direction facing) {
        return switch (facing) {
            case EAST -> 0;
            case SOUTH -> 90;
            case WEST -> 180;
            case NORTH -> 270;
            default -> throw new IllegalArgumentException("Roof tile facing must be horizontal: " + facing);
        };
    }

    private static VerticalSlabBlock.VerticalSlabType relativeType(
            VerticalSlabBlock.VerticalSlabType type, Direction facing) {
        Rotation inverse = switch (facing) {
            case NORTH -> Rotation.NONE;
            case EAST -> Rotation.COUNTERCLOCKWISE_90;
            case SOUTH -> Rotation.CLOCKWISE_180;
            case WEST -> Rotation.CLOCKWISE_90;
            default -> throw new IllegalArgumentException("Roof tile facing must be horizontal: " + facing);
        };
        return VerticalSlabBlock.VerticalSlabType.fromDirection(inverse.rotate(type.direction()));
    }
}
