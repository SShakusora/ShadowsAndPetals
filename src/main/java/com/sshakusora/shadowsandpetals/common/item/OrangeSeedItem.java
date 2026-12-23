package com.sshakusora.shadowsandpetals.common.item;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class OrangeSeedItem extends BlockItem {
    public OrangeSeedItem(Block block, Item.Properties properties) {
        super(block, properties);
    }

    @Override
    public String getDescriptionId() {
        return "item." + ShadowsAndPetals.MOD_ID + ".orange_seed";
    }
}
