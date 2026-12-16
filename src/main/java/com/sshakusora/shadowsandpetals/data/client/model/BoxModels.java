package com.sshakusora.shadowsandpetals.data.client.model;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.BoxBlock;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ItemModelBuilder;
import net.neoforged.neoforge.client.model.generators.ModelFile;

public final class BoxModels {
    private BoxModels() {
    }

    public static void generate(BlockStateProvider provider) {
        var bottom = provider.models().getExistingFile(ShadowsAndPetals.asResource("block/box"));
        var top = provider.models().getExistingFile(ShadowsAndPetals.asResource("block/box_top"));
        var full = provider.models().getExistingFile(ShadowsAndPetals.asResource("block/box_double"));
        provider.getVariantBuilder(ModBlocks.BOX.get()).forAllStates(state -> {
            var model = switch (state.getValue(BoxBlock.TYPE)) {
                case DOUBLE -> full;
                case TOP -> top;
                case BOTTOM -> bottom;
            };
            int rotation = ((int) state.getValue(BoxBlock.FACING).toYRot() + 180) % 360;
            return ConfiguredModel.builder().modelFile(model).rotationY(rotation).build();
        });
        var item = provider.itemModels().getBuilder(ModBlocks.BOX.getId().getPath())
                .parent(new ModelFile.UncheckedModelFile("builtin/entity"))
                .texture("particle", ShadowsAndPetals.asResource("block/empty_box"))
                .guiLight(BlockModel.GuiLight.SIDE);
        boxDisplay(item);
    }

    private static void boxDisplay(ItemModelBuilder builder) {
        builder.transforms()
                .transform(ItemDisplayContext.GUI)
                    .rotation(30.0F, 225.0F, 0.0F)
                    .scale(0.625F)
                    .end()
                .transform(ItemDisplayContext.GROUND)
                    .rotation(0.0F, 0.0F, 0.0F)
                    .translation(0.0F, 3.0F, 0.0F)
                    .scale(0.25F)
                    .end()
                .transform(ItemDisplayContext.FIXED)
                    .rotation(0.0F, 0.0F, 0.0F)
                    .scale(0.5F)
                    .end()
                .transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND)
                    .rotation(75.0F, 45.0F, 0.0F)
                    .translation(0.0F, 2.5F, 0.0F)
                    .scale(0.375F)
                    .end()
                .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND)
                    .rotation(0.0F, 45.0F, 0.0F)
                    .scale(0.4F)
                    .end()
                .transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND)
                    .rotation(0.0F, 225.0F, 0.0F)
                    .scale(0.4F)
                    .end();
    }
}
