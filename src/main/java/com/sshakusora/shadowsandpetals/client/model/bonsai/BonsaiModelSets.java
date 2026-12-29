package com.sshakusora.shadowsandpetals.client.model.bonsai;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.blockentity.BonsaiBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;

public final class BonsaiModelSets {
    private BonsaiModelSets() {
    }

    public static ModelResourceLocation location(BonsaiBlockEntity.Shape shape, boolean dead) {
        String suffix = dead ? "_dead" : "";
        return ModelResourceLocation.standalone(
                ShadowsAndPetals.asResource("block/bonsai/bonsai_" + shape.getSerializedName() + suffix));
    }

    public static BakedModel get(BonsaiBlockEntity.Shape shape, boolean dead) {
        return Minecraft.getInstance().getModelManager().getModel(location(shape, dead));
    }
}
