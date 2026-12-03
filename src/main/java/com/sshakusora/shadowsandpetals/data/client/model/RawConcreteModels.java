package com.sshakusora.shadowsandpetals.data.client.model;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.RawConcreteBlock;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;

public final class RawConcreteModels {
    private RawConcreteModels() {
    }

    public static void generate(BlockStateProvider provider, RawConcreteBlock block, String name, boolean isolated) {
        var model = provider.models().cubeAll(name, ShadowsAndPetals.asResource("block/raw_concrete/base"));
        provider.simpleBlock(block, model);
        if (isolated) {
            var item = provider.models().cubeAll(name + "_item", ShadowsAndPetals.asResource("item/isolated_raw_concrete"));
            provider.simpleBlockItem(block, item);
        } else {
            provider.simpleBlockItem(block, model);
        }
    }
}
