package com.sshakusora.shadowsandpetals.client.model.teapot;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.teapot.CopperTeapotBlock;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.ModelEvent;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.Map;

public final class CopperTeapotModels {
    private static final ModelResourceLocation LID = ModelResourceLocation.standalone(
            ShadowsAndPetals.asResource("block/teapot/copper/lid"));

    private CopperTeapotModels() {
    }

    public static void registerAdditional(ModelEvent.RegisterAdditional event) {
        event.register(LID);
    }

    public static void modifyBakingResult(ModelEvent.ModifyBakingResult event) {
        Map<ModelResourceLocation, BakedModel> originals = new HashMap<>(event.getModels());
        BakedModel lidModel = originals.get(LID);
        if (lidModel == null) {
            throw new IllegalStateException("Missing copper teapot lid model: " + LID);
        }
        Map<Direction, BakedModel> cache = new EnumMap<>(Direction.class);
        for (BlockState state : ModBlocks.COPPER_TEAPOT.get().getStateDefinition().getPossibleStates()) {
            ModelResourceLocation id = BlockModelShaper.stateToModelLocation(state);
            Direction facing = state.getValue(CopperTeapotBlock.FACING);
            BakedModel wrapped = cache.computeIfAbsent(facing, key -> {
                BakedModel original = originals.get(id);
                if (original == null) {
                    throw new IllegalStateException("Missing copper teapot model: " + id);
                }
                return new CopperTeapotBakedModel(original, lidModel, state);
            });
            event.getModels().put(id, wrapped);
        }

        Map<Direction, BakedModel> grillTeapotCache = new EnumMap<>(Direction.class);
        for (BlockState state : ModBlocks.IRORI_GRILL_COPPER_TEAPOT.get().getStateDefinition().getPossibleStates()) {
            ModelResourceLocation id = BlockModelShaper.stateToModelLocation(state);
            Direction facing = state.getValue(CopperTeapotBlock.FACING);
            BakedModel teapotModel = grillTeapotCache.computeIfAbsent(facing, key -> {
                BakedModel original = originals.get(id);
                if (original == null) {
                    throw new IllegalStateException("Missing irori grill copper teapot model: " + id);
                }
                return new CopperTeapotBakedModel(
                        original, lidModel, state, (float) CopperTeapotBlock.IRORI_RENDER_OFFSET);
            });
            event.getModels().put(id, new IroriGrillCopperTeapotBakedModel(
                    ModBlocks.IRORI_GRILL_COPPER_TEAPOT.get(), teapotModel));
        }
    }

    public static BakedModel lid() {
        return Minecraft.getInstance().getModelManager().getModel(LID);
    }
}
