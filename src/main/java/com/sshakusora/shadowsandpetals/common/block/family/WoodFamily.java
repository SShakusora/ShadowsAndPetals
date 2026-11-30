package com.sshakusora.shadowsandpetals.common.block.family;

import com.sshakusora.shadowsandpetals.common.block.StrippableLogBlock;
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
                         DeferredBlock<ButtonBlock> button) {

    public List<DeferredBlock<? extends Block>> getBlocks() {
        return List.of(log, strippedLog, wood, strippedWood, planks, slab, stairs,
                fence, fenceGate, pressurePlate, button);
    }

    public List<DeferredBlock<? extends RotatedPillarBlock>> getLogs() {
        return List.of(log, strippedLog, wood, strippedWood);
    }
}
