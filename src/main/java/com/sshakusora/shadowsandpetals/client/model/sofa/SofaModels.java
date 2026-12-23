package com.sshakusora.shadowsandpetals.client.model.sofa;

import com.sshakusora.shadowsandpetals.init.ModBlocks;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.neoforged.neoforge.client.event.ModelEvent;

public final class SofaModels {
    private SofaModels() {
    }

    public static void modifyBakingResult(ModelEvent.ModifyBakingResult event) {
        for (var sofa : ModBlocks.SOFAS.values()) {
            for (var state : sofa.get().getStateDefinition().getPossibleStates()) {
                var id = BlockModelShaper.stateToModelLocation(state);
                var original = event.getModels().get(id);
                if (original == null) {
                    throw new IllegalStateException("Missing sofa model: " + id);
                }
                event.getModels().put(id, new SofaBakedModel(original));
            }
        }
    }
}
