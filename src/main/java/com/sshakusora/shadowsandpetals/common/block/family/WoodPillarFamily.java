package com.sshakusora.shadowsandpetals.common.block.family;

import com.sshakusora.shadowsandpetals.common.block.WoodPillarBlock;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.function.Supplier;

public record WoodPillarFamily(String name, Supplier<? extends Block> strippedLog,
                               DeferredBlock<WoodPillarBlock> pillar, boolean flammable) {
}
