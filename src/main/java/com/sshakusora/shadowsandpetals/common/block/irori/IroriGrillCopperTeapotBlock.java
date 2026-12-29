package com.sshakusora.shadowsandpetals.common.block.irori;

import com.mojang.serialization.MapCodec;
import com.sshakusora.shadowsandpetals.common.block.teapot.CopperTeapotBlock;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import net.minecraft.core.BlockPos;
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
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class IroriGrillCopperTeapotBlock extends CopperTeapotBlock implements IroriGrillPartHolder {
    public static final MapCodec<IroriGrillCopperTeapotBlock> CODEC =
            simpleCodec(IroriGrillCopperTeapotBlock::new);

    public IroriGrillCopperTeapotBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState()
                .setValue(IroriGrillBlock.GRILL_PART, IroriGrillPart.SINGLE));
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
        return Shapes.or(
                getIroriShape(state.getValue(FACING)),
                IroriGrillVoxelShapes.upper(state.getValue(IroriGrillBlock.GRILL_PART))
        ).optimize();
    }

    @Override
    public VoxelShape getCollisionShape(
            BlockState state,
            BlockGetter level,
            BlockPos pos,
            CollisionContext context
    ) {
        return Shapes.or(
                getIroriShape(state.getValue(FACING)),
                IroriGrillVoxelShapes.upperSurface(
                        state.getValue(IroriGrillBlock.GRILL_PART)
                )
        ).optimize();
    }

    @Override
    public PushReaction getPistonPushReaction(BlockState state) {
        return PushReaction.BLOCK;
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
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return new ItemStack(ModBlocks.COPPER_TEAPOT.get());
    }
}
