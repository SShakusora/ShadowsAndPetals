package com.sshakusora.shadowsandpetals.common.util;

import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.Map;

public final class VoxelShapeUtils {
    private VoxelShapeUtils() {
    }

    public static Map<Direction, VoxelShape> rotateHorizontal(VoxelShape northShape) {
        Map<Direction, VoxelShape> shapes = new EnumMap<>(Direction.class);
        VoxelShape current = northShape;
        for (Direction direction : new Direction[]{Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST}) {
            shapes.put(direction, current.optimize());
            VoxelShape[] rotated = {Shapes.empty()};
            current.forAllBoxes((minX, minY, minZ, maxX, maxY, maxZ) -> rotated[0] = Shapes.or(
                    rotated[0], Shapes.box(1.0D - maxZ, minY, minX, 1.0D - minZ, maxY, maxX)));
            current = rotated[0];
        }
        return Map.copyOf(shapes);
    }

    public static VoxelShape mirrorX(VoxelShape shape) {
        VoxelShape[] mirrored = {Shapes.empty()};
        shape.forAllBoxes((minX, minY, minZ, maxX, maxY, maxZ) -> mirrored[0] = Shapes.or(
                mirrored[0], Shapes.box(1.0D - maxX, minY, minZ, 1.0D - minX, maxY, maxZ)));
        return mirrored[0].optimize();
    }

    public static VoxelShape mirrorZ(VoxelShape shape) {
        VoxelShape[] mirrored = {Shapes.empty()};
        shape.forAllBoxes((minX, minY, minZ, maxX, maxY, maxZ) -> mirrored[0] = Shapes.or(
                mirrored[0], Shapes.box(minX, minY, 1.0D - maxZ, maxX, maxY, 1.0D - minZ)));
        return mirrored[0].optimize();
    }
}
