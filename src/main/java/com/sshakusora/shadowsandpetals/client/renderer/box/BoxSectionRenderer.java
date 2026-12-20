package com.sshakusora.shadowsandpetals.client.renderer.box;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.sshakusora.shadowsandpetals.client.model.box.BoxContentGeometry;
import com.sshakusora.shadowsandpetals.client.model.box.BoxModelBounds;
import com.sshakusora.shadowsandpetals.common.block.box.BoxBlock;
import com.sshakusora.shadowsandpetals.common.blockentity.BoxBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.RenderType;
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
            SlabType type = box.getBlockState().getValue(BoxBlock.TYPE);
            if (type == SlabType.DOUBLE) {
                addSnapshot(snapshots, box, box.contentStack(), false);
                addSnapshot(snapshots, box, box.topContentStack(), true);
            } else {
                addSnapshot(snapshots, box, box.contentStack(), type == SlabType.TOP);
            }
        }
        if (!snapshots.isEmpty()) {
            event.addRenderer(context -> render(context, origin, snapshots));
        }
    }

    private static void addSnapshot(List<BoxRenderSnapshot> snapshots, BoxBlockEntity box,
                                    ItemStack stack, boolean topHalf) {
        BoxContentResolver.ResolvedContent resolved = BoxContentResolver.resolve(stack, box.getLevel());
        if (resolved.path() != BoxContentResolver.RenderPath.STATIC) {
            return;
        }
        snapshots.add(new BoxRenderSnapshot(box.getBlockPos(),
                box.getBlockState().getValue(BoxBlock.FACING), stack, topHalf, resolved));
    }

    private static void render(AddSectionGeometryEvent.SectionRenderingContext context, BlockPos origin,
                               List<BoxRenderSnapshot> snapshots) {
        PoseStack poses = context.getPoseStack();
        ItemRenderer itemRenderer = Minecraft.getInstance().getItemRenderer();
        for (BoxRenderSnapshot snapshot : snapshots) {
            int light = LevelRenderer.getLightColor(context.getRegion(), snapshot.pos());
            renderSnapshot(context, poses, itemRenderer, snapshot, origin, light);
        }
    }

    private static void renderSnapshot(AddSectionGeometryEvent.SectionRenderingContext context, PoseStack poses,
                                       ItemRenderer itemRenderer, BoxRenderSnapshot snapshot,
                                       BlockPos origin, int light) {
        BoxContentResolver.ResolvedContent resolved = snapshot.resolved();
        BakedModel model = resolved.model();
        boolean gui3d = model.isGui3d();
        float scale = BoxContentGeometry.scale(gui3d);
        float yOffset = snapshot.topHalf() ? 0.5F : 0.0F;
        for (int layer = 0; layer < BoxContentGeometry.LAYER_COUNT; layer++) {
            poses.pushPose();
            poses.translate(snapshot.pos().getX() - origin.getX(),
                    snapshot.pos().getY() - origin.getY(),
                    snapshot.pos().getZ() - origin.getZ());
            BoxContentGeometry.applyFacing(poses, snapshot.facing());
            if (resolved.usesBlockGeometry()) {
                BoxModelBounds bounds = resolved.boundsOrThrow();
                BoxContentGeometry.applyBlockModelLayer(poses, snapshot.pos(), snapshot.topHalf(), layer,
                        BoxContentGeometry.blockModelScale(bounds), bounds);
            } else {
                BoxContentGeometry.applyLayer(poses, snapshot.pos(), snapshot.topHalf(), layer,
                        yOffset, scale, gui3d);
                poses.translate(-0.5D, -0.5D, -0.5D);
            }

            for (BakedModel pass : model.getRenderPasses(snapshot.content(), false)) {
                var blockState = resolved.usesBlockGeometry() ? resolved.blockStateOrThrow() : null;
                List<RenderType> renderTypes = resolved.usesBlockGeometry()
                        ? pass.getRenderTypes(blockState, RandomSource.create(42L), ModelData.EMPTY).asList()
                        : List.of(RenderType.cutout());
                for (RenderType renderType : renderTypes) {
                    VertexConsumer buffer = context.getOrCreateChunkBuffer(renderType);
                    for (Direction direction : Direction.values()) {
                        itemRenderer.renderQuadList(poses, buffer,
                                pass.getQuads(blockState, direction, RandomSource.create(42L),
                                        ModelData.EMPTY, resolved.usesBlockGeometry() ? renderType : null),
                                snapshot.content(), light, 0);
                    }
                    itemRenderer.renderQuadList(poses, buffer,
                            pass.getQuads(blockState, null, RandomSource.create(42L),
                                    ModelData.EMPTY, resolved.usesBlockGeometry() ? renderType : null),
                            snapshot.content(), light, 0);
                }
            }
            poses.popPose();
        }
    }
}
