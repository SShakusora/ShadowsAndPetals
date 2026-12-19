package com.sshakusora.shadowsandpetals.client.renderer.box;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.sshakusora.shadowsandpetals.client.model.box.BoxContentGeometry;
import com.sshakusora.shadowsandpetals.common.blockentity.BoxBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.client.event.AddSectionGeometryEvent;
import net.neoforged.neoforge.client.model.data.ModelData;

import java.util.ArrayList;
import java.util.List;

/**
 * Adds static Box contents to the chunk mesh.
 */
public final class BoxSectionRenderer {
    private BoxSectionRenderer() {
    }

    public static void addSectionGeometry(AddSectionGeometryEvent event) {
        if (!(event.getLevel() instanceof ClientLevel level)) {
            return;
        }
        BlockPos origin = event.getSectionOrigin();
        LevelChunk chunk = level.getChunkAt(origin);
        List<BoxRenderSnapshot> snapshots = new ArrayList<>();
        for (BlockEntity entity : chunk.getBlockEntities().values()) {
            if (!(entity instanceof BoxBlockEntity box)) {
                continue;
            }
            BlockPos pos = box.getBlockPos();
            if (pos.getY() < origin.getY() || pos.getY() >= origin.getY() + 16) {
                continue;
            }
            SlabType type = box.getBlockState().getValue(com.sshakusora.shadowsandpetals.common.block.BoxBlock.TYPE);
            if (type == SlabType.DOUBLE) {
                addSnapshot(snapshots, box, box.contentStack(), false);
                addSnapshot(snapshots, box, box.topContentStack(), true);
            } else if (type == SlabType.TOP) {
                addSnapshot(snapshots, box, box.contentStack(), true);
            } else {
                addSnapshot(snapshots, box, box.contentStack(), false);
            }
        }
        if (!snapshots.isEmpty()) {
            event.addRenderer(context -> render(context, origin, snapshots));
        }
    }

    private static void addSnapshot(List<BoxRenderSnapshot> snapshots, BoxBlockEntity box, ItemStack stack, boolean topHalf) {
        if (BoxContentResolver.path(stack) != BoxContentResolver.RenderPath.STATIC) {
            return;
        }
        ItemRenderer renderer = Minecraft.getInstance().getItemRenderer();
        snapshots.add(new BoxRenderSnapshot(box.getBlockPos(),
                box.getBlockState().getValue(com.sshakusora.shadowsandpetals.common.block.BoxBlock.FACING),
                stack, topHalf, renderer.getModel(stack, box.getLevel(), null, 0)));
    }

    private static void render(AddSectionGeometryEvent.SectionRenderingContext context, BlockPos origin,
                               List<BoxRenderSnapshot> snapshots) {
        VertexConsumer buffer = context.getOrCreateChunkBuffer(RenderType.cutout());
        PoseStack poses = context.getPoseStack();
        for (BoxRenderSnapshot snapshot : snapshots) {
            int light = LevelRenderer.getLightColor(context.getRegion(), snapshot.pos());
            renderSnapshot(poses, buffer, snapshot, origin, light);
        }
    }

    private static void renderSnapshot(PoseStack poses, VertexConsumer buffer,
                                       BoxRenderSnapshot snapshot, BlockPos origin, int light) {
        BakedModel model = snapshot.model();
        boolean gui3d = model.isGui3d();
        float scale = BoxContentGeometry.scale(gui3d);
        float yOffset = snapshot.topHalf() ? 0.5F : 0.0F;
        for (int layer = 0; layer < BoxContentGeometry.LAYER_COUNT; layer++) {
            poses.pushPose();
            poses.translate(snapshot.pos().getX() - origin.getX(),
                    snapshot.pos().getY() - origin.getY(),
                    snapshot.pos().getZ() - origin.getZ());
            BoxContentGeometry.applyFacing(poses, snapshot.facing());
            BoxContentGeometry.applyLayer(poses, snapshot.pos(), snapshot.topHalf(), layer, yOffset, scale, gui3d);
            poses.translate(-0.5D, -0.5D, -0.5D);
            for (BakedModel pass : model.getRenderPasses(snapshot.content(), false)) {
                for (Direction direction : Direction.values()) {
                    putQuads(pass.getQuads(null, direction, RandomSource.create(42L), ModelData.EMPTY, null), poses, buffer, light);
                }
                putQuads(pass.getQuads(null, null, RandomSource.create(42L), ModelData.EMPTY, null), poses, buffer, light);
            }
            poses.popPose();
        }
    }

    private static void putQuads(List<BakedQuad> quads, PoseStack poses, VertexConsumer buffer, int light) {
        for (BakedQuad quad : quads) {
            buffer.putBulkData(poses.last(), quad, 1.0F, 1.0F, 1.0F, 1.0F, light, 0);
        }
    }
}
