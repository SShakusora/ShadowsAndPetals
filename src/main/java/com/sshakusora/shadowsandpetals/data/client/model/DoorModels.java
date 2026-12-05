package com.sshakusora.shadowsandpetals.data.client.model;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.family.WoodFamily;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;

public final class DoorModels {
    private DoorModels() {
    }

    public static void generate(BlockStateProvider provider, WoodFamily family) {
        String name = family.door().getId().getPath();
        provider.getVariantBuilder(family.door().get()).forAllStatesExcept(state -> {
            boolean right = state.getValue(DoorBlock.HINGE) == DoorHingeSide.RIGHT;
            boolean open = state.getValue(DoorBlock.OPEN);
            String half = state.getValue(DoorBlock.HALF) == DoubleBlockHalf.LOWER ? "bottom" : "top";
            String hinge = right != open ? "left" : "right";
            // The hand-authored models occupy x=0..3, matching a closed east-facing door.
            int rotation = (int) state.getValue(DoorBlock.FACING).toYRot() + 90;
            if (state.getValue(DoorBlock.OPEN)) {
                rotation += right ? 270 : 90;
            }
            return ConfiguredModel.builder().modelFile(provider.models().getExistingFile(
                            ShadowsAndPetals.asResource("block/door/" + name + "_" + half + "_" + hinge)))
                    .rotationY(rotation % 360).build();
        }, DoorBlock.POWERED);
        provider.itemModels().withExistingParent(name, "minecraft:item/generated")
                .texture("layer0", ShadowsAndPetals.asResource("item/door/" + name));
    }
}
