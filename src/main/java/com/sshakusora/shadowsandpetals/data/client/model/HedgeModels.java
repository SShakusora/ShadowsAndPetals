package com.sshakusora.shadowsandpetals.data.client.model;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.hedge.TallHedgeBlock;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;

public final class HedgeModels {
    private static final ResourceLocation HEDGE_PARENT = ShadowsAndPetals.asResource("block/tree_deco/hedge");
    private static final ResourceLocation TALL_HEDGE_LOWER_PARENT = ShadowsAndPetals.asResource("block/tree_deco/tall_hedge_lower");
    private static final ResourceLocation TALL_HEDGE_UPPER_PARENT = ShadowsAndPetals.asResource("block/tree_deco/tall_hedge_upper");
    private static final ResourceLocation TALL_HEDGE_ITEM_PARENT = ShadowsAndPetals.asResource("block/tree_deco/tall_hedge");

    private HedgeModels() {
    }

    public static void generateHedge(BlockStateProvider provider) {
        var parent = new ModelFile.UncheckedModelFile(HEDGE_PARENT);
        provider.getVariantBuilder(ModBlocks.HEDGE.get()).forAllStates(state ->
                ConfiguredModel.builder().modelFile(parent).build());
        provider.itemModels().withExistingParent(ModBlocks.HEDGE.getId().getPath(), HEDGE_PARENT);
    }

    public static void generateTallHedge(BlockStateProvider provider) {
        var lowerParent = new ModelFile.UncheckedModelFile(TALL_HEDGE_LOWER_PARENT);
        var upperParent = new ModelFile.UncheckedModelFile(TALL_HEDGE_UPPER_PARENT);
        provider.getVariantBuilder(ModBlocks.TALL_HEDGE.get()).forAllStates(state ->
                ConfiguredModel.builder().modelFile(state.getValue(TallHedgeBlock.HALF) == DoubleBlockHalf.LOWER
                        ? lowerParent : upperParent).build());
        provider.itemModels().withExistingParent(ModBlocks.TALL_HEDGE.getId().getPath(), TALL_HEDGE_ITEM_PARENT);
    }
}
