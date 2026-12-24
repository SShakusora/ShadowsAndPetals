package com.sshakusora.shadowsandpetals.common.block.rockery;

import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;

import java.util.List;

/**
 * The size of a rockery structure in blocks. Local positions are those of the
 * unrotated model, which faces south, with part 0 at the origin.
 */
public record RockeryDimensions(int width, int height, int depth) {
    public static final RockeryDimensions SMALLEST = new RockeryDimensions(1, 1, 1);
    /**
     * Every available size. Each needs an OBJ model and a texture at its {@link #modelPath()}.
     */
    public static final List<RockeryDimensions> ALL = List.of(
            SMALLEST,
            new RockeryDimensions(1, 1, 2),
            new RockeryDimensions(1, 2, 1),
            new RockeryDimensions(1, 2, 2),
            new RockeryDimensions(1, 3, 1));

    /**
     * Returns the size saved as the given {@link #suffix()}, or the smallest one if it is unknown.
     */
    public static RockeryDimensions bySuffix(String suffix) {
        return ALL.stream().filter(dimensions -> dimensions.suffix().equals(suffix)).findFirst().orElse(SMALLEST);
    }

    public int partCount() {
        return width * height * depth;
    }

    public Vec3i localPos(int part) {
        return new Vec3i(part / (height * depth), part / depth % height, part % depth);
    }

    /**
     * The world offset from part 0 to the given part.
     */
    public Vec3i worldOffset(int part, Direction facing) {
        Vec3i local = localPos(part);
        return switch (facing) {
            case WEST -> new Vec3i(-local.getZ(), local.getY(), local.getX());
            case NORTH -> new Vec3i(-local.getX(), local.getY(), -local.getZ());
            case EAST -> new Vec3i(local.getZ(), local.getY(), -local.getX());
            default -> local;
        };
    }

    /**
     * For example {@code 1_2_2}.
     */
    public String suffix() {
        return width + "_" + height + "_" + depth;
    }

    /**
     * The path shared by the whole model and its texture.
     */
    public String modelPath() {
        return "block/rockery/" + suffix();
    }
}
