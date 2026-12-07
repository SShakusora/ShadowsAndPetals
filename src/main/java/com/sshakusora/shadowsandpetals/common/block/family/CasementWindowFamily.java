package com.sshakusora.shadowsandpetals.common.block.family;

import com.sshakusora.shadowsandpetals.common.block.casementwindow.CasementWindowBlock;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.function.Supplier;

public record CasementWindowFamily(String name, Supplier<? extends Block> planks,
                                   DeferredBlock<CasementWindowBlock> window, boolean flammable) {
}
