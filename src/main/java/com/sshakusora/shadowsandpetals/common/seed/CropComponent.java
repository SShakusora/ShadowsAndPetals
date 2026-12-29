package com.sshakusora.shadowsandpetals.common.seed;

import net.minecraft.world.level.block.Block;

import java.util.Objects;
import java.util.function.Supplier;

/**
 * Component describing the block planted by a seed.
 *
 * <p>The block is supplied lazily so a seed can reference a {@code DeferredBlock}
 * registered later in static initialization.</p>
 */
public record CropComponent(Supplier<? extends Block> block) {
    public CropComponent {
        Objects.requireNonNull(block, "block");
    }

    public Block get() {
        return Objects.requireNonNull(block.get(), "crop block supplier returned null");
    }
}
