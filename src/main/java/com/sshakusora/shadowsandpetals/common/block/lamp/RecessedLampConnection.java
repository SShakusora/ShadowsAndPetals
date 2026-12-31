package com.sshakusora.shadowsandpetals.common.block.lamp;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Shared connection rules for the two recessed-lamp block implementations.
 */
public final class RecessedLampConnection {
    private static final int HALF_PIXEL_SCALE = 2;

    private RecessedLampConnection() {
    }

    public static boolean isLamp(BlockState state) {
        return state.getBlock() instanceof RecessedLampBlock
                || state.getBlock() instanceof RecessedLampCompositeBlock;
    }

    public static RecessedLampBlock.Mount mount(BlockState state) {
        if (state.getBlock() instanceof RecessedLampCompositeBlock) {
            return state.getValue(RecessedLampCompositeBlock.MOUNT);
        }
        return state.getValue(RecessedLampBlock.MOUNT);
    }

    public static Direction face(BlockState state) {
        return mount(state).face();
    }

    public static BooleanProperty property(Direction direction) {
        return switch (direction) {
            case NORTH -> RecessedLampBlock.NORTH;
            case EAST -> RecessedLampBlock.EAST;
            case SOUTH -> RecessedLampBlock.SOUTH;
            case WEST -> RecessedLampBlock.WEST;
            default -> throw new IllegalArgumentException(
                    "Recessed lamp connection direction must be horizontal: " + direction);
        };
    }

    public static boolean isConnected(BlockState state, Direction direction) {
        return state.getValue(property(direction));
    }

    public static int connectionMask(BlockState state) {
        int mask = 0;
        if (state.getValue(RecessedLampBlock.NORTH)) {
            mask |= 1;
        }
        if (state.getValue(RecessedLampBlock.EAST)) {
            mask |= 2;
        }
        if (state.getValue(RecessedLampBlock.SOUTH)) {
            mask |= 4;
        }
        if (state.getValue(RecessedLampBlock.WEST)) {
            mask |= 8;
        }
        return mask;
    }

    static VoxelShape[] createShapeTable(double minY, double maxY) {
        VoxelShape[] shapes = new VoxelShape[16];
        for (int mask = 0; mask < shapes.length; mask++) {
            double minZ = (mask & 1) != 0 ? 0.0 : 1.0;
            double maxX = (mask & 2) != 0 ? 16.0 : 15.0;
            double maxZ = (mask & 4) != 0 ? 16.0 : 15.0;
            double minX = (mask & 8) != 0 ? 0.0 : 1.0;
            shapes[mask] = Block.box(minX, minY, minZ, maxX, maxY, maxZ);
        }
        return shapes;
    }

    /**
     * Returns the lamp face height in half-pixels relative to its block position.
     */
    public static int localSurfaceHeight(BlockState state) {
        RecessedLampBlock.Mount mount = mount(state);
        boolean composite = state.getBlock() instanceof RecessedLampCompositeBlock;
        return switch (mount) {
            case FLOOR -> 1;
            case FLOOR_SLAB -> composite ? 17 : -15;
            case CEILING -> 31;
            case CEILING_SLAB -> composite ? 15 : 47;
        };
    }

    public static int worldSurfaceHeight(BlockPos pos, BlockState state) {
        return pos.getY() * 16 * HALF_PIXEL_SCALE + localSurfaceHeight(state);
    }

    /**
     * Returns the vertical block offset at which the opposite slab-mounted lamp
     * implementation shares the same coplanar surface, or 0 for full-block mounts.
     */
    public static int crossYOffset(BlockState state) {
        RecessedLampBlock.Mount mount = mount(state);
        boolean composite = state.getBlock() instanceof RecessedLampCompositeBlock;
        return switch (mount) {
            case FLOOR, CEILING -> 0;
            case FLOOR_SLAB -> composite ? 1 : -1;
            case CEILING_SLAB -> composite ? -1 : 1;
        };
    }

    public static boolean isCoplanarLamp(
            BlockPos firstPos,
            BlockState first,
            BlockPos secondPos,
            BlockState second
    ) {
        return isLamp(second)
                && face(first) == face(second)
                && worldSurfaceHeight(firstPos, first) == worldSurfaceHeight(secondPos, second);
    }

    private static boolean offersConnection(
            BlockPos pos,
            BlockState state,
            BlockPos candidatePos,
            BlockState candidateState,
            Direction directionToCandidate
    ) {
        return isCoplanarLamp(pos, state, candidatePos, candidateState)
                && isConnected(candidateState, directionToCandidate.getOpposite());
    }

