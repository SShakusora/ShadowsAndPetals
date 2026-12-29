package com.sshakusora.shadowsandpetals.common.block.irori;

import com.sshakusora.shadowsandpetals.common.util.VoxelShapeUtils;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.Map;

/**
 * Precomputed geometry for the split two-block-tall grill models.
 *
 * <p>All nine {@link IroriGrillPart} variants are derived via horizontal rotation and mirroring
 * from the three base footprints ({@code SINGLE}, {@code STRIP_NORTH}, {@code QUAD_NORTH_WEST}).
 * Both collision surfaces and full selection outlines are pre-optimized at class initialization.</p>
 */
final class IroriGrillVoxelShapes {
    private static final VoxelShape SINGLE_LOWER = shape(
            3.0D, 10.0D, 3.0D, 4.0D, 16.0D, 4.0D,
            3.0D, 10.0D, 12.0D, 4.0D, 16.0D, 13.0D,
            12.0D, 10.0D, 3.0D, 13.0D, 16.0D, 4.0D,
            12.0D, 10.0D, 12.0D, 13.0D, 16.0D, 13.0D
    );
    private static final VoxelShape SINGLE_UPPER_SURFACE = shape(
            6.0D, 4.0D, 0.0D, 10.0D, 5.0D, 2.0D,
            1.0D, 4.0D, 2.0D, 15.0D, 5.0D, 3.0D,
            1.5D, 4.0D, 3.0D, 14.5D, 5.0D, 13.0D,
            1.0D, 4.0D, 13.0D, 15.0D, 5.0D, 14.0D,
            6.0D, 4.0D, 14.0D, 10.0D, 5.0D, 16.0D
    );
    private static final VoxelShape SINGLE_UPPER_OUTLINE = Shapes.or(
            SINGLE_UPPER_SURFACE,
            shape(
                    1.0D, 3.5D, 2.0D, 15.0D, 5.5D, 3.0D,
                    1.0D, 3.5D, 13.0D, 15.0D, 5.5D, 14.0D,
                    1.5D, 0.5D, 2.5D, 14.5D, 1.5D, 3.5D,
                    1.5D, 0.5D, 12.5D, 14.5D, 1.5D, 13.5D,
                    1.5D, 2.5D, 3.0D, 2.5D, 3.5D, 13.0D,
                    13.5D, 2.5D, 3.0D, 14.5D, 3.5D, 13.0D,
                    3.0D, 0.0D, 3.0D, 4.0D, 4.0D, 4.0D,
                    3.0D, 0.0D, 12.0D, 4.0D, 4.0D, 13.0D,
                    12.0D, 0.0D, 3.0D, 13.0D, 4.0D, 4.0D,
                    12.0D, 0.0D, 12.0D, 13.0D, 4.0D, 13.0D
            )
    ).optimize();

    private static final VoxelShape STRIP_NORTH_LOWER = shape(
            4.0D, 10.0D, 4.0D, 5.0D, 16.0D, 5.0D,
            11.0D, 10.0D, 4.0D, 12.0D, 16.0D, 5.0D
    );
    private static final VoxelShape STRIP_NORTH_UPPER_SURFACE = shape(
            6.0D, 4.0D, 1.0D, 10.0D, 5.0D, 3.0D,
            1.0D, 4.0D, 3.0D, 15.0D, 5.0D, 4.0D,
            1.5D, 4.0D, 4.0D, 14.5D, 5.0D, 16.0D
    );
    private static final VoxelShape STRIP_NORTH_UPPER_OUTLINE = Shapes.or(
            STRIP_NORTH_UPPER_SURFACE,
            shape(
                    1.0D, 3.5D, 3.0D, 15.0D, 5.5D, 4.0D,
                    2.5D, 0.5D, 3.5D, 13.5D, 1.5D, 4.5D,
                    3.25D, 2.5D, 3.5D, 4.25D, 3.5D, 16.0D,
                    11.75D, 2.5D, 3.5D, 12.75D, 3.5D, 16.0D,
                    4.0D, 0.0D, 4.0D, 5.0D, 4.0D, 5.0D,
                    11.0D, 0.0D, 4.0D, 12.0D, 4.0D, 5.0D
            )
    ).optimize();

