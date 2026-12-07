package com.sshakusora.shadowsandpetals.client.model.wood_post;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.event.ModelEvent;

import java.util.EnumMap;
import java.util.Map;

public final class WoodPostModels {
    private WoodPostModels() {
    }

    public static void registerAdditional(ModelEvent.RegisterAdditional event) {
        for (Direction direction : Direction.values()) {
            event.register(chainId(direction));
            ModBlocks.WOOD_FAMILIES.forEach(family -> family.getPosts().forEach(post ->
                    event.register(linkId(post.get(), direction))));
        }
    }

    public static void modifyBakingResult(ModelEvent.ModifyBakingResult event) {
        // Each wrapper owns this bake's models; a resource reload never retains old sprites or quads.
        Map<Direction, BakedModel> chains = new EnumMap<>(Direction.class);
        for (Direction direction : Direction.values()) {
            chains.put(direction, requireModel(event.getModels(), chainId(direction)));
        }
        ModBlocks.WOOD_FAMILIES.forEach(family -> family.getPosts().forEach(post -> {
            Map<Direction, BakedModel> links = new EnumMap<>(Direction.class);
            for (Direction direction : Direction.values()) {
                links.put(direction, requireModel(event.getModels(), linkId(post.get(), direction)));
            }
            for (var state : post.get().getStateDefinition().getPossibleStates()) {
                ModelResourceLocation id = BlockModelShaper.stateToModelLocation(state);
                BakedModel original = requireModel(event.getModels(), id);
                event.getModels().put(id, new WoodPostBakedModel(original, links, chains));
            }
        }));
    }

    private static BakedModel requireModel(Map<ModelResourceLocation, BakedModel> models, ModelResourceLocation id) {
        BakedModel model = models.get(id);
        if (model == null) {
            throw new IllegalStateException("Missing wood post model: " + id);
        }
        return model;
    }

    private static ModelResourceLocation chainId(Direction direction) {
        return ModelResourceLocation.standalone(ShadowsAndPetals.asResource(
                "block/wood_post_iron_chain_link_" + direction.getSerializedName()));
    }

    private static ModelResourceLocation linkId(Block post, Direction direction) {
        ResourceLocation id = BuiltInRegistries.BLOCK.getKey(post);
        return ModelResourceLocation.standalone(id.withPrefix("block/")
                .withSuffix("_link_" + direction.getSerializedName()));
    }
}
