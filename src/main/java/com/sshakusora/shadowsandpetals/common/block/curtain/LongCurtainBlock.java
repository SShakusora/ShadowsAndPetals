package com.sshakusora.shadowsandpetals.common.block.curtain;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.sshakusora.shadowsandpetals.common.util.VoxelShapeUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
 * A two-block-tall curtain. The lower half holds the single anchor BlockEntity.
 */
public class LongCurtainBlock extends AbstractCurtainBlock {
    public static final MapCodec<LongCurtainBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            DyeColor.CODEC.fieldOf("color").forGetter(AbstractCurtainBlock::color),
            propertiesCodec()).apply(instance, LongCurtainBlock::new));
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;

    private static final VoxelShape RAIL_BOX = Block.box(0, 14, 14, 16, 16, 16);
    private static final Map<Direction, VoxelShape> CLOSED_LOWER_SHAPES =
            VoxelShapeUtils.rotateHorizontal(Block.box(0, 3, 13, 16, 16, 16));
    private static final Map<Direction, VoxelShape> CLOSED_UPPER_SHAPES =
            VoxelShapeUtils.rotateHorizontal(Block.box(0, 0, 13, 16, 16, 16));
    private static final Map<Direction, VoxelShape> OPEN_LOWER_RIGHT_SHAPES =
            VoxelShapeUtils.rotateHorizontal(Block.box(0, 3, 12, 4, 16, 17));
    private static final Map<Direction, VoxelShape> OPEN_LOWER_LEFT_SHAPES =
            VoxelShapeUtils.rotateHorizontal(Block.box(12, 3, 12, 16, 16, 17));
    private static final Map<Direction, VoxelShape> OPEN_UPPER_RIGHT_SHAPES =
            VoxelShapeUtils.rotateHorizontal(Shapes.or(Block.box(0, 0, 12, 4, 16, 17), RAIL_BOX).optimize());
    private static final Map<Direction, VoxelShape> OPEN_UPPER_LEFT_SHAPES =
            VoxelShapeUtils.rotateHorizontal(Shapes.or(Block.box(12, 0, 12, 16, 16, 17), RAIL_BOX).optimize());

    public LongCurtainBlock(DyeColor color, Properties properties) {
        super(color, properties);
        registerDefaultState(defaultBlockState().setValue(HALF, DoubleBlockHalf.LOWER));
    }

    @Override
    public Size size() {
        return Size.LONG;
    }

    @Override
    public boolean isAnchor(BlockState state) {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER;
    }

    @Override
    public BlockPos anchorOf(BlockPos pos, BlockState state) {
        return state.getValue(HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
    }

    @Override
    public BlockPos railPosOf(BlockPos anchor) {
        return anchor.above();
    }

    @Override
    public BlockPos[] structurePositions(BlockPos anchor, BlockState anchorState) {
        return new BlockPos[]{anchor, anchor.above()};
    }

    @Override
    public boolean isValidStructure(Level level, BlockPos anchor, BlockState anchorState) {
        if (!anchorState.is(this) || anchorState.getValue(HALF) != DoubleBlockHalf.LOWER) {
            return false;
        }
        BlockState upper = level.getBlockState(anchor.above());
        return upper.is(this)
                && upper.getValue(HALF) == DoubleBlockHalf.UPPER
                && upper.getValue(FACING) == anchorState.getValue(FACING)
                && upper.getValue(SIDE) == anchorState.getValue(SIDE);
    }

    @Override
    protected MapCodec<? extends LongCurtainBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(HALF);
    }

    @Override
    public @Nullable BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos clickedPos = context.getClickedPos();
        Level level = context.getLevel();
        boolean belowReplaceable = level.getBlockState(clickedPos.below()).canBeReplaced(context);
        DoubleBlockHalf halfAtClick = belowReplaceable ? DoubleBlockHalf.UPPER : DoubleBlockHalf.LOWER;
        BlockPos lowerPos = belowReplaceable ? clickedPos.below() : clickedPos;
        BlockPos upperPos = belowReplaceable ? clickedPos : clickedPos.above();
        if (!level.getBlockState(lowerPos).canBeReplaced(context)
                || !level.getBlockState(upperPos).canBeReplaced(context)) {
            return null;
        }
        boolean powered = level.hasNeighborSignal(lowerPos) || level.hasNeighborSignal(upperPos);
        Direction facing = context.getHorizontalDirection().getOpposite();
        CurtainSide side = CurtainStructure.sideForPlacement(
                level,
                upperPos,
                facing,
                context.getPlayer() != null && context.getPlayer().isSecondaryUseActive()
        );
        return defaultBlockState()
                .setValue(FACING, facing)
                .setValue(HALF, halfAtClick)
                .setValue(SIDE, side)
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
        if (state.getValue(SIDE) == CurtainSide.LEFT) {
            return (upper ? OPEN_UPPER_LEFT_SHAPES : OPEN_LOWER_LEFT_SHAPES).get(facing);
        }
        return (upper ? OPEN_UPPER_RIGHT_SHAPES : OPEN_LOWER_RIGHT_SHAPES).get(facing);
    }

    @Override
    public void setPlacedBy(
            Level level, BlockPos pos, BlockState state,
            @Nullable LivingEntity placer, ItemStack stack
    ) {
        if (placer == null) {
            return;
        }
        super.setPlacedBy(level, pos, state, placer, stack);
        boolean lower = state.getValue(HALF) == DoubleBlockHalf.LOWER;
        BlockPos otherPos = lower ? pos.above() : pos.below();
        DoubleBlockHalf otherHalf = lower ? DoubleBlockHalf.UPPER : DoubleBlockHalf.LOWER;
        level.setBlock(otherPos, state.setValue(HALF, otherHalf), Block.UPDATE_ALL);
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
        DoubleBlockHalf half = state.getValue(HALF);
        Direction expected = half == DoubleBlockHalf.LOWER ? Direction.UP : Direction.DOWN;
        if (direction == expected
                && !(neighborState.is(this) && neighborState.getValue(HALF) != half)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide()
                && (player.isCreative() || !player.hasCorrectToolForDrops(state, level, pos))
                && state.getValue(HALF) == DoubleBlockHalf.UPPER) {
            BlockPos belowPos = pos.below();
            BlockState below = level.getBlockState(belowPos);
            if (below.is(this) && below.getValue(HALF) == DoubleBlockHalf.LOWER) {
                level.setBlock(belowPos, below.getFluidState().createLegacyBlock(),
                        Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
                level.levelEvent(player, LevelEvent.PARTICLES_DESTROY_BLOCK, belowPos, Block.getId(below));
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }
}
