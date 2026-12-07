package com.sshakusora.shadowsandpetals.common.block.family;

import com.sshakusora.shadowsandpetals.common.block.WindowPaneBlock;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredBlock;

import java.util.function.Supplier;

public record WindowPaneFamily(String name, Supplier<? extends Block> planks,
                               DeferredBlock<WindowPaneBlock> pane, boolean flammable) {
}
