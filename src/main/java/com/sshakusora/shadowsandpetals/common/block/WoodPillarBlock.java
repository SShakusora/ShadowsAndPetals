package com.sshakusora.shadowsandpetals.common.block;

import com.mojang.serialization.MapCodec;
import com.sshakusora.shadowsandpetals.api.client.BlockHighlightRenderable;
import com.sshakusora.shadowsandpetals.client.outline.WoodPillarOutlineRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;

public class WoodPillarBlock extends RotatedPillarBlock
        implements SimpleWaterloggedBlock, BlockHighlightRenderable {
    public static final MapCodec<WoodPillarBlock> CODEC = simpleCodec(WoodPillarBlock::new);
    public static final BooleanProperty WATERLOGGED = BlockStateProperties.WATERLOGGED;

    private static final double CENTER = 8.0D;
    private static final double CORNER_CUT = 4.68629D;
    private static final double OCTAGON_LIMIT = 16.0D - CORNER_CUT;
    private static final VoxelShape X_SHAPE = createShape(Direction.Axis.X);
    private static final VoxelShape Y_SHAPE = createShape(Direction.Axis.Y);
    private static final VoxelShape Z_SHAPE = createShape(Direction.Axis.Z);

    public WoodPillarBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState()
                .setValue(WATERLOGGED, false)
                .setValue(AXIS, Direction.Axis.Y));
    }

    private static VoxelShape shapeFor(BlockState state) {
        return switch (state.getValue(AXIS)) {
            case X -> X_SHAPE;
            case Y -> Y_SHAPE;
            case Z -> Z_SHAPE;
        };
    }

    // Each cross-section strip spans the full length of the pillar.
    private static VoxelShape createShape(Direction.Axis axis) {
        VoxelShape shape = Shapes.empty();
        for (int second = 0; second < 16; second++) {
            int min = 16;
            int max = -1;
            for (int first = 0; first < 16; first++) {
                if (Math.abs(first + 0.5D - CENTER) + Math.abs(second + 0.5D - CENTER) <= OCTAGON_LIMIT) {
                    min = Math.min(min, first);
                    max = Math.max(max, first);
                }
            }
            if (max < min) {
                continue;
            }
            VoxelShape strip = switch (axis) {
                case X -> Block.box(0, min, second, 16, max + 1, second + 1);
                case Y -> Block.box(min, 0, second, max + 1, 16, second + 1);
                case Z -> Block.box(min, second, 0, max + 1, second + 1, 16);
            };
            shape = Shapes.or(shape, strip);
        }
        return shape.optimize();
    }

    @Override
    public MapCodec<? extends RotatedPillarBlock> codec() {
        return CODEC;
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public boolean render(BlockState state, RenderHighlightEvent.Block event) {
        WoodPillarOutlineRenderer.render(
                state,
                event.getPoseStack(),
                event.getMultiBufferSource(),
                event.getTarget().getBlockPos(),
                event.getCamera().getPosition()
        );
        return true;
    }

    @Override
    protected VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
        return shapeFor(state);
    }

    @Override
    protected boolean useShapeForLightOcclusion(BlockState state) {
        return true;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(
                AXIS,
                context.getClickedFace().getAxis()
        ).setValue(
                WATERLOGGED,
                context.getLevel().getFluidState(context.getClickedPos()).getType() == Fluids.WATER
        );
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
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    public FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WATERLOGGED, AXIS);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapeFor(state);
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapeFor(state);
    }
}
