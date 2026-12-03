package com.sshakusora.shadowsandpetals.api.client;

import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;

public interface BlockHighlightRenderable {
    /**
     * Renders a custom selection outline.
     *
     * @return true to cancel the vanilla block highlight, false to retain it
     */
    @OnlyIn(Dist.CLIENT)
    boolean render(BlockState state, RenderHighlightEvent.Block event);
}
