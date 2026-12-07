package com.sshakusora.shadowsandpetals.client.model.casementwindow;

import com.sshakusora.shadowsandpetals.common.block.casementwindow.CasementWindowBlock;
import com.sshakusora.shadowsandpetals.common.block.casementwindow.CasementWindowModelData;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.IDynamicBakedModel;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * Both endpoint poses obey the same immutable per-block chunk visibility snapshot.
 */
public final class CasementWindowDisplayModel extends BakedModelWrapper<BakedModel> implements IDynamicBakedModel {
    public CasementWindowDisplayModel(BakedModel original) {
        super(original);
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction face, RandomSource random) {
        return getQuads(state, face, random, ModelData.EMPTY, null);
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction face, RandomSource random,
                                    ModelData data, @Nullable RenderType type) {
        boolean animated = data.has(CasementWindowModelData.ANIMATED)
                ? Boolean.TRUE.equals(data.get(CasementWindowModelData.ANIMATED))
                : state != null && state.getValue(CasementWindowBlock.ANIMATING);
        return animated ? List.of() : originalModel.getQuads(state, face, random, data, type);
    }
}
