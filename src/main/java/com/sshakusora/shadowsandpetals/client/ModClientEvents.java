package com.sshakusora.shadowsandpetals.client;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.client.creativetab.CreativeTabSections;
import com.sshakusora.shadowsandpetals.client.model.WoodPostModels;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;

@EventBusSubscriber(modid = ShadowsAndPetals.MOD_ID, value = Dist.CLIENT)
public final class ModClientEvents {
    private ModClientEvents() {
    }

    @SubscribeEvent
    public static void registerPostModels(ModelEvent.RegisterAdditional event) {
        WoodPostModels.registerAdditional(event);
    }

    @SubscribeEvent
    public static void bakePostModels(ModelEvent.ModifyBakingResult event) {
        WoodPostModels.modifyBakingResult(event);
    }

    @SubscribeEvent
    public static void registerReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(CreativeTabSections.INSTANCE);
    }
}
