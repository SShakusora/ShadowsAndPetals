package com.sshakusora.shadowsandpetals.data.client.model;

import com.sshakusora.shadowsandpetals.common.block.WoodPostBlock;
import com.sshakusora.shadowsandpetals.common.block.family.WoodFamily;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.neoforge.client.model.generators.BlockModelBuilder;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelBuilder;

public final class WoodPostModels {
    private WoodPostModels() {
    }

    public static void generate(BlockStateProvider provider, WoodFamily family) {
        ResourceLocation bark = provider.blockTexture(family.log().get());
        ResourceLocation stripped = provider.blockTexture(family.strippedLog().get());
        post(provider, family.post().get(), bark, bark.withSuffix("_top"));
        post(provider, family.strippedPost().get(), stripped, stripped.withSuffix("_top"));
        post(provider, family.woodPost().get(), bark, bark);
        post(provider, family.strippedWoodPost().get(), stripped, stripped);
    }

    public static void generateConnections(BlockStateProvider provider) {
        for (Direction direction : Direction.values()) {
            chain(provider, direction);
        }
    }

    private static void post(BlockStateProvider provider, WoodPostBlock block,
                             ResourceLocation side, ResourceLocation end) {
        String name = provider.blockTexture(block).getPath();
        BlockModelBuilder core = provider.models().getBuilder(name)
                .texture("side", side).texture("end", end).texture("particle", side).renderType("solid");
        box(core, new float[]{6, 0, 6}, new float[]{10, 16, 10}, Direction.Axis.Y);
        core.transforms().transform(ItemDisplayContext.GUI).rotation(30, -135, 0).scale(0.65F).end()
                .transform(ItemDisplayContext.GROUND).translation(0, 3, 0).scale(0.25F).end()
                .transform(ItemDisplayContext.FIXED).scale(0.5F).end()
                .transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND).rotation(75, 45, 0)
                .translation(0, 1.5F, 0).scale(0.375F).end()
                .transform(ItemDisplayContext.THIRD_PERSON_LEFT_HAND).rotation(75, 45, 0)
                .translation(0, 1.5F, 0).scale(0.375F).end()
                .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND).rotation(0, 135, 0)
                .translation(0, 1, 0).scale(0.4F).end()
                .transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND).rotation(0, 135, 0)
                .translation(0, 1, 0).scale(0.4F).end().end();
        provider.getVariantBuilder(block).forAllStatesExcept(state -> {
            Direction.Axis axis = state.getValue(WoodPostBlock.AXIS);
            return ConfiguredModel.builder().modelFile(core)
                    .rotationX(axis == Direction.Axis.Y ? 0 : 90)
                    .rotationY(axis == Direction.Axis.X ? 90 : 0).uvLock(true).build();
        }, WoodPostBlock.WATERLOGGED);
        provider.simpleBlockItem(block, core);
        for (Direction direction : Direction.values()) {
            BlockModelBuilder link = provider.models().getBuilder(name + "_link_" + direction.getSerializedName())
                    .texture("side", side).texture("end", end).texture("particle", side).renderType("solid");
            float[] from = transform(direction, 6, 0, 6);
            float[] to = transform(direction, 10, 6, 10);
            box(link, from, to, direction.getAxis());
        }
    }

    private static void box(BlockModelBuilder model, float[] a, float[] b, Direction.Axis axis) {
        var element = model.element().from(Math.min(a[0], b[0]), Math.min(a[1], b[1]), Math.min(a[2], b[2]))
                .to(Math.max(a[0], b[0]), Math.max(a[1], b[1]), Math.max(a[2], b[2]));
        for (Direction face : Direction.values()) {
            element.face(face).texture(face.getAxis() == axis ? "#end" : "#side").end();
        }
        element.end();
    }

    private static void chain(BlockStateProvider provider, Direction direction) {
        String name = "block/wood_post_iron_chain_link_" + direction.getSerializedName();
        BlockModelBuilder model = provider.models().getBuilder(name)
                .texture("all", ResourceLocation.withDefaultNamespace("block/chain"))
                .texture("particle", "#all").renderType("cutout");
        chainPlane(model, direction, 6.5F, 0, 8, 9.5F, 6, 8, 0);
        chainPlane(model, direction, 8, 0, 6.5F, 8, 6, 9.5F, 3);
    }

    private static void chainPlane(BlockModelBuilder model, Direction direction,
                                   float x1, float y1, float z1, float x2, float y2, float z2, float u) {
        float[] a = transform(direction, x1, y1, z1);
        float[] b = transform(direction, x2, y2, z2);
        ModelBuilder<?>.ElementBuilder element = model.element()
                .from(Math.min(a[0], b[0]), Math.min(a[1], b[1]), Math.min(a[2], b[2]))
                .to(Math.max(a[0], b[0]), Math.max(a[1], b[1]), Math.max(a[2], b[2])).shade(false);
        element.rotation().axis(direction.getAxis()).angle(45).origin(8, 8, 8).end();
        Direction.Axis normal = a[0] == b[0] ? Direction.Axis.X
                : a[1] == b[1] ? Direction.Axis.Y : Direction.Axis.Z;
        boolean upper = direction == Direction.UP || direction == Direction.NORTH || direction == Direction.EAST;
        float v = upper ? 0 : 10;
        // Keep the texture's long (V) axis along the chain when generating horizontal planes.
        ModelBuilder.FaceRotation uvRotation = direction.getAxis() == Direction.Axis.X
                || direction.getAxis() == Direction.Axis.Z && normal == Direction.Axis.X
                ? ModelBuilder.FaceRotation.CLOCKWISE_90 : ModelBuilder.FaceRotation.ZERO;
        for (Direction face : Direction.values()) {
            if (face.getAxis() == normal) {
                element.face(face).texture("#all").uvs(u, v, u + 3, v + 6).rotation(uvRotation).end();
            }
        }
        element.end();
    }

    // Rotate the downward-facing arm into each requested direction before baking.
    private static float[] transform(Direction direction, float x, float y, float z) {
        return switch (direction) {
            case DOWN -> new float[]{x, y, z};
            case UP -> new float[]{x, 16 - y, z};
            case NORTH -> new float[]{x, z, y};
            case SOUTH -> new float[]{x, z, 16 - y};
            case WEST -> new float[]{y, x, z};
            case EAST -> new float[]{16 - y, x, z};
        };
    }
}
