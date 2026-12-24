package com.sshakusora.shadowsandpetals.client.renderer.shishiodoshi;

import com.sshakusora.shadowsandpetals.api.shishiodoshi.ShishiOdoshiFluidRegistry;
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

/**
 * Texture, tint and light used to draw a fluid stream.
 */
record ShishiOdoshiFluidRenderInfo(TextureAtlasSprite sprite, int color, int lightEmission) {
    private static final int STREAM_ALPHA = 208;
    private static final ResourceLocation FALLBACK_TEXTURE = ResourceLocation.withDefaultNamespace("block/water_flow");

    static ShishiOdoshiFluidRenderInfo of(Fluid fluid, BlockAndTintGetter level, BlockPos pos) {
        var state = fluid.defaultFluidState();
        var extension = IClientFluidTypeExtensions.of(fluid);
        var properties = ShishiOdoshiFluidRegistry.getRegisteredRenderProperties(fluid);
        ResourceLocation texture = properties != null
                ? properties.flowingTexture()
                : extension.getFlowingTexture(state, level, pos);
        int tint;
        if (fluid == Fluids.WATER) {
            tint = BiomeColors.getAverageWaterColor(level, pos);
        } else {
            tint = properties != null ? properties.tintColor() : extension.getTintColor(state, level, pos);
        }
        return new ShishiOdoshiFluidRenderInfo(
                Minecraft.getInstance().getTextureAtlas(InventoryMenu.BLOCK_ATLAS)
                        // Fluid types without client extensions have no texture.
                        .apply(texture != null ? texture : FALLBACK_TEXTURE),
                STREAM_ALPHA << 24 | tint & 0x00FFFFFF,
                state.createLegacyBlock().getLightEmission(level, pos)
        );
    }

    int applyLightEmission(int packedLight) {
        int emission = Math.min(15, lightEmission) << 4;
        return packedLight & 0xFFFF0000 | Math.max(packedLight & 0xFFFF, emission);
    }
}
