package com.sshakusora.shadowsandpetals.init;

import com.sshakusora.registration.RegistryHub;
import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ModCreativeTabs {
    private static final RegistryHub REGISTRIES = ShadowsAndPetals.getRegistries();
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN =
            REGISTRIES.creativeTab("main")
                    .title(Component.translatable("itemGroup.shadowsandpetals.main"))
                    .icon(() -> Items.PINK_PETALS)
                    .displayItems((parameters, output) -> {
                        ModBlocks.WOOD_FAMILIES.forEach(family ->
                                family.getBlocks().forEach(block -> output.accept(block.get())));
                    })
                    .register();

    private ModCreativeTabs() {
    }

    public static void init() {
    }
}
