package com.sshakusora.shadowsandpetals.common.seed.planting;

import com.sshakusora.shadowsandpetals.common.seed.SoilRequirement;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;

import java.util.List;
import java.util.Objects;

/**
 * Built-in planting rules and composition helpers.
 */
public final class PlantingInterceptors {
    private PlantingInterceptors() {
    }

    /**
     * Verifies the target position is replaceable and the crop can survive there.
     */
    public static PlantingInterceptor placement() {
        return (context, chain) -> {
            if (!context.level().isInWorldBounds(context.targetPos())
                    || !context.placeContext().canPlace()
                    || !context.cropState().canSurvive(context.level(), context.targetPos())) {
                return PlantingResult.DENY;
            }
            return chain.proceed(context);
        };
    }

    public static PlantingInterceptor soil(SoilRequirement requirement) {
        Objects.requireNonNull(requirement, "requirement");
        return (context, chain) -> requirement.test(context.supportState())
                ? chain.proceed(context)
                : PlantingResult.DENY;
    }

    /**
     * Requires the planting position to be a water source with a solid block below it.
     */
    public static PlantingInterceptor waterSource() {
        return (context, chain) -> {
            BlockState support = context.supportState();
            if (support.isAir() || !support.isSolidRender(context.level(), context.supportPos())) {
                return PlantingResult.DENY;
            }
            if (!isWaterSource(context.targetFluid())) {
                return PlantingResult.DENY;
            }
            return chain.proceed(context);
        };
    }

    /**
     * Combines several interceptors into one rule that requires all of them to allow.
     */
    public static PlantingInterceptor all(PlantingInterceptor... interceptors) {
        Objects.requireNonNull(interceptors, "interceptors");
        List<PlantingInterceptor> rules = List.of(interceptors);
        return (context, chain) -> {
            PlantingResult result = PlantingChain.of(rules).proceed(context);
            return result == PlantingResult.DENY ? PlantingResult.DENY : chain.proceed(context);
        };
    }

    public static boolean isWaterSource(FluidState fluid) {
        Objects.requireNonNull(fluid, "fluid");
        return fluid.is(Fluids.WATER) && fluid.isSource();
    }
}
