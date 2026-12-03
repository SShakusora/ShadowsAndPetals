package com.sshakusora.shadowsandpetals.client;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.client.creativetab.CreativeTabSections;
import com.sshakusora.shadowsandpetals.client.model.WoodPostModels;
import com.sshakusora.shadowsandpetals.client.outline.WoodPillarOutlineRenderer;
import com.sshakusora.shadowsandpetals.common.block.WoodPillarBlock;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;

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

    @SubscribeEvent
    public static void renderBlockHighlight(RenderHighlightEvent.Block event) {
        var level = Minecraft.getInstance().level;
        if (level == null) {
            return;
        }
        var pos = event.getTarget().getBlockPos();
        var state = level.getBlockState(pos);
        if (!(state.getBlock() instanceof WoodPillarBlock) || !level.getWorldBorder().isWithinBounds(pos)) {
            return;
        }
        WoodPillarOutlineRenderer.render(state, event.getPoseStack(), event.getMultiBufferSource(),
                pos, event.getCamera().getPosition());
        event.setCanceled(true);
    }
}
