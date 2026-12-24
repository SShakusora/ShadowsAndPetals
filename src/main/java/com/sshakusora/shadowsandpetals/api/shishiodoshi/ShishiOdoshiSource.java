package com.sshakusora.shadowsandpetals.api.shishiodoshi;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.advancements.critereon.StatePropertiesPredicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;

import java.util.Optional;

/**
 * Data map value naming the fluid a shishi-odoshi pipe draws from a block.
 *
 * @param fluid the supplied fluid, or {@code minecraft:empty} to stop the block from being a source
 * @param state block state properties required for this entry to apply
 */
public record ShishiOdoshiSource(Fluid fluid, Optional<StatePropertiesPredicate> state) {
    public static final Codec<ShishiOdoshiSource> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            BuiltInRegistries.FLUID.byNameCodec().fieldOf("fluid").forGetter(ShishiOdoshiSource::fluid),
            StatePropertiesPredicate.CODEC.optionalFieldOf("state").forGetter(ShishiOdoshiSource::state)
    ).apply(instance, ShishiOdoshiSource::new));

    public ShishiOdoshiSource(Fluid fluid) {
        this(fluid, Optional.empty());
    }

    public boolean matches(BlockState blockState) {
        return state.isEmpty() || state.get().matches(blockState);
    }
}
