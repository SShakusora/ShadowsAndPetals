package com.sshakusora.shadowsandpetals.common.seed.planting;

import com.sshakusora.shadowsandpetals.common.seed.SeedDefinition;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

/**
 * Immutable snapshot of one planting attempt.
 *
 * <p>{@code targetPos} is where the crop block will be placed and {@code supportPos}
 * is the block directly below it. For normal crops the support is soil; for aquatic
 * crops the target is a water source block and the support is the solid block beneath it.</p>
 */
public record PlantingContext(
        SeedDefinition seed,
        UseOnContext useOnContext,
        BlockPlaceContext placeContext,
        BlockPos targetPos,
        BlockPos supportPos,
        BlockState targetState,
        FluidState targetFluid,
        BlockState supportState,
        FluidState supportFluid,
        BlockState cropState
) {
    public static PlantingContext create(SeedDefinition seed, UseOnContext context) {
        Objects.requireNonNull(seed, "seed");
        Objects.requireNonNull(context, "context");
        BlockPlaceContext placeContext = new BlockPlaceContext(context);
        BlockPos targetPos = placeContext.getClickedPos();
        BlockPos supportPos = targetPos.below();
        Level level = context.getLevel();
        Block cropBlock = seed.crop().get();
        BlockState cropState = cropBlock.getStateForPlacement(placeContext);
        if (cropState == null) {
            cropState = cropBlock.defaultBlockState();
        }
        return new PlantingContext(
                seed,
                context,
                placeContext,
                targetPos,
                supportPos,
                level.getBlockState(targetPos),
                level.getFluidState(targetPos),
                level.getBlockState(supportPos),
                level.getFluidState(supportPos),
                cropState
        );
    }

    public Level level() {
        return useOnContext.getLevel();
    }

    public @Nullable Player player() {
        return useOnContext.getPlayer();
    }

    public InteractionHand hand() {
        return useOnContext.getHand();
    }

    public ItemStack stack() {
        return useOnContext.getItemInHand();
    }

    public BlockPos clickedPos() {
        return useOnContext.getClickedPos();
    }

    public boolean isClientSide() {
        return level().isClientSide;
    }
}
