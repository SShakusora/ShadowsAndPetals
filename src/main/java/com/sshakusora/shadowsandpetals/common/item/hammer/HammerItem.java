package com.sshakusora.shadowsandpetals.common.item.hammer;

import com.sshakusora.shadowsandpetals.common.block.RawConcreteBlock;
import com.sshakusora.shadowsandpetals.common.block.rockery.RockeryPlacement;
import com.sshakusora.shadowsandpetals.init.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Changes raw concrete textures, and carves stone into rockeries with a chisel in the off hand.
 */
public final class HammerItem extends Item {
    private static final int MAX_USE_DURATION = 72000;

    public HammerItem(Properties properties) {
        super(properties);
    }

    static Direction preferredFacing(Player player) {
        return player.getDirection().getOpposite();
    }

    private static void cycleRawConcrete(Level level, BlockPos pos, BlockState state) {
        BlockState cycled = state.cycle(RawConcreteBlock.TEXTURE);
        if (level.setBlock(pos, cycled, Block.UPDATE_CLIENTS)) {
            level.playSound(null, pos, SoundEvents.STONE_HIT, SoundSource.BLOCKS, 0.7F,
                    0.75F + cycled.getValue(RawConcreteBlock.TEXTURE).ordinal() * 0.1F);
        }
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player == null || context.getHand() != InteractionHand.MAIN_HAND) {
            return InteractionResult.PASS;
        }
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof RawConcreteBlock) {
            if (!level.isClientSide) {
                cycleRawConcrete(level, pos, state);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        if (!player.getOffhandItem().is(ModItems.CHISEL)) {
            return InteractionResult.PASS;
        }
        RockeryPlacement placement = RockeryPlacement.find(level, pos, preferredFacing(player));
        if (placement == null || !RockeryCarving.mayCarve(level, player, placement)) {
            return InteractionResult.PASS;
        }
        player.startUsingItem(context.getHand());
        if (player instanceof ServerPlayer serverPlayer && player.isUsingItem()) {
            RockeryCarving.start(serverPlayer, placement);
        }
        return InteractionResult.CONSUME;
    }

    @Override
    public void onUseTick(Level level, LivingEntity entity, ItemStack stack, int remainingTicks) {
        if (entity instanceof ServerPlayer player) {
            RockeryCarving.tick(player);
        }
    }

    @Override
    public int getUseDuration(ItemStack stack, LivingEntity entity) {
        return MAX_USE_DURATION;
    }
}
