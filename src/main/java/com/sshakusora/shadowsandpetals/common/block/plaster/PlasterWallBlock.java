package com.sshakusora.shadowsandpetals.common.block.plaster;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class PlasterWallBlock extends Block implements SimpleWaterloggedBlock {
    public static final MapCodec<PlasterWallBlock> CODEC = simpleCodec(PlasterWallBlock::new);

    public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
    public static final BooleanProperty EAST = BlockStateProperties.EAST;
    public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
    public static final BooleanProperty WEST = BlockStateProperties.WEST;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    public static final BooleanProperty CRACKED = BlockStateProperties.CRACKED;

    private static final VoxelShape[] SHAPES = buildShapes();

    public PlasterWallBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState()
                .setValue(NORTH, false)
                .setValue(EAST, false)
                .setValue(SOUTH, false)
                .setValue(WEST, false)
                .setValue(WATERLOGGED, false)
                .setValue(CRACKED, false));
    }

    private static VoxelShape[] buildShapes() {
        VoxelShape core = Block.box(5, 0, 5, 11, 16, 11);
        VoxelShape[] arms = {
                Block.box(5, 0, 0, 11, 16, 5),
                Block.box(11, 0, 5, 16, 16, 11),
                Block.box(5, 0, 11, 11, 16, 16),
                Block.box(0, 0, 5, 5, 16, 11)
        };
        VoxelShape[] shapes = new VoxelShape[16];
        for (int mask = 0; mask < shapes.length; mask++) {
            VoxelShape shape = mask == 0 ? Block.box(5, 0, 5, 11, 16, 11) : core;
            for (int i = 0; i < arms.length; i++) {
                if ((mask & (1 << i)) != 0) {
                    shape = Shapes.or(shape, arms[i]);
                }
            }
            shapes[mask] = shape.optimize();
        }
        return shapes;
    }

    private static BooleanProperty propertyFor(Direction direction) {
        return switch (direction) {
            case NORTH -> NORTH;
            case EAST -> EAST;
            case SOUTH -> SOUTH;
            case WEST -> WEST;
            default -> throw new IllegalArgumentException("Unsupported direction: " + direction);
        };
    }

    public static int connectionMask(BlockState state) {
        int mask = 0;
        if (state.getValue(NORTH)) {
            mask |= 1;
        }
        if (state.getValue(EAST)) {
            mask |= 1 << 1;
        }
        if (state.getValue(SOUTH)) {
            mask |= 1 << 2;
        }
        if (state.getValue(WEST)) {
            mask |= 1 << 3;
        }
        return mask;
    }

    @Override
    public MapCodec<PlasterWallBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(NORTH, EAST, SOUTH, WEST, WATERLOGGED, CRACKED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return updateConnections(defaultBlockState(), context.getLevel(), context.getClickedPos())
                .setValue(WATERLOGGED, context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER);
    }

    @Override
    protected BlockState updateShape(
            BlockState state,
            Direction direction,
            BlockState neighborState,
            LevelAccessor level,
            BlockPos pos,
            BlockPos neighborPos
    ) {
        if (state.getValue(WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }

        if (direction.getAxis().isHorizontal()) {
            return state.setValue(propertyFor(direction), canConnectTo(level, neighborPos, neighborState, direction.getOpposite()));
        }

        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return !state.getValue(WATERLOGGED);
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType pathComputationType) {
        return pathComputationType == PathComputationType.WATER && state.getFluidState().is(Fluids.WATER);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[connectionMask(state)];
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[connectionMask(state)];
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        BlockState rotated = state;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            rotated = rotated.setValue(propertyFor(rotation.rotate(direction)), state.getValue(propertyFor(direction)));
        }
        return rotated;
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        BlockState mirrored = state;
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            Direction target = mirror.getRotation(direction).rotate(direction);
            mirrored = mirrored.setValue(propertyFor(target), state.getValue(propertyFor(direction)));
        }
        return mirrored;
    }

    private BlockState updateConnections(BlockState state, BlockGetter level, BlockPos pos) {
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos neighborPos = pos.relative(direction);
            state = state.setValue(
                    propertyFor(direction),
                    canConnectTo(level, neighborPos, level.getBlockState(neighborPos), direction.getOpposite())
            );
        }
        return state;
    }

    private boolean connectsTo(BlockState state, boolean faceSolid, Direction direction) {
        Block block = state.getBlock();
        if (block instanceof PlasterLoopholeBlock) {
            // Thin slits join at their ends, never across the opening.
            return state.getValue(PlasterLoopholeBlock.THICK) || direction.getAxis() != state.getValue(PlasterLoopholeBlock.AXIS);
        }
        boolean wall = block instanceof PlasterWallBlock || state.is(BlockTags.WALLS);
        boolean gate = block instanceof FenceGateBlock && FenceGateBlock.connectsToDirection(state, direction);
        return (!isExceptionForConnection(state) && faceSolid) || wall || gate;
    }

    private boolean canConnectTo(BlockGetter level, BlockPos neighborPos, BlockState neighborState, Direction direction) {
        return connectsTo(neighborState, neighborState.isFaceSturdy(level, neighborPos, direction), direction);
    }
}
