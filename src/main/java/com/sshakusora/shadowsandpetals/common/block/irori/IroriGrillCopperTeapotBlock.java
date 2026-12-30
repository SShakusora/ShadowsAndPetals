package com.sshakusora.shadowsandpetals.common.block.irori;

import com.mojang.serialization.MapCodec;
import com.sshakusora.shadowsandpetals.common.block.teapot.CopperTeapotBlock;
import com.sshakusora.shadowsandpetals.common.blockentity.irori.IroriBlockEntity;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.Function;

public final class IroriGrillCopperTeapotBlock extends CopperTeapotBlock implements IroriGrillPartHolder {
    public static final MapCodec<IroriGrillCopperTeapotBlock> CODEC =
            simpleCodec(IroriGrillCopperTeapotBlock::new);

    private static final Map<Direction, Map<IroriGrillPart, VoxelShape>> SHAPES =
            buildCombinedShapes(IroriGrillVoxelShapes::upper);
    private static final Map<Direction, Map<IroriGrillPart, VoxelShape>> COLLISION_SHAPES =
            buildCombinedShapes(IroriGrillVoxelShapes::upperSurface);

    public IroriGrillCopperTeapotBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState()
                .setValue(IroriGrillBlock.GRILL_PART, IroriGrillPart.SINGLE));
    }

    private static Map<Direction, Map<IroriGrillPart, VoxelShape>> buildCombinedShapes(
            Function<IroriGrillPart, VoxelShape> grillShapeProvider
    ) {
        Map<Direction, Map<IroriGrillPart, VoxelShape>> byFacing = new EnumMap<>(Direction.class);
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            VoxelShape teapotShape = getIroriShape(facing);
            Map<IroriGrillPart, VoxelShape> byPart = new EnumMap<>(IroriGrillPart.class);
            for (IroriGrillPart part : IroriGrillPart.values()) {
                byPart.put(part, Shapes.or(teapotShape, grillShapeProvider.apply(part)).optimize());
            }
            byFacing.put(facing, Map.copyOf(byPart));
        }
        return Map.copyOf(byFacing);
    }

    @Override
    protected MapCodec<IroriGrillCopperTeapotBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(IroriGrillBlock.GRILL_PART);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES.get(state.getValue(FACING)).get(state.getValue(IroriGrillBlock.GRILL_PART));
    }

    @Override
    public VoxelShape getCollisionShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context
    ) {
        return COLLISION_SHAPES.get(state.getValue(FACING)).get(state.getValue(IroriGrillBlock.GRILL_PART));
    }

    @Override
    public PushReaction getPistonPushReaction(BlockState state) {
        return PushReaction.BLOCK;
    }

    @Override
    protected void onRemove(
            BlockState state,
            Level level,
            BlockPos pos,
            BlockState newState,
            boolean movedByPiston
    ) {
        super.onRemove(state, level, pos, newState, movedByPiston);
        if (level.isClientSide() || state.is(newState.getBlock())) {
            return;
        }

        boolean preservesGrillPart = IroriGrillPartHolder.isGrillPart(newState)
                && IroriGrillPartHolder.masterPosition(pos, state)
                .equals(IroriGrillPartHolder.masterPosition(pos, newState));
        if (!preservesGrillPart
                && IroriGrillBlock.isValidLower(level.getBlockState(pos.below()))) {
            IroriBlockEntity.removeInstalledGrill(
                    level,
                    pos.below(),
                    pos,
                    true
            );
        }
    }

    @Override
    public boolean onDestroyedByPlayer(
            BlockState state,
            Level level,
            BlockPos pos,
            Player player,
            boolean willHarvest,
            FluidState fluid
    ) {
        // This block is the upper teapot half of an installed grill. Replacing it
        // with the bare grill triggers CopperTeapotBlock.onRemove, which drops the
        // teapot contents once without duplicating them.
        BlockState grillState = ModBlocks.IRORI_GRILL.get()
                .defaultBlockState()
                .setValue(IroriGrillBlock.GRILL_PART, state.getValue(IroriGrillBlock.GRILL_PART))
                .setValue(IroriGrillBlock.WATERLOGGED, state.getValue(WATERLOGGED));
        return level.setBlock(pos, grillState, Block.UPDATE_ALL);
    }

    @Override
    public ItemStack getCloneItemStack(
            BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player
    ) {
        return new ItemStack(ModBlocks.COPPER_TEAPOT.get());
    }
}
