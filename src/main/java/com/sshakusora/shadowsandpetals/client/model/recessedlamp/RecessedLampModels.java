package com.sshakusora.shadowsandpetals.client.model.recessedlamp;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.ModelEvent;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.Map;

public final class RecessedLampModels {
    private static final Map<ModelResourceLocation, BakedModel> RECESSED_MODELS = new HashMap<>();

    private RecessedLampModels() {
    }

    public static void registerAdditional(ModelEvent.RegisterAdditional event) {
        for (boolean ceiling : new boolean[]{false, true}) {
            for (boolean lit : new boolean[]{false, true}) {
                for (int index = 1; index <= 15; index++) {
                    event.register(modelLocation(ceiling, lit, index));
                }
            }
        }
    }

    public static void modifyBakingResult(ModelEvent.ModifyBakingResult event) {
        RECESSED_MODELS.clear();
        for (boolean ceiling : new boolean[]{false, true}) {
            for (boolean lit : new boolean[]{false, true}) {
                for (int index = 1; index <= 15; index++) {
                    ModelResourceLocation id = modelLocation(ceiling, lit, index);
                    BakedModel model = event.getModels().get(id);
                    if (model != null) RECESSED_MODELS.put(id, model);
                }
            }
        }
        for (Map.Entry<ModelResourceLocation, BakedModel> entry : event.getModels().entrySet()) {
            ResourceLocation id = entry.getKey().id();
            if (id.equals(ModBlocks.RECESSED_LAMP.getId()) && !entry.getKey().getVariant().equals("inventory")) {
                entry.setValue(new RecessedLampConnectedBlockBakedModel(ModBlocks.RECESSED_LAMP.get(), entry.getValue()));
            } else if (id.equals(ModBlocks.RECESSED_LAMP_COMPOSITE.getId())
                    && !entry.getKey().getVariant().equals("inventory")) {
                entry.setValue(new RecessedLampCompositeBlockBakedModel(
                        ModBlocks.RECESSED_LAMP_COMPOSITE.get(), entry.getValue()));
            }
        }
        RecessedLampConnectedBlockBakedModel.clearCache();
    }

    public static @Nullable BakedModel get(boolean ceiling, boolean lit, int index) {
        return RECESSED_MODELS.get(modelLocation(ceiling, lit, index));
    }

    private static ModelResourceLocation modelLocation(boolean ceiling, boolean lit, int index) {
        return ModelResourceLocation.standalone(ShadowsAndPetals.asResource("block/recessed_lamp/"
                + (ceiling ? "down" : "up") + "_" + index + (lit ? "_on" : "_off")));
    }
}
