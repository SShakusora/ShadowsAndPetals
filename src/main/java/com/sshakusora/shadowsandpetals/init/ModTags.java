package com.sshakusora.shadowsandpetals.init;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class ModTags {
    private ModTags() {
    }

    public static final class Blocks {
        public static final TagKey<Block> LEAF_DECORATIONS = TagKey.create(Registries.BLOCK,
                ShadowsAndPetals.asResource("leaf_decorations"));
        public static final TagKey<Block> WOOD_POST_HANGING_CONNECTIONS = TagKey.create(Registries.BLOCK,
                ShadowsAndPetals.asResource("wood_post_hanging_connections"));

        private Blocks() {
        }
    }

    public static final class Items {
        public static final TagKey<Item> LEAF_DECORATIONS = TagKey.create(Registries.ITEM,
                ShadowsAndPetals.asResource("leaf_decorations"));

        private Items() {
        }
    }
}
