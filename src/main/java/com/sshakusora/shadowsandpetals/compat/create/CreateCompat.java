package com.sshakusora.shadowsandpetals.compat.create;

import com.simibubi.create.content.decoration.copycat.CopycatBlockEntity;
import com.sshakusora.shadowsandpetals.common.block.RawConcreteBlock;
import com.sshakusora.shadowsandpetals.init.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.TriState;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

public final class CreateCompat {
    private CreateCompat() {
    }

    public static void init() {
        NeoForge.EVENT_BUS.addListener(CreateCompat::onRightClickBlock);
    }

    private static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (event.getHand() != InteractionHand.MAIN_HAND
                || !event.getItemStack().is(ModItems.HAMMER)
                || event.getUseBlock() == TriState.FALSE) {
            return;
        }
        Player player = event.getEntity();
        if (player.isSpectator() || player.isSecondaryUseActive()) {
            return;
        }
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        if (!(level.getBlockEntity(pos) instanceof CopycatBlockEntity copycat)) {
            return;
        }
        BlockState material = copycat.getMaterial();
        if (!(material.getBlock() instanceof RawConcreteBlock)) {
            return;
        }
        if (!level.isClientSide) {
            BlockState cycled = material.cycle(RawConcreteBlock.TEXTURE);
            copycat.setMaterial(cycled);
            level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, level.getBlockState(pos)));
            RawConcreteBlock.playCycleSound(level, pos, cycled.getValue(RawConcreteBlock.TEXTURE));
        }
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
        event.setCanceled(true);
    }
}
