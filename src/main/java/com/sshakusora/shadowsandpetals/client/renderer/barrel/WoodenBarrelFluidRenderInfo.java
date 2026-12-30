package com.sshakusora.shadowsandpetals.client.renderer.barrel;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Resolves and caches still-surface texture, tint, and light emission for fluids inside wooden barrels.
 */
public final class WoodenBarrelFluidRenderInfo {
    private static final ResourceLocation WATER_STILL = ResourceLocation.withDefaultNamespace("block/water_still");
    private static final ResourceLocation LAVA_STILL = ResourceLocation.withDefaultNamespace("block/lava_still");

    private WoodenBarrelFluidRenderInfo() {
    }

    public static Info createSurface(Fluid fluid, BlockAndTintGetter level, BlockPos pos) {
        IClientFluidTypeExtensions extension = IClientFluidTypeExtensions.of(fluid);
        ResourceLocation texture = extension.getStillTexture(fluid.defaultFluidState(), level, pos);
        if (texture == null) {
            texture = fallbackTexture(fluid);
        }
        int tint = fluid == Fluids.WATER
                ? BiomeColors.getAverageWaterColor(level, pos)
                : extension.getTintColor(fluid.defaultFluidState(), level, pos);
        return new Info(sprite(texture), 0xFF000000 | (tint & 0x00FFFFFF), fluidLight(fluid));
    }

    public static Info createItemSurface(
            FluidStack stack,
            @Nullable BlockAndTintGetter level,
            @Nullable BlockPos pos
    ) {
        Fluid fluid = stack.getFluid();
        IClientFluidTypeExtensions extension = IClientFluidTypeExtensions.of(fluid);
        ResourceLocation texture = extension.getStillTexture(stack);
        if (texture == null) {
            texture = fallbackTexture(fluid);
        }
        int tint = extension.getTintColor(stack);
        if (fluid == Fluids.WATER && level != null && pos != null) {
            tint = BiomeColors.getAverageWaterColor(level, pos);
        }
        return new Info(sprite(texture), 0xFF000000 | (tint & 0x00FFFFFF), fluidLight(fluid));
    }

    public static int applyLightEmission(int packedLight, int lightEmission) {
        if (lightEmission <= 0) {
            return packedLight;
        }
        int blockLight = packedLight & 0xFFFF;
        int emission = Math.min(15, lightEmission) << 4;
        return (packedLight & 0xFFFF0000) | Math.max(blockLight, emission);
    }

    private static TextureAtlasSprite sprite(ResourceLocation texture) {
        return Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS).apply(texture);
    }

    private static ResourceLocation fallbackTexture(Fluid fluid) {
        return fluid == Fluids.LAVA ? LAVA_STILL : WATER_STILL;
    }

    private static int fluidLight(Fluid fluid) {
        return fluid.defaultFluidState().createLegacyBlock().getLightEmission();
    }

    public record Info(@Nullable TextureAtlasSprite sprite, int color, int lightEmission) {
    }

    public static final class Cache<T> {
        private final Map<T, CachedInfo> entries = new WeakHashMap<>();

        public Info getSurface(T owner, Fluid fluid, BlockAndTintGetter level, BlockPos pos) {
            long packedPos = pos.asLong();
            CachedInfo cached = entries.get(owner);
            if (cached != null && cached.fluid == fluid && cached.pos == packedPos) {
                return cached.info;
            }
            Info info = createSurface(fluid, level, pos);
            entries.put(owner, new CachedInfo(fluid, packedPos, info));
            return info;
        }

        public void invalidate() {
            entries.clear();
        }

        private record CachedInfo(Fluid fluid, long pos, Info info) {
        }
    }
}
