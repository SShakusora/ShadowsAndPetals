package com.sshakusora.shadowsandpetals.common.block.plaster;

import com.mojang.serialization.MapCodec;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public class PlasterBlock extends Block {
    public static final MapCodec<PlasterBlock> CODEC = simpleCodec(PlasterBlock::new);
    public static final BooleanProperty CRACKED = BlockStateProperties.CRACKED;

    public PlasterBlock(Properties properties) {
        super(properties);
        registerDefaultState(defaultBlockState().setValue(CRACKED, false));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CRACKED);
    }
}
