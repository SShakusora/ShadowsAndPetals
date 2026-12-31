package com.sshakusora.shadowsandpetals.client.model.recessedlamp;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.ModelEvent;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.function.Function;

public final class RecessedLampModels {
    private static final int[] USED_MODEL_INDICES = {1, 2, 3, 4, 5, 7, 8, 10, 11, 12, 13, 14, 15};
    private static final BakedModel[] RECESSED_MODELS = new BakedModel[64];

    private RecessedLampModels() {
    }

    public static void registerAdditional(ModelEvent.RegisterAdditional event) {
        for (boolean ceiling : new boolean[]{false, true}) {
            for (boolean lit : new boolean[]{false, true}) {
                for (int index : USED_MODEL_INDICES) {
                    event.register(modelLocation(ceiling, lit, index));
                }
            }
        }
    }

    public static void modifyBakingResult(ModelEvent.ModifyBakingResult event) {
        Arrays.fill(RECESSED_MODELS, null);
        Map<ModelResourceLocation, BakedModel> models = event.getModels();
        for (boolean ceiling : new boolean[]{false, true}) {
            for (boolean lit : new boolean[]{false, true}) {
                for (int index : USED_MODEL_INDICES) {
                    RECESSED_MODELS[modelSlot(ceiling, lit, index)] = models.get(modelLocation(ceiling, lit, index));
                }
            }
        }

        Block lampBlock = ModBlocks.RECESSED_LAMP.get();
        wrapBlockModels(models, lampBlock, original -> new RecessedLampConnectedBlockBakedModel(lampBlock, original));

        Block compositeBlock = ModBlocks.RECESSED_LAMP_COMPOSITE.get();
        wrapBlockModels(models, compositeBlock,
                original -> new RecessedLampCompositeBlockBakedModel(compositeBlock, original));

        RecessedLampConnectedBlockBakedModel.clearCache();
    }

    public static @Nullable BakedModel get(boolean ceiling, boolean lit, int index) {
        if (index < 0 || index >= 16) {
            return null;
        }
        return RECESSED_MODELS[modelSlot(ceiling, lit, index)];
    }

    private static void wrapBlockModels(
            Map<ModelResourceLocation, BakedModel> models,
            Block block,
            Function<BakedModel, BakedModel> wrapperFactory
    ) {
        Map<BakedModel, BakedModel> wrapped = new IdentityHashMap<>();
        for (BlockState state : block.getStateDefinition().getPossibleStates()) {
            ModelResourceLocation id = BlockModelShaper.stateToModelLocation(state);
            BakedModel original = models.get(id);
            if (original == null) {
                throw new IllegalStateException("Missing recessed lamp model: " + id);
            }
            models.put(id, wrapped.computeIfAbsent(original, wrapperFactory));
        }
    }

    private static int modelSlot(boolean ceiling, boolean lit, int index) {
        return (ceiling ? 32 : 0) | (lit ? 16 : 0) | index;
    }

    private static ModelResourceLocation modelLocation(boolean ceiling, boolean lit, int index) {
        return ModelResourceLocation.standalone(ShadowsAndPetals.asResource("block/recessed_lamp/"
                + (ceiling ? "down" : "up") + "_" + index + (lit ? "_on" : "_off")));
    }
}
