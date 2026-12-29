package com.sshakusora.shadowsandpetals.data.common;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.rockery.RockeryDimensions;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/**
 * The faces of a rockery OBJ exported by Blockbench. Positions are in blocks, with
 * the minimum corner of the root part at the origin.
 */
public record RockeryObjModel(List<List<Vec3>> faces) {
    /**
     * Blockbench exports the horizontal origin at the center of the root block.
     */
    public static final Vec3 ORIGIN = new Vec3(0.5D, 0.0D, 0.5D);
    private static final double EPSILON = 1.0E-5D;

    public static RockeryObjModel load(ExistingFileHelper files, RockeryDimensions dimensions) {
        var id = ShadowsAndPetals.asResource(dimensions.modelPath());
        try (BufferedReader reader = files.getResource(id, PackType.CLIENT_RESOURCES, ".obj", "models").openAsReader()) {
            RockeryObjModel model = parse(reader);
            AABB bounds = model.bounds();
            AABB limit = new AABB(0, 0, 0, dimensions.width(), dimensions.height(), dimensions.depth())
                    .inflate(EPSILON);
            if (!bounds.minmax(limit).equals(limit)) {
                throw new IllegalArgumentException("Bounds " + bounds + " exceed " + dimensions);
            }
            return model;
        } catch (IOException | RuntimeException e) {
            throw new IllegalStateException("Failed to read rockery model " + id, e);
        }
    }

    private static RockeryObjModel parse(BufferedReader reader) throws IOException {
        List<Vec3> positions = new ArrayList<>();
        List<List<Vec3>> faces = new ArrayList<>();
        for (String line = reader.readLine(); line != null; line = reader.readLine()) {
            String[] values = line.trim().split("\\s+");
            if (values[0].equals("v")) {
                positions.add(new Vec3(Double.parseDouble(values[1]), Double.parseDouble(values[2]),
                        Double.parseDouble(values[3])).add(ORIGIN));
            } else if (values[0].equals("f")) {
                List<Vec3> face = new ArrayList<>(values.length - 1);
                for (int corner = 1; corner < values.length; corner++) {
                    int index = Integer.parseInt(values[corner].split("/")[0]);
                    face.add(positions.get(index > 0 ? index - 1 : positions.size() + index));
                }
                faces.add(face);
            }
        }
        return new RockeryObjModel(faces);
    }

    private static AABB bounds(List<Vec3> points) {
        return points.stream().map(point -> new AABB(point, point)).reduce(AABB::minmax).orElseThrow();
    }

    /**
     * Keeps the side of the plane that {@code sign} points to.
     */
    private static List<Vec3> clip(List<Vec3> polygon, Direction.Axis axis, double limit, double sign) {
        List<Vec3> result = new ArrayList<>();
        for (int index = 0; index < polygon.size(); index++) {
            Vec3 current = polygon.get(index);
            Vec3 next = polygon.get((index + 1) % polygon.size());
            double currentDistance = (current.get(axis) - limit) * sign;
            double nextDistance = (next.get(axis) - limit) * sign;
            if (currentDistance >= 0.0D) {
                result.add(current);
            }
            if (currentDistance * nextDistance < 0.0D) {
                result.add(current.lerp(next, currentDistance / (currentDistance - nextDistance)));
            }
        }
        return result;
    }

    public AABB bounds() {
        return bounds(faces.stream().flatMap(List::stream).toList());
    }

    /**
     * Returns the smallest box around the faces inside one block, relative to that block.
     */
    public AABB bounds(Vec3i cell) {
        List<Vec3> points = new ArrayList<>();
        for (List<Vec3> face : faces) {
            List<Vec3> section = face;
            for (Direction.Axis axis : Direction.Axis.values()) {
                double min = cell.get(axis);
                // A face that only touches this block from below belongs to the previous one.
                if (min > 0.0D && face.stream().allMatch(point -> point.get(axis) <= min + EPSILON)) {
                    section = List.of();
                }
                section = clip(clip(section, axis, min, 1.0D), axis, min + 1.0D, -1.0D);
            }
            points.addAll(section);
        }
        return bounds(points).move(Vec3.atLowerCornerOf(cell).reverse());
    }
}
