package com.sshakusora.shadowsandpetals.client.model.sofa;

import com.sshakusora.shadowsandpetals.common.block.seat.sofa.SofaBlock;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.IDynamicBakedModel;
import net.neoforged.neoforge.client.model.IQuadTransformer;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

/**
 * Clips armrests at the block boundary where two sofas place their armrests
 * against each other. Armrests extend past the block, so they would otherwise
 * overlap with coplanar faces and cause z-fighting.
 */
public final class SofaBakedModel extends BakedModelWrapper<BakedModel> implements IDynamicBakedModel {
    private static final int VERTEX_COUNT = 4;

    public SofaBakedModel(BakedModel original) {
        super(original);
    }

    /**
     * Moves vertices beyond the given block side back onto it, interpolating
     * their UVs so the texture is cropped rather than squashed. The outer face
     * is moved as a whole instead of removed because oppositely facing sofas
     * have offset armrests that leave a strip of it visible.
     */
    private static BakedQuad clip(BakedQuad quad, Direction side) {
        int[] source = quad.getVertices();
        int axis = IQuadTransformer.POSITION + side.getAxis().ordinal();
        boolean positive = side.getAxisDirection() == Direction.AxisDirection.POSITIVE;
        float limit = positive ? 1.0F : 0.0F;
        int[] vertices = null;
        for (int vertex = 0; vertex < VERTEX_COUNT; vertex++) {
            float coordinate = read(source, vertex, axis);
            if (positive ? coordinate <= limit : coordinate >= limit) {
                continue;
            }
            if (vertices == null) {
                // The source array is shared by every chunk-building thread.
                vertices = source.clone();
            }
            write(vertices, vertex, axis, limit);

            // One of the two adjacent vertices lies across the clipped axis,
            // unless the whole quad is parallel to the block side.
            int previous = (vertex + VERTEX_COUNT - 1) % VERTEX_COUNT;
            int next = (vertex + 1) % VERTEX_COUNT;
            int inner = Mth.equal(read(source, previous, axis), coordinate) ? next : previous;
            float innerCoordinate = read(source, inner, axis);
            if (Mth.equal(innerCoordinate, coordinate)) {
                continue;
            }
            float delta = (limit - coordinate) / (innerCoordinate - coordinate);
            for (int uv = IQuadTransformer.UV0; uv < IQuadTransformer.UV0 + 2; uv++) {
                write(vertices, vertex, uv, Mth.lerp(delta, read(source, vertex, uv), read(source, inner, uv)));
            }
        }
        return vertices == null
                ? quad
                : new BakedQuad(vertices, quad.getTintIndex(), quad.getDirection(), quad.getSprite(),
                quad.isShade(), quad.hasAmbientOcclusion());
    }

    private static float read(int[] vertices, int vertex, int offset) {
        return Float.intBitsToFloat(vertices[vertex * IQuadTransformer.STRIDE + offset]);
    }

    private static void write(int[] vertices, int vertex, int offset, float value) {
        vertices[vertex * IQuadTransformer.STRIDE + offset] = Float.floatToRawIntBits(value);
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
        ModelData originalData = super.getModelData(level, pos, state, data);
        Set<Direction> clipped = EnumSet.noneOf(Direction.class);
        for (Direction side : Direction.Plane.HORIZONTAL) {
            if (SofaBlock.hasArm(state, side)
                    && SofaBlock.hasArm(level.getBlockState(pos.relative(side)), side.getOpposite())) {
                clipped.add(side);
            }
        }
        return clipped.isEmpty()
                ? originalData
                : originalData.derive().with(SofaModelData.CLIPPED_ARMS, clipped).build();
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction face, RandomSource random) {
        return getQuads(state, face, random, ModelData.EMPTY, null);
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction face, RandomSource random,
                                    ModelData data, @Nullable RenderType renderType) {
        List<BakedQuad> quads = originalModel.getQuads(state, face, random, data, renderType);
        Set<Direction> clipped = data.get(SofaModelData.CLIPPED_ARMS);
        if (clipped == null || quads.isEmpty()) {
            return quads;
        }
        List<BakedQuad> result = new ArrayList<>(quads.size());
        for (BakedQuad quad : quads) {
            for (Direction side : clipped) {
                quad = clip(quad, side);
            }
            result.add(quad);
        }
        return result;
    }
}
