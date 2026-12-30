package com.sshakusora.shadowsandpetals.client;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.api.client.BlockHighlightRenderable;
import com.sshakusora.shadowsandpetals.client.creativetab.CreativeTabSections;
import com.sshakusora.shadowsandpetals.client.extension.HammerClientExtensions;
import com.sshakusora.shadowsandpetals.client.extension.HarrowClientExtensions;
import com.sshakusora.shadowsandpetals.client.item.decorator.RockerySizeItemDecorator;
import com.sshakusora.shadowsandpetals.client.model.barrel.WoodenBarrelItemClientExtensions;
import com.sshakusora.shadowsandpetals.client.model.bonsai.BonsaiModels;
import com.sshakusora.shadowsandpetals.client.model.bonsai.BonsaiTreeGeometryCache;
import com.sshakusora.shadowsandpetals.client.model.casementwindow.CasementWindowModels;
import com.sshakusora.shadowsandpetals.client.model.curtain.CurtainGeometryLoader;
import com.sshakusora.shadowsandpetals.client.model.hedge.HedgeBlockClientExtensions;
import com.sshakusora.shadowsandpetals.client.model.hedge.HedgeItemClientExtensions;
import com.sshakusora.shadowsandpetals.client.model.hedge.HedgeModels;
import com.sshakusora.shadowsandpetals.client.model.irori.IroriModels;
import com.sshakusora.shadowsandpetals.client.model.rawconcrete.RawConcreteModels;
import com.sshakusora.shadowsandpetals.client.model.recessedlamp.RecessedLampModels;
import com.sshakusora.shadowsandpetals.client.model.rockery.RockeryModels;
import com.sshakusora.shadowsandpetals.client.model.shishiodoshi.ShishiOdoshiModels;
import com.sshakusora.shadowsandpetals.client.model.sofa.SofaModels;
import com.sshakusora.shadowsandpetals.client.model.teapot.CopperTeapotModels;
import com.sshakusora.shadowsandpetals.client.model.vanity.VanityModels;
import com.sshakusora.shadowsandpetals.client.model.windchime.WindChimeItemClientExtensions;
import com.sshakusora.shadowsandpetals.client.model.windchime.WindChimeModels;
import com.sshakusora.shadowsandpetals.client.model.woodpost.WoodPostModels;
import com.sshakusora.shadowsandpetals.client.particle.FallingLeafParticle;
import com.sshakusora.shadowsandpetals.client.renderer.CasementWindowBlockEntityRenderer;
import com.sshakusora.shadowsandpetals.client.renderer.barrel.WoodenBarrelBlockEntityRenderer;
import com.sshakusora.shadowsandpetals.client.renderer.bonsai.BonsaiBlockTintSources;
import com.sshakusora.shadowsandpetals.client.renderer.curtain.CurtainBlockEntityRenderer;
import com.sshakusora.shadowsandpetals.client.renderer.excavation.SandExcavationBlockEntityRenderer;
import com.sshakusora.shadowsandpetals.client.renderer.irori.IroriBlockEntityRenderer;
import com.sshakusora.shadowsandpetals.client.renderer.shishiodoshi.ShishiOdoshiBlockEntityRenderer;
import com.sshakusora.shadowsandpetals.client.renderer.shishiodoshi.ShishiOdoshiPipeBlockEntityRenderer;
import com.sshakusora.shadowsandpetals.client.renderer.teapot.CopperTeapotBlockEntityRenderer;
import com.sshakusora.shadowsandpetals.client.renderer.vanity.VanityBlockEntityRenderer;
import com.sshakusora.shadowsandpetals.client.renderer.windchime.WindChimeBlockEntityRenderer;
import com.sshakusora.shadowsandpetals.client.screen.IroriScreen;
import com.sshakusora.shadowsandpetals.client.screen.TeapotScreen;
import com.sshakusora.shadowsandpetals.client.tooltip.ClientRockeryTooltip;
import com.sshakusora.shadowsandpetals.common.block.lamp.RecessedLampCompositeBlock;
import com.sshakusora.shadowsandpetals.common.item.RockeryBlockItem;
import com.sshakusora.shadowsandpetals.init.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.entity.NoopRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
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
    public static void registerMenuScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.TEAPOT.get(), TeapotScreen::new);
        event.register(ModMenus.IRORI.get(), IroriScreen::new);
    }

    @SubscribeEvent
    public static void registerClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new HedgeItemClientExtensions(), ModBlocks.HEDGE.get().asItem(), ModBlocks.TALL_HEDGE.get().asItem());
        event.registerItem(new WindChimeItemClientExtensions(), ModBlocks.WIND_CHIME.get().asItem());
        event.registerItem(new WoodenBarrelItemClientExtensions(), ModBlocks.WOODEN_BARREL.get().asItem());
        event.registerItem(new HammerClientExtensions(), ModItems.HAMMER.get(), ModItems.CHISEL.get());
        event.registerItem(new HarrowClientExtensions(), ModItems.HARROW.get());
        event.registerBlock(new HedgeBlockClientExtensions(), ModBlocks.TALL_HEDGE.get());
        event.registerFluidType(new IClientFluidTypeExtensions() {
            @Override
            public ResourceLocation getStillTexture() {
                return ResourceLocation.withDefaultNamespace("block/water_still");
            }

            @Override
            public ResourceLocation getFlowingTexture() {
                return ResourceLocation.withDefaultNamespace("block/water_flow");
            }

            @Override
            public ResourceLocation getOverlayTexture() {
                return ResourceLocation.withDefaultNamespace("block/water_overlay");
            }

            @Override
            public int getTintColor() {
                return 0xFFCCC957;
            }
        }, ModFluids.TEA_TYPE.get());
    }

    @SubscribeEvent
    public static void registerItemDecorations(RegisterItemDecorationsEvent event) {
        event.register(ModBlocks.ROCKERY.get(), new RockerySizeItemDecorator());
    }

    @SubscribeEvent
    public static void registerTooltipComponents(RegisterClientTooltipComponentFactoriesEvent event) {
        event.register(RockeryBlockItem.Preview.class, ClientRockeryTooltip::new);
    }

    @SubscribeEvent
    public static void registerGeometryLoaders(ModelEvent.RegisterGeometryLoaders event) {
        event.register(CurtainGeometryLoader.ID, CurtainGeometryLoader.INSTANCE);
    }

    @SubscribeEvent
    public static void registerAdditionalModels(ModelEvent.RegisterAdditional event) {
        WoodPostModels.registerAdditional(event);
        VanityModels.registerAdditional(event);
        HedgeModels.registerAdditional(event);
        RockeryModels.registerAdditional(event);
        BonsaiModels.registerAdditional(event);
        RecessedLampModels.registerAdditional(event);
        ShishiOdoshiModels.registerAdditional(event);
        WindChimeModels.registerAdditional(event);
        CopperTeapotModels.registerAdditional(event);
        IroriModels.registerAdditional(event);
    }

    @SubscribeEvent
    public static void modifyBakingResult(ModelEvent.ModifyBakingResult event) {
        WoodPostModels.modifyBakingResult(event);
        RawConcreteModels.modifyBakingResult(event);
        CasementWindowModels.modifyBakingResult(event);
        HedgeModels.modifyBakingResult(event);
        BonsaiModels.modifyBakingResult(event);
        RecessedLampModels.modifyBakingResult(event);
        SofaModels.modifyBakingResult(event);
        RockeryModels.modifyBakingResult(event);
        CopperTeapotModels.modifyBakingResult(event);
        IroriModels.modifyBakingResult(event);
    }

    @SubscribeEvent
    public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        HedgeModels.registerBlockColors(event);
        BonsaiBlockTintSources.register(event);
    }

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        HedgeModels.registerItemColors(event);
    }

    @SubscribeEvent
    public static void registerBlockEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerBlockEntityRenderer(ModBlockEntities.CASEMENT_WINDOW.get(), CasementWindowBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.VANITY.get(), VanityBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.SHISHI_ODOSHI.get(), ShishiOdoshiBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.SHISHI_ODOSHI_PIPE.get(), ShishiOdoshiPipeBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.WIND_CHIME.get(), WindChimeBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.COPPER_TEAPOT.get(), CopperTeapotBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.WOODEN_BARREL.get(), WoodenBarrelBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.IRORI.get(), IroriBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.SAND_EXCAVATION.get(), SandExcavationBlockEntityRenderer::new);
        event.registerBlockEntityRenderer(ModBlockEntities.CURTAIN.get(), CurtainBlockEntityRenderer::new);
        event.registerEntityRenderer(ModEntities.SEAT.get(), NoopRenderer::new);
    }

    @SubscribeEvent
    public static void registerReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener(CreativeTabSections.INSTANCE);
        event.registerReloadListener(BonsaiTreeGeometryCache.INSTANCE);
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
