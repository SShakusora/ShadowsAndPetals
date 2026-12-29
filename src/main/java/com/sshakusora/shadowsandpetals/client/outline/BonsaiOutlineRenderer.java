package com.sshakusora.shadowsandpetals.client.outline;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sshakusora.shadowsandpetals.common.block.bonsai.BonsaiModelTransform;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public final class BonsaiOutlineRenderer {
    private static final List<List<Line>> ROTATED_OUTLINES = createRotatedOutlines();

    private BonsaiOutlineRenderer() {
    }

    public static void render(
            int rotationSegment,
            PoseStack poseStack,
            MultiBufferSource buffers,
            BlockPos pos,
            Vec3 cameraPosition
    ) {
        List<Line> lines = ROTATED_OUTLINES.get(Math.floorMod(rotationSegment, 16));
        var buffer = buffers.getBuffer(RenderType.lines());
        PoseStack.Pose pose = poseStack.last();
        double x = pos.getX() - cameraPosition.x;
        double y = pos.getY() - cameraPosition.y;
        double z = pos.getZ() - cameraPosition.z;
        for (Line line : lines) {
            Vec3 normal = line.to().subtract(line.from()).normalize();
            buffer.addVertex(pose, (float) (x + line.from().x), (float) (y + line.from().y),
                            (float) (z + line.from().z))
                    .setColor(0.0F, 0.0F, 0.0F, 0.4F)
                    .setNormal(pose, (float) normal.x, (float) normal.y, (float) normal.z);
            buffer.addVertex(pose, (float) (x + line.to().x), (float) (y + line.to().y),
                            (float) (z + line.to().z))
                    .setColor(0.0F, 0.0F, 0.0F, 0.4F)
                    .setNormal(pose, (float) normal.x, (float) normal.y, (float) normal.z);
        }
    }

    private static List<List<Line>> createRotatedOutlines() {
        List<Line> base = createBaseOutline();
        List<List<Line>> result = new ArrayList<>(16);
        for (int rotation = 0; rotation < 16; rotation++) {
            int segment = rotation;
            result.add(base.stream()
                    .map(line -> new Line(
                            toBlockSpace(BonsaiModelTransform.transformModelPoint(line.from(), segment)),
                            toBlockSpace(BonsaiModelTransform.transformModelPoint(line.to(), segment))))
                    .toList());
        }
        return List.copyOf(result);
    }

    private static List<Line> createBaseOutline() {
        double[][] cuboids = {
                {4.0D, 1.0D, 3.0D, 12.0D, 6.0D, 13.0D},
                {4.0D, 0.0D, 11.0D, 12.0D, 1.0D, 13.0D},
                {4.0D, 0.0D, 3.0D, 12.0D, 1.0D, 5.0D},
                {3.0D, 1.0D, 3.0D, 4.0D, 7.0D, 13.0D},
                {12.0D, 1.0D, 3.0D, 13.0D, 7.0D, 13.0D},
                {4.0D, 1.0D, 13.0D, 12.0D, 7.0D, 14.0D},
                {4.0D, 1.0D, 2.0D, 12.0D, 7.0D, 3.0D}
        };
        List<Line> result = new ArrayList<>(cuboids.length * 12);
        for (double[] cuboid : cuboids) {
            addBox(result, cuboid[0], cuboid[1], cuboid[2], cuboid[3], cuboid[4], cuboid[5]);
        }
        return List.copyOf(result);
    }

    private static void addBox(List<Line> lines, double minX, double minY, double minZ,
                               double maxX, double maxY, double maxZ) {
        Vec3[] corners = {
                new Vec3(minX, minY, minZ), new Vec3(maxX, minY, minZ),
                new Vec3(maxX, minY, maxZ), new Vec3(minX, minY, maxZ),
                new Vec3(minX, maxY, minZ), new Vec3(maxX, maxY, minZ),
                new Vec3(maxX, maxY, maxZ), new Vec3(minX, maxY, maxZ)
        };
        int[][] edges = {
                {0, 1}, {1, 2}, {2, 3}, {3, 0},
                {4, 5}, {5, 6}, {6, 7}, {7, 4},
                {0, 4}, {1, 5}, {2, 6}, {3, 7}
        };
        for (int[] edge : edges) {
            lines.add(new Line(corners[edge[0]], corners[edge[1]]));
        }
    }

    private static Vec3 toBlockSpace(Vec3 modelSpace) {
        return modelSpace.scale(1.0D / 16.0D);
    }

    private record Line(Vec3 from, Vec3 to) {
    }
}
