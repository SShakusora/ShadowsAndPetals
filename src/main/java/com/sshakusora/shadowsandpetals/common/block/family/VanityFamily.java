package com.sshakusora.shadowsandpetals.common.block.family;

import com.sshakusora.shadowsandpetals.common.block.vanity.VanityBlock;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.function.Supplier;

public record VanityFamily(String name, Supplier<? extends Block> planks, Supplier<? extends Block> slab,
                           DeferredBlock<VanityBlock> vanity, boolean flammable) {
}
