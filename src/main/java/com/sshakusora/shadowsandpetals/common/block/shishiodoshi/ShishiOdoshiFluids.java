package com.sshakusora.shadowsandpetals.common.block.shishiodoshi;

import com.sshakusora.shadowsandpetals.api.shishiodoshi.ShishiOdoshiFluidProperties;
import com.sshakusora.shadowsandpetals.init.ModDataMaps;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.CauldronFluidContent;
import org.jetbrains.annotations.Nullable;

/**
 * Looks up fluid sources and behaviour, which data packs configure through {@link ModDataMaps}.
 */
public final class ShishiOdoshiFluids {
    private ShishiOdoshiFluids() {
    }

    /**
     * Data map entries come first, so packs can override or disable waterlogged blocks and cauldrons.
     */
    public static @Nullable Fluid findSource(BlockGetter level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        var source = state.getBlockHolder().getData(ModDataMaps.SHISHI_ODOSHI_SOURCES);
        if (source != null && source.matches(state)) {
            return emptyToNull(source.fluid());
        }
        if (state.getOptionalValue(BlockStateProperties.WATERLOGGED).orElse(false)) {
            return Fluids.WATER;
        }
        var cauldron = CauldronFluidContent.getForBlock(state.getBlock());
        return cauldron == null || cauldron.currentLevel(state) == 0 ? null : emptyToNull(cauldron.fluid);
    }

    public static ShishiOdoshiFluidProperties properties(Fluid fluid) {
        var properties = fluid.builtInRegistryHolder().getData(ModDataMaps.SHISHI_ODOSHI_FLUIDS);
        return properties == null ? ShishiOdoshiFluidProperties.DEFAULT : properties;
    }

    private static @Nullable Fluid emptyToNull(Fluid fluid) {
        return fluid == Fluids.EMPTY ? null : fluid;
    }
}
