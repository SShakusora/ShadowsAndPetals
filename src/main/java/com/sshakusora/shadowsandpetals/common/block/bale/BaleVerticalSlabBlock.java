package com.sshakusora.shadowsandpetals.common.block.bale;

import com.mojang.serialization.MapCodec;
import com.sshakusora.shadowsandpetals.common.block.VerticalSlabBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class BaleVerticalSlabBlock extends VerticalSlabBlock {
    public static final MapCodec<BaleVerticalSlabBlock> CODEC = simpleCodec(BaleVerticalSlabBlock::new);

    public BaleVerticalSlabBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<? extends BaleVerticalSlabBlock> codec() {
        return CODEC;
    }

    @Override
    public void fallOn(Level level, BlockState state, BlockPos pos, Entity entity, float fallDistance) {
        entity.causeFallDamage(fallDistance, 0.2F, level.damageSources().fall());
    }
}
