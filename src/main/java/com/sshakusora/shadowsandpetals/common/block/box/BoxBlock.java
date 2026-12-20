package com.sshakusora.shadowsandpetals.common.block.box;

import com.mojang.serialization.MapCodec;
import com.sshakusora.shadowsandpetals.common.blockentity.box.BoxBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class BoxBlock extends BaseEntityBlock {
    public static final MapCodec<BoxBlock> CODEC = simpleCodec(BoxBlock::new);
    public static final EnumProperty<SlabType> TYPE = BlockStateProperties.SLAB_TYPE;
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;

    private static final VoxelShape BOTTOM_SHAPE = Shapes.or(
            Block.box(0.0D, 0.0D, 0.0D, 16.0D, 1.0D, 16.0D),
            Block.box(0.0D, 1.0D, 0.0D, 1.0D, 8.0D, 15.0D),
            Block.box(0.0D, 1.0D, 15.0D, 15.0D, 8.0D, 16.0D),
            Block.box(15.0D, 1.0D, 1.0D, 16.0D, 8.0D, 16.0D),
            Block.box(1.0D, 1.0D, 0.0D, 16.0D, 8.0D, 1.0D)
    ).optimize();
    private static final VoxelShape TOP_SHAPE = Shapes.or(
            Block.box(0.0D, 8.0D, 0.0D, 16.0D, 9.0D, 16.0D),
            Block.box(0.0D, 9.0D, 0.0D, 1.0D, 16.0D, 15.0D),
            Block.box(0.0D, 9.0D, 15.0D, 15.0D, 16.0D, 16.0D),
            Block.box(15.0D, 9.0D, 1.0D, 16.0D, 16.0D, 16.0D),
            Block.box(1.0D, 9.0D, 0.0D, 16.0D, 16.0D, 1.0D)
    ).optimize();
    private static final VoxelShape DOUBLE_SHAPE = Shapes.or(
            TOP_SHAPE,
            Block.box(0.0D, 0.0D, 0.0D, 16.0D, 8.0D, 16.0D)
    ).optimize();

    public BoxBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState()
                .setValue(FACING, Direction.NORTH)
                .setValue(TYPE, SlabType.BOTTOM));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapeFor(state.getValue(TYPE));
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapeFor(state.getValue(TYPE));
    }

    private static VoxelShape shapeFor(SlabType type) {
        return switch (type) {
            case DOUBLE -> DOUBLE_SHAPE;
            case TOP -> TOP_SHAPE;
            default -> BOTTOM_SHAPE;
        };
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        List<ItemStack> drops = super.getDrops(state, params);
        if (drops.isEmpty()) {
            return drops;
        }

        if (!(params.getOptionalParameter(LootContextParams.BLOCK_ENTITY) instanceof BoxBlockEntity box)) {
            return state.getValue(TYPE) == SlabType.DOUBLE
                    ? List.of(new ItemStack(asItem()), new ItemStack(asItem()))
                    : List.of(new ItemStack(asItem()));
        }
        if (state.getValue(TYPE) == SlabType.DOUBLE) {
            return List.of(
                    BoxContents.createSingleBox(asItem(), box.halfContents(false),
                            box.getType(), params.getLevel().registryAccess()),
                    BoxContents.createSingleBox(asItem(), box.halfContents(true),
                            box.getType(), params.getLevel().registryAccess()));
        }
        return List.of(BoxContents.createSingleBox(
                asItem(), box.halfContents(state.getValue(TYPE) == SlabType.TOP),
                box.getType(), params.getLevel().registryAccess()));
    }

    @Override
    public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player) {
        if (!(level.getBlockEntity(pos) instanceof BoxBlockEntity box)) {
            return new ItemStack(asItem());
        }
        if (state.getValue(TYPE) == SlabType.DOUBLE) {
            if (player.isCreative()) {
                return BoxContents.createDoubleBox(
                        asItem(), box.halfContents(false), box.halfContents(true),
                        box.getType(), level.registryAccess());
            }
            boolean top = target.getLocation().y - pos.getY() >= 0.5D;
            return BoxContents.createSingleBox(
                    asItem(), box.halfContents(top), box.getType(), level.registryAccess());
        }
        return BoxContents.createSingleBox(
                asItem(), box.halfContents(state.getValue(TYPE) == SlabType.TOP),
                box.getType(), level.registryAccess());
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new BoxBlockEntity(pos, state);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState currentState = context.getLevel().getBlockState(context.getClickedPos());
        if (currentState.is(this)) {
            if (currentState.getValue(TYPE) == SlabType.DOUBLE
                    || BoxContents.isDoubleBox(context.getItemInHand())) {
                return null;
            }

            return currentState.setValue(TYPE, SlabType.DOUBLE);
        }

        BlockState state = defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getOpposite());
        if (BoxContents.isDoubleBox(context.getItemInHand())) {
            return state.setValue(TYPE, SlabType.DOUBLE);
        }

        Direction face = context.getClickedFace();
        boolean top = face == Direction.DOWN
                || (face != Direction.UP && context.getClickLocation().y - context.getClickedPos().getY() > 0.5D);
        return state.setValue(TYPE, top ? SlabType.TOP : SlabType.BOTTOM);
    }

    @Override
    public boolean canBeReplaced(BlockState state, BlockPlaceContext context) {
        if (!context.getItemInHand().is(asItem()) || BoxContents.isDoubleBox(context.getItemInHand())) {
            return false;
        }

        SlabType type = state.getValue(TYPE);
        if (type == SlabType.DOUBLE) {
            return false;
        }

        if (!context.replacingClickedOnBlock()) {
            return true;
        }

        boolean upper = context.getClickLocation().y - context.getClickedPos().getY() > 0.5D;
        Direction face = context.getClickedFace();
        return type == SlabType.BOTTOM
                ? face == Direction.UP || upper && face.getAxis().isHorizontal()
                : face == Direction.DOWN || !upper && face.getAxis().isHorizontal();
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, TYPE);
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
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, @Nullable LivingEntity placer, ItemStack stack) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (!level.isClientSide) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity != null) {
                blockEntity.setChanged();
                level.sendBlockUpdated(pos, state, state, Block.UPDATE_CLIENTS);
            }
        }
    }
}
