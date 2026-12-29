package com.sshakusora.shadowsandpetals.client.renderer.excavation;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sshakusora.shadowsandpetals.common.block.excavation.SandExcavationBlock;
import com.sshakusora.shadowsandpetals.common.blockentity.SandExcavationBlockEntity;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

public class SandExcavationBlockEntityRenderer implements BlockEntityRenderer<SandExcavationBlockEntity> {
    private final ItemRenderer itemRenderer;

    public SandExcavationBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.itemRenderer = context.getItemRenderer();
    }

    @Override
    public AABB getRenderBoundingBox(SandExcavationBlockEntity blockEntity) {
        BlockPos pos = blockEntity.getBlockPos();
        return new AABB(
                pos.getX() - 0.25D,
                pos.getY() - 0.25D,
                pos.getZ() - 0.25D,
                pos.getX() + 1.25D,
                pos.getY() + 1.25D,
                pos.getZ() + 1.25D
        );
    }

    @Override
    public void render(
            SandExcavationBlockEntity blockEntity,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource buffer,
            int packedLight,
            int packedOverlay
    ) {
        if (blockEntity.getLevel() == null) {
            return;
        }
        int dusted = blockEntity.getBlockState().getValue(SandExcavationBlock.DUSTED);
        Direction direction = blockEntity.getHitDirection();
        ItemStack item = blockEntity.getItem();
        if (dusted <= 0 || direction == null || item.isEmpty()) {
            return;
        }
        poseStack.pushPose();
        poseStack.translate(0.0F, 0.5F, 0.0F);
        float offset = dusted / 10.0F * 0.75F;
        switch (direction) {
            case EAST -> poseStack.translate(0.73F + offset, 0.0F, 0.5F);
            case WEST -> poseStack.translate(0.25F - offset, 0.0F, 0.5F);
            case UP -> poseStack.translate(0.5F, 0.25F + offset, 0.5F);
            case DOWN -> poseStack.translate(0.5F, -0.23F - offset, 0.5F);
            case NORTH -> poseStack.translate(0.5F, 0.0F, 0.25F - offset);
            case SOUTH -> poseStack.translate(0.5F, 0.0F, 0.73F + offset);
        }
        poseStack.mulPose(Axis.YP.rotationDegrees(75.0F));
        boolean eastWest = direction == Direction.EAST || direction == Direction.WEST;
        poseStack.mulPose(Axis.YP.rotationDegrees((eastWest ? 90.0F : 0.0F) + 11.0F));
        poseStack.scale(0.5F, 0.5F, 0.5F);
        int light = LevelRenderer.getLightColor(
                blockEntity.getLevel(),
                blockEntity.getBlockState(),
                blockEntity.getBlockPos().relative(direction)
        );
        itemRenderer.renderStatic(
                item,
                ItemDisplayContext.FIXED,
                light,
                OverlayTexture.NO_OVERLAY,
                poseStack,
                buffer,
                blockEntity.getLevel(),
                0
        );
        poseStack.popPose();
    }
}
