package com.sshakusora.shadowsandpetals.compat.jei.box;

import com.sshakusora.shadowsandpetals.common.block.box.BoxContents;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import net.minecraft.world.item.ItemStack;

public enum BoxContentSubtypeInterpreter implements ISubtypeInterpreter<ItemStack> {
    INSTANCE;

    @Override
    public Object getSubtypeData(ItemStack stack, UidContext context) {
        return BoxContents.subtypeKey(stack);
    }

    @Override
    public String getLegacyStringSubtypeInfo(ItemStack stack, UidContext context) {
        return getSubtypeData(stack, context).toString();
    }
}
