package com.sshakusora.shadowsandpetals.client.model.casementwindow;

import com.sshakusora.shadowsandpetals.common.block.casementwindow.CasementWindowBlock;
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
        // Read delegates before replacing any entry, so a closed model never wraps itself.
        var originals = new HashMap<>(event.getModels());
        ModBlocks.CASEMENT_WINDOW_FAMILIES.forEach(family -> {
            for (BlockState state : family.window().get().getStateDefinition().getPossibleStates()) {
                BlockState closed = state.setValue(CasementWindowBlock.OPEN, false)
                        .setValue(CasementWindowBlock.ANIMATING, false).setValue(CasementWindowBlock.WATERLOGGED, false);
                BlockState pose = closed.setValue(CasementWindowBlock.OPEN, state.getValue(CasementWindowBlock.OPEN));
                BakedModel model = cache.computeIfAbsent(pose, key -> {
                    BakedModel original = originals.get(BlockModelShaper.stateToModelLocation(closed));
                    if (original == null) {
                        throw new IllegalStateException("Missing casement window model: " + family.window().getId());
                    }
                    BakedModel endpoint = key.getValue(CasementWindowBlock.OPEN)
                            ? new CasementWindowBakedModel(original, closed) : original;
                    return new CasementWindowDisplayModel(endpoint);
                });
                event.getModels().put(BlockModelShaper.stateToModelLocation(state), model);
            }
        });
    }
}
