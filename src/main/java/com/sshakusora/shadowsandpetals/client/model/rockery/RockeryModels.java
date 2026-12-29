package com.sshakusora.shadowsandpetals.client.model.rockery;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.rockery.RockeryDimensions;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.neoforged.neoforge.client.event.ModelEvent;

import java.util.HashMap;
import java.util.Map;

public final class RockeryModels {
    private RockeryModels() {
    }

    private static ModelResourceLocation wholeModel(RockeryDimensions dimensions) {
        return ModelResourceLocation.standalone(ShadowsAndPetals.asResource(dimensions.modelPath()));
    }

    public static void registerAdditional(ModelEvent.RegisterAdditional event) {
        RockeryDimensions.ALL.forEach(dimensions -> event.register(wholeModel(dimensions)));
    }

    public static void modifyBakingResult(ModelEvent.ModifyBakingResult event) {
        Map<RockeryDimensions, BakedModel> wholeModels = new HashMap<>();
        for (RockeryDimensions dimensions : RockeryDimensions.ALL) {
            BakedModel model = event.getModels().get(wholeModel(dimensions));
            if (model == null) {
                throw new IllegalStateException("Missing rockery model: " + wholeModel(dimensions));
            }
            wholeModels.put(dimensions, model);
        }
        BakedModel model = new RockeryBakedModel(wholeModels);
        for (var state : ModBlocks.ROCKERY.get().getStateDefinition().getPossibleStates()) {
            event.getModels().put(BlockModelShaper.stateToModelLocation(state), model);
        }
    }
}
