package com.sshakusora.shadowsandpetals.client.outline;

import net.minecraft.world.phys.Vec3;

import java.util.List;

/**
 * Immutable line segments in model units (16 units per block).
 */
public record OutlineGeometry(List<OutlineGeometry.Line> lines) {
    public OutlineGeometry {
        lines = List.copyOf(lines);
    }

    public static OutlineGeometry of(List<Line> lines) {
        return new OutlineGeometry(lines);
    }

    public record Line(Vec3 from, Vec3 to) {
    }
}
