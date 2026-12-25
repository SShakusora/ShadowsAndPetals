package com.sshakusora.shadowsandpetals.data.server;

import com.sshakusora.shadowsandpetals.api.shishiodoshi.ShishiOdoshiFluidProperties;
import com.sshakusora.shadowsandpetals.api.shishiodoshi.ShishiOdoshiSource;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import com.sshakusora.shadowsandpetals.init.ModDataMaps;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.data.DataMapProvider;
import net.neoforged.neoforge.registries.datamaps.builtin.Compostable;
import net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps;

import java.util.concurrent.CompletableFuture;

public final class ModDataMapProvider extends DataMapProvider {
    public ModDataMapProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookup) {
        super(output, lookup);
    }

    @Override
    protected void gather(HolderLookup.Provider provider) {
        var compostables = builder(NeoForgeDataMaps.COMPOSTABLES);
        ModBlocks.TREE_FAMILIES.forEach(family -> {
            compostables.add(family.sapling().get().asItem().builtInRegistryHolder(), new Compostable(0.3F), false);
            compostables.add(family.leaves().get().asItem().builtInRegistryHolder(), new Compostable(0.3F), false);
        });
        ModBlocks.BALE_FAMILIES.forEach(family -> {
            compostables.add(family.block().get().asItem().builtInRegistryHolder(), new Compostable(0.85F), false);
            compostables.add(family.stairs().get().asItem().builtInRegistryHolder(), new Compostable(0.65F), false);
            compostables.add(family.slab().get().asItem().builtInRegistryHolder(), new Compostable(0.5F), false);
            compostables.add(family.verticalSlab().get().asItem().builtInRegistryHolder(), new Compostable(0.5F), false);
        });

        builder(ModDataMaps.SHISHI_ODOSHI_SOURCES)
                .add(Blocks.MAGMA_BLOCK.builtInRegistryHolder(), new ShishiOdoshiSource(Fluids.LAVA), false);
        builder(ModDataMaps.SHISHI_ODOSHI_FLUIDS)
                .add(Fluids.LAVA.builtInRegistryHolder(), new ShishiOdoshiFluidProperties(0.25F), false);
    }
}
