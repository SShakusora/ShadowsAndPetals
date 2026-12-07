package com.sshakusora.shadowsandpetals.common.block.casementwindow;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.EnumMap;
import java.util.Map;

public final class CasementWindowGeometry {
    private static final Map<Direction, VoxelShape> CLOSED = new EnumMap<>(Direction.class);
    private static final Map<Direction, Map<CasementWindowBlock.CasementWindowSide, VoxelShape>> OPEN = new EnumMap<>(Direction.class);

    static {
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            VoxelShape closed = facing.getAxis() == Direction.Axis.Z
                    ? Block.box(0, 0, 7, 16, 16, 9) : Block.box(7, 0, 0, 9, 16, 16);
            CLOSED.put(facing, closed);
            Map<CasementWindowBlock.CasementWindowSide, VoxelShape> sides = new EnumMap<>(CasementWindowBlock.CasementWindowSide.class);
            for (CasementWindowBlock.CasementWindowSide side : CasementWindowBlock.CasementWindowSide.values()) {
                VoxelShape[] rotated = {Shapes.empty()};
                closed.forAllBoxes((x1, y1, z1, x2, y2, z2) -> {
                    Vec3 first = rotate(new Vec3(x1, y1, z1), facing, side, targetAngle(side));
                    Vec3 second = rotate(new Vec3(x2, y2, z2), facing, side, targetAngle(side));
                    rotated[0] = Shapes.or(rotated[0], Shapes.box(
                            Math.min(first.x, second.x), y1, Math.min(first.z, second.z),
                            Math.max(first.x, second.x), y2, Math.max(first.z, second.z)));
                });
                sides.put(side, rotated[0]);
            }
            OPEN.put(facing, sides);
        }
    }

    private CasementWindowGeometry() {
    }

    public static Direction partnerDirection(Direction facing, CasementWindowBlock.CasementWindowSide side) {
        return side == CasementWindowBlock.CasementWindowSide.RIGHT ? facing.getClockWise() : facing.getCounterClockWise();
    }

    public static BlockPos partnerPosition(BlockPos pos, Direction facing, CasementWindowBlock.CasementWindowSide side) {
        return pos.relative(partnerDirection(facing, side));
    }

    public static VoxelShape shape(Direction facing, CasementWindowBlock.CasementWindowSide side, boolean open) {
        return open ? OPEN.get(facing).get(side) : CLOSED.get(facing);
    }

    public static Vec3 pivot(Direction facing, CasementWindowBlock.CasementWindowSide side) {
        Direction hinge = partnerDirection(facing, side).getOpposite();
        return new Vec3(0.5 + hinge.getStepX() * 7.0 / 16.0, 0.5, 0.5 + hinge.getStepZ() * 7.0 / 16.0);
    }

    public static float targetAngle(CasementWindowBlock.CasementWindowSide side) {
        return side == CasementWindowBlock.CasementWindowSide.LEFT ? 90.0F : -90.0F;
    }

    public static Vec3 rotate(Vec3 point, Direction facing, CasementWindowBlock.CasementWindowSide side, float angle) {
        Vec3 pivot = pivot(facing, side);
        double radians = Math.toRadians(angle);
        // Exact quarter turns keep collision bounds and baked endpoints aligned.
        double sin = angle == 90 ? 1 : angle == -90 ? -1 : Math.sin(radians);
        double cos = Math.abs(angle) == 90 ? 0 : Math.cos(radians);
        double x = point.x - pivot.x;
        double z = point.z - pivot.z;
        return new Vec3(x * cos + z * sin + pivot.x, point.y, -x * sin + z * cos + pivot.z);
    }
}
