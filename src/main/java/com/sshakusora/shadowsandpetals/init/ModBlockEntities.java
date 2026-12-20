package com.sshakusora.shadowsandpetals.init;

import com.sshakusora.registration.RegistryHub;
import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.blockentity.CasementWindowBlockEntity;
import com.sshakusora.shadowsandpetals.common.blockentity.HedgeBlockEntity;
import com.sshakusora.shadowsandpetals.common.blockentity.RecessedLampBlockEntity;
import com.sshakusora.shadowsandpetals.common.blockentity.VanityBlockEntity;
import com.sshakusora.shadowsandpetals.common.blockentity.box.BoxBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ModBlockEntities {
    private static final RegistryHub REGISTRIES = ShadowsAndPetals.getRegistries();

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CasementWindowBlockEntity>> CASEMENT_WINDOW =
            registerCasementWindow();

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BoxBlockEntity>> BOX =
            REGISTRIES.<BoxBlockEntity>blockEntity("box")
                    .factory(BoxBlockEntity::new)
                    .validBlocks(ModBlocks.BOX)
                    .register();

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<HedgeBlockEntity>> HEDGE =
            REGISTRIES.<HedgeBlockEntity>blockEntity("hedge")
                    .factory(HedgeBlockEntity::new)
                    .validBlocks(ModBlocks.HEDGE, ModBlocks.TALL_HEDGE)
                    .register();

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<VanityBlockEntity>> VANITY = registerVanity();

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RecessedLampBlockEntity>> RECESSED_LAMP =
            REGISTRIES.<RecessedLampBlockEntity>blockEntity("recessed_lamp")
                    .factory(RecessedLampBlockEntity::new).validBlocks(ModBlocks.RECESSED_LAMP_COMPOSITE).register();

    private ModBlockEntities() {
    }

    private static DeferredHolder<BlockEntityType<?>, BlockEntityType<CasementWindowBlockEntity>> registerCasementWindow() {
        var builder = REGISTRIES.<CasementWindowBlockEntity>blockEntity("casement_window")
                .factory(CasementWindowBlockEntity::new);
        ModBlocks.CASEMENT_WINDOW_FAMILIES.forEach(family -> builder.validBlocks(family.window()));
        return builder.register();
    }

    private static DeferredHolder<BlockEntityType<?>, BlockEntityType<VanityBlockEntity>> registerVanity() {
        var builder = REGISTRIES.<VanityBlockEntity>blockEntity("vanity").factory(VanityBlockEntity::new);
        ModBlocks.VANITY_FAMILIES.forEach(family -> builder.validBlocks(family.vanity()));
        return builder.register();
    }

    public static void init() {
    }

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                BOX.get(),
                (box, side) -> box.itemHandler());
    }
}
