package com.sshakusora.shadowsandpetals.init;

import com.sshakusora.registration.RegistryHub;
import com.sshakusora.registration.builder.FluidFamilyBuilder;
import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ModFluids {
    private static final RegistryHub REGISTRIES = ShadowsAndPetals.getRegistries();

    private static final FluidFamilyBuilder.RegisteredFluid TEA_FLUID = REGISTRIES.fluid("tea")
            .typeProperties(properties -> properties
                    .density(1000)
                    .viscosity(1000)
                    .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                    .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY))
            .register();

    public static final DeferredHolder<FluidType, FluidType> TEA_TYPE = TEA_FLUID.type();
    public static final DeferredHolder<Fluid, BaseFlowingFluid.Source> TEA = TEA_FLUID.source();
    public static final DeferredHolder<Fluid, BaseFlowingFluid.Flowing> FLOWING_TEA = TEA_FLUID.flowing();

    private ModFluids() {
    }

    public static void init() {
    }
}
