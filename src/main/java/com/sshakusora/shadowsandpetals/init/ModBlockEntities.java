package com.sshakusora.shadowsandpetals.init;

import com.sshakusora.registration.RegistryHub;
import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.blockentity.CasementWindowBlockEntity;
import com.sshakusora.shadowsandpetals.common.blockentity.HedgeBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ModBlockEntities {
    private static final RegistryHub REGISTRIES = ShadowsAndPetals.getRegistries();

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CasementWindowBlockEntity>> CASEMENT_WINDOW =
            registerCasementWindow();

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HedgeBlockEntity>> HEDGE =
            REGISTRIES.<HedgeBlockEntity>blockEntity("hedge")
                    .factory(HedgeBlockEntity::new)
                    .validBlocks(ModBlocks.HEDGE, ModBlocks.TALL_HEDGE)
                    .register();

    private ModBlockEntities() {
    }

    private static DeferredHolder<BlockEntityType<?>, BlockEntityType<CasementWindowBlockEntity>> registerCasementWindow() {
        var builder = REGISTRIES.<CasementWindowBlockEntity>blockEntity("casement_window")
                .factory(CasementWindowBlockEntity::new);
        ModBlocks.CASEMENT_WINDOW_FAMILIES.forEach(family -> builder.validBlocks(family.window()));
        return builder.register();
    }

    public static void init() {
    }
}
