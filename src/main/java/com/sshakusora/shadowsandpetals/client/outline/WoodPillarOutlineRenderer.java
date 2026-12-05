package com.sshakusora.shadowsandpetals.client.outline;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sshakusora.shadowsandpetals.common.block.WoodPillarBlock;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

public final class WoodPillarOutlineRenderer {
    private static final double CORNER_CUT = 4.68629D / 16.0D;
    private static final List<Line> X_OUTLINE = createOutline(Direction.Axis.X);
    private static final List<Line> Y_OUTLINE = createOutline(Direction.Axis.Y);
    private static final List<Line> Z_OUTLINE = createOutline(Direction.Axis.Z);

    private WoodPillarOutlineRenderer() {
    }

    public static void render(BlockState state, PoseStack poseStack, MultiBufferSource buffers,
                              BlockPos pos, Vec3 cameraPosition) {
        List<Line> lines = switch (state.getValue(WoodPillarBlock.AXIS)) {
            case X -> X_OUTLINE;
            case Y -> Y_OUTLINE;
            case Z -> Z_OUTLINE;
        };
        var buffer = buffers.getBuffer(RenderType.lines());
        PoseStack.Pose pose = poseStack.last();
        // Subtract the camera in double precision before converting to render coordinates.
        double x = pos.getX() - cameraPosition.x;
        double y = pos.getY() - cameraPosition.y;
        double z = pos.getZ() - cameraPosition.z;
        for (Line line : lines) {
            Vec3 normal = line.normal();
            buffer.addVertex(pose, (float) (x + line.from().x), (float) (y + line.from().y), (float) (z + line.from().z))
                    .setColor(0.0F, 0.0F, 0.0F, 0.4F)
                    .setNormal(pose, (float) normal.x, (float) normal.y, (float) normal.z);
            buffer.addVertex(pose, (float) (x + line.to().x), (float) (y + line.to().y), (float) (z + line.to().z))
                    .setColor(0.0F, 0.0F, 0.0F, 0.4F)
                    .setNormal(pose, (float) normal.x, (float) normal.y, (float) normal.z);
        }
    }

    private static List<Line> createOutline(Direction.Axis axis) {
        double cut = CORNER_CUT;
        Vec3[] ring = {
                new Vec3(cut, 0, 0), new Vec3(1 - cut, 0, 0),
                new Vec3(1, 0, cut), new Vec3(1, 0, 1 - cut),
                new Vec3(1 - cut, 0, 1), new Vec3(cut, 0, 1),
                new Vec3(0, 0, 1 - cut), new Vec3(0, 0, cut)
        };
        List<Line> lines = new ArrayList<>(24);
        for (int i = 0; i < ring.length; i++) {
            Vec3 from = ring[i];
            Vec3 to = ring[(i + 1) % ring.length];
            addLine(lines, axis, from, to);
            addLine(lines, axis, from.add(0, 1, 0), to.add(0, 1, 0));
            addLine(lines, axis, from, from.add(0, 1, 0));
        }
        return List.copyOf(lines);
    }

    private static void addLine(List<Line> lines, Direction.Axis axis, Vec3 from, Vec3 to) {
        Vec3 rotatedFrom = rotate(from, axis);
        Vec3 rotatedTo = rotate(to, axis);
        lines.add(new Line(rotatedFrom, rotatedTo, rotatedTo.subtract(rotatedFrom).normalize()));
    }

    private static Vec3 rotate(Vec3 point, Direction.Axis axis) {
        return switch (axis) {
            case X -> new Vec3(point.y, 1 - point.x, point.z);
            case Y -> point;
            case Z -> new Vec3(point.x, 1 - point.z, point.y);
        };
    }

    private record Line(Vec3 from, Vec3 to, Vec3 normal) {
    }
}