    public static BlockState withPlacementConnections(BlockState state, BlockGetter level, BlockPos pos) {
        BlockState updated = state;
        int yOffset = crossYOffset(state);
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos sameYPos = pos.relative(direction);
            boolean connected = isCoplanarLamp(pos, state, sameYPos, level.getBlockState(sameYPos));
            if (!connected && yOffset != 0) {
                BlockPos offsetPos = sameYPos.offset(0, yOffset, 0);
                connected = isCoplanarLamp(pos, state, offsetPos, level.getBlockState(offsetPos));
            }
            updated = updated.setValue(property(direction), connected);
        }
        return updated;
    }

    public static BlockState updateHorizontalConnection(
            BlockState state,
            Direction direction,
            BlockState neighborState,
            BlockGetter level,
            BlockPos pos,
            BlockPos neighborPos
    ) {
        if (!direction.getAxis().isHorizontal()) {
            return state;
        }
        boolean connected = offersConnection(pos, state, neighborPos, neighborState, direction);
        if (!connected) {
            int yOffset = crossYOffset(state);
            if (yOffset != 0) {
                BlockPos offsetPos = neighborPos.offset(0, yOffset, 0);
                connected = offersConnection(pos, state, offsetPos, level.getBlockState(offsetPos), direction);
            }
        }
        return state.setValue(property(direction), connected);
    }

    /**
     * Propagates shape updates to coplanar slab-mounted lamps offset by y +/- 1,
     * following the same vanilla hook used by RedStoneWireBlock.
     */
    public static void updateIndirectNeighbourShapes(
            BlockState state,
            LevelAccessor level,
            BlockPos pos,
            int flags,
            int recursionLeft
    ) {
        int yOffset = crossYOffset(state);
        if (yOffset == 0) {
            return;
        }
        BlockPos.MutableBlockPos targetPos = new BlockPos.MutableBlockPos();
        BlockPos.MutableBlockPos neighborPos = new BlockPos.MutableBlockPos();
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            targetPos.set(pos.getX() + direction.getStepX(), pos.getY() + yOffset, pos.getZ() + direction.getStepZ());
            BlockState targetState = level.getBlockState(targetPos);
            if (isCoplanarLamp(pos, state, targetPos, targetState)) {
                Direction fromTarget = direction.getOpposite();
                neighborPos.setWithOffset(targetPos, fromTarget);
                level.neighborShapeChanged(
                        fromTarget,
                        level.getBlockState(neighborPos),
                        targetPos,
                        neighborPos,
                        flags,
                        recursionLeft
                );
            }
        }
    }

    public static @Nullable BlockState findConnectedNeighbor(
            BlockGetter level,
            BlockPos pos,
            BlockState state,
            Direction direction
    ) {
        if (!direction.getAxis().isHorizontal()) {
            return null;
        }
        BlockPos sameYPos = pos.relative(direction);
        BlockState sameYState = level.getBlockState(sameYPos);
        if (offersConnection(pos, state, sameYPos, sameYState, direction)) {
            return sameYState;
        }
        int yOffset = crossYOffset(state);
        if (yOffset != 0) {
            BlockPos offsetPos = sameYPos.offset(0, yOffset, 0);
            BlockState offsetState = level.getBlockState(offsetPos);
            if (offersConnection(pos, state, offsetPos, offsetState, direction)) {
                return offsetState;
            }
        }
        return null;
    }

    public static BlockState rotate(BlockState state, Rotation rotation) {
        return switch (rotation) {
            case NONE -> state;
            case CLOCKWISE_180 -> state
                    .setValue(RecessedLampBlock.NORTH, state.getValue(RecessedLampBlock.SOUTH))
                    .setValue(RecessedLampBlock.EAST, state.getValue(RecessedLampBlock.WEST))
                    .setValue(RecessedLampBlock.SOUTH, state.getValue(RecessedLampBlock.NORTH))
                    .setValue(RecessedLampBlock.WEST, state.getValue(RecessedLampBlock.EAST));
            case COUNTERCLOCKWISE_90 -> state
                    .setValue(RecessedLampBlock.NORTH, state.getValue(RecessedLampBlock.EAST))
                    .setValue(RecessedLampBlock.EAST, state.getValue(RecessedLampBlock.SOUTH))
                    .setValue(RecessedLampBlock.SOUTH, state.getValue(RecessedLampBlock.WEST))
                    .setValue(RecessedLampBlock.WEST, state.getValue(RecessedLampBlock.NORTH));
            case CLOCKWISE_90 -> state
                    .setValue(RecessedLampBlock.NORTH, state.getValue(RecessedLampBlock.WEST))
                    .setValue(RecessedLampBlock.EAST, state.getValue(RecessedLampBlock.NORTH))
                    .setValue(RecessedLampBlock.SOUTH, state.getValue(RecessedLampBlock.EAST))
                    .setValue(RecessedLampBlock.WEST, state.getValue(RecessedLampBlock.SOUTH));
        };
    }

    public static BlockState mirror(BlockState state, Mirror mirror) {
        return switch (mirror) {
            case NONE -> state;
            case LEFT_RIGHT -> state
                    .setValue(RecessedLampBlock.NORTH, state.getValue(RecessedLampBlock.SOUTH))
                    .setValue(RecessedLampBlock.SOUTH, state.getValue(RecessedLampBlock.NORTH));
            case FRONT_BACK -> state
                    .setValue(RecessedLampBlock.EAST, state.getValue(RecessedLampBlock.WEST))
                    .setValue(RecessedLampBlock.WEST, state.getValue(RecessedLampBlock.EAST));
        };
    }
}
