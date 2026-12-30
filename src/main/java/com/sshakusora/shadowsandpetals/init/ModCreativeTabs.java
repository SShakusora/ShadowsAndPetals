package com.sshakusora.shadowsandpetals.init;

import com.sshakusora.registration.RegistryHub;
import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.hedge.HedgeContents;
import com.sshakusora.shadowsandpetals.common.block.rockery.RockeryDimensions;
import com.sshakusora.shadowsandpetals.common.item.RockeryBlockItem;
import com.sshakusora.shadowsandpetals.common.item.barrel.WoodenBarrelBlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.NeoForgeMod;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ModCreativeTabs {
    private static final RegistryHub REGISTRIES = ShadowsAndPetals.getRegistries();
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAIN =
            REGISTRIES.creativeTab("main")
                    .lang("Shadows And Petals")
                    .icon(() -> ModBlocks.MAPLE_SAPLING)
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.RAW_BAUXITE.get());
                        output.accept(ModItems.ALUMINUM_INGOT.get());
                        output.accept(ModBlocks.COPPER_TEAPOT.get());
                        output.accept(ModBlocks.WOODEN_BARREL.get());
                        output.accept(WoodenBarrelBlockItem.filledWoodenBarrel(Fluids.WATER));
                        output.accept(WoodenBarrelBlockItem.filledWoodenBarrel(NeoForgeMod.MILK.value()));
                        output.accept(ModItems.ORANGE_SEED.get());
                        output.accept(ModItems.ORANGE.get());
                        output.accept(ModItems.BEAN_POD.get());
                        output.accept(ModItems.CABBAGE.get());
                        output.accept(ModItems.CHERRY.get());
                        output.accept(ModItems.CHESTNUT.get());
                        output.accept(ModItems.CHILI_PEPPER.get());
                        output.accept(ModItems.CHINESE_CABBAGE.get());
                        output.accept(ModItems.CORN.get());
                        output.accept(ModItems.DRIED_RICE.get());
                        output.accept(ModItems.GRAPE.get());
                        output.accept(ModItems.ONION.get());
                        output.accept(ModItems.RICE.get());
                        output.accept(ModItems.SPINACH.get());
                        output.accept(ModItems.STRAW.get());
                        output.accept(ModItems.TOMATO.get());
                        output.accept(ModItems.PICKLED_CHINESE_CABBAGE.get());
                        output.accept(ModItems.RICE_BALL.get());
                        output.accept(ModItems.CLAM.get());
                        output.accept(ModBlocks.BONSAI.get());
                        output.accept(ModBlocks.SHISHI_ODOSHI.get());
                        output.accept(ModBlocks.SHISHI_ODOSHI_PIPE.get());
                        output.accept(ModBlocks.WIND_CHIME.get());
                        output.accept(ModItems.HAMMER.get());
                        output.accept(ModItems.CHISEL.get());
                        output.accept(ModItems.HARROW.get());
                        output.accept(ModBlocks.SAMON.get());
                        RockeryDimensions.ALL.forEach(size -> output.accept(RockeryBlockItem.create(size)));
                        output.accept(ModBlocks.BENCH.get());
                        output.accept(ModBlocks.IRORI.get());
                        ModBlocks.METAL_BLOCKS.forEach(block -> output.accept(block.get()));
                        ModBlocks.TREE_FAMILIES.forEach(family ->
                                family.getBlocks().forEach(block -> output.accept(block.get())));
                        HedgeContents.creativeStacks(ModBlocks.HEDGE.get()).forEach(output::accept);
                        HedgeContents.creativeStacks(ModBlocks.TALL_HEDGE.get()).forEach(output::accept);
                        ModBlocks.WOOD_FAMILIES.forEach(family ->
                                family.getBlocks().forEach(block -> output.accept(block.get())));
                        ModBlocks.WINDOW_PANE_FAMILIES.forEach(family -> output.accept(family.pane().get()));
                        output.accept(ModBlocks.RED_LACQUERED_WINDOW_PANE.get());
                        ModBlocks.CASEMENT_WINDOW_FAMILIES.forEach(family -> output.accept(family.window().get()));
                        ModBlocks.WOOD_PILLAR_FAMILIES.forEach(family -> output.accept(family.pillar().get()));
                        output.accept(ModBlocks.RED_LACQUERED_WOOD_PILLAR.get());
                        output.accept(ModBlocks.RAW_CONCRETE.get());
                        output.accept(ModBlocks.ISOLATED_RAW_CONCRETE.get());
                        output.accept(ModBlocks.TATAMI.get());
                        output.accept(ModBlocks.SUN_DRIED_TATAMI.get());
                        ModBlocks.BALE_FAMILIES.forEach(family ->
                                family.getBlocks().forEach(block -> output.accept(block.get())));
                        ModBlocks.PLASTER_FAMILIES.forEach(family ->
                                family.getBlocks().forEach(block -> output.accept(block.get())));
                        ModBlocks.ROOF_TILE_FAMILIES.forEach(family ->
                                family.getBlocks().forEach(block -> output.accept(block.get())));
                        ModBlocks.CAFE_CHAIRS.values().forEach(block -> output.accept(block.get()));
                        ModBlocks.VANITY_FAMILIES.forEach(family -> output.accept(family.vanity().get()));
                        ModBlocks.SOFAS.values().forEach(block -> output.accept(block.get()));
                        ModBlocks.CURTAINS.values().forEach(block -> output.accept(block.get()));
                        ModBlocks.LONG_CURTAINS.values().forEach(block -> output.accept(block.get()));
                        ModBlocks.LARGE_CURTAINS.values().forEach(block -> output.accept(block.get()));
                        ModBlocks.LAMPS.forEach(block -> output.accept(block.get()));
                        ModBlocks.INGOT_PILES.forEach(block -> output.accept(block.get()));
                    })
                    .register(ShadowsAndPetals.getDatagen());

    private ModCreativeTabs() {
    }

    public static void init() {
    }
}
