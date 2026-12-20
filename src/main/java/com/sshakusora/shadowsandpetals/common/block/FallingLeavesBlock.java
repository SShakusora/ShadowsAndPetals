package com.sshakusora.shadowsandpetals.common.block;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.ParticleUtils;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import java.util.function.Supplier;

public class FallingLeavesBlock extends LeavesBlock {
    public static final MapCodec<FallingLeavesBlock> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            Codec.floatRange(0.0F, 1.0F)
                    .fieldOf("leaf_particle_chance")
                    .forGetter(block -> block.leafParticleChance),
            propertiesCodec()
    ).apply(instance, FallingLeavesBlock::new));

    private final float leafParticleChance;
    private final Supplier<? extends ParticleOptions> fallingLeafParticle;

    public FallingLeavesBlock(float leafParticleChance, BlockBehaviour.Properties properties) {
        this(leafParticleChance, properties, () -> ParticleTypes.CHERRY_LEAVES);
    }

    public FallingLeavesBlock(float leafParticleChance, BlockBehaviour.Properties properties,
                              Supplier<? extends ParticleOptions> fallingLeafParticle) {
        super(properties);
        this.leafParticleChance = leafParticleChance;
        this.fallingLeafParticle = fallingLeafParticle;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        super.animateTick(state, level, pos, random);
        if (random.nextFloat() >= this.leafParticleChance) {
            return;
        }

        BlockPos below = pos.below();
        BlockState belowState = level.getBlockState(below);
        if (!Block.isFaceFull(belowState.getCollisionShape(level, below), Direction.UP)) {
            ParticleUtils.spawnParticleBelow(level, pos, random, this.fallingLeafParticle.get());
        }
    }

    @Override
    public MapCodec<FallingLeavesBlock> codec() {
        return CODEC;
    }
}
