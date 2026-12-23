package com.sshakusora.shadowsandpetals.common.block.seat.sofa;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.sshakusora.shadowsandpetals.common.block.seat.AbstractSeatBlock;
import com.sshakusora.shadowsandpetals.common.util.VoxelShapeUtils;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.DyeItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.Set;

public class SofaBlock extends AbstractSeatBlock {
    public static final MapCodec<SofaBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            DyeColor.CODEC.fieldOf("color").forGetter(SofaBlock::getColor),
            propertiesCodec()
    ).apply(instance, SofaBlock::new));
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    public static final EnumProperty<SofaShape> SHAPE = EnumProperty.create("shape", SofaShape.class);

    private static final double SEAT_HEIGHT = 7.0D / 16.0D;
    private static final VoxelShape NORTH_SINGLE = Shapes.or(
            Block.box(13.5D, 0.0D, 0.5D, 15.5D, 4.0D, 14.5D),
            Block.box(13.0D, 4.0D, 0.5D, 17.0D, 11.0D, 14.5D),
            Block.box(0.5D, 0.0D, 0.5D, 2.5D, 4.0D, 14.5D),
            Block.box(-1.0D, 4.0D, 0.5D, 3.0D, 11.0D, 14.5D),
            Block.box(2.5D, 0.5D, 0.5D, 13.5D, 4.5D, 14.5D),
            Block.box(1.0D, 0.025D, 14.0D, 15.0D, 15.025D, 16.0D),
            Block.box(1.0D, 5.025D, 12.0D, 15.0D, 15.025D, 14.0D),
            Block.box(2.5D, 4.0D, 0.0D, 13.5D, 7.0D, 12.0D)
    ).optimize();
    private static final VoxelShape NORTH_CENTER = Shapes.or(
            Block.box(0.0D, 0.5D, 0.55D, 16.0D, 4.5D, 14.55D),
            Block.box(0.0D, 5.025D, 12.0D, 16.0D, 15.025D, 14.0D),
            Block.box(0.0D, 4.0D, 0.0D, 16.0D, 7.0D, 12.0D),
            Block.box(0.0D, 0.025D, 14.0D, 16.0D, 15.025D, 16.0D)
    ).optimize();
    private static final VoxelShape NORTH_LEFT_EDGE = Shapes.or(
            Block.box(0.5D, 0.0D, 0.5D, 2.5D, 4.0D, 14.5D),
            Block.box(-1.0D, 4.0D, 0.5D, 3.0D, 11.0D, 14.5D),
            Block.box(2.0D, 0.5D, 0.55D, 16.0D, 4.5D, 14.55D),
            Block.box(1.0D, 0.025D, 14.0D, 16.0D, 15.025D, 16.0D),
            Block.box(1.0D, 5.025D, 12.0D, 16.0D, 15.025D, 14.0D),
            Block.box(2.0D, 4.0D, 0.0D, 16.0D, 7.0D, 12.0D)
    ).optimize();
    private static final VoxelShape NORTH_RIGHT_EDGE = Shapes.or(
            Block.box(13.5D, 0.0D, 0.5D, 15.5D, 4.0D, 14.5D),
            Block.box(13.0D, 4.0D, 0.5D, 17.0D, 11.0D, 14.5D),
            Block.box(0.0D, 0.5D, 0.55D, 14.0D, 4.5D, 14.55D),
            Block.box(0.0D, 0.025D, 14.0D, 15.0D, 15.025D, 16.0D),
            Block.box(0.0D, 5.025D, 12.0D, 15.0D, 15.025D, 14.0D),
            Block.box(0.0D, 4.0D, 0.0D, 14.0D, 7.0D, 12.0D)
    ).optimize();
    /**
     * The unrotated contents of sofa_inner_corner.json.
     */
    private static final VoxelShape INNER_CORNER_MODEL = Shapes.or(
            Block.box(4.0D, 4.0D, 0.0D, 16.0D, 7.0D, 12.0D),
            Block.box(0.0D, 0.025D, 0.0D, 2.0D, 15.025D, 14.0D),
            Block.box(2.0D, 6.025D, 0.0D, 4.0D, 15.025D, 12.0D),
            Block.box(2.0D, 0.025D, 14.0D, 16.0D, 15.025D, 16.0D),
            Block.box(0.0D, 0.025D, 14.0D, 2.0D, 15.025D, 16.0D),
            Block.box(4.0D, 6.025D, 12.0D, 16.0D, 15.025D, 14.0D),
            Block.box(14.0D, 0.0D, 0.0D, 16.0D, 0.5D, 2.0D),
            Block.box(2.0D, 0.5D, 0.0D, 16.0D, 4.5D, 14.0D),
            Block.box(2.0D, 13.025D, 12.0D, 4.0D, 15.025D, 14.0D)
    ).optimize();
    /**
     * The unrotated contents of sofa_outer_corner.json.
     */
    private static final VoxelShape OUTER_CORNER_MODEL = Shapes.or(
            Block.box(14.0D, 0.025D, 14.0D, 16.0D, 15.025D, 16.0D),
            Block.box(14.0D, 5.025D, 12.0D, 16.0D, 15.025D, 14.0D),
            Block.box(12.0D, 4.0D, 0.0D, 16.0D, 7.0D, 12.0D),
            Block.box(5.5D, 0.5D, 0.55D, 16.0D, 4.5D, 5.55D),
            Block.box(5.5D, 0.5D, 5.55D, 16.0D, 4.5D, 16.0D),
            Block.box(0.55D, 0.5D, 5.55D, 5.5D, 4.5D, 16.0D),
            Block.box(0.55D, 0.5D, 0.55D, 5.5D, 4.5D, 5.55D),
            Block.box(0.0D, 4.0D, 12.0D, 12.0D, 7.0D, 16.0D),
            Block.box(0.0D, 4.0D, 0.0D, 12.0D, 7.0D, 12.0D),
            Block.box(12.0D, 5.025D, 14.0D, 14.0D, 15.025D, 16.0D),
            Block.box(12.0D, 5.025D, 12.0D, 14.0D, 15.025D, 14.0D),
            Block.box(0.75D, 0.0D, 0.75D, 2.75D, 1.0D, 2.75D)
    ).optimize();
    private static final VoxelShape NORTH_INNER_LEFT = rotateModel(INNER_CORNER_MODEL, 270);
    private static final VoxelShape NORTH_INNER_RIGHT = INNER_CORNER_MODEL;
    private static final VoxelShape NORTH_OUTER_LEFT = OUTER_CORNER_MODEL;
    private static final VoxelShape NORTH_OUTER_RIGHT = rotateModel(OUTER_CORNER_MODEL, 90);
    private static final Map<Direction, VoxelShape> SINGLE_SHAPES =
            VoxelShapeUtils.rotateHorizontal(NORTH_SINGLE);
    private static final Map<Direction, VoxelShape> CENTER_SHAPES =
            VoxelShapeUtils.rotateHorizontal(NORTH_CENTER);
    private static final Map<Direction, VoxelShape> LEFT_EDGE_SHAPES =
            VoxelShapeUtils.rotateHorizontal(NORTH_LEFT_EDGE);
    private static final Map<Direction, VoxelShape> RIGHT_EDGE_SHAPES =
            VoxelShapeUtils.rotateHorizontal(NORTH_RIGHT_EDGE);
    private static final Map<Direction, VoxelShape> INNER_LEFT_SHAPES =
            VoxelShapeUtils.rotateHorizontal(NORTH_INNER_LEFT);
    private static final Map<Direction, VoxelShape> INNER_RIGHT_SHAPES =
            VoxelShapeUtils.rotateHorizontal(NORTH_INNER_RIGHT);
    private static final Map<Direction, VoxelShape> OUTER_LEFT_SHAPES =
            VoxelShapeUtils.rotateHorizontal(NORTH_OUTER_LEFT);
    private static final Map<Direction, VoxelShape> OUTER_RIGHT_SHAPES =
            VoxelShapeUtils.rotateHorizontal(NORTH_OUTER_RIGHT);
    private final DyeColor color;

    public SofaBlock(DyeColor color, BlockBehaviour.Properties properties) {
        super(properties, SEAT_HEIGHT);
        this.color = color;
        registerDefaultState(defaultBlockState()
                .setValue(FACING, Direction.NORTH)
                .setValue(SHAPE, SofaShape.SINGLE)
                .setValue(WATERLOGGED, false));
    }

    public static BlockState getDyedState(BlockState state, DyeColor dyeColor) {
        return ModBlocks.SOFAS.get(dyeColor).get().defaultBlockState()
                .setValue(FACING, state.getValue(FACING))
                .setValue(SHAPE, state.getValue(SHAPE))
                .setValue(WATERLOGGED, state.getValue(WATERLOGGED));
    }

    private static boolean isRecolor(BlockState before, BlockState after) {
        return before.getBlock() instanceof SofaBlock && after.getBlock() instanceof SofaBlock
                && before.getValue(FACING) == after.getValue(FACING)
                && before.getValue(SHAPE) == after.getValue(SHAPE)
                && before.getValue(WATERLOGGED).equals(after.getValue(WATERLOGGED));
    }

    public static DyeColor getColor(BlockState state) {
        return ((SofaBlock) state.getBlock()).getColor();
    }

    public static boolean canApplyDye(BlockState state, DyeColor dyeColor) {
        return state.getBlock() instanceof SofaBlock
                && dyeColor != null
                && getColor(state) != dyeColor;
    }

    /**
     * Returns whether the state is a sofa with an armrest on the given world-space side.
     */
    public static boolean hasArm(BlockState state, Direction side) {
        if (!(state.getBlock() instanceof SofaBlock)) {
            return false;
        }
        Direction facing = state.getValue(FACING);
        return switch (state.getValue(SHAPE)) {
            case SINGLE -> side.getAxis() == facing.getClockWise().getAxis();
            case LEFT_EDGE -> side == facing.getCounterClockWise();
            case RIGHT_EDGE -> side == facing.getClockWise();
            default -> false;
        };
    }

    private static SofaShape mirrorShape(SofaShape shape) {
        return switch (shape) {
            case LEFT_EDGE -> SofaShape.RIGHT_EDGE;
            case RIGHT_EDGE -> SofaShape.LEFT_EDGE;
            case INNER_LEFT -> SofaShape.INNER_RIGHT;
            case INNER_RIGHT -> SofaShape.INNER_LEFT;
            case OUTER_LEFT -> SofaShape.OUTER_RIGHT;
            case OUTER_RIGHT -> SofaShape.OUTER_LEFT;
            default -> shape;
        };
    }

    private static VoxelShape shapeFor(BlockState state) {
        Direction facing = state.getValue(FACING);
        return switch (state.getValue(SHAPE)) {
            case SINGLE -> SINGLE_SHAPES.get(facing);
            case CENTER -> CENTER_SHAPES.get(facing);
            case LEFT_EDGE -> LEFT_EDGE_SHAPES.get(facing);
            case RIGHT_EDGE -> RIGHT_EDGE_SHAPES.get(facing);
            case INNER_LEFT -> INNER_LEFT_SHAPES.get(facing);
            case INNER_RIGHT -> INNER_RIGHT_SHAPES.get(facing);
            case OUTER_LEFT -> OUTER_LEFT_SHAPES.get(facing);
            case OUTER_RIGHT -> OUTER_RIGHT_SHAPES.get(facing);
        };
    }

    private static VoxelShape rotateModel(VoxelShape shape, int degrees) {
        return switch (Math.floorMod(degrees, 360)) {
            case 0 -> shape;
            case 90 -> VoxelShapeUtils.rotateHorizontal(shape).get(Direction.EAST);
            case 180 -> VoxelShapeUtils.rotateHorizontal(shape).get(Direction.SOUTH);
            case 270 -> VoxelShapeUtils.rotateHorizontal(shape).get(Direction.WEST);
            default -> throw new IllegalArgumentException("Sofa model rotation must be a quarter turn");
        };
    }

    @Override
    protected MapCodec<SofaBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return super.getStateForPlacement(context)
                .setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(SHAPE, SofaShape.SINGLE);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING, SHAPE);
    }

    @Override
    protected void onPlace(
            BlockState state,
            Level level,
            BlockPos pos,
            BlockState oldState,
            boolean movedByPiston
    ) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (level instanceof ServerLevel serverLevel && isRecolor(oldState, state)
                && serverLevel.getBlockTicks().hasScheduledTick(pos, oldState.getBlock())) {
            // Scheduled ticks are keyed by block type; transfer a deferred boundary retry on recolor.
            serverLevel.scheduleTick(pos, this, 20);
        }
        if (level instanceof ServerLevel serverLevel
                && oldState.getBlock() != state.getBlock()
                && !isRecolor(oldState, state)) {
            SofaConnectionManager.reconcileAfterPlacement(serverLevel, pos);
        }
    }

    @Override
    public void setPlacedBy(
            Level level,
            BlockPos pos,
            BlockState state,
            @Nullable LivingEntity placer,
            ItemStack stack
    ) {
        super.setPlacedBy(level, pos, state, placer, stack);
        if (level instanceof ServerLevel serverLevel) {
            // NeoForge defers onPlace until after setPlacedBy for player item placement,
            // so a sneaking placement is recorded here and honoured by onPlace.
            boolean isolated = placer instanceof Player player && player.isSecondaryUseActive();
            SofaConnectionManager.reconcileAfterItemPlacement(serverLevel, pos, state, isolated);
        }
    }

    /**
     * Recomputes the affected connection components after this sofa has been
     * removed. The removal is never cancelled; invalid ports are closed by
     * converting affected sections to a representable edge, corner, or single
     * shape.
     */
    @Override
    protected void onRemove(
            BlockState state,
            Level level,
            BlockPos pos,
            BlockState newState,
            boolean movedByPiston
    ) {
        super.onRemove(state, level, pos, newState, movedByPiston);
        if (level instanceof ServerLevel serverLevel
                && state.getBlock() != newState.getBlock()
                && !isRecolor(state, newState)) {
            SofaConnectionManager.reconcileAfterRemoval(serverLevel, pos);
        }
    }

    @Override
    public BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        SofaConnectionManager.retryDeferred(level, pos);
    }

    @Override
    public BlockState mirror(BlockState state, Mirror mirror) {
        BlockState mirrored = state.setValue(FACING, mirror.mirror(state.getValue(FACING)));
        return mirror == Mirror.NONE
                ? mirrored
                : mirrored.setValue(SHAPE, mirrorShape(state.getValue(SHAPE)));
    }

    @Override
    protected ItemInteractionResult useItemOn(
            ItemStack stack,
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            InteractionHand hand,
            BlockHitResult hitResult
    ) {
        // Buckets and an applicable offhand dye must run before the sitting fallback.
        if (stack.getItem() instanceof BucketItem
                || (hand == InteractionHand.MAIN_HAND && !(stack.getItem() instanceof DyeItem)
                && (player.getOffhandItem().getItem() instanceof BucketItem
                || player.getOffhandItem().getItem() instanceof DyeItem offhandDye
                && canApplyDye(state, offhandDye.getDyeColor())))) {
            return ItemInteractionResult.SKIP_DEFAULT_BLOCK_INTERACTION;
        }
        if (stack.getItem() instanceof DyeItem) {
            DyeColor dyeColor = DyeColor.getColor(stack);
            if (dyeColor != null) {
                BlockState dyedState = getDyedState(state, dyeColor);
                if (dyedState.getBlock() != state.getBlock()) {
                    if (!level.isClientSide()) {
                        if (!level.setBlock(pos, dyedState, Block.UPDATE_ALL)) {
                            return ItemInteractionResult.FAIL;
                        }
                        level.playSound(null, pos, SoundEvents.DYE_USE, SoundSource.BLOCKS, 0.45F, 0.95F);
                        if (!player.isCreative()) {
                            stack.shrink(1);
                        }
                    }
                    return ItemInteractionResult.SUCCESS;
                }
            }
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    public DyeColor getColor() {
        return color;
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return shapeFor(state);
    }

    @Override
    public VoxelShape getCollisionShape(
            BlockState state, BlockGetter level, BlockPos pos, CollisionContext context
    ) {
        return shapeFor(state);
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
        super.fallOn(level, state, pos, entity, fallDistance * 0.5F);
    }

    @Override
    public void updateEntityAfterFallOn(BlockGetter level, Entity entity) {
        if (entity.isSuppressingBounce()) {
            super.updateEntityAfterFallOn(level, entity);
            return;
        }
        Vec3 deltaMovement = entity.getDeltaMovement();
        if (deltaMovement.y < 0.0D) {
            double bounceScale = entity instanceof LivingEntity ? 1.0D : 0.8D;
            entity.setDeltaMovement(deltaMovement.x, -deltaMovement.y * 0.66D * bounceScale, deltaMovement.z);
        }
    }

    public enum SofaShape implements StringRepresentable {
        SINGLE("single", "", 0, Set.of()),
        LEFT_EDGE("left_edge", "left_edge", 0, Set.of(new SofaPort(Direction.EAST, Direction.SOUTH))),
        RIGHT_EDGE("right_edge", "right_edge", 0, Set.of(new SofaPort(Direction.WEST, Direction.SOUTH))),
        CENTER("center", "center", 0, Set.of(
                new SofaPort(Direction.EAST, Direction.SOUTH),
                new SofaPort(Direction.WEST, Direction.SOUTH))),
        INNER_LEFT("inner_left", "inner_corner", 270, Set.of(
                new SofaPort(Direction.NORTH, Direction.WEST),
                new SofaPort(Direction.EAST, Direction.SOUTH))),
        INNER_RIGHT("inner_right", "inner_corner", 0, Set.of(
                new SofaPort(Direction.NORTH, Direction.WEST),
                new SofaPort(Direction.EAST, Direction.SOUTH))),
        OUTER_LEFT("outer_left", "outer_corner", 0, Set.of(
                new SofaPort(Direction.SOUTH, Direction.EAST),
                new SofaPort(Direction.EAST, Direction.SOUTH))),
        OUTER_RIGHT("outer_right", "outer_corner", 90, Set.of(
                new SofaPort(Direction.SOUTH, Direction.EAST),
                new SofaPort(Direction.EAST, Direction.SOUTH)));

        private final String name;
        private final String modelSuffix;
        private final int modelRotationDegrees;
        private final Set<SofaPort> localPorts;

        SofaShape(
                String name,
                String modelSuffix,
                int modelRotationDegrees,
                Set<SofaPort> localPorts
        ) {
            this.name = name;
            this.modelSuffix = modelSuffix;
            this.modelRotationDegrees = modelRotationDegrees;
            this.localPorts = localPorts;
        }

        /**
         * Returns the extra clockwise model rotation used by the asymmetric
         * corner mesh, in degrees. This is shared by blockstate generation
         * and connection validation so the topology follows the rendered
         * model if these rotations ever change.
         */
        public int modelRotationDegrees() {
            return modelRotationDegrees;
        }

        /**
         * Returns the complete blockstate Y rotation for this shape.
         */
        public int modelRotationDegrees(Direction facing) {
            int facingRotation = switch (facing) {
                case NORTH -> 0;
                case EAST -> 90;
                case SOUTH -> 180;
                case WEST -> 270;
                default -> throw new IllegalArgumentException(
                        "Sofa facing must be horizontal: " + facing);
            };
            return facingRotation + modelRotationDegrees();
        }

        /**
         * Returns the physical model suffix used by data generation.
         */
        public String modelSuffix() {
            return modelSuffix;
        }

        /**
         * Returns the complete set of local model ports before rotation.
         */
        Set<SofaPort> localPorts() {
            return localPorts;
        }

        @Override
        public String getSerializedName() {
            return name;
        }
    }
}
