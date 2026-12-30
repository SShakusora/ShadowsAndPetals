package com.sshakusora.shadowsandpetals.common.block.rockery;

import com.mojang.serialization.MapCodec;
import com.sshakusora.shadowsandpetals.common.blockentity.RockeryBlockEntity;
import com.sshakusora.shadowsandpetals.common.item.RockeryBlockItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * A rock spanning one or more blocks. Each block entity stores the size and its own
 * part, so removing any part removes the whole structure. Only part 0 has drops.
 */
public class RockeryBlock extends HorizontalDirectionalBlock
        implements EntityBlock, SimpleWaterloggedBlock {
    public static final MapCodec<RockeryBlock> CODEC = simpleCodec(RockeryBlock::new);
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    public RockeryBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState()
                .setValue(FACING, Direction.SOUTH)
                .setValue(WATERLOGGED, false));
    }

    public static RockeryPart partAt(BlockGetter level, BlockPos pos) {
        return level.getBlockEntity(pos) instanceof RockeryBlockEntity rockery ? rockery.getPart() : RockeryPart.DEFAULT;
    }

    public static BlockPos rootPos(BlockGetter level, BlockPos pos, BlockState state) {
        RockeryPart part = partAt(level, pos);
        return pos.subtract(part.dimensions().worldOffset(part.index(), state.getValue(FACING)));
    }

    private static void setPart(Level level, BlockPos pos, RockeryPart part) {
        if (level.getBlockEntity(pos) instanceof RockeryBlockEntity rockery) {
            rockery.setPart(part);
        }
    }

    /**
     * Places one part of the structure rooted at the given position, keeping water that is already there.
     */
    void placePart(Level level, BlockPos root, Direction facing, RockeryPart part, int flags) {
        BlockPos pos = root.offset(part.dimensions().worldOffset(part.index(), facing));
        level.setBlock(pos, defaultBlockState().setValue(FACING, facing)
                .setValue(WATERLOGGED, level.getFluidState(pos).getType() == Fluids.WATER), flags);
        setPart(level, pos, part);
    }

    @Override
    protected MapCodec<RockeryBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RockeryBlockEntity(pos, state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, WATERLOGGED);
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Level level = context.getLevel();
        BlockPos root = context.getClickedPos();
        Direction facing = context.getHorizontalDirection().getClockWise();
        RockeryDimensions dimensions = RockeryBlockItem.getSize(context.getItemInHand());
        for (int part = 1; part < dimensions.partCount(); part++) {
            BlockPos pos = root.offset(dimensions.worldOffset(part, facing));
            // Positions above the world report replaceable void air.
            if (level.isOutsideBuildHeight(pos) || !level.getWorldBorder().isWithinBounds(pos)
                    || !level.getBlockState(pos).canBeReplaced(context)) {
                return null;
            }
        }
        return defaultBlockState().setValue(FACING, facing)
                .setValue(WATERLOGGED, level.getFluidState(root).getType() == Fluids.WATER);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        if (stack == null || !stack.is(asItem())) {
            return;
        }
        RockeryDimensions dimensions = RockeryBlockItem.getSize(stack);
        setPart(level, pos, new RockeryPart(dimensions, 0));
        for (int part = 1; part < dimensions.partCount(); part++) {
            placePart(level, pos, state.getValue(FACING), new RockeryPart(dimensions, part), Block.UPDATE_ALL);
        }
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        BlockPos root = rootPos(level, pos, state);
        if (!level.isClientSide && !root.equals(pos)) {
            BlockState rootState = level.getBlockState(root);
            if (isSameStructure(rootState, state)) {
                // Drop the root with the player's tool, then remove it without shape updates so the
                // mined part is still present when the game mode removes it. That removal takes the rest.
                if (!player.isCreative() && player.hasCorrectToolForDrops(state, level, pos)) {
                    dropResources(rootState, level, root, level.getBlockEntity(root), player, player.getMainHandItem());
                }
                level.setBlock(root, rootState.getFluidState().createLegacyBlock(),
                        Block.UPDATE_ALL | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
                level.levelEvent(null, LevelEvent.PARTICLES_DESTROY_BLOCK, root, Block.getId(rootState));
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    /**
     * Compares states only: structure templates and commands update neighbors before they load block entities.
     */
    private boolean isSameStructure(BlockState other, BlockState state) {
        return other.is(this) && other.getValue(FACING) == state.getValue(FACING);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
                                     LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        if (!isSameStructure(neighborState, state)) {
            RockeryDimensions dimensions = partAt(level, pos).dimensions();
            BlockPos root = rootPos(level, pos, state);
            for (int part = 0; part < dimensions.partCount(); part++) {
                if (root.offset(dimensions.worldOffset(part, state.getValue(FACING))).equals(neighborPos)) {
                    return Blocks.AIR.defaultBlockState();
                }
            }
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    /**
     * The loot table describes a single block of rock and is rolled once for each part.
     */
    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        RockeryPart part = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof RockeryBlockEntity rockery
                ? rockery.getPart() : RockeryPart.DEFAULT;
        List<ItemStack> drops = new ArrayList<>();
        if (part.index() == 0) {
            for (int roll = 0; roll < part.dimensions().partCount(); roll++) {
                drops.addAll(super.getDrops(state, params));
            }
        }
        return drops;
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return RockeryBlockItem.create(partAt(level, pos).dimensions());
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return !state.getValue(WATERLOGGED);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return RockeryShapes.get(partAt(level, pos), state.getValue(FACING));
    }
}
