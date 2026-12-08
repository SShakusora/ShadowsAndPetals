package com.sshakusora.shadowsandpetals.client.model.vanity;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.client.event.ModelEvent;

public final class VanityModels {
    private VanityModels() {
    }

    public static void registerAdditional(ModelEvent.RegisterAdditional event) {
        ModBlocks.VANITY_FAMILIES.forEach(family -> event.register(drawerId(family.name())));
    }

    public static BakedModel drawer(Block block) {
        var manager = Minecraft.getInstance().getModelManager();
        for (var family : ModBlocks.VANITY_FAMILIES) {
            if (family.vanity().get() == block) {
                // Resolve against the current bake, so F3+T cannot retain obsolete sprites.
                return manager.getModel(drawerId(family.name()));
            }
        }
        throw new IllegalArgumentException("Unregistered vanity: " + block);
    }

    private static ModelResourceLocation drawerId(String wood) {
        return ModelResourceLocation.standalone(ShadowsAndPetals.asResource("block/vanity/" + wood + "_drawer"));
    }
}
