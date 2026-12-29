package com.sshakusora.shadowsandpetals.init;

import com.sshakusora.registration.RegistryHub;
import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.menu.IroriMenu;
import com.sshakusora.shadowsandpetals.common.menu.TeapotMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ModMenus {
    private static final RegistryHub REGISTRIES = ShadowsAndPetals.getRegistries();

    public static final DeferredHolder<MenuType<?>, MenuType<TeapotMenu>> TEAPOT = REGISTRIES
            .<TeapotMenu>menu("teapot")
            .factory(TeapotMenu::new)
            .register();

    public static final DeferredHolder<MenuType<?>, MenuType<IroriMenu>> IRORI = REGISTRIES
            .<IroriMenu>menu("irori")
            .factory(IroriMenu::new)
            .register();

    private ModMenus() {
    }

    public static void init() {
    }
}
