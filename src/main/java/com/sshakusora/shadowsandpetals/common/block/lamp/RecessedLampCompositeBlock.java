package com.sshakusora.shadowsandpetals.common.block.lamp;

import com.mojang.serialization.MapCodec;
import com.sshakusora.shadowsandpetals.common.blockentity.RecessedLampBlockEntity;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public final class RecessedLampCompositeBlock extends BaseEntityBlock implements SimpleWaterloggedBlock {
    public static final MapCodec<RecessedLampCompositeBlock> CODEC =
            simpleCodec(RecessedLampCompositeBlock::new);
    public static final EnumProperty<RecessedLampBlock.Mount> MOUNT = EnumProperty.create(
            "mount",
            RecessedLampBlock.Mount.class,
            RecessedLampBlock.Mount.FLOOR_SLAB,
            RecessedLampBlock.Mount.CEILING_SLAB
    );
    public static final BooleanProperty OCCLUDES = BooleanProperty.create("occludes");

    private static final VoxelShape BOTTOM_SLAB_SHAPE = box(0.0, 0.0, 0.0, 16.0, 8.0, 16.0);
    private static final VoxelShape TOP_SLAB_SHAPE = box(0.0, 8.0, 0.0, 16.0, 16.0, 16.0);
    private static final VoxelShape[] BOTTOM_LAMP_SHAPES = RecessedLampConnection.createShapeTable(5.0, 9.0);
    private static final VoxelShape[] TOP_LAMP_SHAPES = RecessedLampConnection.createShapeTable(7.0, 11.0);

    public RecessedLampCompositeBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState()
                .setValue(MOUNT, RecessedLampBlock.Mount.FLOOR_SLAB)
                .setValue(RecessedLampBlock.LIT, false)
                .setValue(RecessedLampBlock.WATERLOGGED, false)
                .setValue(OCCLUDES, false)
                .setValue(RecessedLampBlock.NORTH, false)
                .setValue(RecessedLampBlock.EAST, false)
                .setValue(RecessedLampBlock.SOUTH, false)
                .setValue(RecessedLampBlock.WEST, false));
    }

    public static BlockState stateForPlacement(
            BlockPlaceContext context,
            RecessedLampBlock.Mount mount,
            BlockState replacedState
    ) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        boolean waterlogged = replacedState.hasProperty(BlockStateProperties.WATERLOGGED)
                ? replacedState.getValue(BlockStateProperties.WATERLOGGED)
                : level.getFluidState(pos).is(Fluids.WATER);
        BlockState state = ModBlocks.RECESSED_LAMP_COMPOSITE.get()
                .defaultBlockState()
                .setValue(MOUNT, mount)
                .setValue(RecessedLampBlock.WATERLOGGED, waterlogged)
                .setValue(OCCLUDES, usesFullSlabOcclusion(replacedState));
        if (context.isSecondaryUseActive()) {
            // Closed connection properties prevent existing neighbors from joining this placement.
            return state;
        }
        return RecessedLampConnection.withPlacementConnections(state, level, pos);
    }

    public static @Nullable BlockState getEffectiveStoredSlab(
            BlockGetter level,
            BlockPos pos,
            BlockState hostState
    ) {
        if (level.getBlockEntity(pos) instanceof RecessedLampBlockEntity blockEntity) {
            return RecessedLampBlockEntity.applyHostWaterlogged(blockEntity.getStoredSlab(), hostState);
        }
        return null;
    }

    public static boolean usesFullSlabOcclusion(BlockState slabState) {
        if (!RecessedLampBlockEntity.isValidStoredSlab(slabState) || !slabState.canOcclude()) {
            return false;
        }

        VoxelShape expectedShape =
                slabState.getValue(BlockStateProperties.SLAB_TYPE) == SlabType.TOP
                        ? TOP_SLAB_SHAPE
                        : BOTTOM_SLAB_SHAPE;

        return !Shapes.joinIsNotEmpty(
                slabState.getOcclusionShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO),
                expectedShape,
                BooleanOp.NOT_SAME
        );
    }

    private static VoxelShape fallbackSlabShape(BlockState state) {
        return slabType(state) == SlabType.TOP ? TOP_SLAB_SHAPE : BOTTOM_SLAB_SHAPE;
    }

    private static VoxelShape lampShape(BlockState state) {
        int mask = RecessedLampConnection.connectionMask(state);
        return slabType(state) == SlabType.TOP ? TOP_LAMP_SHAPES[mask] : BOTTOM_LAMP_SHAPES[mask];
    }

    private static SlabType slabType(BlockState state) {
        return state.getValue(MOUNT) == RecessedLampBlock.Mount.CEILING_SLAB
                ? SlabType.TOP
                : SlabType.BOTTOM;
    }

    @Override
    protected MapCodec<RecessedLampCompositeBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(
                MOUNT,
                RecessedLampBlock.LIT,
                RecessedLampBlock.WATERLOGGED,
                OCCLUDES,
                RecessedLampBlock.NORTH,
                RecessedLampBlock.EAST,
                RecessedLampBlock.SOUTH,
                RecessedLampBlock.WEST
        );
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new RecessedLampBlockEntity(pos, state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context
    ) {
        BlockState storedSlab = getEffectiveStoredSlab(level, pos, state);
        VoxelShape slabShape = storedSlab != null
                ? storedSlab.getShape(level, pos, context)
                : fallbackSlabShape(state);
        return Shapes.or(slabShape, lampShape(state));
    }

    @Override
    protected VoxelShape getCollisionShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context
    ) {
        BlockState storedSlab = getEffectiveStoredSlab(level, pos, state);
        return storedSlab != null
                ? storedSlab.getCollisionShape(level, pos, context)
                : fallbackSlabShape(state);
    }

    @Override
    protected VoxelShape getVisualShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context
    ) {
        BlockState storedSlab = getEffectiveStoredSlab(level, pos, state);
        return storedSlab != null
                ? storedSlab.getVisualShape(level, pos, context)
                : fallbackSlabShape(state);
    }

    @Override
    protected VoxelShape getBlockSupportShape(BlockState state, BlockGetter level, BlockPos pos) {
        BlockState storedSlab = getEffectiveStoredSlab(level, pos, state);
        return storedSlab != null
                ? storedSlab.getBlockSupportShape(level, pos)
                : fallbackSlabShape(state);
    }

    @Override
    protected VoxelShape getOcclusionShape(BlockState state, BlockGetter level, BlockPos pos) {
        return state.getValue(OCCLUDES) ? fallbackSlabShape(state) : Shapes.empty();
    }

    @Override
    protected boolean useShapeForLightOcclusion(BlockState state) {
        return true;
    }

    @Override
    protected float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
        BlockState storedSlab = getEffectiveStoredSlab(level, pos, state);
        return storedSlab != null
                ? storedSlab.getDestroyProgress(player, level, pos)
                : super.getDestroyProgress(state, player, level, pos);
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        List<ItemStack> drops = new ArrayList<>();
        drops.add(new ItemStack(ModBlocks.RECESSED_LAMP.get()));

        BlockEntity blockEntity = params.getOptionalParameter(LootContextParams.BLOCK_ENTITY);
        if (!(blockEntity instanceof RecessedLampBlockEntity lampBlockEntity)) {
            return drops;
        }

        BlockState storedSlab = lampBlockEntity.getEffectiveStoredSlab();
        if (storedSlab == null) {
            return drops;
        }

        Entity breaker = params.getOptionalParameter(LootContextParams.THIS_ENTITY);
        if (breaker instanceof Player player
                && !storedSlab.canHarvestBlock(params.getLevel(), lampBlockEntity.getBlockPos(), player)) {
            return drops;
        }

        LootParams.Builder slabParams = new LootParams.Builder(params.getLevel())
                .withParameter(LootContextParams.ORIGIN, params.getParameter(LootContextParams.ORIGIN))
                .withParameter(LootContextParams.TOOL, params.getParameter(LootContextParams.TOOL))
                .withOptionalParameter(LootContextParams.THIS_ENTITY, breaker);
        Float explosionRadius = params.getOptionalParameter(LootContextParams.EXPLOSION_RADIUS);
        if (explosionRadius != null) {
            slabParams.withParameter(LootContextParams.EXPLOSION_RADIUS, explosionRadius);
        }

        drops.addAll(storedSlab.getDrops(slabParams));
        return drops;
    }

    @Override
    protected InteractionResult useWithoutItem(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            BlockHitResult hitResult
    ) {
        if (hitResult.getDirection() != RecessedLampConnection.face(state)) {
            return InteractionResult.PASS;
        }
        return LampToggle.toggle(state, level, pos, player, RecessedLampBlock.LIT);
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
        if (state.getValue(RecessedLampBlock.WATERLOGGED)) {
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
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(RecessedLampBlock.WATERLOGGED)
                ? Fluids.WATER.getSource(false)
                : super.getFluidState(state);
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return new ItemStack(ModBlocks.RECESSED_LAMP.get());
    }

    @Override
    public float getFriction(BlockState state, LevelReader level, BlockPos pos, @Nullable Entity entity) {
        BlockState storedSlab = getEffectiveStoredSlab(level, pos, state);
        return storedSlab != null
                ? storedSlab.getFriction(level, pos, entity)
                : super.getFriction();
    }

    @Override
    public SoundType getSoundType(BlockState state, LevelReader level, BlockPos pos, @Nullable Entity entity) {
        BlockState storedSlab = getEffectiveStoredSlab(level, pos, state);
        return storedSlab != null
                ? storedSlab.getSoundType(level, pos, entity)
                : SoundType.METAL;
    }

    @Override
    public float getExplosionResistance(BlockState state, BlockGetter level, BlockPos pos, Explosion explosion) {
        BlockState storedSlab = getEffectiveStoredSlab(level, pos, state);
        return storedSlab != null
                ? storedSlab.getExplosionResistance(level, pos, explosion)
                : super.getExplosionResistance(state, level, pos, explosion);
    }

    @Override
    public MapColor getMapColor(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            MapColor defaultColor
    ) {
        BlockState storedSlab = getEffectiveStoredSlab(level, pos, state);
        return storedSlab != null
                ? storedSlab.getMapColor(level, pos)
                : defaultColor;
    }

    @Override
    public boolean ignitedByLava(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        BlockState storedSlab = getEffectiveStoredSlab(level, pos, state);
        return storedSlab != null && storedSlab.ignitedByLava(level, pos, direction);
    }

    @Override
    public int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        BlockState storedSlab = getEffectiveStoredSlab(level, pos, state);
        return storedSlab != null ? storedSlab.getFlammability(level, pos, direction) : 0;
    }

    @Override
    public boolean isFlammable(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        BlockState storedSlab = getEffectiveStoredSlab(level, pos, state);
        return storedSlab != null && storedSlab.isFlammable(level, pos, direction);
    }

    @Override
    public BlockState getAppearance(
            BlockState state,
            BlockAndTintGetter level,
            BlockPos pos,
            Direction side,
            @Nullable BlockState queryState,
            @Nullable BlockPos queryPos
    ) {
        ModelData modelData = level.getModelData(pos);
        BlockState storedSlab = modelData.get(RecessedLampBlockEntity.STORED_SLAB_MODEL_PROPERTY);
        return storedSlab != null ? storedSlab : state;
    }

    @Override
    public PushReaction getPistonPushReaction(BlockState state) {
        return PushReaction.BLOCK;
    }
}
