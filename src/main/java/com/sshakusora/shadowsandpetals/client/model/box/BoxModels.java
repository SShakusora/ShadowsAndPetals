package com.sshakusora.shadowsandpetals.client.model.box;

import com.sshakusora.shadowsandpetals.init.ModBlocks;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.ModelEvent;

import java.util.Map;

/**
 * Installs the dynamic box wrapper around the placed box block variants.
 *
 * <p>Only block variants are wrapped: the {@code inventory} model is {@code builtin/entity}
 * and must keep going through {@code BoxItemClientExtensions} (BEWLR).</p>
 */
public final class BoxModels {
    private BoxModels() {
    }

    public static void modifyBakingResult(ModelEvent.ModifyBakingResult event) {
        ResourceLocation boxId = ModBlocks.BOX.getId();
        Map<ModelResourceLocation, BakedModel> models = event.getModels();

        for (Map.Entry<ModelResourceLocation, BakedModel> entry : models.entrySet()) {
            ModelResourceLocation key = entry.getKey();
            if (!key.id().equals(boxId) || key.variant().equals(ModelResourceLocation.INVENTORY_VARIANT)) {
                continue;
            }

            BakedModel model = entry.getValue();
            if (!(model instanceof BoxBakedModel)) {
                entry.setValue(new BoxBakedModel(model));
            }
        }
    }

    public static void bakingCompleted(ModelEvent.BakingCompleted event) {
        // Baked quads and atlas sprites are replaced by the reload; never reuse the old ones.
        BoxContentQuadCache.invalidate();
    }
}