    private static final VoxelShape QUAD_NORTH_WEST_LOWER = shape(
            4.0D, 10.0D, 4.0D, 5.0D, 16.0D, 5.0D,
            15.5D, 10.0D, 4.0D, 16.0D, 16.0D, 5.0D
    );
    private static final VoxelShape QUAD_NORTH_WEST_UPPER_SURFACE = shape(
            7.0D, 4.0D, 1.0D, 11.0D, 5.0D, 3.0D,
            2.0D, 4.0D, 3.0D, 16.0D, 5.0D, 4.0D,
            2.5D, 4.0D, 4.0D, 15.5D, 5.0D, 16.0D
    );
    private static final VoxelShape QUAD_NORTH_WEST_UPPER_OUTLINE = Shapes.or(
            QUAD_NORTH_WEST_UPPER_SURFACE,
            shape(
                    2.0D, 3.5D, 3.0D, 16.0D, 5.5D, 4.0D,
                    2.75D, 0.5D, 3.0D, 15.75D, 1.5D, 4.0D,
                    2.5D, 2.5D, 4.0D, 3.5D, 3.5D, 16.0D,
                    14.5D, 2.5D, 4.0D, 15.5D, 3.5D, 16.0D,
                    4.0D, 0.0D, 4.0D, 5.0D, 4.0D, 5.0D,
                    15.5D, 0.0D, 4.0D, 16.0D, 4.0D, 5.0D
            )
    ).optimize();

    private static final Map<IroriGrillPart, VoxelShape> LOWER_SHAPES =
            buildPartMap(SINGLE_LOWER, STRIP_NORTH_LOWER, QUAD_NORTH_WEST_LOWER);
    private static final Map<IroriGrillPart, VoxelShape> UPPER_SURFACE_SHAPES =
            buildPartMap(SINGLE_UPPER_SURFACE, STRIP_NORTH_UPPER_SURFACE, QUAD_NORTH_WEST_UPPER_SURFACE);
    private static final Map<IroriGrillPart, VoxelShape> UPPER_OUTLINE_SHAPES =
            buildPartMap(SINGLE_UPPER_OUTLINE, STRIP_NORTH_UPPER_OUTLINE, QUAD_NORTH_WEST_UPPER_OUTLINE);

    private IroriGrillVoxelShapes() {
    }

    static VoxelShape lower(IroriGrillPart part) {
        return LOWER_SHAPES.get(part);
    }

    static VoxelShape upper(IroriGrillPart part) {
        return UPPER_OUTLINE_SHAPES.get(part);
    }

    static VoxelShape upperSurface(IroriGrillPart part) {
        return UPPER_SURFACE_SHAPES.get(part);
    }

    private static Map<IroriGrillPart, VoxelShape> buildPartMap(
            VoxelShape single,
            VoxelShape stripNorth,
            VoxelShape quadNorthWest
    ) {
        Map<Direction, VoxelShape> strips = VoxelShapeUtils.rotateHorizontal(stripNorth);
        VoxelShape quadNorthEast = VoxelShapeUtils.mirrorX(quadNorthWest);
        VoxelShape quadSouthWest = VoxelShapeUtils.mirrorZ(quadNorthWest);
        VoxelShape quadSouthEast = VoxelShapeUtils.mirrorZ(quadNorthEast);

        Map<IroriGrillPart, VoxelShape> shapes = new EnumMap<>(IroriGrillPart.class);
        shapes.put(IroriGrillPart.SINGLE, single);
        shapes.put(IroriGrillPart.STRIP_NORTH, strips.get(Direction.NORTH));
        shapes.put(IroriGrillPart.STRIP_EAST, strips.get(Direction.EAST));
        shapes.put(IroriGrillPart.STRIP_SOUTH, strips.get(Direction.SOUTH));
        shapes.put(IroriGrillPart.STRIP_WEST, strips.get(Direction.WEST));
        shapes.put(IroriGrillPart.QUAD_NORTH_WEST, quadNorthWest);
        shapes.put(IroriGrillPart.QUAD_NORTH_EAST, quadNorthEast);
        shapes.put(IroriGrillPart.QUAD_SOUTH_WEST, quadSouthWest);
        shapes.put(IroriGrillPart.QUAD_SOUTH_EAST, quadSouthEast);
        return Map.copyOf(shapes);
    }

    private static VoxelShape shape(double... bounds) {
        if (bounds.length % 6 != 0) {
            throw new IllegalArgumentException("A grill shape must contain complete cuboid bounds");
        }
        VoxelShape shape = Shapes.empty();
        for (int i = 0; i < bounds.length; i += 6) {
            shape = Shapes.or(shape, Shapes.box(
                    bounds[i] / 16.0D, bounds[i + 1] / 16.0D, bounds[i + 2] / 16.0D,
                    bounds[i + 3] / 16.0D, bounds[i + 4] / 16.0D, bounds[i + 5] / 16.0D
            ));
        }
        return shape.optimize();
    }
}
