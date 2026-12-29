package com.sshakusora.shadowsandpetals.data.server;

import com.sshakusora.shadowsandpetals.common.block.family.TreeFamily;
import com.sshakusora.shadowsandpetals.common.datamap.*;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import com.sshakusora.shadowsandpetals.init.ModDataMaps;
import com.sshakusora.shadowsandpetals.init.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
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

        var bonsaiTrees = builder(ModDataMaps.BONSAI_TREES);
        bonsaiTrees.add(Blocks.OAK_SAPLING.builtInRegistryHolder(), new BonsaiTree(Blocks.OAK_LOG, Blocks.OAK_LEAVES), false);
        bonsaiTrees.add(Blocks.SPRUCE_SAPLING.builtInRegistryHolder(), new BonsaiTree(Blocks.SPRUCE_LOG, Blocks.SPRUCE_LEAVES), false);
        bonsaiTrees.add(Blocks.BIRCH_SAPLING.builtInRegistryHolder(), new BonsaiTree(Blocks.BIRCH_LOG, Blocks.BIRCH_LEAVES), false);
        bonsaiTrees.add(Blocks.JUNGLE_SAPLING.builtInRegistryHolder(), new BonsaiTree(Blocks.JUNGLE_LOG, Blocks.JUNGLE_LEAVES), false);
        bonsaiTrees.add(Blocks.ACACIA_SAPLING.builtInRegistryHolder(), new BonsaiTree(Blocks.ACACIA_LOG, Blocks.ACACIA_LEAVES), false);
        bonsaiTrees.add(Blocks.DARK_OAK_SAPLING.builtInRegistryHolder(), new BonsaiTree(Blocks.DARK_OAK_LOG, Blocks.DARK_OAK_LEAVES), false);
        bonsaiTrees.add(Blocks.CHERRY_SAPLING.builtInRegistryHolder(), new BonsaiTree(Blocks.CHERRY_LOG, Blocks.CHERRY_LEAVES), false);
        bonsaiTrees.add(Blocks.MANGROVE_PROPAGULE.builtInRegistryHolder(), new BonsaiTree(Blocks.MANGROVE_LOG, Blocks.MANGROVE_LEAVES), false);
        for (TreeFamily family : ModBlocks.TREE_FAMILIES) {
            Block trunk = switch (family.name()) {
                case "sakura" -> ModBlocks.SAKURA_LOG.get();
                case "maple" -> ModBlocks.MAPLE_LOG.get();
                case "ginkgo" -> ModBlocks.GINKGO_LOG.get();
                default -> Blocks.OAK_LOG;
            };
            bonsaiTrees.add(family.sapling().get().builtInRegistryHolder(),
                    new BonsaiTree(trunk, family.leaves().get()), false);
        }

        builder(ModDataMaps.SAND_EXCAVATION_DROPS)
                .add(Items.FLINT.builtInRegistryHolder(),
                        new SandExcavationDropData(SandExcavationDropCategory.TRASH, 2, 1, 1), false)
                .add(Items.GRAVEL.builtInRegistryHolder(),
                        new SandExcavationDropData(SandExcavationDropCategory.TRASH, 1, 1, 1), false)
                .add(Items.STICK.builtInRegistryHolder(),
                        new SandExcavationDropData(SandExcavationDropCategory.TRASH, 3, 1, 1), false)
                .add(ModItems.CLAM.get().builtInRegistryHolder(),
                        new SandExcavationDropData(SandExcavationDropCategory.SEAFOOD, 10, 1, 1), false);
    }
}
