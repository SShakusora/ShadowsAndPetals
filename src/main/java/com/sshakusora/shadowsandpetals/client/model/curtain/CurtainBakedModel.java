package com.sshakusora.shadowsandpetals.client.model.curtain;

import com.sshakusora.shadowsandpetals.common.block.curtain.*;
import com.sshakusora.shadowsandpetals.common.blockentity.curtain.CurtainBlockEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.RenderTypeGroup;
import net.neoforged.neoforge.client.model.IDynamicBakedModel;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Map;

/**
 * Unified baked model for all three curtain sizes. Serves pre-baked per-cell
 * static quads when idle, resolves anchor ModelData across multiblock cells
 * (compatible with both Vanilla RenderChunkRegion and Sodium LevelSlice), and
 * holds the lightweight per-bone rig used by CurtainBlockEntityRenderer.
 */
public final class CurtainBakedModel implements IDynamicBakedModel {
    private static final SectionKey DEFAULT_KEY = new SectionKey(
            Direction.NORTH, CurtainSide.RIGHT, false, DoubleBlockHalf.LOWER, LargeCurtainBlock.Column.OUTER);

    private final AbstractCurtainBlock.Size size;
    private final Map<SectionKey, List<BakedQuad>> sections;
    private final CurtainRig leftRig;
    private final CurtainRig rightRig;
    private final TextureAtlasSprite particleIcon;
    private final boolean ambientOcclusion;
    private final boolean usesBlockLight;
    private final boolean gui3d;
    private final ItemTransforms transforms;
    private final @Nullable ChunkRenderTypeSet blockRenderTypes;

    public CurtainBakedModel(
            AbstractCurtainBlock.Size size,
            Map<SectionKey, List<BakedQuad>> sections,
            CurtainRig leftRig,
            CurtainRig rightRig,
            TextureAtlasSprite particleIcon,
            boolean ambientOcclusion,
            boolean usesBlockLight,
            boolean gui3d,
            ItemTransforms transforms,
            RenderTypeGroup renderTypes
    ) {
        this.size = size;
        this.sections = Map.copyOf(sections);
        this.leftRig = leftRig;
        this.rightRig = rightRig;
        this.particleIcon = particleIcon;
        this.ambientOcclusion = ambientOcclusion;
        this.usesBlockLight = usesBlockLight;
        this.gui3d = gui3d;
        this.transforms = transforms;
        this.blockRenderTypes = renderTypes.isEmpty() ? null : ChunkRenderTypeSet.of(renderTypes.block());
    }

    public CurtainRig rig(boolean left) {
        return left ? leftRig : rightRig;
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData modelData) {
        if (!(state.getBlock() instanceof AbstractCurtainBlock curtain)) {
            return modelData;
        }
        BlockPos anchorPos = curtain.anchorOf(pos, state);
        ModelData anchorData = anchorPos.equals(pos) ? modelData : level.getModelData(anchorPos);
        if (anchorData == null) {
            anchorData = ModelData.EMPTY;
        }
        if (Boolean.TRUE.equals(anchorData.get(CurtainModelData.ANIMATED))) {
            return CurtainModelData.DYNAMIC_MODEL_DATA;
        }
        if (!anchorPos.equals(pos)) {
            BlockState anchorState = level.getBlockState(anchorPos);
            if (anchorState.is(curtain)
                    && anchorState.getValue(AbstractCurtainBlock.OPEN) != state.getValue(AbstractCurtainBlock.OPEN)) {
                return CurtainModelData.DYNAMIC_MODEL_DATA;
            }
        }
        return anchorData;
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random,
                                    ModelData data, @Nullable RenderType renderType) {
        if (side != null || Boolean.TRUE.equals(data.get(CurtainModelData.ANIMATED))) {
            return List.of();
        }
        if (state == null) {
            return sections.getOrDefault(DEFAULT_KEY, List.of());
        }
        Direction facing = state.getValue(AbstractCurtainBlock.FACING);
        CurtainSide curtainSide = state.getValue(AbstractCurtainBlock.SIDE);
        boolean open = state.getValue(AbstractCurtainBlock.OPEN);
        DoubleBlockHalf half = switch (size) {
            case CURTAIN -> DoubleBlockHalf.LOWER;
            case LONG -> state.getValue(LongCurtainBlock.HALF);
            case LARGE -> state.getValue(LargeCurtainBlock.HALF);
        };
        LargeCurtainBlock.Column column = size == AbstractCurtainBlock.Size.LARGE
                ? state.getValue(LargeCurtainBlock.COLUMN)
                : LargeCurtainBlock.Column.OUTER;
        return sections.getOrDefault(new SectionKey(facing, curtainSide, open, half, column), List.of());
    }

    @Override
    public boolean useAmbientOcclusion() {
        return ambientOcclusion;
    }

    @Override
    public boolean isGui3d() {
        return gui3d;
    }

    @Override
    public boolean usesBlockLight() {
        return usesBlockLight;
    }

    @Override
    public boolean isCustomRenderer() {
        return false;
    }

    @Override
    public TextureAtlasSprite getParticleIcon() {
        return particleIcon;
    }

    @Override
    public TextureAtlasSprite getParticleIcon(ModelData data) {
        return particleIcon;
    }

    @Override
    public ItemTransforms getTransforms() {
        return transforms;
    }

    @Override
    public ItemOverrides getOverrides() {
        return ItemOverrides.EMPTY;
    }

    @Override
    public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
        return blockRenderTypes != null ? blockRenderTypes : IDynamicBakedModel.super.getRenderTypes(state, rand, data);
    }

    public record SectionKey(
            Direction facing,
            CurtainSide side,
            boolean open,
            DoubleBlockHalf half,
            LargeCurtainBlock.Column column
    ) {
    }

    public record CurtainRig(BakedModel rail, List<PanelModels> panels) {
        public record PanelModels(
                CurtainKinematics.PanelSpec spec,
                BakedModel anchor,
                BakedModel fabric,
                @Nullable BakedModel lowerFabric
        ) {
        }
    }

    /**
     * Minimal BakedModel wrapping a bone's quad list so BER rendering goes through
     * ModelBlockRenderer.renderModel and preserves Sodium's fast BakedModelEncoder path.
     */
    static final class QuadListModel implements IDynamicBakedModel {
        private final List<BakedQuad> quads;
        private final TextureAtlasSprite particleIcon;

        QuadListModel(List<BakedQuad> quads, TextureAtlasSprite particleIcon) {
            this.quads = List.copyOf(quads);
            this.particleIcon = particleIcon;
        }

        @Override
        public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand,
                                        ModelData data, @Nullable RenderType renderType) {
            return side == null ? quads : List.of();
        }

        @Override
        public boolean useAmbientOcclusion() {
            return true;
        }

        @Override
        public boolean isGui3d() {
            return false;
        }

        @Override
        public boolean usesBlockLight() {
            return true;
        }

        @Override
        public boolean isCustomRenderer() {
            return false;
        }

        @Override
        public TextureAtlasSprite getParticleIcon() {
            return particleIcon;
        }

        @Override
        public ItemTransforms getTransforms() {
            return ItemTransforms.NO_TRANSFORMS;
        }

        @Override
        public ItemOverrides getOverrides() {
            return ItemOverrides.EMPTY;
        }
    }
}
