package com.sshakusora.shadowsandpetals.client;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.api.client.BlockHighlightRenderable;
import com.sshakusora.shadowsandpetals.client.creativetab.CreativeTabSections;
import com.sshakusora.shadowsandpetals.client.model.CasementWindowModels;
import com.sshakusora.shadowsandpetals.client.model.RawConcreteModels;
import com.sshakusora.shadowsandpetals.client.model.WoodPostModels;
import com.sshakusora.shadowsandpetals.client.model.hedge.HedgeItemModel;
import com.sshakusora.shadowsandpetals.client.particle.HedgeBlockClientExtensions;
import com.sshakusora.shadowsandpetals.client.renderer.CasementWindowBlockEntityRenderer;
import com.sshakusora.shadowsandpetals.init.ModBlockEntities;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;

@EventBusSubscriber(modid = ShadowsAndPetals.MOD_ID, value = Dist.CLIENT)
public final class ModClientEvents {
    private ModClientEvents() {
    }

    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new HedgeItemModel(), ModBlocks.HEDGE.get().asItem(), ModBlocks.TALL_HEDGE.get().asItem());
        event.registerBlock(new HedgeBlockClientExtensions(), ModBlocks.TALL_HEDGE.get());
    }

    @SubscribeEvent
    public static void registerPostModels(ModelEvent.RegisterAdditional event) {
        WoodPostModels.registerAdditional(event);
    }

    @SubscribeEvent
    public static void bakePostModels(ModelEvent.ModifyBakingResult event) {
        WoodPostModels.modifyBakingResult(event);
        RawConcreteModels.modifyBakingResult(event);
        CasementWindowModels.modifyBakingResult(event);
    }

    @SubscribeEvent
    public static void registerBlockEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.CASEMENT_WINDOW.get(), CasementWindowBlockEntityRenderer::new);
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
        if (!level.getWorldBorder().isWithinBounds(pos)) {
            return;
        }
        if (state.getBlock() instanceof BlockHighlightRenderable renderable
                && renderable.render(state, event)) {
            event.setCanceled(true);
        }
    }
}
