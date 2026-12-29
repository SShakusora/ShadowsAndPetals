package com.sshakusora.shadowsandpetals.common.block.curtain;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.sshakusora.shadowsandpetals.common.util.VoxelShapeUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Map;

/**
 * Four-block (2x2) curtain. The LOWER + OUTER cell holds the single anchor
 * BlockEntity, while all four cells share its ModelData for flicker-free handoff.
 */
public class LargeCurtainBlock extends AbstractCurtainBlock {
    public static final MapCodec<LargeCurtainBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            DyeColor.CODEC.fieldOf("color").forGetter(AbstractCurtainBlock::color),
            propertiesCodec()).apply(instance, LargeCurtainBlock::new));
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
    public static final EnumProperty<Column> COLUMN = EnumProperty.create("column", Column.class);

    private static final VoxelShape NORTH_OPEN_RAIL = Block.box(0, 14, 14, 16, 15, 15);
    private static final Map<Direction, VoxelShape> CLOSED_LOWER_SHAPES =
            VoxelShapeUtils.rotateHorizontal(Block.box(0, 3, 13, 16, 16, 16));
    private static final Map<Direction, VoxelShape> CLOSED_UPPER_SHAPES =
            VoxelShapeUtils.rotateHorizontal(Block.box(0, 0, 13, 16, 16, 16));
    private static final Map<Direction, VoxelShape> OPEN_RAIL_SHAPES =
            VoxelShapeUtils.rotateHorizontal(NORTH_OPEN_RAIL);
    private static final Map<Direction, VoxelShape> OPEN_PILE_RIGHT_LOWER_SHAPES =
            VoxelShapeUtils.rotateHorizontal(Block.box(1, 3, 12, 9, 16, 17));
    private static final Map<Direction, VoxelShape> OPEN_PILE_RIGHT_UPPER_SHAPES =
            VoxelShapeUtils.rotateHorizontal(Shapes.or(Block.box(1, 0, 12, 9, 16, 17), NORTH_OPEN_RAIL).optimize());
    private static final Map<Direction, VoxelShape> OPEN_PILE_LEFT_LOWER_SHAPES =
            VoxelShapeUtils.rotateHorizontal(Block.box(7, 3, 12, 15, 16, 17));
    private static final Map<Direction, VoxelShape> OPEN_PILE_LEFT_UPPER_SHAPES =
            VoxelShapeUtils.rotateHorizontal(Shapes.or(Block.box(7, 0, 12, 15, 16, 17), NORTH_OPEN_RAIL).optimize());

    public LargeCurtainBlock(DyeColor color, Properties properties) {
        super(color, properties);
        registerDefaultState(defaultBlockState()
                .setValue(HALF, DoubleBlockHalf.LOWER)
                .setValue(COLUMN, Column.OUTER)
                .setValue(SIDE, CurtainSide.RIGHT));
    }

    public static Direction innerStep(Direction facing, CurtainSide side) {
        return side == CurtainSide.RIGHT
                ? facing.getClockWise().getOpposite()
                : facing.getClockWise();
    }

    public static Direction innerStep(BlockState state) {
        return innerStep(state.getValue(FACING), state.getValue(SIDE));
    }

    private static BlockPos[] cellPositions(BlockPos anchor, Direction inner) {
        return new BlockPos[]{
                anchor,
                anchor.relative(inner),
                anchor.above(),
                anchor.above().relative(inner)
        };
    }

    private static boolean allReplaceable(Level level, BlockPlaceContext context, BlockPos anchor, Direction inner) {
        for (BlockPos part : cellPositions(anchor, inner)) {
            if (!level.getBlockState(part).canBeReplaced(context)) {
                return false;
            }
        }
        return true;
    }

    private boolean isSameCurtainNeighbor(BlockState neighbor, BlockState state) {
        return neighbor.is(this)
                && neighbor.getValue(FACING) == state.getValue(FACING)
                && neighbor.getValue(SIDE) == state.getValue(SIDE)
                && ((neighbor.getValue(HALF) != state.getValue(HALF)
                && neighbor.getValue(COLUMN) == state.getValue(COLUMN))
                || (neighbor.getValue(HALF) == state.getValue(HALF)
                && neighbor.getValue(COLUMN) != state.getValue(COLUMN)));
    }

    @Override
    public Size size() {
        return Size.LARGE;
    }

    @Override
    public boolean isAnchor(BlockState state) {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER && state.getValue(COLUMN) == Column.OUTER;
    }

    @Override
    public BlockPos anchorOf(BlockPos pos, BlockState state) {
        BlockPos lower = state.getValue(HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
        return state.getValue(COLUMN) == Column.INNER
                ? lower.relative(innerStep(state).getOpposite())
                : lower;
    }

    @Override
    public BlockPos railPosOf(BlockPos anchor) {
        return anchor.above();
    }

    @Override
    public BlockPos[] structurePositions(BlockPos anchor, BlockState anchorState) {
        return cellPositions(anchor, innerStep(anchorState));
    }

    @Override
    public boolean isValidStructure(Level level, BlockPos anchor, BlockState anchorState) {
        if (!anchorState.is(this) || !isAnchor(anchorState)) {
            return false;
        }
        BlockPos[] parts = structurePositions(anchor, anchorState);
        for (int index = 0; index < parts.length; index++) {
            BlockState part = level.getBlockState(parts[index]);
            DoubleBlockHalf expectedHalf = index >= 2 ? DoubleBlockHalf.UPPER : DoubleBlockHalf.LOWER;
            Column expectedColumn = (index & 1) == 0 ? Column.OUTER : Column.INNER;
            if (!part.is(this)
                    || part.getValue(FACING) != anchorState.getValue(FACING)
                    || part.getValue(SIDE) != anchorState.getValue(SIDE)
                    || part.getValue(HALF) != expectedHalf
                    || part.getValue(COLUMN) != expectedColumn) {
                return false;
            }
        }
        return true;
    }

    @Override
    protected MapCodec<LargeCurtainBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(HALF, COLUMN);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos clickedPos = context.getClickedPos();
        Level level = context.getLevel();
        Direction facing = context.getHorizontalDirection().getOpposite();
        boolean sneaking = context.getPlayer() != null && context.getPlayer().isSecondaryUseActive();

        CurtainSide side = CurtainStructure.sideForPlacement(level, clickedPos, facing, sneaking);
        BlockPos lowerOuter = clickedPos.below();
        boolean clickedUpper = true;
        if (!allReplaceable(level, context, lowerOuter, innerStep(facing, side))) {
            side = CurtainStructure.sideForPlacement(level, clickedPos.above(), facing, sneaking);
            lowerOuter = clickedPos;
            clickedUpper = false;
            if (!allReplaceable(level, context, lowerOuter, innerStep(facing, side))) {
                return null;
            }
        }

        boolean powered = false;
        for (BlockPos position : cellPositions(lowerOuter, innerStep(facing, side))) {
            if (level.hasNeighborSignal(position)) {
                powered = true;
                break;
            }
        }
        return defaultBlockState()
                .setValue(FACING, facing)
                .setValue(SIDE, side)
                .setValue(HALF, clickedUpper ? DoubleBlockHalf.UPPER : DoubleBlockHalf.LOWER)
                .setValue(COLUMN, Column.OUTER)
                .setValue(POWERED, powered)
                .setValue(OPEN, powered);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        Direction facing = state.getValue(FACING);
        boolean upper = state.getValue(HALF) == DoubleBlockHalf.UPPER;
        if (!state.getValue(OPEN)) {
            return (upper ? CLOSED_UPPER_SHAPES : CLOSED_LOWER_SHAPES).get(facing);
        }
        if (state.getValue(COLUMN) == Column.OUTER) {
            return upper ? OPEN_RAIL_SHAPES.get(facing) : Shapes.empty();
        }
        if (state.getValue(SIDE) == CurtainSide.LEFT) {
            return (upper ? OPEN_PILE_LEFT_UPPER_SHAPES : OPEN_PILE_LEFT_LOWER_SHAPES).get(facing);
        }
        return (upper ? OPEN_PILE_RIGHT_UPPER_SHAPES : OPEN_PILE_RIGHT_LOWER_SHAPES).get(facing);
    }

    @Override
    public void setPlacedBy(
            Level level, BlockPos pos, BlockState state,
            @Nullable LivingEntity placer, ItemStack stack
    ) {
        if (placer == null) {
            return;
        }
        BlockPos lowerOuterPos = state.getValue(HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
        BlockState anchor = state.setValue(HALF, DoubleBlockHalf.LOWER).setValue(COLUMN, Column.OUTER);
        Direction inner = innerStep(anchor);
        BlockPos lowerInnerPos = lowerOuterPos.relative(inner);

        level.setBlock(lowerOuterPos, anchor, Block.UPDATE_ALL);
        level.setBlock(lowerInnerPos, anchor.setValue(COLUMN, Column.INNER), Block.UPDATE_ALL);
        level.setBlock(lowerOuterPos.above(), anchor.setValue(HALF, DoubleBlockHalf.UPPER), Block.UPDATE_ALL);
        level.setBlock(lowerInnerPos.above(),
                anchor.setValue(HALF, DoubleBlockHalf.UPPER).setValue(COLUMN, Column.INNER), Block.UPDATE_ALL);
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
        Direction vertical = state.getValue(HALF) == DoubleBlockHalf.LOWER ? Direction.UP : Direction.DOWN;
        Direction columnStep = state.getValue(COLUMN) == Column.OUTER
                ? innerStep(state)
                : innerStep(state).getOpposite();
        if ((direction == vertical || direction == columnStep)
                && !isSameCurtainNeighbor(neighborState, state)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide()
                && (player.isCreative() || !player.hasCorrectToolForDrops(state, level, pos))
                && !isAnchor(state)) {
            BlockPos anchorPos = anchorOf(pos, state);
            BlockState anchorState = level.getBlockState(anchorPos);
            if (anchorState.is(this)
                    && isAnchor(anchorState)
                    && anchorState.getValue(FACING) == state.getValue(FACING)
                    && anchorState.getValue(SIDE) == state.getValue(SIDE)) {
                level.setBlock(anchorPos, anchorState.getFluidState().createLegacyBlock(),
                        Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
                level.levelEvent(player, LevelEvent.PARTICLES_DESTROY_BLOCK, anchorPos, Block.getId(anchorState));
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    public enum Column implements StringRepresentable {
        OUTER("outer"),
        INNER("inner");

        private final String name;

        Column(String name) {
            this.name = name;
        }

        @Override
        public String getSerializedName() {
            return name;
        }

        public Column mirror() {
            return this == OUTER ? INNER : OUTER;
        }
    }
}
