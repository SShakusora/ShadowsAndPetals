package com.sshakusora.shadowsandpetals.client.model.bonsai;

import com.sshakusora.shadowsandpetals.common.blockentity.BonsaiBlockEntity;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.ModelEvent;

import java.util.Map;

public final class BonsaiModels {
    private BonsaiModels() {
    }

    public static void registerAdditional(ModelEvent.RegisterAdditional event) {
        for (BonsaiBlockEntity.Shape shape : BonsaiBlockEntity.Shape.values()) {
            event.register(BonsaiModelSets.location(shape, false));
            event.register(BonsaiModelSets.location(shape, true));
        }
    }

    public static void modifyBakingResult(ModelEvent.ModifyBakingResult event) {
        ResourceLocation bonsaiId = ModBlocks.BONSAI.getId();
        for (Map.Entry<ModelResourceLocation, BakedModel> entry : event.getModels().entrySet()) {
            ModelResourceLocation location = entry.getKey();
            if (!location.id().equals(bonsaiId) || location.getVariant().equals("inventory")) {
                continue;
            }
            if (!(entry.getValue() instanceof BonsaiBakedModel)) {
                entry.setValue(new BonsaiBakedModel(ModBlocks.BONSAI.get(),
                        ModBlocks.BONSAI.get().defaultBlockState()
                                .setValue(com.sshakusora.shadowsandpetals.common.block.bonsai.BonsaiBlock.ROTATION,
                                        parseRotation(location)), entry.getValue()));
            }
        }
        BonsaiTreeGeometryCache.invalidate();
    }

    private static int parseRotation(ModelResourceLocation location) {
        String variant = location.getVariant();
        int index = variant.indexOf("rotation=");
        if (index < 0) {
            return 0;
        }
        try {
            return Integer.parseInt(variant.substring(index + "rotation=".length()).split(",")[0]);
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }
}
