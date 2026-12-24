package com.sshakusora.shadowsandpetals.client.model.windchime;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.neoforged.neoforge.client.event.ModelEvent;

import java.util.EnumMap;
import java.util.Map;

public final class WindChimeModels {
    private static final ModelResourceLocation ITEM_BODY = ModelResourceLocation.standalone(
            ShadowsAndPetals.asResource("item/wind_chime/body"));
    private static final Map<DyeColor, ModelResourceLocation> BODIES = partIds("body");
    private static final Map<DyeColor, ModelResourceLocation> MAIN_RIBBONS = partIds("main_ribbon");
    private static final Map<DyeColor, ModelResourceLocation> VANES = partIds("vane");

    private WindChimeModels() {
    }

    public static void registerAdditional(ModelEvent.RegisterAdditional event) {
        event.register(ITEM_BODY);
        BODIES.values().forEach(event::register);
        MAIN_RIBBONS.values().forEach(event::register);
        VANES.values().forEach(event::register);
    }

    public static BakedModel itemBody() {
        return get(ITEM_BODY);
    }

    public static BakedModel body(DyeColor ribbon) {
        return get(BODIES.get(ribbon));
    }

    public static BakedModel mainRibbon(DyeColor ribbon) {
        return get(MAIN_RIBBONS.get(ribbon));
    }

    public static BakedModel vane(DyeColor vane) {
        return get(VANES.get(vane));
    }

    private static BakedModel get(ModelResourceLocation id) {
        return Minecraft.getInstance().getModelManager().getModel(id);
    }

    private static Map<DyeColor, ModelResourceLocation> partIds(String part) {
        Map<DyeColor, ModelResourceLocation> ids = new EnumMap<>(DyeColor.class);
        for (DyeColor color : DyeColor.values()) {
            ids.put(color, ModelResourceLocation.standalone(
                    ShadowsAndPetals.asResource("block/wind_chime/" + part + "_" + color.getName())));
        }
        return ids;
    }
}
