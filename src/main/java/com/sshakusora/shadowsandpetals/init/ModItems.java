package com.sshakusora.shadowsandpetals.init;

import com.sshakusora.registration.RegistryHub;
import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredItem;

public final class ModItems {
    private static final RegistryHub REGISTRIES = ShadowsAndPetals.getRegistries();

    public static final DeferredItem<Item> RAW_BAUXITE = REGISTRIES.item("raw_bauxite").register();
    public static final DeferredItem<Item> ALUMINUM_INGOT = REGISTRIES.item("aluminum_ingot").register();

    private ModItems() {
    }

    public static void init() {
    }
}
