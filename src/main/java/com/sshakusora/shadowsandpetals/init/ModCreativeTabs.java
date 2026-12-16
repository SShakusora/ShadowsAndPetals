package com.sshakusora.shadowsandpetals.init;

import com.sshakusora.registration.RegistryHub;
import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.hedge.HedgeContents;
import com.sshakusora.shadowsandpetals.common.util.BoxContents;
import net.minecraft.world.item.CreativeModeTab;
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
                        ModBlocks.PLASTER_FAMILIES.forEach(family ->
                                family.getBlocks().forEach(block -> output.accept(block.get())));
                        ModBlocks.ROOF_TILE_FAMILIES.forEach(family ->
                                family.getBlocks().forEach(block -> output.accept(block.get())));
                        ModBlocks.CAFE_CHAIRS.values().forEach(block -> output.accept(block.get()));
                        ModBlocks.VANITY_FAMILIES.forEach(family -> output.accept(family.vanity().get()));
                        ModBlocks.SOFAS.values().forEach(block -> output.accept(block.get()));
                        ModBlocks.LAMPS.forEach(block -> output.accept(block.get()));
                        ModBlocks.INGOT_PILES.forEach(block -> output.accept(block.get()));
                    })
                    .register(ShadowsAndPetals.getDatagen());

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> BOXES =
            REGISTRIES.creativeTab("boxes")
                    .lang("Shadows & Petals: Boxes")
                    .icon(() -> ModBlocks.BOX)
                    .displayItems((parameters, output) -> BoxContents.creativeTabStacks(
                            ModBlocks.BOX.get().asItem(), ModBlockEntities.BOX.get()).forEach(output::accept))
                    .register(ShadowsAndPetals.getDatagen());

    private ModCreativeTabs() {
    }

    public static void init() {
    }
}
