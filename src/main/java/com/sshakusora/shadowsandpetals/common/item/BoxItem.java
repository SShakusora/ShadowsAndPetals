package com.sshakusora.shadowsandpetals.common.item;

import com.sshakusora.shadowsandpetals.common.block.box.BoxContents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

/**
 * Block item whose display name reflects the content stored on the stack.
 */
public class BoxItem extends BlockItem {
    public BoxItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        Item bottomItem = BoxContents.firstContentItem(stack, false);
        Item topItem = BoxContents.isDoubleBox(stack) ? BoxContents.firstContentItem(stack, true) : null;
        ItemStack bottom = bottomItem == null ? ItemStack.EMPTY : new ItemStack(bottomItem);
        ItemStack top = topItem == null ? ItemStack.EMPTY : new ItemStack(topItem);

        if (!bottom.isEmpty() && !top.isEmpty()) {
            return Component.translatable(
                    "item.shadowsandpetals.box.double_name",
                    bottom.getHoverName(),
                    top.getHoverName()
            );
        }

        ItemStack content = bottom.isEmpty() ? top : bottom;
        if (content.isEmpty()) {
            return super.getName(stack);
        }

        return Component.translatable(
                "item.shadowsandpetals.box.content_name",
                content.getHoverName()
        );
    }
}
