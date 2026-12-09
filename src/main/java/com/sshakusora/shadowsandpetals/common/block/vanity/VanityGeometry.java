package com.sshakusora.shadowsandpetals.common.block.vanity;

import com.sshakusora.shadowsandpetals.common.util.VoxelShapeUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;

public final class VanityGeometry {
    public static final float BASE_DRAWER_TRAVEL_DISTANCE = 7.0F / 16.0F;
    public static final float MAX_DRAWER_TRAVEL_SCALE = 1.16F;
    public static final float MAX_DRAWER_TRAVEL_DISTANCE = BASE_DRAWER_TRAVEL_DISTANCE * MAX_DRAWER_TRAVEL_SCALE;
    private static final Map<Direction, VoxelShape> LOWER_SHAPES = VoxelShapeUtils.rotateHorizontal(
            Block.box(0.0D, 0.0D, 0.94D, 16.0D, 16.0D, 15.06D));
    private static final Map<Direction, VoxelShape> UPPER_SHAPES = VoxelShapeUtils.rotateHorizontal(
            Block.box(0.25D, 0.0D, 10.75D, 15.75D, 14.82513D, 14.75D));
    private static final double DRAWER_FRONT_MIN_X = 4.0D / 16.0D;
    private static final double DRAWER_FRONT_MAX_X = 12.0D / 16.0D;
    private static final double DRAWER_FRONT_MIN_Y = 8.75D / 16.0D;
    private static final double DRAWER_FRONT_MAX_Y = 13.0D / 16.0D;
    private static final double DRAWER_FRONT_INSET = 2.25D / 16.0D;
    public static final float MIN_DRAWER_OPEN_DISTANCE = (float) DRAWER_FRONT_INSET;

    private VanityGeometry() {
    }

    public static VoxelShape shape(BlockState state) {
        return state.getValue(VanityBlock.HALF) == DoubleBlockHalf.LOWER
                ? LOWER_SHAPES.get(state.getValue(VanityBlock.FACING))
                : UPPER_SHAPES.get(state.getValue(VanityBlock.FACING));
    }

    public static float computeDrawerTravelLimit(Level level, BlockPos basePos, Direction facing) {
        BlockPos frontPos = basePos.relative(facing);
        VoxelShape collisionShape = level.getBlockState(frontPos).getCollisionShape(level, frontPos);
        if (collisionShape.isEmpty()) {
            return MAX_DRAWER_TRAVEL_DISTANCE;
        }

        float[] nearestObstacleDistance = {MAX_DRAWER_TRAVEL_DISTANCE};
        collisionShape.forAllBoxes((minX, minY, minZ, maxX, maxY, maxZ) -> {
            AABB obstacleBox = new AABB(
                    frontPos.getX() + minX,
                    frontPos.getY() + minY,
                    frontPos.getZ() + minZ,
                    frontPos.getX() + maxX,
                    frontPos.getY() + maxY,
                    frontPos.getZ() + maxZ
            );
            if (overlapsDrawerFrontProjection(basePos, facing, obstacleBox)) {
                float obstacleDistance = computeObstacleDistanceFromDrawerFront(basePos, facing, obstacleBox);
                nearestObstacleDistance[0] = Math.min(nearestObstacleDistance[0], obstacleDistance);
            }
        });

        return nearestObstacleDistance[0];
    }

    private static boolean overlapsDrawerFrontProjection(BlockPos basePos, Direction facing, AABB obstacleBox) {
        double minY = basePos.getY() + DRAWER_FRONT_MIN_Y;
        double maxY = basePos.getY() + DRAWER_FRONT_MAX_Y;
        if (!overlaps(minY, maxY, obstacleBox.minY, obstacleBox.maxY)) {
            return false;
        }

        return switch (facing.getAxis()) {
            case Z ->
                    overlaps(basePos.getX() + DRAWER_FRONT_MIN_X, basePos.getX() + DRAWER_FRONT_MAX_X, obstacleBox.minX, obstacleBox.maxX);
            case X ->
                    overlaps(basePos.getZ() + DRAWER_FRONT_MIN_X, basePos.getZ() + DRAWER_FRONT_MAX_X, obstacleBox.minZ, obstacleBox.maxZ);
            case Y -> false;
        };
    }

    private static float computeObstacleDistanceFromDrawerFront(BlockPos basePos, Direction facing, AABB obstacleBox) {
        return switch (facing) {
            case NORTH -> clampTravelDistance((float) ((basePos.getZ() + DRAWER_FRONT_INSET) - obstacleBox.maxZ));
            case SOUTH ->
                    clampTravelDistance((float) (obstacleBox.minZ - (basePos.getZ() + 1.0D - DRAWER_FRONT_INSET)));
            case WEST -> clampTravelDistance((float) ((basePos.getX() + DRAWER_FRONT_INSET) - obstacleBox.maxX));
            case EAST -> clampTravelDistance((float) (obstacleBox.minX - (basePos.getX() + 1.0D - DRAWER_FRONT_INSET)));
            default -> MAX_DRAWER_TRAVEL_DISTANCE;
        };
    }

    private static float clampTravelDistance(float travelDistance) {
        if (travelDistance <= 0.0F) {
            return 0.0F;
        }
        return Math.min(travelDistance, MAX_DRAWER_TRAVEL_DISTANCE);
    }

    private static boolean overlaps(double minA, double maxA, double minB, double maxB) {
        return overlapAmount(minA, maxA, minB, maxB) > 0.0D;
    }

    private static double overlapAmount(double minA, double maxA, double minB, double maxB) {
        return Math.min(maxA, maxB) - Math.max(minA, minB);
    }
}
