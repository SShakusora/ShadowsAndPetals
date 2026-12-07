package com.sshakusora.shadowsandpetals.client.model.wood_post;

import com.sshakusora.shadowsandpetals.common.block.WoodPostBlock;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.IDynamicBakedModel;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public final class WoodPostBakedModel extends BakedModelWrapper<BakedModel> implements IDynamicBakedModel {
    private static final ModelProperty<WoodPostBlock.Connections> CONNECTIONS = new ModelProperty<>();
    private final Map<Direction, BakedModel> links;
    private final Map<Direction, BakedModel> chains;

    public WoodPostBakedModel(BakedModel original, Map<Direction, BakedModel> links, Map<Direction, BakedModel> chains) {
        super(original);
        this.links = Map.copyOf(links);
        this.chains = Map.copyOf(chains);
    }

    private static void append(List<BakedQuad> result, BakedModel model, @Nullable BlockState state,
                               @Nullable Direction face, RandomSource random, ModelData data,
                               @Nullable RenderType renderType) {
        if (state == null || renderType == null || model.getRenderTypes(state, random, data).contains(renderType)) {
            result.addAll(model.getQuads(state, face, random, data, renderType));
        }
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
        return super.getModelData(level, pos, state, data).derive()
                .with(CONNECTIONS, WoodPostBlock.connections(level, pos)).build();
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource random, ModelData data) {
        List<ChunkRenderTypeSet> layers = new ArrayList<>();
        layers.add(originalModel.getRenderTypes(state, random, data));
        WoodPostBlock.Connections connections = data.get(CONNECTIONS);
        if (connections != null) {
            for (Direction direction : Direction.values()) {
                BakedModel model = connectionModel(state, connections, direction);
                if (model != null) {
                    layers.add(model.getRenderTypes(state, random, data));
                }
            }
        }
        return ChunkRenderTypeSet.union(layers);
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction face, RandomSource random) {
        return getQuads(state, face, random, ModelData.EMPTY, null);
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction face, RandomSource random,
                                    ModelData data, @Nullable RenderType renderType) {
        List<BakedQuad> quads = new ArrayList<>();
        append(quads, originalModel, state, face, random, data, renderType);
        WoodPostBlock.Connections connections = data.get(CONNECTIONS);
        if (state != null && connections != null) {
            for (Direction direction : Direction.values()) {
                BakedModel model = connectionModel(state, connections, direction);
                if (model != null) {
                    append(quads, model, state, face, random, data, renderType);
                }
            }
        }
        return quads;
    }

    private @Nullable BakedModel connectionModel(BlockState state, WoodPostBlock.Connections connections,
                                                 Direction direction) {
        return switch (connections.get(direction)) {
            case NONE -> null;
            case IRON_CHAIN -> chains.get(direction);
            case OTHER_POST -> state.getValue(WoodPostBlock.AXIS) == direction.getAxis() ? null : links.get(direction);
        };
    }
}
