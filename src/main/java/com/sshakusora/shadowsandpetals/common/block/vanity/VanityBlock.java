package com.sshakusora.shadowsandpetals.common.block.vanity;

import com.mojang.serialization.MapCodec;
import com.sshakusora.shadowsandpetals.api.client.BlockHighlightRenderable;
import com.sshakusora.shadowsandpetals.client.outline.VanityOutlineRenderer;
import com.sshakusora.shadowsandpetals.common.blockentity.VanityBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.util.RandomSource;
import net.minecraft.world.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class VanityBlock extends BaseEntityBlock implements SimpleWaterloggedBlock, BlockHighlightRenderable {
    public static final MapCodec<VanityBlock> CODEC = simpleCodec(VanityBlock::new);
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    public static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    public VanityBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState()
                .setValue(FACING, Direction.NORTH)
                .setValue(HALF, DoubleBlockHalf.LOWER)
                .setValue(WATERLOGGED, false));
    }

    @Override
    protected MapCodec<VanityBlock> codec() {
        return CODEC;
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER ? new VanityBlockEntity(pos, state) : null;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        BlockPos abovePos = pos.above();
        Level level = context.getLevel();
        if (abovePos.getY() >= level.getMaxBuildHeight() || !level.getBlockState(abovePos).canBeReplaced(context)) {
            return null;
        }

        return defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(WATERLOGGED, level.getFluidState(pos).getType() == Fluids.WATER);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        level.setBlock(
                pos.above(),
                state.setValue(HALF, DoubleBlockHalf.UPPER)
                        .setValue(WATERLOGGED, level.getFluidState(pos.above()).getType() == Fluids.WATER),
                Block.UPDATE_ALL
        );
        level.scheduleTick(pos, this, 1);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        return canOpenDrawer(state, level, pos, hitResult) ? openMenu(state, level, pos, player) : InteractionResult.PASS;
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        if (!canOpenDrawer(state, level, pos, hitResult)) {
            return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
        }
        openMenu(state, level, pos, player);
        return ItemInteractionResult.sidedSuccess(level.isClientSide());
    }

    private InteractionResult openMenu(BlockState state, Level level, BlockPos pos, Player player) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        VanityBlockEntity vanityBlockEntity = getVanityBlockEntity(level, state, pos);
        if (vanityBlockEntity != null) {
            player.openMenu(vanityBlockEntity);
            player.awardStat(Stats.OPEN_BARREL);
        }
        return InteractionResult.CONSUME;
    }

    private boolean canOpenDrawer(BlockState state, Level level, BlockPos pos, BlockHitResult hitResult) {
        Direction facing = state.getValue(FACING);
        Direction hitFace = hitResult.getDirection();
        if (hitFace == facing.getOpposite()) {
            return false;
        }

        if (hitFace.getAxis().isVertical() && state.getValue(HALF) != DoubleBlockHalf.LOWER) {
            return false;
        }

        BlockPos basePos = getBasePos(state, pos);
        float drawerTravelLimit = VanityGeometry.computeDrawerTravelLimit(level, basePos, facing);
        if (!level.isClientSide() && level.getBlockEntity(basePos) instanceof VanityBlockEntity vanity) {
            vanity.updateDrawerTravelLimit(drawerTravelLimit);
        }
        return drawerTravelLimit > VanityGeometry.MIN_DRAWER_OPEN_DISTANCE;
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

        if (state.getValue(HALF) == DoubleBlockHalf.LOWER && direction == state.getValue(FACING)) {
            level.scheduleTick(pos, this, 1);
        }

        DoubleBlockHalf half = state.getValue(HALF);
        if (direction.getAxis() == Direction.Axis.Y) {
            Direction expectedDirection = half == DoubleBlockHalf.LOWER ? Direction.UP : Direction.DOWN;
            if (direction == expectedDirection) {
                if (neighborState.is(this) && neighborState.getValue(HALF) != half
                        && neighborState.getValue(FACING) == state.getValue(FACING)) {
                    return state;
                }
                return state.getValue(WATERLOGGED)
                        ? Fluids.WATER.defaultFluidState().createLegacyBlock()
                        : Blocks.AIR.defaultBlockState();
            }
        }

        return half == DoubleBlockHalf.LOWER && direction == Direction.DOWN && !state.canSurvive(level, pos)
                ? state.getValue(WATERLOGGED)
                ? Fluids.WATER.defaultFluidState().createLegacyBlock()
                : Blocks.AIR.defaultBlockState()
                : super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (state.getValue(HALF) == DoubleBlockHalf.LOWER) {
            return true;
        }
        BlockState below = level.getBlockState(pos.below());
        return below.is(this) && below.getValue(HALF) == DoubleBlockHalf.LOWER
                && below.getValue(FACING) == state.getValue(FACING);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide() && (player.isCreative() || !player.hasCorrectToolForDrops(state, level, pos))) {
            if (state.getValue(HALF) == DoubleBlockHalf.UPPER) {
                BlockPos belowPos = pos.below();
                BlockState below = level.getBlockState(belowPos);
                if (below.is(this) && below.getValue(HALF) == DoubleBlockHalf.LOWER) {
                    level.setBlock(belowPos, below.getFluidState().createLegacyBlock(),
                            Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
                    level.levelEvent(player, 2001, belowPos, Block.getId(below));
                }
            }
        }

        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        return state.getValue(HALF) == DoubleBlockHalf.UPPER ? List.of() : super.getDrops(state, params);
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, HALF, WATERLOGGED);
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        return state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return VanityGeometry.shape(state);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return getShape(state, level, pos, context);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
        return AbstractContainerMenu.getRedstoneSignalFromBlockEntity(getBaseBlockEntity(level, state, pos));
    }

    @Override
    public PushReaction getPistonPushReaction(BlockState state) {
        return PushReaction.BLOCK;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        BlockPos basePos = getBasePos(state, pos);
        VanityBlockEntity vanityBlockEntity = getVanityBlockEntity(level, state, pos);
        if (vanityBlockEntity != null) {
            vanityBlockEntity.updateDrawerTravelLimit(VanityGeometry.computeDrawerTravelLimit(level, basePos, state.getValue(FACING)));
            vanityBlockEntity.recheckOpen();
        }
    }

    @Override
    protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int param) {
        BlockEntity blockEntity = getBaseBlockEntity(level, state, pos);
        return blockEntity != null && blockEntity.triggerEvent(id, param);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState replacement, boolean moving) {
        if (state.getValue(HALF) == DoubleBlockHalf.LOWER) {
            Containers.dropContentsOnDestroy(state, replacement, level, pos);
        }
        super.onRemove(state, level, pos, replacement, moving);
    }

    @Override
    protected @Nullable MenuProvider getMenuProvider(BlockState state, Level level, BlockPos pos) {
        return getVanityBlockEntity(level, state, pos);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public boolean render(BlockState state, RenderHighlightEvent.Block event) {
        return VanityOutlineRenderer.render(state, event);
    }

    public static BlockPos getBasePos(BlockState state, BlockPos pos) {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos : pos.below();
    }

    private static @Nullable BlockEntity getBaseBlockEntity(Level level, BlockState state, BlockPos pos) {
        return level.getBlockEntity(getBasePos(state, pos));
    }

    private static @Nullable VanityBlockEntity getVanityBlockEntity(Level level, BlockState state, BlockPos pos) {
        BlockEntity blockEntity = getBaseBlockEntity(level, state, pos);
        return blockEntity instanceof VanityBlockEntity vanityBlockEntity ? vanityBlockEntity : null;
    }

}
