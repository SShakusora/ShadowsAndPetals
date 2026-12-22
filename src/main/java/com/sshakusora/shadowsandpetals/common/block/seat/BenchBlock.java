package com.sshakusora.shadowsandpetals.common.block.seat;

import com.mojang.serialization.MapCodec;
import com.sshakusora.shadowsandpetals.common.util.VoxelShapeUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Map;

public class BenchBlock extends AbstractSeatBlock {
    public static final MapCodec<BenchBlock> CODEC = simpleCodec(BenchBlock::new);
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    public static final EnumProperty<BenchShape> SHAPE = EnumProperty.create("shape", BenchShape.class);

    private static final double SEAT_HEIGHT = 6.5D / 16.0D;
    private static final VoxelShape NORTH_CENTER = Shapes.or(
            Block.box(0.0D, 4.5D, 2.25D, 16.0D, 5.5D, 3.25D),
            Block.box(0.0D, 5.5D, 2.25D, 16.0D, 6.5D, 14.5D),
            Block.box(0.0D, 6.5D, 10.75D, 16.0D, 15.5D, 14.5D)
    ).optimize();
    private static final Map<Direction, VoxelShape> CENTER_SHAPES = VoxelShapeUtils.rotateHorizontal(NORTH_CENTER);
    private static final Map<Direction, VoxelShape> SINGLE_SHAPES = makeEndShapes(true, true);
    private static final Map<Direction, VoxelShape> LEFT_EDGE_SHAPES = makeEndShapes(false, true);
    private static final Map<Direction, VoxelShape> RIGHT_EDGE_SHAPES = makeEndShapes(true, false);

    public BenchBlock(BlockBehaviour.Properties properties) {
        super(properties, SEAT_HEIGHT);
        registerDefaultState(defaultBlockState()
                .setValue(FACING, Direction.NORTH)
                .setValue(SHAPE, BenchShape.SINGLE)
                .setValue(WATERLOGGED, false));
    }

    private static Map<Direction, VoxelShape> makeEndShapes(boolean leftClosed, boolean rightClosed) {
        VoxelShape shape = NORTH_CENTER;
        if (leftClosed) {
            shape = Shapes.or(shape,
                    Block.box(0.0D, 0.0D, 2.0D, 2.0D, 11.0D, 13.0D));
        }
        if (rightClosed) {
            shape = Shapes.or(shape,
                    Block.box(14.0D, 0.0D, 2.0D, 16.0D, 11.0D, 13.0D));
        }
        return VoxelShapeUtils.rotateHorizontal(shape.optimize());
    }

    private static BlockState withConnections(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            boolean requireOpenNeighborEnd
    ) {
        Direction facing = state.getValue(FACING);
        Direction leftDirection = facing.getCounterClockWise();
        Direction rightDirection = facing.getClockWise();
        boolean leftConnected = connectsTo(
                level.getBlockState(pos.relative(leftDirection)), facing, leftDirection, requireOpenNeighborEnd);
        boolean rightConnected = connectsTo(
                level.getBlockState(pos.relative(rightDirection)), facing, rightDirection, requireOpenNeighborEnd);
        BenchShape shape = switch ((leftConnected ? 2 : 0) | (rightConnected ? 1 : 0)) {
            case 0 -> BenchShape.SINGLE;
            case 1 -> BenchShape.RIGHT_EDGE;
            case 2 -> BenchShape.LEFT_EDGE;
            case 3 -> BenchShape.CENTER;
            default -> throw new IllegalStateException("Unexpected bench connection state");
        };
        return state.setValue(SHAPE, shape);
    }

    private static boolean connectsTo(
            BlockState neighborState,
            Direction facing,
            Direction directionToNeighbor,
            boolean requireOpenNeighborEnd
    ) {
        if (!(neighborState.getBlock() instanceof BenchBlock)
                || neighborState.getValue(FACING) != facing) {
            return false;
        }

        if (!requireOpenNeighborEnd) {
            return true;
        }

        Direction directionToCurrent = directionToNeighbor.getOpposite();
        return hasOpenEnd(neighborState, directionToCurrent);
    }

    private static boolean hasOpenEnd(BlockState state, Direction directionToCurrent) {
        Direction facing = state.getValue(FACING);
        return switch (state.getValue(SHAPE)) {
            case SINGLE -> false;
            case LEFT_EDGE -> directionToCurrent == facing.getCounterClockWise();
            case CENTER -> true;
            case RIGHT_EDGE -> directionToCurrent == facing.getClockWise();
        };
    }

    private static VoxelShape shapeFor(BlockState state) {
        Direction facing = state.getValue(FACING);
        return switch (state.getValue(SHAPE)) {
            case SINGLE -> SINGLE_SHAPES.get(facing);
            case LEFT_EDGE -> LEFT_EDGE_SHAPES.get(facing);
            case CENTER -> CENTER_SHAPES.get(facing);
            case RIGHT_EDGE -> RIGHT_EDGE_SHAPES.get(facing);
        };
    }

    @Override
    protected MapCodec<BenchBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context)
                .setValue(FACING, context.getHorizontalDirection().getOpposite());
        if (context.isSecondaryUseActive()) {
            // The closed SINGLE shape prevents existing neighbors from joining this placement.
            return state;
        }
        return withConnections(state, context.getLevel(), context.getClickedPos(), false);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING, SHAPE);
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
        BlockState updated = super.updateShape(state, direction, neighborState, level, pos, neighborPos);
        if (direction.getAxis().getPlane() == Direction.Plane.HORIZONTAL) {
            updated = withConnections(updated, level, pos, true);
        }
        return updated;
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        BlockState mirrored = state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
        if (mirror == Mirror.NONE) {
            return mirrored;
        }
        return mirrored.setValue(SHAPE, switch (state.getValue(SHAPE)) {
            case LEFT_EDGE -> BenchShape.RIGHT_EDGE;
            case RIGHT_EDGE -> BenchShape.LEFT_EDGE;
            default -> state.getValue(SHAPE);
        });
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapeFor(state);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapeFor(state);
    }

    public enum BenchShape implements StringRepresentable {
        SINGLE("single"),
        LEFT_EDGE("left_edge"),
        CENTER("center"),
        RIGHT_EDGE("right_edge");

        private final String name;

        BenchShape(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}
