package com.sshakusora.shadowsandpetals.common.block;

import com.mojang.serialization.MapCodec;
import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.common.ItemAbilities;
import net.neoforged.neoforge.common.ItemAbility;
import net.neoforged.neoforge.common.Tags;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public class WoodPostBlock extends Block implements SimpleWaterloggedBlock {
    public static final MapCodec<WoodPostBlock> CODEC = simpleCodec(WoodPostBlock::new);

    public static final TagKey<Block> HANGING_CONNECTIONS = TagKey.create(Registries.BLOCK,
            ShadowsAndPetals.asResource("wood_post_hanging_connections"));

    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.AXIS;

    private static final Direction[] ALL_DIRECTIONS = Direction.values();

    private static final double INNER_MIN = 6.0D;
    private static final double INNER_MAX = 10.0D;
    private static final VoxelShape CORE_SHAPE = Block.box(INNER_MIN, INNER_MIN, INNER_MIN, INNER_MAX, INNER_MAX, INNER_MAX);
    private static final VoxelShape HANGING_SUPPORT_SHAPE = Block.box(7.0D, 0.0D, 7.0D, 9.0D, 1.0D, 9.0D);
    private static final VoxelShape[] ARM_SHAPES = new VoxelShape[]{
            Block.box(INNER_MIN, 0.0D, INNER_MIN, INNER_MAX, INNER_MAX, INNER_MAX),
            Block.box(INNER_MIN, INNER_MIN, INNER_MIN, INNER_MAX, 16.0D, INNER_MAX),
            Block.box(INNER_MIN, INNER_MIN, 0.0D, INNER_MAX, INNER_MAX, INNER_MAX),
            Block.box(INNER_MIN, INNER_MIN, INNER_MIN, INNER_MAX, INNER_MAX, 16.0D),
            Block.box(0.0D, INNER_MIN, INNER_MIN, INNER_MAX, INNER_MAX, INNER_MAX),
            Block.box(INNER_MIN, INNER_MIN, INNER_MIN, 16.0D, INNER_MAX, INNER_MAX)
    };
    private static final VoxelShape[] SHAPES = createShapes();
    private final @Nullable Supplier<? extends WoodPostBlock> stripped;

    private static VoxelShape[] createShapes() {
        VoxelShape[] shapes = new VoxelShape[64];
        for (int mask = 0; mask < shapes.length; mask++) {
            VoxelShape shape = CORE_SHAPE;
            for (Direction direction : ALL_DIRECTIONS) {
                if ((mask & (1 << direction.ordinal())) != 0) {
                    shape = Shapes.or(shape, ARM_SHAPES[direction.ordinal()]);
                }
            }
            shapes[mask] = shape.optimize();
        }
        return shapes;
    }

    public WoodPostBlock(BlockBehaviour.Properties properties) {
        this(properties, null);
    }

    public WoodPostBlock(BlockBehaviour.Properties properties, @Nullable Supplier<? extends WoodPostBlock> stripped) {
        super(properties);
        this.stripped = stripped;
        registerDefaultState(defaultBlockState()
                .setValue(WATERLOGGED, false)
                .setValue(AXIS, Direction.Axis.Y));
    }

    @Override
    public MapCodec<WoodPostBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WATERLOGGED, AXIS);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction.Axis axis = context.getClickedFace().getAxis();
        BlockPos pos = context.getClickedPos();
        LevelReader level = context.getLevel();
        return defaultBlockState()
                .setValue(AXIS, axis)
                .setValue(WATERLOGGED, level.getFluidState(pos).getType() == Fluids.WATER);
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

        return state;
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return cachedShape(state, level, pos);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return cachedShape(state, level, pos);
    }

    @Override
    protected VoxelShape getBlockSupportShape(BlockState state, BlockGetter level, BlockPos pos) {
        return Shapes.or(super.getBlockSupportShape(state, level, pos), HANGING_SUPPORT_SHAPE);
    }

    private static VoxelShape cachedShape(BlockState state, BlockGetter level, BlockPos pos) {
        Connections connections = connections(level, pos);
        return SHAPES[connectionMask(connections, state.getValue(AXIS))];
    }

    private static int connectionMask(Connections connections, Direction.Axis axis) {
        int mask = 0;
        for (Direction direction : ALL_DIRECTIONS) {
            if (direction.getAxis() == axis || connections.get(direction).isSolid()) {
                mask |= 1 << direction.ordinal();
            }
        }
        return mask;
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        if (rotation == Rotation.CLOCKWISE_90 || rotation == Rotation.COUNTERCLOCKWISE_90) {
            return switch (state.getValue(AXIS)) {
                case X -> state.setValue(AXIS, Direction.Axis.Z);
                case Z -> state.setValue(AXIS, Direction.Axis.X);
                case Y -> state;
            };
        }
        return state;
    }

    @Override
    public @Nullable BlockState getToolModifiedState(BlockState state, UseOnContext context,
                                                     ItemAbility ability, boolean simulate) {
        if (stripped != null && ability == ItemAbilities.AXE_STRIP
                && context.getItemInHand().canPerformAction(ability)) {
            return stripped.get().withPropertiesOf(state);
        }
        return super.getToolModifiedState(state, context, ability, simulate);
    }

    public static Connections connections(BlockGetter level, BlockPos pos) {
        return new Connections(
                resolveConnection(level, pos, Direction.DOWN),
                resolveConnection(level, pos, Direction.UP),
                resolveConnection(level, pos, Direction.NORTH),
                resolveConnection(level, pos, Direction.SOUTH),
                resolveConnection(level, pos, Direction.WEST),
                resolveConnection(level, pos, Direction.EAST)
        );
    }

    public static ConnectionType resolveConnection(BlockGetter level, BlockPos pos, Direction direction) {
        BlockState neighbor = level.getBlockState(pos.relative(direction));

        if (isAlignedChain(neighbor, direction)) {
            return ConnectionType.IRON_CHAIN;
        }

        if (direction == Direction.DOWN && isHangingConnection(neighbor)) {
            return ConnectionType.IRON_CHAIN;
        }

        if (neighbor.getBlock() instanceof WoodPostBlock && neighbor.getValue(AXIS) == direction.getAxis()) {
            return ConnectionType.OTHER_POST;
        }

        return ConnectionType.NONE;
    }

    private static boolean isAlignedChain(BlockState state, Direction direction) {
        return state.is(Tags.Blocks.CHAINS)
                && state.hasProperty(BlockStateProperties.AXIS)
                && state.getValue(BlockStateProperties.AXIS) == direction.getAxis();
    }

    private static boolean isHangingConnection(BlockState state) {
        return state.is(HANGING_CONNECTIONS)
                && (!state.hasProperty(BlockStateProperties.HANGING)
                || state.getValue(BlockStateProperties.HANGING));
    }

    public record Connections(
            ConnectionType down,
            ConnectionType up,
            ConnectionType north,
            ConnectionType south,
            ConnectionType west,
            ConnectionType east
    ) {
        public ConnectionType get(Direction direction) {
            return switch (direction) {
                case DOWN -> down;
                case UP -> up;
                case NORTH -> north;
                case SOUTH -> south;
                case WEST -> west;
                case EAST -> east;
            };
        }
    }

    public enum ConnectionType {
        NONE,
        IRON_CHAIN,
        OTHER_POST;

        public boolean isSolid() {
            return this != NONE;
        }
    }
}
