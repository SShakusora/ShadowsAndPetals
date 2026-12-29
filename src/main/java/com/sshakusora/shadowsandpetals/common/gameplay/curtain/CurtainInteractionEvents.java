package com.sshakusora.shadowsandpetals.common.gameplay.curtain;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.curtain.AbstractCurtainBlock;
import net.minecraft.world.InteractionResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * Keeps an in-flight curtain transition from being re-triggered or bypassed
 * by an item interaction.
 */
@EventBusSubscriber(modid = ShadowsAndPetals.MOD_ID)
public final class CurtainInteractionEvents {
    private CurtainInteractionEvents() {
    }

    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        if (!AbstractCurtainBlock.isAnimating(
                event.getLevel(), event.getPos(), event.getLevel().getBlockState(event.getPos()))) {
            return;
        }
        event.setCancellationResult(InteractionResult.CONSUME);
        event.setCanceled(true);
    }
}
