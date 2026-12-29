package com.sshakusora.shadowsandpetals.client.model.shishiodoshi;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.neoforged.neoforge.client.event.ModelEvent;

public final class ShishiOdoshiModels {
    private static final ModelResourceLocation TUBE = ModelResourceLocation.standalone(
            ShadowsAndPetals.asResource("block/shishi_odoshi/main"));

    private ShishiOdoshiModels() {
    }

    public static void registerAdditional(ModelEvent.RegisterAdditional event) {
        event.register(TUBE);
    }

    public static BakedModel tube() {
        return Minecraft.getInstance().getModelManager().getModel(TUBE);
    }
}
