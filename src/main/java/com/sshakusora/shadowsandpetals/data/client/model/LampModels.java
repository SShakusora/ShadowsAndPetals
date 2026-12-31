package com.sshakusora.shadowsandpetals.data.client.model;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.lamp.RecessedLampBlock;
import com.sshakusora.shadowsandpetals.common.block.lamp.RecessedLampCompositeBlock;
import com.sshakusora.shadowsandpetals.common.block.lamp.RecessedLampConnection;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;

public final class LampModels {
    private LampModels() {
    }

    public static void generate(BlockStateProvider provider, Block block, String name) {
        provider.getVariantBuilder(block).forAllStates(state -> {
            String variant = state.getValue(BlockStateProperties.LIT) ? "on" : "off";
            int xRotation = 0;
            int yRotation = 0;
            if (state.hasProperty(BlockStateProperties.FACING)) {
                Direction facing = state.getValue(BlockStateProperties.FACING);
                xRotation = facing == Direction.UP ? 0 : facing == Direction.DOWN ? 180 : 90;
                if (facing.getAxis().isHorizontal()) {
                    yRotation = horizontalRotation(facing);
                }
            } else if (state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
                yRotation = horizontalRotation(state.getValue(BlockStateProperties.HORIZONTAL_FACING));
            }
            return ConfiguredModel.builder().modelFile(model(provider, name + "/" + variant))
                    .rotationX(xRotation).rotationY(yRotation).build();
        });
        provider.simpleBlockItem(block, model(provider, name + "/off"));
    }

    public static void generateRecessed(BlockStateProvider provider, Block block, boolean composite) {
        Property<?>[] ignored = composite
                ? new Property<?>[]{
                RecessedLampBlock.WATERLOGGED,
                RecessedLampCompositeBlock.OCCLUDES,
                RecessedLampBlock.NORTH,
                RecessedLampBlock.EAST,
                RecessedLampBlock.SOUTH,
                RecessedLampBlock.WEST
        }
                : new Property<?>[]{
                RecessedLampBlock.WATERLOGGED,
                RecessedLampBlock.NORTH,
                RecessedLampBlock.EAST,
                RecessedLampBlock.SOUTH,
                RecessedLampBlock.WEST
        };
        provider.getVariantBuilder(block).forAllStatesExcept(state -> {
            RecessedLampBlock.Mount mount = RecessedLampConnection.mount(state);
            String face = mount.face() == Direction.DOWN ? "down" : "up";
            String mounting = switch (mount) {
                case FLOOR, CEILING -> "";
                case FLOOR_SLAB, CEILING_SLAB -> composite ? "_composite" : "_slab";
            };
            String lit = state.getValue(RecessedLampBlock.LIT) ? "_on" : "_off";
            return ConfiguredModel.builder()
                    .modelFile(model(provider, "recessed_lamp/" + face + mounting + lit)).build();
        }, ignored);
        if (!composite) {
            provider.simpleBlockItem(block, model(provider, "recessed_lamp/up_off"));
        }
    }

    private static ModelFile model(BlockStateProvider provider, String path) {
        return provider.models().getExistingFile(ShadowsAndPetals.asResource("block/" + path));
    }

    private static int horizontalRotation(Direction facing) {
        return switch (facing) {
            case NORTH -> 0;
            case EAST -> 90;
            case SOUTH -> 180;
            case WEST -> 270;
            default -> throw new IllegalArgumentException("Non-horizontal lamp facing: " + facing);
        };
    }
}
