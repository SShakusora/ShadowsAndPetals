package com.sshakusora.shadowsandpetals.common.block.plaster;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

public class PlasterStairBlock extends StairBlock {
    public static final MapCodec<PlasterStairBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            BlockState.CODEC.fieldOf("base_state").forGetter(block -> block.baseState),
            propertiesCodec()).apply(instance, PlasterStairBlock::new));
    public static final BooleanProperty CRACKED = BlockStateProperties.CRACKED;

    public PlasterStairBlock(BlockState baseState, Properties properties) {
        super(baseState, properties);
        registerDefaultState(defaultBlockState().setValue(CRACKED, false));
    }

    @Override
    public MapCodec<? extends PlasterStairBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(CRACKED);
    }
}
