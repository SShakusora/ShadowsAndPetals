package com.sshakusora.shadowsandpetals.client.model.box;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sshakusora.shadowsandpetals.common.util.BoxContents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.Nullable;

/**
 * Renders inventory, held, and dropped boxes with the shell plus their stored content.
 */
public final class BoxItemClientExtensions implements IClientItemExtensions {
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
        private Renderer(BlockEntityRenderDispatcher dispatcher, EntityModelSet modelSet) {
            super(dispatcher, modelSet);
        }

        @Override
        public void renderByItem(
                ItemStack stack,
                ItemDisplayContext displayContext,
                PoseStack poseStack,
                MultiBufferSource buffer,
                int packedLight,
                int packedOverlay
        ) {
            if (BoxContents.isDoubleItem(stack)) {
                BoxContentRenderer.renderShell(poseStack, buffer, packedLight, packedOverlay, SlabType.DOUBLE);
                BoxContentRenderer.renderContents(BoxContents.contentStack(stack), poseStack, buffer, packedLight, packedOverlay);
                BoxContentRenderer.renderContents(BoxContents.topContentStack(stack), poseStack, buffer, packedLight, packedOverlay, 0.5F);
                return;
            }

            BoxContentRenderer.renderShell(poseStack, buffer, packedLight, packedOverlay, SlabType.BOTTOM);
            BoxContentRenderer.renderContents(
                    BoxContents.contentStack(stack),
                    poseStack,
                    buffer,
                    packedLight,
                    packedOverlay
            );
        }
    }
}
