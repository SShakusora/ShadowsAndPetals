package com.sshakusora.shadowsandpetals.client;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.api.client.BlockHighlightRenderable;
import com.sshakusora.shadowsandpetals.client.creativetab.CreativeTabSections;
import com.sshakusora.shadowsandpetals.client.model.box.BoxItemClientExtensions;
import com.sshakusora.shadowsandpetals.client.model.casementwindow.CasementWindowModels;
import com.sshakusora.shadowsandpetals.client.model.hedge.HedgeBlockClientExtensions;
import com.sshakusora.shadowsandpetals.client.model.hedge.HedgeItemClientExtensions;
import com.sshakusora.shadowsandpetals.client.model.hedge.HedgeModels;
import com.sshakusora.shadowsandpetals.client.model.rawconcrete.RawConcreteModels;
import com.sshakusora.shadowsandpetals.client.model.recessedlamp.RecessedLampModels;
import com.sshakusora.shadowsandpetals.client.model.vanity.VanityModels;
import com.sshakusora.shadowsandpetals.client.model.woodpost.WoodPostModels;
import com.sshakusora.shadowsandpetals.client.particle.FallingLeafParticle;
import com.sshakusora.shadowsandpetals.client.renderer.CasementWindowBlockEntityRenderer;
import com.sshakusora.shadowsandpetals.client.renderer.box.BoxBlockEntityRenderer;
import com.sshakusora.shadowsandpetals.client.renderer.box.BoxSectionRenderer;
import com.sshakusora.shadowsandpetals.client.renderer.vanity.VanityBlockEntityRenderer;
import com.sshakusora.shadowsandpetals.common.block.lamp.RecessedLampCompositeBlock;
import com.sshakusora.shadowsandpetals.init.ModBlockEntities;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import com.sshakusora.shadowsandpetals.init.ModEntities;
import com.sshakusora.shadowsandpetals.init.ModParticles;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;

@EventBusSubscriber(modid = ShadowsAndPetals.MOD_ID, value = Dist.CLIENT)
public final class ModClientEvents {
    private ModClientEvents() {
    }

    @SubscribeEvent
    public static void registerParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.GINKGO.get(), FallingLeafParticle.GinkgoProvider::new);
        event.registerSpriteSet(ModParticles.MAPLE.get(), FallingLeafParticle.MapleProvider::new);
        event.registerSpriteSet(ModParticles.SAKURA.get(), FallingLeafParticle.SakuraProvider::new);
    }

    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new BoxItemClientExtensions(), ModBlocks.BOX.get().asItem());
        event.registerItem(new HedgeItemClientExtensions(), ModBlocks.HEDGE.get().asItem(), ModBlocks.TALL_HEDGE.get().asItem());
        event.registerBlock(new HedgeBlockClientExtensions(), ModBlocks.TALL_HEDGE.get());
    }

    @SubscribeEvent
    public static void registerAdditionalModels(ModelEvent.RegisterAdditional event) {
        WoodPostModels.registerAdditional(event);
        VanityModels.registerAdditional(event);
        HedgeModels.registerAdditional(event);
        RecessedLampModels.registerAdditional(event);
    }

    @SubscribeEvent
    public static void modifyBakingResult(ModelEvent.ModifyBakingResult event) {
        WoodPostModels.modifyBakingResult(event);
        RawConcreteModels.modifyBakingResult(event);
        CasementWindowModels.modifyBakingResult(event);
        HedgeModels.modifyBakingResult(event);
        RecessedLampModels.modifyBakingResult(event);
    }

    @SubscribeEvent
    public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        HedgeModels.registerBlockColors(event);
    }

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        HedgeModels.registerItemColors(event);
    }

    @SubscribeEvent
    public static void registerBlockEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.BOX.get(), BoxBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.CASEMENT_WINDOW.get(), CasementWindowBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.VANITY.get(), VanityBlockEntityRenderer::new);
        event.registerEntityRenderer(ModEntities.SEAT.get(), NoopRenderer::new);
    }

    @SubscribeEvent
    public static void addSectionGeometry(AddSectionGeometryEvent event) {
        BoxSectionRenderer.addSectionGeometry(event);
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

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onHarvestCheck(PlayerEvent.HarvestCheck event) {
        if (!(event.getLevel() instanceof ClientLevel)
                || !(event.getTargetBlock().getBlock() instanceof RecessedLampCompositeBlock)) return;
        BlockState slab = RecessedLampCompositeBlock.getEffectiveStoredSlab(
                event.getLevel(), event.getPos(), event.getTargetBlock());
        if (slab != null)
            event.setCanHarvest(slab.canHarvestBlock(event.getLevel(), event.getPos(), event.getEntity()));
    }
}
