package com.sshakusora.shadowsandpetals.data.client.model;

import com.google.gson.JsonObject;
import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.client.model.curtain.CurtainGeometryLoader;
import com.sshakusora.shadowsandpetals.common.block.curtain.AbstractCurtainBlock;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.neoforge.client.model.generators.*;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/**
 * Emits minimal custom-loader blockstate, block model, and item model descriptors
 * for all three curtain sizes. Actual geometry baking happens in CurtainGeometryLoader.
 */
public final class CurtainModels {
    private static final ResourceLocation CURTAIN_ITEM_DISPLAY =
            ShadowsAndPetals.asResource("block/curtain/item_display");

    private CurtainModels() {
    }

    public static void generate(BlockStateProvider provider, AbstractCurtainBlock block) {
        String name = BuiltInRegistries.BLOCK.getKey(block).getPath();
        AbstractCurtainBlock.Size size = block.size();
        DyeColor color = block.color();

        BlockModelBuilder blockModel = provider.models().getBuilder(name)
                .customLoader((parent, helper) -> new CurtainLoaderBuilder<>(parent, helper, size, color, false))
                .end();
        provider.simpleBlock(block, blockModel);

        ItemModelBuilder itemModel = provider.itemModels().getBuilder(name);
        if (size == AbstractCurtainBlock.Size.CURTAIN) {
            ensureCurtainItemDisplay(provider);
            itemModel.parent(new ModelFile.UncheckedModelFile(CURTAIN_ITEM_DISPLAY));
        }
        itemModel.customLoader((parent, helper) -> new CurtainLoaderBuilder<>(parent, helper, size, color, true))
                .end();
    }

    private static void ensureCurtainItemDisplay(BlockStateProvider provider) {
        if (provider.models().generatedModels.containsKey(CURTAIN_ITEM_DISPLAY)) {
            return;
        }
        provider.models().getBuilder("block/curtain/item_display")
                .guiLight(BlockModel.GuiLight.FRONT)
                .transforms()
                .transform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND)
                .rotation(75, 45, 0).translation(0, 2.5F, 0).scale(0.375F)
                .end()
                .transform(ItemDisplayContext.THIRD_PERSON_LEFT_HAND)
                .rotation(75, 45, 0).translation(0, 2.5F, 0).scale(0.375F)
                .end()
                .transform(ItemDisplayContext.FIRST_PERSON_RIGHT_HAND)
                .rotation(0, -47, 0).scale(0.4F)
                .end()
                .transform(ItemDisplayContext.FIRST_PERSON_LEFT_HAND)
                .rotation(0, -47, 0).scale(0.4F)
                .end()
                .transform(ItemDisplayContext.GROUND)
                .translation(0, 3, 0).scale(0.25F)
                .end()
                .transform(ItemDisplayContext.GUI)
                .rotation(30, -27, 0).translation(0.5F, 0.25F, 0).scale(0.7F)
                .end()
                .transform(ItemDisplayContext.FIXED)
                .scale(0.5F)
                .end()
                .end();
    }

    private static final class CurtainLoaderBuilder<T extends ModelBuilder<T>> extends CustomLoaderBuilder<T> {
        private final AbstractCurtainBlock.Size size;
        private final DyeColor color;
        private final boolean item;

        private CurtainLoaderBuilder(
                T parent,
                ExistingFileHelper existingFileHelper,
                AbstractCurtainBlock.Size size,
                DyeColor color,
                boolean item
        ) {
            super(CurtainGeometryLoader.ID, parent, existingFileHelper, false);
            this.size = size;
            this.color = color;
            this.item = item;
        }

        @Override
        public JsonObject toJson(JsonObject json) {
            json = super.toJson(json);
            json.addProperty("size", size.getSerializedName());
            json.addProperty("color", color.getName());
            if (item) {
                json.addProperty("item", true);
            }
            return json;
        }
    }
}
