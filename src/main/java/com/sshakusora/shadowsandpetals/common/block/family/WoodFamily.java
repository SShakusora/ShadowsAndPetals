package com.sshakusora.shadowsandpetals.common.block.family;

import com.sshakusora.shadowsandpetals.common.block.StrippableLogBlock;
import com.sshakusora.shadowsandpetals.common.block.WoodPostBlock;
import net.minecraft.world.level.block.*;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.List;

public record WoodFamily(String name,
                         DeferredBlock<StrippableLogBlock> log,
                         DeferredBlock<RotatedPillarBlock> strippedLog,
                         DeferredBlock<StrippableLogBlock> wood,
                         DeferredBlock<RotatedPillarBlock> strippedWood,
                         DeferredBlock<Block> planks,
                         DeferredBlock<SlabBlock> slab,
                         DeferredBlock<StairBlock> stairs,
                         DeferredBlock<FenceBlock> fence,
                         DeferredBlock<FenceGateBlock> fenceGate,
                         DeferredBlock<PressurePlateBlock> pressurePlate,
                         DeferredBlock<ButtonBlock> button,
                         DeferredBlock<DoorBlock> door,
                         DeferredBlock<WoodPostBlock> post,
                         DeferredBlock<WoodPostBlock> strippedPost,
                         DeferredBlock<WoodPostBlock> woodPost,
                         DeferredBlock<WoodPostBlock> strippedWoodPost) {

    public List<DeferredBlock<? extends Block>> getBlocks() {
        return List.of(log, strippedLog, wood, strippedWood, planks, slab, stairs,
                fence, fenceGate, pressurePlate, button, door, post, strippedPost, woodPost, strippedWoodPost);
    }

    public List<DeferredBlock<WoodPostBlock>> getPosts() {
        return List.of(post, strippedPost, woodPost, strippedWoodPost);
    }

    public List<DeferredBlock<? extends RotatedPillarBlock>> getLogs() {
        return List.of(log, strippedLog, wood, strippedWood);
    }
}
