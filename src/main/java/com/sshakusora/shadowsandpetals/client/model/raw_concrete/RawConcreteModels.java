package com.sshakusora.shadowsandpetals.client.model.raw_concrete;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.Material;
import net.neoforged.neoforge.client.event.ModelEvent;

import java.util.List;
import java.util.stream.Stream;

public final class RawConcreteModels {
    private RawConcreteModels() {
    }

    public static void modifyBakingResult(ModelEvent.ModifyBakingResult event) {
        // Resolve sprites from this bake, never from the global model manager on its worker thread.
        var base = event.getTextureGetter().apply(material("block/raw_concrete/base"));
        var textures = Stream.of("connected", "connected_hole", "connected_dense_hole")
                .map(name -> event.getTextureGetter().apply(material("block/raw_concrete/" + name))).toList();
        for (var entry : List.of(ModBlocks.RAW_CONCRETE, ModBlocks.ISOLATED_RAW_CONCRETE)) {
            for (var state : entry.get().getStateDefinition().getPossibleStates()) {
                var id = BlockModelShaper.stateToModelLocation(state);
                var original = event.getModels().get(id);
                if (original == null) {
                    throw new IllegalStateException("Missing raw concrete model: " + id);
                }
                event.getModels().put(id, new RawConcreteBakedModel(original, entry.get(), base, textures));
            }
        }
    }

    private static Material material(String path) {
        return new Material(TextureAtlas.LOCATION_BLOCKS, ShadowsAndPetals.asResource(path));
    }
}
