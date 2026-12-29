package com.sshakusora.shadowsandpetals.init;

import com.sshakusora.petalflow.api.registration.ItemUseAnimationDefinition;
import com.sshakusora.petalflow.api.registration.PetalFlowRegistries;
import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItemUseAnimations {
    private static final DeferredRegister<ItemUseAnimationDefinition> ANIMATIONS =
            DeferredRegister.create(PetalFlowRegistries.ITEM_USE_ANIMATION_KEY, ShadowsAndPetals.MOD_ID);

    public static final DeferredHolder<ItemUseAnimationDefinition, ItemUseAnimationDefinition> HAMMER =
            ANIMATIONS.register("hammer", id -> ItemUseAnimationDefinition.bundle(id));
    public static final DeferredHolder<ItemUseAnimationDefinition, ItemUseAnimationDefinition> HARROW =
            ANIMATIONS.register("harrow", id -> ItemUseAnimationDefinition.bundle(id));

    private ModItemUseAnimations() {
    }

    public static void init(IEventBus modBus) {
        ANIMATIONS.register(modBus);
    }
}
