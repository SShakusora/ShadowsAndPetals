package com.sshakusora.shadowsandpetals.data.client.model;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.family.PlasterFamily;
import com.sshakusora.shadowsandpetals.common.block.plaster.PlasterLoopholeBlock;
import com.sshakusora.shadowsandpetals.common.block.plaster.PlasterWallBlock;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.client.model.generators.ModelFile;
import net.neoforged.neoforge.registries.DeferredBlock;

public final class PlasterDecorationModels {
    private static final String[] WALL_SHAPES = {"post", "end", "straight", "corner", "t_junction", "cross"};
    // Bits are north, east, south, west; each model's unrotated geometry defines its mask.
    private static final int[] WALL_MASKS = {0, 1, 10, 9, 11, 15};

    private PlasterDecorationModels() {
    }

    public static void generate(BlockStateProvider provider, PlasterFamily family) {
        ModelFile[][] walls = new ModelFile[2][WALL_SHAPES.length];
        for (int cracked = 0; cracked < 2; cracked++) {
            ResourceLocation texture = texture(family, cracked);
            String suffix = cracked == 0 ? "" : "_cracked";
            for (int shape = 0; shape < WALL_SHAPES.length; shape++) {
                walls[cracked][shape] = provider.models().withExistingParent(
                                family.wall().getId().getPath() + suffix + "_" + WALL_SHAPES[shape],
                                ShadowsAndPetals.asResource("block/plaster/wall_" + WALL_SHAPES[shape]))
                        .texture("0", texture).texture("particle", texture);
            }
        }
        provider.getVariantBuilder(family.wall().get()).forAllStatesExcept(state -> {
            int mask = PlasterWallBlock.connectionMask(state);
            for (int shape = 0; shape < WALL_MASKS.length; shape++) {
                int rotatedMask = WALL_MASKS[shape];
                for (int rotation = 0; rotation < 360; rotation += 90) {
                    if (mask == rotatedMask) {
                        return ConfiguredModel.builder()
                                .modelFile(walls[state.getValue(PlasterWallBlock.CRACKED) ? 1 : 0][shape])
                                .rotationY(rotation).uvLock(true).build();
                    }
                    rotatedMask = ((rotatedMask << 1) | (rotatedMask >> 3)) & 15;
                }
            }
            throw new IllegalStateException("Unsupported plaster wall mask: " + mask);
        }, PlasterWallBlock.WATERLOGGED);
        // World models cull covered boundary faces; the item keeps every face unconditionally.
        ModelFile inventory = provider.models().withExistingParent(family.wall().getId().getPath() + "_inventory",
                        provider.mcLoc("block/block"))
                .texture("all", texture(family, 0)).texture("particle", texture(family, 0))
                .element().from(0, 0, 5).to(16, 16, 11)
                .allFaces((direction, face) -> face.texture("#all")).end();
        provider.simpleBlockItem(family.wall().get(), inventory);
        loophole(provider, family);
    }

    private static void loophole(BlockStateProvider provider, PlasterFamily family) {
        DeferredBlock<PlasterLoopholeBlock> block = family.loophole();
        ModelFile[][] models = new ModelFile[2][2];
        for (int thick = 0; thick < 2; thick++) {
            String thickness = thick == 0 ? "thin" : "thick";
            for (int cracked = 0; cracked < 2; cracked++) {
                ResourceLocation texture = texture(family, cracked);
                models[thick][cracked] = provider.models().withExistingParent(
                                block.getId().getPath() + "_" + thickness + (cracked == 0 ? "" : "_cracked"),
                                ShadowsAndPetals.asResource("block/plaster/loophole_" + thickness))
                        .texture("0", texture).texture("particle", texture);
            }
        }
        provider.getVariantBuilder(block.get()).forAllStatesExcept(state -> ConfiguredModel.builder()
                .modelFile(models[state.getValue(PlasterLoopholeBlock.THICK) ? 1 : 0]
                        [state.getValue(PlasterLoopholeBlock.CRACKED) ? 1 : 0])
                .rotationY(state.getValue(PlasterLoopholeBlock.AXIS) == Direction.Axis.X ? 90 : 0)
                .uvLock(true).build(), PlasterLoopholeBlock.WATERLOGGED);
        provider.simpleBlockItem(block.get(), models[0][0]);
    }

    private static ResourceLocation texture(PlasterFamily family, int cracked) {
        return ShadowsAndPetals.asResource("block/plaster/" + family.color().getName() + (cracked == 0 ? "" : "_crack"));
    }
}
