package com.sshakusora.shadowsandpetals.api.shishiodoshi;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ExtraCodecs;

import java.util.Optional;

/**
 * Data map value describing how a fluid behaves in a shishi-odoshi and its pipe.
 *
 * @param animationSpeed speed multiplier of the tipping, the pour and the stream's texture scrolling
 * @param flowingTexture block atlas sprite replacing the fluid's own flowing texture
 * @param tint           RGB colour replacing the fluid's own tint
 */
public record ShishiOdoshiFluidProperties(
        float animationSpeed,
        Optional<ResourceLocation> flowingTexture,
        Optional<Integer> tint
) {
    public static final ShishiOdoshiFluidProperties DEFAULT = new ShishiOdoshiFluidProperties(1.0F);
    public static final Codec<ShishiOdoshiFluidProperties> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ExtraCodecs.POSITIVE_FLOAT.optionalFieldOf("animation_speed", 1.0F)
                    .forGetter(ShishiOdoshiFluidProperties::animationSpeed),
            ResourceLocation.CODEC.optionalFieldOf("flowing_texture")
                    .forGetter(ShishiOdoshiFluidProperties::flowingTexture),
            Codec.INT.optionalFieldOf("tint").forGetter(ShishiOdoshiFluidProperties::tint)
    ).apply(instance, ShishiOdoshiFluidProperties::new));

    public ShishiOdoshiFluidProperties(float animationSpeed) {
        this(animationSpeed, Optional.empty(), Optional.empty());
    }
}
