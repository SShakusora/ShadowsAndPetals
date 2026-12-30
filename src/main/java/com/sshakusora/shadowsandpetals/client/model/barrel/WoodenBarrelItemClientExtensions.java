package com.sshakusora.shadowsandpetals.client.model.barrel;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.sshakusora.shadowsandpetals.client.renderer.barrel.WoodenBarrelFluidGeometry;
import com.sshakusora.shadowsandpetals.client.renderer.barrel.WoodenBarrelFluidRenderInfo;
import com.sshakusora.shadowsandpetals.common.blockentity.WoodenBarrelBlockEntity;
import com.sshakusora.shadowsandpetals.common.item.barrel.WoodenBarrelItemFluid;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

/**
 * Renders the wooden barrel block model together with a static surface for its stored fluid.
 */
public final class WoodenBarrelItemClientExtensions implements IClientItemExtensions {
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
        private Renderer(BlockEntityRenderDispatcher dispatcher, EntityModelSet entityModels) {
            super(dispatcher, entityModels);
        }

        private static void renderFluid(
                FluidStack fluid,
                PoseStack poseStack,
                MultiBufferSource buffers,
                int packedLight
        ) {
            int amount = Math.min(fluid.getAmount(), WoodenBarrelBlockEntity.FLUID_CAPACITY);
            if (amount <= 0) {
                return;
            }
            Minecraft minecraft = Minecraft.getInstance();
            var player = minecraft.player;
            WoodenBarrelFluidRenderInfo.Info info = WoodenBarrelFluidRenderInfo.createItemSurface(
                    fluid,
                    minecraft.level,
                    player == null ? null : player.blockPosition()
            );
            if (info.sprite() == null) {
                return;
            }
            float fillRatio = Mth.clamp(amount / (float) WoodenBarrelBlockEntity.FLUID_CAPACITY, 0.0F, 1.0F);
            float surfaceY = Mth.lerp(
                    fillRatio,
                    WoodenBarrelFluidGeometry.MIN_SURFACE_Y,
                    WoodenBarrelFluidGeometry.MAX_SURFACE_Y
            ) + WoodenBarrelFluidGeometry.ITEM_SURFACE_EPSILON;
            int light = WoodenBarrelFluidRenderInfo.applyLightEmission(packedLight, info.lightEmission());
            poseStack.pushPose();
            WoodenBarrelFluidGeometry.renderSurface(
                    buffers.getBuffer(RenderType.translucent()),
                    poseStack.last(),
                    info.sprite(),
                    surfaceY,
                    info.color(),
                    light,
                    Direction.Axis.Z
            );
            poseStack.popPose();
        }

        @Override
        public void renderByItem(
                ItemStack stack,
                ItemDisplayContext displayContext,
                PoseStack poseStack,
                MultiBufferSource buffers,
                int packedLight,
                int packedOverlay
        ) {
            Minecraft minecraft = Minecraft.getInstance();
            ItemRenderer itemRenderer = minecraft.getItemRenderer();
            BakedModel baseModel = minecraft.getBlockRenderer().getBlockModel(
                    ModBlocks.WOODEN_BARREL.get().defaultBlockState());
            if (baseModel != minecraft.getModelManager().getMissingModel()) {
                boolean fabulous = displayContext == ItemDisplayContext.GUI || displayContext.firstPerson();
                for (RenderType renderType : baseModel.getRenderTypes(stack, fabulous)) {
                    VertexConsumer consumer = fabulous
                            ? ItemRenderer.getFoilBufferDirect(buffers, renderType, true, stack.hasFoil())
                            : ItemRenderer.getFoilBuffer(buffers, renderType, true, stack.hasFoil());
                    itemRenderer.renderModelLists(baseModel, stack, packedLight, packedOverlay, poseStack, consumer);
                }
            }

            WoodenBarrelItemFluid.read(stack).ifPresent(fluid -> renderFluid(fluid, poseStack, buffers, packedLight));
        }
    }
}
