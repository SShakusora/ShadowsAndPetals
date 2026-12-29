package com.sshakusora.shadowsandpetals.client.model.windchime;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.sshakusora.shadowsandpetals.common.block.windchime.WindChimeColors;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.Nullable;

/**
 * Assembles the chime from its bell and the ribbon and vane matching the stack's colors.
 */
public final class WindChimeItemClientExtensions implements IClientItemExtensions {
    private @Nullable BlockEntityWithoutLevelRenderer renderer;

    @Override
    public BlockEntityWithoutLevelRenderer getCustomRenderer() {
        if (renderer == null) {
            Minecraft minecraft = Minecraft.getInstance();
            renderer = new Renderer(minecraft.getBlockEntityRenderDispatcher(), minecraft.getEntityModels());
        }
        return renderer;
    }

    private static final class Renderer extends BlockEntityWithoutLevelRenderer {
        private Renderer(BlockEntityRenderDispatcher dispatcher, EntityModelSet models) {
            super(dispatcher, models);
        }

        private static void renderPart(BakedModel model, ItemStack stack, PoseStack poseStack,
                                       MultiBufferSource buffers, int packedLight, int packedOverlay) {
            for (RenderType renderType : model.getRenderTypes(stack, false)) {
                VertexConsumer vertices = ItemRenderer.getFoilBuffer(buffers, renderType, true, stack.hasFoil());
                Minecraft.getInstance().getItemRenderer().renderModelLists(
                        model, stack, packedLight, packedOverlay, poseStack, vertices);
            }
        }

        @Override
        public void renderByItem(ItemStack stack, ItemDisplayContext displayContext, PoseStack poseStack,
                                 MultiBufferSource buffers, int packedLight, int packedOverlay) {
            WindChimeColors colors = WindChimeColors.fromStack(stack);
            renderPart(WindChimeModels.itemBody(), stack, poseStack, buffers, packedLight, packedOverlay);
            renderPart(WindChimeModels.mainRibbon(colors.ribbon()), stack, poseStack, buffers, packedLight, packedOverlay);
            renderPart(WindChimeModels.vane(colors.vane()), stack, poseStack, buffers, packedLight, packedOverlay);
        }
    }
}
