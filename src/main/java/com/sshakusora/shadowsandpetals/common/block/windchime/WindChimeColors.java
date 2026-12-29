package com.sshakusora.shadowsandpetals.common.block.windchime;

import com.sshakusora.shadowsandpetals.init.ModBlockEntities;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;

/**
 * The independently dyeable parts of a wind chime, stored in the item's block entity data.
 */
public record WindChimeColors(DyeColor ribbon, DyeColor vane) {
    public static final DyeColor DEFAULT_COLOR = DyeColor.PINK;
    public static final WindChimeColors DEFAULT = new WindChimeColors(DEFAULT_COLOR, DEFAULT_COLOR);
    private static final String RIBBON_KEY = "wind_chime_ribbon";
    private static final String VANE_KEY = "wind_chime_vane";

    public static WindChimeColors fromStack(ItemStack stack) {
        return fromTag(stack.getOrDefault(DataComponents.BLOCK_ENTITY_DATA, CustomData.EMPTY).copyTag());
    }

    public static WindChimeColors fromTag(CompoundTag tag) {
        return new WindChimeColors(
                DyeColor.byName(tag.getString(RIBBON_KEY), DEFAULT_COLOR),
                DyeColor.byName(tag.getString(VANE_KEY), DEFAULT_COLOR));
    }

    private static void save(CompoundTag tag, String key, DyeColor color) {
        // Default colors need no data, so undyed chimes stack with freshly crafted ones.
        if (color == DEFAULT_COLOR) {
            tag.remove(key);
        } else {
            tag.putString(key, color.getName());
        }
    }

    public WindChimeColors withRibbon(DyeColor color) {
        return new WindChimeColors(color, vane);
    }

    public WindChimeColors withVane(DyeColor color) {
        return new WindChimeColors(ribbon, color);
    }

    public void applyToStack(ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(DataComponents.BLOCK_ENTITY_DATA, CustomData.EMPTY).copyTag();
        saveToTag(tag);
        BlockItem.setBlockEntityData(stack, ModBlockEntities.WIND_CHIME.get(), tag);
    }

    public void saveToTag(CompoundTag tag) {
        save(tag, RIBBON_KEY, ribbon);
        save(tag, VANE_KEY, vane);
    }
}
