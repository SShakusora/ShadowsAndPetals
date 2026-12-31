package com.sshakusora.shadowsandpetals.common.block.lamp;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class RecessedLampBlock extends Block implements SimpleWaterloggedBlock {
    public static final MapCodec<RecessedLampBlock> CODEC = simpleCodec(RecessedLampBlock::new);
    public static final EnumProperty<Mount> MOUNT = EnumProperty.create("mount", Mount.class);
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;
    public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
    public static final BooleanProperty EAST = BlockStateProperties.EAST;
    public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
    public static final BooleanProperty WEST = BlockStateProperties.WEST;

    private static final VoxelShape[][] SHAPES = createShapes();

    public RecessedLampBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState()
                .setValue(MOUNT, Mount.FLOOR)
                .setValue(LIT, false)
                .setValue(WATERLOGGED, false)
                .setValue(NORTH, false)
                .setValue(EAST, false)
                .setValue(SOUTH, false)
                .setValue(WEST, false));
    }

    private static VoxelShape[][] createShapes() {
        VoxelShape[][] shapes = new VoxelShape[Mount.values().length][];
        shapes[Mount.FLOOR.ordinal()] = RecessedLampConnection.createShapeTable(-3.0, 1.0);
        shapes[Mount.FLOOR_SLAB.ordinal()] = RecessedLampConnection.createShapeTable(-11.0, -7.0);
        shapes[Mount.CEILING.ordinal()] = RecessedLampConnection.createShapeTable(15.0, 19.0);
        shapes[Mount.CEILING_SLAB.ordinal()] = RecessedLampConnection.createShapeTable(23.0, 27.0);
        return shapes;
    }

    private static boolean isSlabType(BlockState state, SlabType type) {
        return state.hasProperty(BlockStateProperties.SLAB_TYPE)
                && state.getValue(BlockStateProperties.SLAB_TYPE) == type;
    }

    @Override
    protected MapCodec<RecessedLampBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(MOUNT, LIT, WATERLOGGED, NORTH, EAST, SOUTH, WEST);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction clickedFace = context.getClickedFace();
        if (clickedFace.getAxis() != Direction.Axis.Y) {
            return null;
        }

        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockPos supportPos = pos.relative(clickedFace.getOpposite());
        Mount mount = Mount.forPlacement(clickedFace, level.getBlockState(supportPos));
        BlockState state = defaultBlockState()
                .setValue(MOUNT, mount)
                .setValue(WATERLOGGED, level.getFluidState(pos).is(Fluids.WATER));
        if (context.isSecondaryUseActive()) {
            // Closed connection properties prevent existing neighbors from joining this placement.
            return state;
        }
        return RecessedLampConnection.withPlacementConnections(state, level, pos);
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

        BlockState updated = super.updateShape(state, direction, neighborState, level, pos, neighborPos);
        if (direction.getAxis().isHorizontal()) {
            updated = RecessedLampConnection.updateHorizontalConnection(
                    updated, direction, neighborState, level, pos, neighborPos);
        }
        return updated;
    }

    @Override
    protected void updateIndirectNeighbourShapes(
            BlockState state,
            LevelAccessor level,
            BlockPos pos,
            int flags,
            int recursionLeft
    ) {
        RecessedLampConnection.updateIndirectNeighbourShapes(state, level, pos, flags, recursionLeft);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return RecessedLampConnection.rotate(state, rotation);
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return RecessedLampConnection.mirror(state, mirror);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[state.getValue(MOUNT).ordinal()][RecessedLampConnection.connectionMask(state)];
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            BlockHitResult hitResult
    ) {
        return LampToggle.toggle(state, level, pos, player, LIT);
    }

    public enum Mount implements StringRepresentable {
        FLOOR("floor", Direction.UP, null),
        FLOOR_SLAB("floor_slab", Direction.UP, SlabType.BOTTOM),
        CEILING("ceiling", Direction.DOWN, null),
        CEILING_SLAB("ceiling_slab", Direction.DOWN, SlabType.TOP);

        private final String name;
        private final Direction face;
        private final @Nullable SlabType slabType;

        Mount(String name, Direction face, @Nullable SlabType slabType) {
            this.name = name;
            this.face = face;
            this.slabType = slabType;
        }

        private static Mount forPlacement(Direction face, BlockState supportState) {
            if (face == Direction.UP) {
                return isSlabType(supportState, SlabType.BOTTOM) ? FLOOR_SLAB : FLOOR;
            }
            return isSlabType(supportState, SlabType.TOP) ? CEILING_SLAB : CEILING;
        }

        public Direction face() {
            return face;
        }

        public @Nullable SlabType slabType() {
            return slabType;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}
