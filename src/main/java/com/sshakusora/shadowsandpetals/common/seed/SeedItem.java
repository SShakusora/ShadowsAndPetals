package com.sshakusora.shadowsandpetals.common.seed;

import com.sshakusora.shadowsandpetals.common.seed.planting.PlantingContext;
import com.sshakusora.shadowsandpetals.common.seed.planting.PlantingInterceptors;
import com.sshakusora.shadowsandpetals.common.seed.planting.PlantingResult;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

import java.util.Objects;

/**
 * Seed item backed by a component-defined {@link SeedDefinition}.
 *
 * <p>Planting succeeds only when the seed's interceptor chain allows the attempt.
 * Normal seeds plant above the clicked support block; aquatic seeds are planted
 * into a water source block, either by using the seed on the block below the
 * water or directly on a water source.</p>
 */
public final class SeedItem extends Item {
    private final SeedDefinition definition;

    public SeedItem(Item.Properties properties, SeedDefinition definition) {
        super(properties);
        this.definition = Objects.requireNonNull(definition, "definition");
    }

    public SeedDefinition definition() {
        return definition;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        return plant(context);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!definition.isAquatic()) {
            return InteractionResultHolder.pass(stack);
        }

        BlockHitResult hit = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        if (hit.getType() != HitResult.Type.BLOCK) {
            return InteractionResultHolder.pass(stack);
        }
        BlockPos waterPos = hit.getBlockPos();
        FluidState fluid = level.getFluidState(waterPos);
        if (!PlantingInterceptors.isWaterSource(fluid)) {
            return InteractionResultHolder.pass(stack);
        }

        BlockHitResult waterHit = new BlockHitResult(
                hit.getLocation(), Direction.UP, waterPos, false);
        InteractionResult result = plant(new UseOnContext(level, player, hand, stack, waterHit));
        return new InteractionResultHolder<>(result, stack);
    }

    private InteractionResult plant(UseOnContext context) {
        Level level = context.getLevel();
        PlantingContext plantingContext = PlantingContext.create(definition, context);
        PlantingResult result = definition.plantingChain().proceed(plantingContext);
        if (result != PlantingResult.ALLOW) {
            return InteractionResult.FAIL;
        }

        BlockPos targetPos = plantingContext.targetPos();
        BlockState cropState = plantingContext.cropState();
        if (!level.setBlock(targetPos, cropState, 11)) {
            return InteractionResult.FAIL;
        }

        Player player = context.getPlayer();
        ItemStack stack = context.getItemInHand();
        BlockState placedState = level.getBlockState(targetPos);
        if (placedState.is(cropState.getBlock())) {
            placedState.getBlock().setPlacedBy(level, targetPos, placedState, player, stack);
            if (player instanceof ServerPlayer serverPlayer) {
                CriteriaTriggers.PLACED_BLOCK.trigger(serverPlayer, targetPos, stack);
            }
        }

        SoundType soundType = placedState.getSoundType(level, targetPos, player);
        level.playSound(player, targetPos, soundType.getPlaceSound(), SoundSource.BLOCKS,
                (soundType.getVolume() + 1.0F) / 2.0F, soundType.getPitch() * 0.8F);
        level.gameEvent(GameEvent.BLOCK_PLACE, targetPos, GameEvent.Context.of(player, placedState));
        stack.consume(1, player);
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
