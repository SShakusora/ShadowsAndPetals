package com.sshakusora.shadowsandpetals.data.client.model;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.rockery.RockeryBlock;
import com.sshakusora.shadowsandpetals.common.block.rockery.RockeryDimensions;
import com.sshakusora.shadowsandpetals.data.common.RockeryObjModel;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ModelBuilder;
import net.neoforged.neoforge.client.model.generators.loaders.ObjModelBuilder;
import net.neoforged.neoforge.common.util.TransformationHelper;

public final class RockeryModels {
    private RockeryModels() {
    }

    /**
     * The block's own model is the smallest rockery. The client replaces it with the part
     * stored in the block entity, taken from one whole model for each size.
     */
    public static void generate(BlockStateProvider provider, RockeryBlock block) {
        RockeryDimensions.ALL.forEach(dimensions -> wholeModel(provider, dimensions));
        var model = provider.models().getExistingFile(
                ShadowsAndPetals.asResource(RockeryDimensions.SMALLEST.modelPath()));
        provider.simpleBlock(block, model);

        // Every size shares this icon, with the rock centered in the slot.
        Vec3 center = RockeryObjModel.load(provider.models().existingFileHelper, RockeryDimensions.SMALLEST)
                .bounds().getCenter().subtract(RockeryObjModel.ORIGIN);
        transform(provider.itemModels().getBuilder("rockery").parent(model),
                new Vec3(0.5D, 0.5D, 0.5D).subtract(center));
    }

    private static void wholeModel(BlockStateProvider provider, RockeryDimensions dimensions) {
        var model = provider.models().withExistingParent(dimensions.modelPath(), "block/block")
                .texture("texture", ShadowsAndPetals.asResource(dimensions.modelPath()))
                .texture("particle", provider.mcLoc("block/stone"))
                .customLoader(ObjModelBuilder::begin)
                .modelLocation(ShadowsAndPetals.asResource("models/" + dimensions.modelPath() + ".obj"))
                .flipV(true)
                .automaticCulling(false)
                .shadeQuads(true)
                .end();
        transform(model, RockeryObjModel.ORIGIN);
    }

    private static <T extends ModelBuilder<T>> void transform(T model, Vec3 translation) {
        model.rootTransforms()
                .origin(TransformationHelper.TransformOrigin.CORNER)
                .translation(translation.toVector3f())
                .end();
    }
}
