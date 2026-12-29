package com.sshakusora.shadowsandpetals.data.client.model;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;

public final class BonsaiModels {
    private static final ResourceLocation PARENT = ShadowsAndPetals.asResource("block/bonsai/bonsai");

    private BonsaiModels() {
    }

    public static void generate(BlockStateProvider provider) {
        ModelFile parent = new ModelFile.UncheckedModelFile(PARENT);
        provider.getVariantBuilder(ModBlocks.BONSAI.get()).forAllStates(state ->
                ConfiguredModel.builder().modelFile(parent).build());
        provider.itemModels().withExistingParent(ModBlocks.BONSAI.getId().getPath(), PARENT);
    }
}
