package com.sshakusora.shadowsandpetals.client.model.raw_concrete;

import com.sshakusora.shadowsandpetals.client.ct.CTTextureType;
import com.sshakusora.shadowsandpetals.common.block.RawConcreteBlock;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.IDynamicBakedModel;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.client.model.data.ModelProperty;
import org.jetbrains.annotations.Nullable;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public final class RawConcreteBakedModel extends BakedModelWrapper<BakedModel> implements IDynamicBakedModel {
    private static final ModelProperty<Map<Direction, Integer>> TILES = new ModelProperty<>();
    private final RawConcreteBlock block;
    private final TextureAtlasSprite base;
    private final List<TextureAtlasSprite> textures;

    public RawConcreteBakedModel(BakedModel original, RawConcreteBlock block, TextureAtlasSprite base,
                                 List<TextureAtlasSprite> textures) {
        super(original);
        this.block = block;
        this.base = base;
        this.textures = List.copyOf(textures);
    }

    @Override
    public ModelData getModelData(BlockAndTintGetter level, BlockPos pos, BlockState state, ModelData data) {
        ModelData original = super.getModelData(level, pos, state, data);
        if (!state.is(block)) {
            return original;
        }
        Map<Direction, Integer> tiles = new EnumMap<>(Direction.class);
        for (Direction face : Direction.values()) {
            tiles.put(face, CTTextureType.OMNIDIRECTIONAL.getTextureIndex(
                    RawConcreteConnections.context(level, pos, state, face)));
        }
        return original.derive().with(TILES, Map.copyOf(tiles)).build();
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random,
                                    ModelData data, @Nullable RenderType renderType) {
        List<BakedQuad> quads = originalModel.getQuads(state, side, random, data, renderType);
        Map<Direction, Integer> tiles = data.get(TILES);
        if (state == null || !state.is(block) || tiles == null) {
            return quads;
        }
        TextureAtlasSprite sprite = textures.get(switch (state.getValue(RawConcreteBlock.TEXTURE)) {
            case BLANK -> 0;
            case SINGLE_HOLE -> 1;
            case FOUR_HOLE -> 2;
        });
        // Also handle unculled quads from resource packs using their actual face direction.
        return quads.stream().map(quad -> quad.getSprite() == base
                ? remap(quad, sprite, tiles.get(quad.getDirection())) : quad).toList();
    }

    private BakedQuad remap(BakedQuad quad, TextureAtlasSprite sprite, int tile) {
        int[] vertices = quad.getVertices().clone();
        int stride = vertices.length / 4;
        for (int vertex = 0; vertex < 4; vertex++) {
            int offset = vertex * stride;
            float u = (Float.intBitsToFloat(vertices[offset + 4]) - base.getU0()) / (base.getU1() - base.getU0());
            float v = (Float.intBitsToFloat(vertices[offset + 5]) - base.getV0()) / (base.getV1() - base.getV0());
            // Preserve the original baked UV inset while shifting into an unpadded sheet tile.
            vertices[offset + 4] = Float.floatToRawIntBits(sprite.getU((u + tile % 8) / 8.0F));
            vertices[offset + 5] = Float.floatToRawIntBits(sprite.getV((v + tile / 8) / 8.0F));
        }
        return new BakedQuad(vertices, quad.getTintIndex(), quad.getDirection(), sprite,
                quad.isShade(), quad.hasAmbientOcclusion());
    }
}
