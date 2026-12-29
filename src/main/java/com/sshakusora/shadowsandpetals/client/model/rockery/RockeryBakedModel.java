package com.sshakusora.shadowsandpetals.client.model.rockery;

import com.sshakusora.shadowsandpetals.common.block.rockery.RockeryBlock;
import com.sshakusora.shadowsandpetals.common.block.rockery.RockeryDimensions;
import com.sshakusora.shadowsandpetals.common.block.rockery.RockeryPart;
import com.sshakusora.shadowsandpetals.common.blockentity.RockeryBlockEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;

import java.util.*;

/**
 * Shows the section of a whole rockery model that belongs to the part in the model data.
 * Splitting the models gives every block its own lighting, chunk section and breaking overlay.
 */
public final class RockeryBakedModel extends BakedModelWrapper<BakedModel> {
    private final Map<Section, List<BakedQuad>> sections = new HashMap<>();

    public RockeryBakedModel(Map<RockeryDimensions, BakedModel> wholeModels) {
        super(wholeModels.get(RockeryDimensions.SMALLEST));
        wholeModels.forEach((dimensions, model) -> {
            List<BakedQuad> quads = allQuads(model);
            Direction facing = Direction.SOUTH;
            for (int turn = 0; turn < 4; turn++) {
                split(dimensions, facing, quads);
                quads = quads.stream().map(RockeryQuads::rotateClockwise).toList();
                facing = facing.getClockWise();
            }
        });
    }

    private static List<BakedQuad> allQuads(BakedModel model) {
        RandomSource random = RandomSource.create(42L);
        List<BakedQuad> quads = new ArrayList<>(model.getQuads(null, null, random, ModelData.EMPTY, null));
        for (Direction side : Direction.values()) {
            quads.addAll(model.getQuads(null, side, random, ModelData.EMPTY, null));
        }
        return quads;
    }

    private void split(RockeryDimensions dimensions, Direction facing, List<BakedQuad> quads) {
        List<Vec3i> cells = new ArrayList<>();
        for (int part = 0; part < dimensions.partCount(); part++) {
            cells.add(dimensions.worldOffset(part, facing));
        }
        for (int part = 0; part < dimensions.partCount(); part++) {
            List<BakedQuad> section = new ArrayList<>();
            for (BakedQuad quad : quads) {
                RockeryQuads.clip(quad, cells.get(part), cells, section);
            }
            sections.put(new Section(new RockeryPart(dimensions, part), facing), List.copyOf(section));
        }
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random) {
        return getQuads(state, side, random, ModelData.EMPTY, null);
    }

    @Override
    public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource random,
                                    ModelData data, @Nullable RenderType renderType) {
        if (side != null) {
            return List.of();
        }
        RockeryPart part = Objects.requireNonNullElse(data.get(RockeryBlockEntity.MODEL_PROPERTY), RockeryPart.DEFAULT);
        Direction facing = state == null ? Direction.SOUTH : state.getValue(RockeryBlock.FACING);
        return sections.getOrDefault(new Section(part, facing), List.of());
    }

    private record Section(RockeryPart part, Direction facing) {
    }
}
