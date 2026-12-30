package com.sshakusora.shadowsandpetals.common.item.barrel;

import com.sshakusora.shadowsandpetals.init.ModBlockEntities;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.Optional;

/**
 * Reads and writes the fluid stored in a wooden barrel item.
 */
public final class WoodenBarrelItemFluid {
    private WoodenBarrelItemFluid() {
    }

    /**
     * Writes a fluid stack to a wooden barrel item using the same serialized format as the barrel block entity.
     */
    public static ItemStack write(ItemStack stack, FluidStack fluid) {
        stack.applyComponents(fluidComponents(fluid));
        return stack;
    }

    /**
     * Removes the stored block-entity data, returning an empty barrel.
     */
    public static ItemStack withoutFluid(ItemStack stack) {
        stack.remove(DataComponents.BLOCK_ENTITY_DATA);
        return stack;
    }

    /**
     * Builds the item component patch used to represent a filled wooden barrel.
     */
    public static DataComponentPatch fluidComponents(FluidStack fluid) {
        if (fluid.isEmpty() || fluid.getAmount() <= 0) {
            throw new IllegalArgumentException("Cannot write an empty fluid stack");
        }

        var encodedFluid = FluidStack.CODEC
                .encodeStart(NbtOps.INSTANCE, fluid)
                .getOrThrow();

        CompoundTag barrelData = new CompoundTag();
        BlockEntity.addEntityType(barrelData, ModBlockEntities.WOODEN_BARREL.get());
        barrelData.put("Fluid", encodedFluid);
        return DataComponentPatch.builder()
                .set(DataComponents.BLOCK_ENTITY_DATA, CustomData.of(barrelData))
                .build();
    }

    public static Optional<FluidStack> read(ItemStack stack) {
        CustomData blockEntityData = stack.get(DataComponents.BLOCK_ENTITY_DATA);
        if (blockEntityData == null) {
            return Optional.empty();
        }

        CompoundTag barrelData = blockEntityData.copyTag();
        ResourceLocation barrelTypeId = BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(ModBlockEntities.WOODEN_BARREL.get());
        if (barrelTypeId == null || !barrelTypeId.toString().equals(barrelData.getString("id"))) {
            return Optional.empty();
        }
        var serializedFluid = barrelData.get("Fluid");
        if (serializedFluid == null) {
            return Optional.empty();
        }
        return FluidStack.CODEC.parse(NbtOps.INSTANCE, serializedFluid).result();
    }
}
