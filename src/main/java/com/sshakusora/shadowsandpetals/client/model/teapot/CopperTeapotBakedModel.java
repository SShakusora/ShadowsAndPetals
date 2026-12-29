package com.sshakusora.shadowsandpetals.client.model.teapot;

import com.sshakusora.shadowsandpetals.client.model.teapot.CopperTeapotModelData.LidPose;
import com.sshakusora.shadowsandpetals.common.block.teapot.CopperTeapotBlock;
import com.sshakusora.shadowsandpetals.common.blockentity.CopperTeapotBlockEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.IDynamicBakedModel;
import net.neoforged.neoforge.client.model.IQuadTransformer;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class CopperTeapotBakedModel extends BakedModelWrapper<BakedModel> implements IDynamicBakedModel {
    private final ChunkRenderTypeSet combinedRenderTypes;
    private final Map<RenderType, List<BakedQuad>> closedLidQuads;
    private final Map<RenderType, List<BakedQuad>> openLidQuads;

    public CopperTeapotBakedModel(BakedModel bodyModel, BakedModel lidModel, BlockState state) {
        this(bodyModel, lidModel, state, 0.0F);
    }

    public CopperTeapotBakedModel(BakedModel bodyModel, BakedModel lidModel, BlockState state, float baseOffsetY) {
        super(bodyModel);
        int clockwiseSteps = clockwiseSteps(state.getValue(CopperTeapotBlock.FACING));
        this.combinedRenderTypes = ChunkRenderTypeSet.union(
                bodyModel.getRenderTypes(state, RandomSource.create(42L), ModelData.EMPTY),
                lidModel.getRenderTypes(state, RandomSource.create(42L), ModelData.EMPTY)
        );
        this.closedLidQuads = bakeLidQuads(lidModel, state, clockwiseSteps, baseOffsetY, combinedRenderTypes);
        this.openLidQuads = bakeLidQuads(
                lidModel, state, clockwiseSteps, baseOffsetY + CopperTeapotBlockEntity.MAX_LID_LIFT, combinedRenderTypes);
    }

    private static int clockwiseSteps(Direction facing) {
        return switch (facing) {
            case EAST -> 1;
            case SOUTH -> 2;
            case WEST -> 3;
            default -> 0;
        };
    }

    private static Map<RenderType, List<BakedQuad>> bakeLidQuads(
            BakedModel lidModel,
            BlockState state,
            int clockwiseSteps,
            float offsetY,
            ChunkRenderTypeSet renderTypes
    ) {
        Map<RenderType, List<BakedQuad>> baked = new HashMap<>();
        baked.put(null, collectTransformedQuads(lidModel, state, clockwiseSteps, offsetY, null));
        for (RenderType type : renderTypes) {
            baked.put(type, collectTransformedQuads(lidModel, state, clockwiseSteps, offsetY, type));
        }
        return baked;
    }

    private static List<BakedQuad> collectTransformedQuads(
            BakedModel lidModel,
            BlockState state,
            int clockwiseSteps,
            float offsetY,
            @Nullable RenderType type
    ) {
        List<BakedQuad> result = new ArrayList<>();
        RandomSource random = RandomSource.create(42L);
        for (Direction direction : Direction.values()) {
            for (BakedQuad quad : lidModel.getQuads(state, direction, random, ModelData.EMPTY, type)) {
                result.add(transformQuad(quad, clockwiseSteps, offsetY));
            }
        }
        for (BakedQuad quad : lidModel.getQuads(state, null, random, ModelData.EMPTY, type)) {
            result.add(transformQuad(quad, clockwiseSteps, offsetY));
        }
        return List.copyOf(result);
    }

    private static BakedQuad transformQuad(BakedQuad quad, int clockwiseSteps, float offsetY) {
        int[] vertices = quad.getVertices().clone();
        int stride = vertices.length / 4;
        for (int vertex = 0; vertex < 4; vertex++) {
            int offset = vertex * stride;
            float x = Float.intBitsToFloat(vertices[offset]);
            float y = Float.intBitsToFloat(vertices[offset + 1]);
            float z = Float.intBitsToFloat(vertices[offset + 2]);
            for (int step = 0; step < clockwiseSteps; step++) {
                float nextX = 1.0F - z;
                float nextZ = x;
                x = nextX;
                z = nextZ;
            }
            vertices[offset] = Float.floatToRawIntBits(x);
            vertices[offset + 1] = Float.floatToRawIntBits(y + offsetY);
            vertices[offset + 2] = Float.floatToRawIntBits(z);

            int normal = vertices[offset + IQuadTransformer.NORMAL];
            if ((normal & 0x00FFFFFF) != 0 && clockwiseSteps > 0) {
                int nx = (byte) (normal & 0xFF);
                int ny = (byte) ((normal >> 8) & 0xFF);
                int nz = (byte) ((normal >> 16) & 0xFF);
                for (int step = 0; step < clockwiseSteps; step++) {
                    int nextNx = Math.clamp(-nz, -127, 127);
                    int nextNz = nx;
                    nx = nextNx;
                    nz = nextNz;
                }
                vertices[offset + IQuadTransformer.NORMAL] = (normal & 0xFF000000)
                        | (nx & 0xFF)
                        | ((ny & 0xFF) << 8)
                        | ((nz & 0xFF) << 16);
            }
        }

        Direction direction = quad.getDirection();
        if (direction.getAxis().isHorizontal()) {
            for (int step = 0; step < clockwiseSteps; step++) {
                direction = direction.getClockWise();
            }
        }
        return new BakedQuad(
                vertices,
                quad.getTintIndex(),
                direction,
                quad.getSprite(),
                quad.isShade(),
                quad.hasAmbientOcclusion()
        );
    }

    private static LidPose resolvePose(ModelData data) {
        LidPose pose = data.get(CopperTeapotModelData.LID_POSE);
        return pose != null ? pose : LidPose.CLOSED;
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
        return resolvePose(data) == LidPose.ANIMATING
                ? originalModel.getRenderTypes(state, rand, data)
                : combinedRenderTypes;
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction face, RandomSource random) {
        return getQuads(state, face, random, ModelData.EMPTY, null);
    }

    @Override
    public List<BakedQuad> getQuads(
            @Nullable BlockState state,
            @Nullable Direction face,
            RandomSource random,
            ModelData data,
            @Nullable RenderType type
    ) {
        List<BakedQuad> bodyQuads = originalModel.getQuads(state, face, random, data, type);
        if (face != null) {
            return bodyQuads;
        }
        LidPose pose = resolvePose(data);
        if (pose == LidPose.ANIMATING) {
            return bodyQuads;
        }
        List<BakedQuad> lidQuads = (pose == LidPose.OPEN ? openLidQuads : closedLidQuads)
                .getOrDefault(type, List.of());
        if (lidQuads.isEmpty()) {
            return bodyQuads;
        }
        List<BakedQuad> combined = new ArrayList<>(bodyQuads.size() + lidQuads.size());
        combined.addAll(bodyQuads);
        combined.addAll(lidQuads);
        return combined;
    }
}
