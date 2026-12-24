package com.sshakusora.shadowsandpetals.init;

import com.sshakusora.registration.RegistryHub;
import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import net.minecraft.sounds.SoundEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ModSounds {
    private static final RegistryHub REGISTRIES = ShadowsAndPetals.getRegistries();

    public static final DeferredHolder<SoundEvent, SoundEvent> SHISHI_ODOSHI = REGISTRIES
            .sound("shishi_odoshi")
            .subtitle("Shishi-odoshi clacks")
            .register(ShadowsAndPetals.getDatagen());

    public static final DeferredHolder<SoundEvent, SoundEvent> WIND_CHIME = REGISTRIES
            .sound("wind_chime")
            .subtitle("Wind chime rings")
            .register(ShadowsAndPetals.getDatagen());

    private ModSounds() {
    }

    public static void init() {
    }
}
