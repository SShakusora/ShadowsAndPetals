package com.sshakusora.shadowsandpetals.client.model.windchime;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.neoforged.neoforge.client.event.ModelEvent;

public final class WindChimeModels {
    private static final ModelResourceLocation ITEM_BODY = ModelResourceLocation.standalone(
            ShadowsAndPetals.asResource("item/wind_chime/body"));

    private WindChimeModels() {
    }

    public static void registerAdditional(ModelEvent.RegisterAdditional event) {
        event.register(ITEM_BODY);
        for (DyeColor color : DyeColor.values()) {
            event.register(partId("body", color));
            event.register(partId("main_ribbon", color));
            event.register(partId("vane", color));
        }
    }

    public static BakedModel itemBody() {
        return get(ITEM_BODY);
    }

    public static BakedModel body(DyeColor ribbon) {
        return get(partId("body", ribbon));
    }

    public static BakedModel mainRibbon(DyeColor ribbon) {
        return get(partId("main_ribbon", ribbon));
    }

    public static BakedModel vane(DyeColor vane) {
        return get(partId("vane", vane));
    }

    private static BakedModel get(ModelResourceLocation id) {
        return Minecraft.getInstance().getModelManager().getModel(id);
    }

    private static ModelResourceLocation partId(String part, DyeColor color) {
        return ModelResourceLocation.standalone(
                ShadowsAndPetals.asResource("block/wind_chime/" + part + "_" + color.getName()));
    }
}
