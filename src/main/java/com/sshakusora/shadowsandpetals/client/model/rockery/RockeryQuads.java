package com.sshakusora.shadowsandpetals.client.model.rockery;

import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import net.neoforged.neoforge.client.model.IQuadTransformer;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Rotates quads of a whole structure and clips them to a single block of it.
 */
final class RockeryQuads {
    private static final int VERTEX_COUNT = 4;
    private static final float EPSILON = 1.0E-5F;

    private RockeryQuads() {
    }

    /**
     * Turns the quad a quarter clockwise around the center of the root block.
     */
    static BakedQuad rotateClockwise(BakedQuad quad) {
        int[] vertices = quad.getVertices().clone();
        for (int start = 0; start < vertices.length; start += IQuadTransformer.STRIDE) {
            int position = start + IQuadTransformer.POSITION;
            float x = read(vertices, position);
            write(vertices, position, 1.0F - read(vertices, position + 2));
            write(vertices, position + 2, x);

            // Normals are packed as signed bytes, starting with x in the lowest byte.
            int normal = vertices[start + IQuadTransformer.NORMAL];
            vertices[start + IQuadTransformer.NORMAL] = normal & 0xFF00FF00
                    | -(byte) (normal >> 16) & 0xFF | (normal & 0xFF) << 16;
        }
        Direction direction = quad.getDirection();
        return new BakedQuad(vertices, quad.getTintIndex(),
                direction.getAxis().isHorizontal() ? direction.getClockWise() : direction,
                quad.getSprite(), quad.isShade(), quad.hasAmbientOcclusion());
    }

    /**
     * Adds the section of the quad inside {@code cell}, moved into that block's space.
     */
    static void clip(BakedQuad quad, Vec3i cell, List<Vec3i> cells, List<BakedQuad> output) {
        List<int[]> polygon = new ArrayList<>(VERTEX_COUNT);
        for (int vertex = 0; vertex < VERTEX_COUNT; vertex++) {
            int start = vertex * IQuadTransformer.STRIDE;
            polygon.add(Arrays.copyOfRange(quad.getVertices(), start, start + IQuadTransformer.STRIDE));
        }
        for (Direction.Axis axis : Direction.Axis.values()) {
            float min = cell.get(axis);
            // A quad lying on the boundary between two parts belongs to the lower one only.
            if (polygon.stream().allMatch(vertex -> Math.abs(position(vertex, axis) - min) <= EPSILON)
                    && cells.contains(cell.relative(axis, -1))) {
                return;
            }
            polygon = clip(polygon, axis, min, 1.0F);
            polygon = clip(polygon, axis, min + 1.0F, -1.0F);
        }
        if (polygon.size() < 3) {
            return;
        }
        for (int[] vertex : polygon) {
            for (Direction.Axis axis : Direction.Axis.values()) {
                write(vertex, IQuadTransformer.POSITION + axis.ordinal(), position(vertex, axis) - cell.get(axis));
            }
        }
        // Fan the convex polygon into quads, repeating the last vertex for a triangle.
        for (int index = 1; index < polygon.size() - 1; index += 2) {
            int[] vertices = new int[VERTEX_COUNT * IQuadTransformer.STRIDE];
            int[] corners = {0, index, index + 1, Math.min(index + 2, polygon.size() - 1)};
            for (int vertex = 0; vertex < VERTEX_COUNT; vertex++) {
                System.arraycopy(polygon.get(corners[vertex]), 0, vertices,
                        vertex * IQuadTransformer.STRIDE, IQuadTransformer.STRIDE);
            }
            output.add(new BakedQuad(vertices, quad.getTintIndex(), quad.getDirection(), quad.getSprite(),
                    quad.isShade(), quad.hasAmbientOcclusion()));
        }
    }

    /**
     * Keeps the side of the plane that {@code sign} points to.
     */
    private static List<int[]> clip(List<int[]> polygon, Direction.Axis axis, float limit, float sign) {
        List<int[]> result = new ArrayList<>(polygon.size() + 1);
        for (int index = 0; index < polygon.size(); index++) {
            int[] current = polygon.get(index);
            int[] next = polygon.get((index + 1) % polygon.size());
            float currentDistance = (position(current, axis) - limit) * sign;
            float nextDistance = (position(next, axis) - limit) * sign;
            if (currentDistance >= -EPSILON) {
                result.add(current);
            }
            // Vertices within the tolerance count as lying on the plane and need no crossing.
            if (currentDistance > EPSILON && nextDistance < -EPSILON
                    || currentDistance < -EPSILON && nextDistance > EPSILON) {
                result.add(interpolate(current, next, currentDistance / (currentDistance - nextDistance)));
            }
        }
        return result;
    }

    // Color, light and normal are constant across the faces of these models.
    private static int[] interpolate(int[] from, int[] to, float delta) {
        int[] result = from.clone();
        for (int offset = IQuadTransformer.POSITION; offset < IQuadTransformer.POSITION + 3; offset++) {
            write(result, offset, Mth.lerp(delta, read(from, offset), read(to, offset)));
        }
        for (int offset = IQuadTransformer.UV0; offset < IQuadTransformer.UV0 + 2; offset++) {
            write(result, offset, Mth.lerp(delta, read(from, offset), read(to, offset)));
        }
        return result;
    }

    private static float position(int[] vertex, Direction.Axis axis) {
        return read(vertex, IQuadTransformer.POSITION + axis.ordinal());
    }

    private static float read(int[] vertex, int offset) {
        return Float.intBitsToFloat(vertex[offset]);
    }

    private static void write(int[] vertex, int offset, float value) {
        vertex[offset] = Float.floatToRawIntBits(value);
    }
}
