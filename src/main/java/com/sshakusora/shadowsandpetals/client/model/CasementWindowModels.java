package com.sshakusora.shadowsandpetals.client.model;

import com.sshakusora.shadowsandpetals.common.block.window.CasementWindowBlock;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.ModelEvent;

import java.util.HashMap;
import java.util.Map;

public final class CasementWindowModels {
    private CasementWindowModels() {
    }

    public static void modifyBakingResult(ModelEvent.ModifyBakingResult event) {
        // This cache belongs to this bake only; F3+T always gets fresh sprites and quads.
        Map<BlockState, BakedModel> cache = new HashMap<>();
        ModBlocks.CASEMENT_WINDOW_FAMILIES.forEach(family -> {
            for (BlockState state : family.window().get().getStateDefinition().getPossibleStates()) {
                if (!state.getValue(CasementWindowBlock.OPEN)) {
                    continue;
                }
                BlockState closed = state.setValue(CasementWindowBlock.OPEN, false)
                        .setValue(CasementWindowBlock.ANIMATING, false).setValue(CasementWindowBlock.WATERLOGGED, false);
                BakedModel model = cache.computeIfAbsent(closed, key -> {
                    BakedModel original = event.getModels().get(BlockModelShaper.stateToModelLocation(key));
                    if (original == null) {
                        throw new IllegalStateException("Missing casement window model: " + family.window().getId());
                    }
                    return new CasementWindowBakedModel(original, key);
                });
                event.getModels().put(BlockModelShaper.stateToModelLocation(state), model);
            }
        });
    }
}
