package com.sshakusora.shadowsandpetals.common.block.plaster;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public class PlasterSlabBlock extends SlabBlock {
    public static final MapCodec<PlasterSlabBlock> CODEC = simpleCodec(PlasterSlabBlock::new);
    public static final BooleanProperty CRACKED = BlockStateProperties.CRACKED;

    public PlasterSlabBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(CRACKED, false));
    }

    @Override
    public MapCodec<? extends PlasterSlabBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(CRACKED);
    }
}
