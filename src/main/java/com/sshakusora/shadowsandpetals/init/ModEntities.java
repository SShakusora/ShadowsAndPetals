package com.sshakusora.shadowsandpetals.init;

import com.sshakusora.registration.RegistryHub;
import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.entity.SeatEntity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ModEntities {
    private static final RegistryHub REGISTRIES = ShadowsAndPetals.getRegistries();

    public static final DeferredHolder<EntityType<?>, EntityType<SeatEntity>> SEAT =
            REGISTRIES.<SeatEntity>entity("seat", MobCategory.MISC)
                    .factory(SeatEntity::new)
                    .dimensions(0.01F, 0.01F)
                    .clientTrackingRange(8)
                    .updateInterval(1)
                    .summonable(false)
                    .serialize(false)
                    .register();

    private ModEntities() {
    }

    public static void init() {
    }
}
