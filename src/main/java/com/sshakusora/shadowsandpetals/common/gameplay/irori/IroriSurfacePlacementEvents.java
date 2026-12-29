package com.sshakusora.shadowsandpetals.common.gameplay.irori;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.blockentity.irori.IroriBlockEntity;
import com.sshakusora.shadowsandpetals.init.ModTags;
import net.minecraft.core.BlockPos;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.level.BlockEvent;

@EventBusSubscriber(modid = ShadowsAndPetals.MOD_ID)
public final class IroriSurfacePlacementEvents {
    private IroriSurfacePlacementEvents() {
    }

    @SubscribeEvent
    public static void onBlockPlaced(BlockEvent.EntityPlaceEvent event) {
        if (!event.getPlacedBlock().is(ModTags.Blocks.OCCUPIES_IRORI_GRILL_SURFACE)) {
            return;
        }

        BlockPos placementPos = event.getPos();
        BlockPos cookingPos = placementPos.below();
        if (event.getLevel().getBlockEntity(cookingPos) instanceof IroriBlockEntity irori
                && irori.hasCookingItem(cookingPos)) {
            event.setCanceled(true);
        }
    }
}
