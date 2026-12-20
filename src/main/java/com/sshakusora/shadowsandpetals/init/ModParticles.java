package com.sshakusora.shadowsandpetals.init;

import com.sshakusora.registration.RegistryHub;
import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ModParticles {
    private static final RegistryHub REGISTRIES = ShadowsAndPetals.getRegistries();

    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> GINKGO =
            REGISTRIES.particle("ginkgo").register();
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> MAPLE =
            REGISTRIES.particle("maple").register();
    public static final DeferredHolder<ParticleType<?>, SimpleParticleType> SAKURA =
            REGISTRIES.particle("sakura").register();

    private ModParticles() {
    }

}
