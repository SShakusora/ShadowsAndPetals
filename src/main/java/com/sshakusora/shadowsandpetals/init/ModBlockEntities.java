package com.sshakusora.shadowsandpetals.init;

import com.sshakusora.registration.RegistryHub;
import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.blockentity.*;
import com.sshakusora.shadowsandpetals.common.blockentity.curtain.CurtainBlockEntity;
import com.sshakusora.shadowsandpetals.common.blockentity.irori.IroriBlockEntity;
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

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<VanityBlockEntity>> VANITY = registerVanity();

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RecessedLampBlockEntity>> RECESSED_LAMP =
            REGISTRIES.<RecessedLampBlockEntity>blockEntity("recessed_lamp")
                    .factory(RecessedLampBlockEntity::new).validBlocks(ModBlocks.RECESSED_LAMP_COMPOSITE).register();

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<BonsaiBlockEntity>> BONSAI =
            REGISTRIES.<BonsaiBlockEntity>blockEntity("bonsai")
                    .factory(BonsaiBlockEntity::new)
                    .validBlocks(ModBlocks.BONSAI)
                    .register();

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ShishiOdoshiBlockEntity>> SHISHI_ODOSHI =
            REGISTRIES.<ShishiOdoshiBlockEntity>blockEntity("shishi_odoshi")
                    .factory(ShishiOdoshiBlockEntity::new)
                    .validBlocks(ModBlocks.SHISHI_ODOSHI)
                    .register();

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ShishiOdoshiPipeBlockEntity>> SHISHI_ODOSHI_PIPE =
            REGISTRIES.<ShishiOdoshiPipeBlockEntity>blockEntity("shishi_odoshi_pipe")
                    .factory(ShishiOdoshiPipeBlockEntity::new)
                    .validBlocks(ModBlocks.SHISHI_ODOSHI_PIPE)
                    .register();

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<RockeryBlockEntity>> ROCKERY =
            REGISTRIES.<RockeryBlockEntity>blockEntity("rockery")
                    .factory(RockeryBlockEntity::new)
                    .validBlocks(ModBlocks.ROCKERY)
                    .register();

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WindChimeBlockEntity>> WIND_CHIME =
            REGISTRIES.<WindChimeBlockEntity>blockEntity("wind_chime")
                    .factory(WindChimeBlockEntity::new)
                    .validBlocks(ModBlocks.WIND_CHIME)
                    .register();

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CopperTeapotBlockEntity>> COPPER_TEAPOT =
            REGISTRIES.<CopperTeapotBlockEntity>blockEntity("copper_teapot")
                    .factory(CopperTeapotBlockEntity::new)
                    .validBlocks(ModBlocks.COPPER_TEAPOT, ModBlocks.IRORI_GRILL_COPPER_TEAPOT)
                    .register();

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WoodenBarrelBlockEntity>> WOODEN_BARREL =
            REGISTRIES.<WoodenBarrelBlockEntity>blockEntity("wooden_barrel")
                    .factory(WoodenBarrelBlockEntity::new)
                    .validBlocks(ModBlocks.WOODEN_BARREL)
                    .register();

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<IroriBlockEntity>> IRORI =
            REGISTRIES.<IroriBlockEntity>blockEntity("irori")
                    .factory(IroriBlockEntity::new)
                    .validBlocks(ModBlocks.IRORI)
                    .register();

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SandExcavationBlockEntity>> SAND_EXCAVATION =
            REGISTRIES.<SandExcavationBlockEntity>blockEntity("sand_excavation")
                    .factory(SandExcavationBlockEntity::new)
                    .validBlocks(ModBlocks.SAND_EXCAVATION)
                    .register();

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<CurtainBlockEntity>> CURTAIN =
            registerCurtain();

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

    private static DeferredHolder<BlockEntityType<?>, BlockEntityType<CurtainBlockEntity>> registerCurtain() {
        var builder = REGISTRIES.<CurtainBlockEntity>blockEntity("curtain").factory(CurtainBlockEntity::new);
        ModBlocks.CURTAINS.values().forEach(builder::validBlocks);
        ModBlocks.LONG_CURTAINS.values().forEach(builder::validBlocks);
        ModBlocks.LARGE_CURTAINS.values().forEach(builder::validBlocks);
        return builder.register();
    }

    public static void init() {
    }
}
