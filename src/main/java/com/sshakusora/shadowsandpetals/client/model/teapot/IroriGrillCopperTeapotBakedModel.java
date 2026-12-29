package com.sshakusora.shadowsandpetals.client.model.teapot;

import com.sshakusora.shadowsandpetals.client.model.ModelBakeUtil;
import com.sshakusora.shadowsandpetals.common.block.irori.IroriGrillBlock;
import com.sshakusora.shadowsandpetals.common.block.teapot.CopperTeapotBlock;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.IDynamicBakedModel;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

/**
 * Adds the upper grill mesh to the composite copper-teapot block model.
 */
public final class IroriGrillCopperTeapotBakedModel extends BakedModelWrapper<BakedModel>
        implements IDynamicBakedModel {
    private final Block expectedBlock;

    public IroriGrillCopperTeapotBakedModel(Block expectedBlock, BakedModel delegate) {
        super(delegate);
        this.expectedBlock = expectedBlock;
    }

    private static BlockState grillState(BlockState teapotState) {
        BlockState grillState = ModBlocks.IRORI_GRILL.get().defaultBlockState()
                .setValue(IroriGrillBlock.GRILL_PART,
                        teapotState.getValue(IroriGrillBlock.GRILL_PART));
        if (teapotState.hasProperty(CopperTeapotBlock.WATERLOGGED)) {
            grillState = grillState.setValue(
                    IroriGrillBlock.WATERLOGGED,
                    teapotState.getValue(CopperTeapotBlock.WATERLOGGED));
        }
        return grillState;
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource random, ModelData data) {
        ChunkRenderTypeSet baseTypes = originalModel.getRenderTypes(state, random, data);
        if (state.getBlock() != expectedBlock || !state.hasProperty(IroriGrillBlock.GRILL_PART)) {
            return baseTypes;
        }
        BlockState grillState = grillState(state);
        BakedModel grillModel = ModelBakeUtil.blockModel(grillState);
        return ChunkRenderTypeSet.union(
                baseTypes,
                grillModel.getRenderTypes(grillState, random, ModelData.EMPTY)
        );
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
            @Nullable RenderType renderType
    ) {
        List<BakedQuad> result = new ArrayList<>();
        if (renderType == null || (state != null
                && originalModel.getRenderTypes(state, random, data).contains(renderType))) {
            result.addAll(ModelBakeUtil.getQuads(originalModel, state, face, random, data, renderType));
        }
        if (state == null || state.getBlock() != expectedBlock || !state.hasProperty(IroriGrillBlock.GRILL_PART)) {
            return result;
        }
        BlockState grillState = grillState(state);
        BakedModel grillModel = ModelBakeUtil.blockModel(grillState);
        if (renderType == null || grillModel.getRenderTypes(grillState, random, ModelData.EMPTY).contains(renderType)) {
            result.addAll(ModelBakeUtil.getQuads(
                    grillModel, grillState, face, random, ModelData.EMPTY, renderType));
        }
        return result;
    }
}
