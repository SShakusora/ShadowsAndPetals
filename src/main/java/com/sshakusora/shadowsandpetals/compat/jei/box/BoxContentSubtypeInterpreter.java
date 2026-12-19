package com.sshakusora.shadowsandpetals.compat.jei.box;

import com.sshakusora.shadowsandpetals.common.block.box.BoxContents;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public enum BoxContentSubtypeInterpreter implements ISubtypeInterpreter<ItemStack> {
    INSTANCE;

    @Nullable
    @Override
    public Object getSubtypeData(ItemStack stack, UidContext context) {
        if (BoxContents.isDoubleBox(stack)) {
            return "double";
        }
        return BoxContents.contentId(stack);
    }

    @Override
    public String getLegacyStringSubtypeInfo(ItemStack stack, UidContext context) {
        Object data = getSubtypeData(stack, context);
        return data == null ? "" : data.toString();
    }
}
