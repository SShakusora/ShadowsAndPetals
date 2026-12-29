package com.sshakusora.shadowsandpetals.common.block.curtain;

import com.mojang.serialization.MapCodec;
import com.sshakusora.shadowsandpetals.api.client.BlockHighlightRenderable;
import com.sshakusora.shadowsandpetals.client.outline.CurtainOutlineRenderer;
import com.sshakusora.shadowsandpetals.common.blockentity.curtain.CurtainBlockEntity;
import com.sshakusora.shadowsandpetals.init.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;
import org.jetbrains.annotations.Nullable;

/**
 * Common interaction, redstone, and single-anchor animation behavior for every curtain size.
 */
public abstract class AbstractCurtainBlock extends BaseEntityBlock implements BlockHighlightRenderable {
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final EnumProperty<CurtainSide> SIDE = EnumProperty.create("side", CurtainSide.class);
    public static final BooleanProperty OPEN = BlockStateProperties.OPEN;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    public static final int ANIMATION_TICKS = 12;

    private final DyeColor color;

    protected AbstractCurtainBlock(DyeColor color, Properties properties) {
        super(properties);
        this.color = color;
        registerDefaultState(defaultBlockState()
                .setValue(FACING, Direction.NORTH)
                .setValue(SIDE, CurtainSide.LEFT)
                .setValue(OPEN, false)
                .setValue(POWERED, false));
    }

    public static boolean isAnimating(Level level, BlockPos pos, BlockState state) {
        if (!(state.getBlock() instanceof AbstractCurtainBlock curtain)) {
            return false;
        }
        BlockPos anchorPos = curtain.anchorOf(pos, state);
        if (!(level.getBlockEntity(anchorPos) instanceof CurtainBlockEntity blockEntity)) {
            return false;
        }
        return level.isClientSide()
                ? blockEntity.shouldRenderAnimation()
                : blockEntity.isServerAnimating(level.getGameTime());
    }

    public DyeColor color() {
        return color;
    }

    public abstract Size size();

    public boolean isAnchor(BlockState state) {
        return true;
    }

    public BlockPos anchorOf(BlockPos pos, BlockState state) {
        return pos;
    }

    public BlockPos railPosOf(BlockPos anchor) {
        return anchor;
    }

    public BlockPos[] structurePositions(BlockPos anchor, BlockState anchorState) {
        return new BlockPos[]{anchor};
    }

    public boolean isValidStructure(Level level, BlockPos anchor, BlockState anchorState) {
        return anchorState.is(this) && isAnchor(anchorState);
    }

    @Override
    protected abstract MapCodec<? extends AbstractCurtainBlock> codec();

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, SIDE, OPEN, POWERED);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        // ModelData hides static chunk geometry independently while the anchor BER animates.
        return RenderShape.MODEL;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return isAnchor(state) ? ModBlockEntities.CURTAIN.get().create(pos, state) : null;
    }

    @Override
    public @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(
            Level level, BlockState state, BlockEntityType<T> type
    ) {
        return level.isClientSide && isAnchor(state)
                ? createTickerHelper(type, ModBlockEntities.CURTAIN.get(),
                (clientLevel, pos, clientState, curtain) -> curtain.clientTick())
                : null;
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult
    ) {
        if (isAnimating(level, pos, state)) {
            return InteractionResult.CONSUME;
        }
        if (CurtainStructure.isPoweredPair(level, pos, state)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide()) {
            CurtainStructure.togglePair(level, pos, !state.getValue(OPEN));
        }
        return InteractionResult.sidedSuccess(level.isClientSide());
    }

    @Override
    protected ItemInteractionResult useItemOn(
            ItemStack itemStack,
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hitResult
    ) {
        if (isAnimating(level, pos, state)) {
            return ItemInteractionResult.CONSUME;
        }
        return super.useItemOn(itemStack, state, level, pos, player, hand, hitResult);
    }

    @Override
    protected void neighborChanged(
            BlockState state, Level level, BlockPos pos, Block block,
            BlockPos fromPos, boolean movedByPiston
    ) {
        if (level.isClientSide()) {
            return;
        }
        boolean powered = CurtainStructure.resolve(level, pos)
                .map(structure -> structure.hasLiveRedstoneSignal(level))
                .orElseGet(() -> level.hasNeighborSignal(pos));
        if (powered != state.getValue(POWERED)) {
            if (powered != state.getValue(OPEN)) {
                CurtainStructure.togglePair(level, pos, powered);
            } else {
                CurtainStructure.setPowered(level, pos, powered);
            }
        }
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        if (mirror == Mirror.NONE) {
            return state;
        }
        return state.rotate(mirror.getRotation(state.getValue(FACING)))
                .setValue(SIDE, state.getValue(SIDE).mirror());
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public boolean render(BlockState state, RenderHighlightEvent.Block event) {
        return CurtainOutlineRenderer.render(state, event);
    }

    @Override
    protected abstract VoxelShape getShape(
            BlockState state, BlockGetter level, BlockPos pos, CollisionContext context
    );

    public enum Size implements StringRepresentable {
        CURTAIN("curtain"),
        LONG("long_curtain"),
        LARGE("large_curtain");

        private final String name;

        Size(String name) {
            this.name = name;
        }

        public static @Nullable Size byName(String name) {
            for (Size size : values()) {
                if (size.name.equals(name)) {
                    return size;
                }
            }
            return null;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}
