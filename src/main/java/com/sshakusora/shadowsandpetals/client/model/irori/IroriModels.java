package com.sshakusora.shadowsandpetals.client.model.irori;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.blockentity.irori.IroriFuelState;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.BakedModelWrapper;
import net.neoforged.neoforge.client.model.data.ModelData;
import net.neoforged.neoforge.common.util.TriState;

import java.util.EnumMap;
import java.util.IdentityHashMap;
import java.util.Map;

public final class IroriModels {
    private static final Map<IroriFuelState.FirewoodModel, ModelResourceLocation> FIREWOOD_MODELS =
            createFirewoodModels();

    private IroriModels() {
    }

    public static void registerAdditional(ModelEvent.RegisterAdditional event) {
        FIREWOOD_MODELS.values().forEach(event::register);
    }

    public static void modifyBakingResult(ModelEvent.ModifyBakingResult event) {
        Map<BakedModel, BakedModel> wrappedCache = new IdentityHashMap<>();
        for (BlockState state : ModBlocks.IRORI.get().getStateDefinition().getPossibleStates()) {
            ModelResourceLocation id = BlockModelShaper.stateToModelLocation(state);
            BakedModel original = event.getModels().get(id);
            if (original == null) {
                throw new IllegalStateException("Missing irori model: " + id);
            }
            event.getModels().put(id, wrappedCache.computeIfAbsent(original, SmoothLitIroriBakedModel::new));
        }
    }

    public static BakedModel firewood(IroriFuelState.FirewoodModel model) {
        return Minecraft.getInstance().getModelManager().getModel(FIREWOOD_MODELS.get(model));
    }

    private static Map<IroriFuelState.FirewoodModel, ModelResourceLocation> createFirewoodModels() {
        Map<IroriFuelState.FirewoodModel, ModelResourceLocation> models =
                new EnumMap<>(IroriFuelState.FirewoodModel.class);
        for (IroriFuelState.FirewoodModel model : IroriFuelState.FirewoodModel.values()) {
            models.put(model, ModelResourceLocation.standalone(
                    ShadowsAndPetals.asResource("block/irori/firewood/" + model.modelName())));
        }
        return Map.copyOf(models);
    }

    private static final class SmoothLitIroriBakedModel extends BakedModelWrapper<BakedModel> {
        private SmoothLitIroriBakedModel(BakedModel originalModel) {
            super(originalModel);
        }

        @Override
        public TriState useAmbientOcclusion(BlockState state, ModelData data, RenderType renderType) {
            return originalModel.useAmbientOcclusion() ? TriState.TRUE : TriState.FALSE;
        }
    }
}
