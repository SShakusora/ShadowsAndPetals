package com.sshakusora.shadowsandpetals.data.server;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.bonsai.BonsaiTreeResolver;
import com.sshakusora.shadowsandpetals.common.block.family.TreeFamily;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;

public final class ModBonsaiTreeProvider implements DataProvider {
    private final PackOutput.PathProvider pathProvider;

    public ModBonsaiTreeProvider(PackOutput output) {
        this.pathProvider = output.createPathProvider(PackOutput.Target.DATA_PACK, "bonsai_trees");
    }

    private static ResourceLocation key(Block block) {
        return BuiltInRegistries.BLOCK.getKey(block);
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        List<CompletableFuture<?>> tasks = new ArrayList<>();
        add(tasks, cache, "oak", Blocks.OAK_SAPLING, Blocks.OAK_LOG, Blocks.OAK_LEAVES);
        add(tasks, cache, "spruce", Blocks.SPRUCE_SAPLING, Blocks.SPRUCE_LOG, Blocks.SPRUCE_LEAVES);
        add(tasks, cache, "birch", Blocks.BIRCH_SAPLING, Blocks.BIRCH_LOG, Blocks.BIRCH_LEAVES);
        add(tasks, cache, "jungle", Blocks.JUNGLE_SAPLING, Blocks.JUNGLE_LOG, Blocks.JUNGLE_LEAVES);
        add(tasks, cache, "acacia", Blocks.ACACIA_SAPLING, Blocks.ACACIA_LOG, Blocks.ACACIA_LEAVES);
        add(tasks, cache, "dark_oak", Blocks.DARK_OAK_SAPLING, Blocks.DARK_OAK_LOG, Blocks.DARK_OAK_LEAVES);
        add(tasks, cache, "cherry", Blocks.CHERRY_SAPLING, Blocks.CHERRY_LOG, Blocks.CHERRY_LEAVES);
        add(tasks, cache, "mangrove", Blocks.MANGROVE_PROPAGULE, Blocks.MANGROVE_LOG, Blocks.MANGROVE_LEAVES);
        for (TreeFamily family : ModBlocks.TREE_FAMILIES) {
            Block trunk = switch (family.name()) {
                case "sakura" -> ModBlocks.SAKURA_LOG.get();
                case "maple" -> ModBlocks.MAPLE_LOG.get();
                case "ginkgo" -> ModBlocks.GINKGO_LOG.get();
                default -> Blocks.OAK_LOG;
            };
            add(tasks, cache, family.name(), family.sapling().get(), trunk, family.leaves().get());
        }
        return CompletableFuture.allOf(tasks.toArray(CompletableFuture[]::new));
    }

    @Override
    public String getName() {
        return "Shadows And Petals Bonsai Tree Mappings";
    }

    private void add(List<CompletableFuture<?>> tasks, CachedOutput cache, String name,
                     Block sapling, Block trunk, Block leaves) {
        BonsaiTreeResolver.Definition definition = new BonsaiTreeResolver.Definition(
                key(sapling), key(trunk), Optional.of(key(leaves)));
        JsonElement json = BonsaiTreeResolver.DEFINITION_CODEC.encodeStart(JsonOps.INSTANCE, definition)
                .getOrThrow(error -> new IllegalStateException("Failed to encode bonsai mapping " + name + ": " + error));
        tasks.add(DataProvider.saveStable(cache, json, pathProvider.json(ShadowsAndPetals.asResource(name))));
    }
}
