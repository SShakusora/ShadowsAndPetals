package com.sshakusora.shadowsandpetals.client.model.box;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sshakusora.shadowsandpetals.common.block.box.BoxContents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.core.BlockPos;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.Nullable;

/**
 * Renders inventory, held, and dropped boxes with the shell plus their stored content.
 */
public final class BoxItemClientExtensions implements IClientItemExtensions {
    private @Nullable BlockEntityWithoutLevelRenderer renderer;

    public static @Nullable RegistryAccess levelRegistries() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft == null || minecraft.level == null ? null : minecraft.level.registryAccess();
    }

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
            Minecraft minecraft = Minecraft.getInstance();
            boolean doubleBox = BoxContents.isDoubleBox(stack);
            BoxContentRenderer.renderShell(poseStack, buffer, packedLight, packedOverlay, doubleBox);
            if (minecraft.level == null) {
                return;
            }
            renderHalf(stack, false, minecraft.level.registryAccess(),
                    poseStack, buffer, packedLight, packedOverlay);
            if (doubleBox) {
                renderHalf(stack, true, minecraft.level.registryAccess(),
                        poseStack, buffer, packedLight, packedOverlay);
            }
        }

        private static void renderHalf(ItemStack boxStack, boolean topHalf,
                                       net.minecraft.core.HolderLookup.Provider registries,
                                       PoseStack poseStack, MultiBufferSource buffer,
                                       int packedLight, int packedOverlay) {
            var contents = BoxContents.readHalf(boxStack, topHalf, registries);
            for (int slot = 0; slot < contents.size(); slot++) {
                BoxContentRenderer.renderContent(contents.get(slot), BlockPos.ZERO, topHalf, slot,
                        poseStack, buffer, packedLight, packedOverlay);
            }
        }
    }
}
