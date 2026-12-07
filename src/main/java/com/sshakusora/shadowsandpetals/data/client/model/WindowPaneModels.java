package com.sshakusora.shadowsandpetals.data.client.model;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.WindowPaneBlock;
import com.sshakusora.shadowsandpetals.common.block.family.WindowPaneFamily;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;

public final class WindowPaneModels {
    private WindowPaneModels() {
    }

    public static void generate(BlockStateProvider provider, WindowPaneFamily family) {
        generate(provider, family.pane().get(), family.name(), provider.blockTexture(family.planks().get()));
    }

    public static void generateRedLacquered(BlockStateProvider provider, WindowPaneBlock block) {
        generate(provider, block, "red", ShadowsAndPetals.asResource("block/window_pane/red"));
    }

    private static void generate(BlockStateProvider provider, WindowPaneBlock block,
                                 String name, ResourceLocation texture) {
        var model = provider.models().withExistingParent("block/window_pane/" + name,
                        ShadowsAndPetals.asResource("block/window_pane/window_pane"))
                .texture("windowframes", texture).texture("particle", texture);
        provider.getVariantBuilder(block).forAllStatesExcept(state -> {
            Direction.Axis axis = state.getValue(WindowPaneBlock.AXIS);
            return ConfiguredModel.builder().modelFile(model)
                    .rotationX(axis == Direction.Axis.Y ? 90 : 0)
                    .rotationY(axis == Direction.Axis.X ? 90 : 0)
                    .build();
        }, WindowPaneBlock.WATERLOGGED);
        provider.simpleBlockItem(block, model);
    }
}
