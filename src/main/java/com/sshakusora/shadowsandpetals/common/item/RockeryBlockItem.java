package com.sshakusora.shadowsandpetals.common.item;

import com.sshakusora.shadowsandpetals.common.block.rockery.RockeryDimensions;
import com.sshakusora.shadowsandpetals.common.blockentity.RockeryBlockEntity;
import com.sshakusora.shadowsandpetals.init.ModBlockEntities;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.Block;

import java.util.Optional;

public final class RockeryBlockItem extends BlockItem {
    public static final String SIZE_KEY = "tooltip.shadowsandpetals.rockery.size";

    public RockeryBlockItem(Block block, Properties properties) {
        super(block, properties);
    }

    public static ItemStack create(RockeryDimensions dimensions) {
        ItemStack stack = new ItemStack(ModBlocks.ROCKERY.get());
        // The smallest size is the default, so it needs no data and stacks with plain items.
        if (!dimensions.equals(RockeryDimensions.SMALLEST)) {
            CompoundTag tag = new CompoundTag();
            tag.putString(RockeryBlockEntity.SIZE_KEY, dimensions.suffix());
            setBlockEntityData(stack, ModBlockEntities.ROCKERY.get(), tag);
        }
        return stack;
    }

    @SuppressWarnings("deprecation")
    public static RockeryDimensions getSize(ItemStack stack) {
        CustomData data = stack.getOrDefault(DataComponents.BLOCK_ENTITY_DATA, CustomData.EMPTY);
        return RockeryDimensions.bySuffix(data.getUnsafe().getString(RockeryBlockEntity.SIZE_KEY));
    }

    /**
     * The size with each axis in its own color. The caller styles the remaining text.
     */
    public static MutableComponent sizeText(RockeryDimensions dimensions) {
        return Component.translatable(SIZE_KEY,
                Component.literal(Integer.toString(dimensions.width())).withStyle(ChatFormatting.RED),
                Component.literal(Integer.toString(dimensions.height())).withStyle(ChatFormatting.GREEN),
                Component.literal(Integer.toString(dimensions.depth())).withStyle(ChatFormatting.BLUE));
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        return Optional.of(new Preview(getSize(stack)));
    }

    public record Preview(RockeryDimensions dimensions) implements TooltipComponent {
    }
}
