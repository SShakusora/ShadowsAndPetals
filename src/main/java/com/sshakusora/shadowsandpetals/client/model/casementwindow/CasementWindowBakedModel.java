package com.sshakusora.shadowsandpetals.client.model.casementwindow;

import com.sshakusora.shadowsandpetals.common.block.casementwindow.CasementWindowBlock;
import com.sshakusora.shadowsandpetals.common.block.casementwindow.CasementWindowGeometry;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.IDynamicBakedModel;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class CasementWindowBakedModel extends BakedModelWrapper<BakedModel> implements IDynamicBakedModel {
    private final Map<RenderType, List<BakedQuad>> quads = new HashMap<>();

    public CasementWindowBakedModel(BakedModel original, BlockState closedState) {
        super(original);
        quads.put(null, bakeQuads(closedState, null));
        for (RenderType type : original.getRenderTypes(closedState, RandomSource.create(42), ModelData.EMPTY)) {
            quads.put(type, bakeQuads(closedState, type));
        }
    }

    private static BakedQuad rotate(BakedQuad quad, BlockState state) {
        Direction facing = state.getValue(CasementWindowBlock.FACING);
        CasementWindowBlock.CasementWindowSide side = state.getValue(CasementWindowBlock.SIDE);
        float angle = CasementWindowGeometry.targetAngle(side);
        int[] vertices = quad.getVertices().clone();
        int stride = vertices.length / 4;
        int sign = angle > 0 ? 1 : -1;
        for (int vertex = 0; vertex < 4; vertex++) {
            int offset = vertex * stride;
            Vec3 point = CasementWindowGeometry.rotate(new Vec3(
                    Float.intBitsToFloat(vertices[offset]), Float.intBitsToFloat(vertices[offset + 1]),
                    Float.intBitsToFloat(vertices[offset + 2])), facing, side, angle);
            vertices[offset] = Float.floatToRawIntBits((float) point.x);
            vertices[offset + 1] = Float.floatToRawIntBits((float) point.y);
            vertices[offset + 2] = Float.floatToRawIntBits((float) point.z);
            int normal = vertices[offset + 7];
            int x = (byte) normal;
            int z = (byte) (normal >>> 16);
            vertices[offset + 7] = (normal & 0xFF00FF00) | ((sign * z) & 0xFF) | (((-sign * x) & 0xFF) << 16);
        }
        Direction direction = quad.getDirection();
        if (direction.getAxis().isHorizontal()) {
            direction = sign > 0 ? direction.getCounterClockWise() : direction.getClockWise();
        }
        return new BakedQuad(vertices, quad.getTintIndex(), direction, quad.getSprite(), quad.isShade(), quad.hasAmbientOcclusion());
    }

    private List<BakedQuad> bakeQuads(BlockState state, @Nullable RenderType type) {
        List<BakedQuad> result = new ArrayList<>();
        RandomSource random = RandomSource.create(42);
        for (Direction face : Direction.values()) {
            for (BakedQuad quad : originalModel.getQuads(state, face, random, ModelData.EMPTY, type)) {
                result.add(rotate(quad, state));
            }
        }
        for (BakedQuad quad : originalModel.getQuads(state, null, random, ModelData.EMPTY, type)) {
            result.add(rotate(quad, state));
        }
        return List.copyOf(result);
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction face, RandomSource random) {
        return face == null ? quads.get(null) : List.of();
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction face, RandomSource random,
                                    ModelData data, @Nullable RenderType type) {
        return face == null ? quads.getOrDefault(type, List.of()) : List.of();
    }
}
