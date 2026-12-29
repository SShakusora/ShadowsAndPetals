package com.sshakusora.shadowsandpetals.data.client.model;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.irori.IroriGrillBlock;
import com.sshakusora.shadowsandpetals.common.block.irori.IroriGrillCopperTeapotBlock;
import com.sshakusora.shadowsandpetals.common.block.teapot.CopperTeapotBlock;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;

public final class CopperTeapotModels {
    private CopperTeapotModels() {
    }

    public static void generate(BlockStateProvider provider, CopperTeapotBlock block) {
        ModelFile main = provider.models().getExistingFile(ShadowsAndPetals.asResource("block/teapot/copper/main"));
        provider.getVariantBuilder(block).forAllStatesExcept(state -> ConfiguredModel.builder()
                .modelFile(main)
                .rotationY(((int) state.getValue(CopperTeapotBlock.FACING).toYRot() + 180) % 360)
                .build(), CopperTeapotBlock.WATERLOGGED);
        provider.itemModels().withExistingParent(
                BuiltInRegistries.BLOCK.getKey(block).getPath(),
                ShadowsAndPetals.asResource("item/teapot/copper")
        );
    }

    public static void generateOnGrill(BlockStateProvider provider, IroriGrillCopperTeapotBlock block) {
        ModelFile mainOnGrill = provider.models()
                .withExistingParent("block/teapot/copper/main_on_grill",
                        ShadowsAndPetals.asResource("block/teapot/copper/main"))
                .rootTransforms()
                .translation(0.0F, 0.3125F, 0.0F)
                .end();
        provider.getVariantBuilder(block).forAllStatesExcept(state -> ConfiguredModel.builder()
                .modelFile(mainOnGrill)
                .rotationY(((int) state.getValue(CopperTeapotBlock.FACING).toYRot() + 180) % 360)
                .build(), CopperTeapotBlock.WATERLOGGED, IroriGrillBlock.GRILL_PART);
    }
}
