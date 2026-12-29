package com.sshakusora.shadowsandpetals.client.renderer.windchime;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.sshakusora.shadowsandpetals.client.model.windchime.WindChimeModels;
import com.sshakusora.shadowsandpetals.common.block.windchime.WindChimeBlock;
import com.sshakusora.shadowsandpetals.common.block.windchime.WindChimeColors;
import com.sshakusora.shadowsandpetals.common.block.windchime.WindChimeMotion;
import com.sshakusora.shadowsandpetals.common.blockentity.WindChimeBlockEntity;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.RenderTypeHelper;
import net.neoforged.neoforge.client.model.data.ModelData;

public final class WindChimeBlockEntityRenderer implements BlockEntityRenderer<WindChimeBlockEntity> {
    private static final float VANE_DROP = 4.0F / 16.0F;

    private final BlockRenderDispatcher blockRenderer;
    private final RandomSource random = RandomSource.create(42L);

    public WindChimeBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.blockRenderer = context.getBlockRenderDispatcher();
    }

    @Override
    public AABB getRenderBoundingBox(WindChimeBlockEntity blockEntity) {
        // The vane hangs half a block below and can swing past the sides.
        return new AABB(blockEntity.getBlockPos()).inflate(0.75D);
    }

    @Override
    public void render(WindChimeBlockEntity blockEntity, float partialTick, PoseStack poseStack,
                       MultiBufferSource buffer, int packedLight, int packedOverlay) {
        if (blockEntity.getLevel() == null) {
            return;
        }
        BlockState state = blockEntity.getBlockState();
        WindChimeColors colors = blockEntity.getColors();
        WindChimeMotion motion = blockEntity.getMotion();
        motion.markDrawn();
        float axisRotation = state.getValue(WindChimeBlock.HORIZONTAL_AXIS) == Direction.Axis.X ? 90.0F : 0.0F;
        float bodyX = motion.bodyX(partialTick);
        float bodyZ = motion.bodyZ(partialTick);

        poseStack.pushPose();
        poseStack.translate(0.5F, 1.0F, 0.5F);
        poseStack.pushPose();
        hang(poseStack, bodyX, bodyZ, axisRotation + motion.bodyTwist(partialTick));
        renderPart(WindChimeModels.body(colors.ribbon()), state, poseStack, buffer, packedLight, packedOverlay);
        poseStack.popPose();

        // The vane hangs from the lower end of the tilted bell, but tilts on its own.
        float radiansX = bodyX * Mth.DEG_TO_RAD;
        float radiansZ = bodyZ * Mth.DEG_TO_RAD;
        float depth = VANE_DROP * Mth.cos(radiansZ);
        poseStack.translate(
                VANE_DROP * Mth.sin(radiansZ), -depth * Mth.cos(radiansX), -depth * Mth.sin(radiansX));
        hang(poseStack, motion.vaneX(partialTick), motion.vaneZ(partialTick),
                axisRotation + motion.vaneTwist(partialTick));
        renderPart(WindChimeModels.mainRibbon(colors.ribbon()), state, poseStack, buffer, packedLight, packedOverlay);
        int vaneLight = LevelRenderer.getLightColor(blockEntity.getLevel(), blockEntity.getBlockPos().below());
        renderPart(WindChimeModels.vane(colors.vane()), state, poseStack, buffer, vaneLight, packedOverlay);
        poseStack.popPose();
    }

    /**
     * Tilts a part around the current origin and places its model with the top center at that origin.
     */
    private static void hang(PoseStack poseStack, float x, float z, float twist) {
        poseStack.mulPose(Axis.XP.rotationDegrees(x));
        poseStack.mulPose(Axis.ZP.rotationDegrees(z));
        poseStack.mulPose(Axis.YP.rotationDegrees(twist));
        poseStack.translate(-0.5F, -1.0F, -0.5F);
    }

    private void renderPart(BakedModel model, BlockState state, PoseStack poseStack,
                            MultiBufferSource buffer, int light, int overlay) {
        random.setSeed(42L);
        for (var type : model.getRenderTypes(state, random, ModelData.EMPTY)) {
            blockRenderer.getModelRenderer().renderModel(poseStack.last(),
                    buffer.getBuffer(RenderTypeHelper.getEntityRenderType(type, false)),
                    state, model, 1, 1, 1, light, overlay, ModelData.EMPTY, type);
        }
    }
}
