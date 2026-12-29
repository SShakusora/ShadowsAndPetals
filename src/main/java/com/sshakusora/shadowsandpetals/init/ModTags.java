package com.sshakusora.shadowsandpetals.init;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class ModTags {
    private ModTags() {
    }

    public static final class Blocks {
        public static final TagKey<Block> LEAF_DECORATIONS = BlockTags.create(
                ShadowsAndPetals.asResource("leaf_decorations"));
        public static final TagKey<Block> WOOD_POST_HANGING_CONNECTIONS = BlockTags.create(
                ShadowsAndPetals.asResource("wood_post_hanging_connections"));
        public static final TagKey<Block> OCCUPIES_IRORI_GRILL_SURFACE = BlockTags.create(
                ShadowsAndPetals.asResource("occupies_irori_grill_surface"));

        public static final TagKey<Block> ORES_BAUXITE = tag("ores/bauxite");
        public static final TagKey<Block> STORAGE_BLOCKS_RAW_BAUXITE = tag("storage_blocks/raw_bauxite");
        public static final TagKey<Block> STORAGE_BLOCKS_ALUMINUM = tag("storage_blocks/aluminum");

        private Blocks() {
        }

        private static TagKey<Block> tag(String name) {
            return BlockTags.create(ResourceLocation.fromNamespaceAndPath("c", name));
        }
    }

    public static final class Items {
        public static final TagKey<Item> LEAF_DECORATIONS = ItemTags.create(
                ShadowsAndPetals.asResource("leaf_decorations"));

        public static final TagKey<Item> RAW_MATERIALS_BAUXITE = tag("raw_materials/bauxite");
        public static final TagKey<Item> INGOTS_ALUMINUM = tag("ingots/aluminum");
        public static final TagKey<Item> ORES_BAUXITE = tag("ores/bauxite");
        public static final TagKey<Item> STORAGE_BLOCKS_RAW_BAUXITE = tag("storage_blocks/raw_bauxite");
        public static final TagKey<Item> STORAGE_BLOCKS_ALUMINUM = tag("storage_blocks/aluminum");

        private Items() {
        }

        private static TagKey<Item> tag(String name) {
            return ItemTags.create(ResourceLocation.fromNamespaceAndPath("c", name));
        }
    }
}
