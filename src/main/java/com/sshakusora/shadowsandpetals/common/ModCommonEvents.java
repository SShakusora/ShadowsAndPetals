package com.sshakusora.shadowsandpetals.common;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.WoodPostBlock;
import com.sshakusora.shadowsandpetals.common.block.bonsai.BonsaiTreeResolver;
import com.sshakusora.shadowsandpetals.common.entity.SeatEntity;
import com.sshakusora.shadowsandpetals.common.gameplay.excavation.SandExcavationLootPool;
import com.sshakusora.shadowsandpetals.common.item.hammer.RockeryCarving;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.furnace.FurnaceFuelBurnTimeEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.registries.datamaps.DataMapsUpdatedEvent;

@EventBusSubscriber(modid = ShadowsAndPetals.MOD_ID)
public final class ModCommonEvents {
    private ModCommonEvents() {
    }

    @SubscribeEvent
    public static void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            FireBlock fire = (FireBlock) Blocks.FIRE;
            ModBlocks.WOOD_PILLAR_FAMILIES.stream().filter(family -> family.flammable())
                    .forEach(family -> fire.setFlammable(family.pillar().get(), 5, 5));
            fire.setFlammable(ModBlocks.RED_LACQUERED_WOOD_PILLAR.get(), 5, 20);
            ModBlocks.WINDOW_PANE_FAMILIES.stream().filter(family -> family.flammable())
                    .forEach(family -> fire.setFlammable(family.pane().get(), 5, 20));
            fire.setFlammable(ModBlocks.RED_LACQUERED_WINDOW_PANE.get(), 5, 20);
            ModBlocks.VANITY_FAMILIES.stream().filter(family -> family.flammable())
                    .forEach(family -> fire.setFlammable(family.vanity().get(), 5, 20));
            ModBlocks.CASEMENT_WINDOW_FAMILIES.stream().filter(family -> family.flammable())
                    .forEach(family -> fire.setFlammable(family.window().get(), 5, 20));
            ModBlocks.TREE_FAMILIES.forEach(family -> {
                fire.setFlammable(family.leaves().get(), 30, 60);
                family.getLeafDecorations().forEach(block -> fire.setFlammable(block.get(), 30, 60));
            });
            ModBlocks.WOOD_FAMILIES.forEach(family -> {
                family.getLogs().forEach(log -> fire.setFlammable(log.get(), 5, 5));
                family.getPosts().forEach(post -> fire.setFlammable(post.get(), 5, 5));
                fire.setFlammable(family.planks().get(), 5, 20);
                fire.setFlammable(family.slab().get(), 5, 20);
                fire.setFlammable(family.stairs().get(), 5, 20);
                fire.setFlammable(family.fence().get(), 5, 20);
                fire.setFlammable(family.fenceGate().get(), 5, 20);
            });
            ModBlocks.BALE_FAMILIES.forEach(family ->
                    family.getBlocks().forEach(block -> fire.setFlammable(block.get(), 60, 20)));
        });
    }

    @SubscribeEvent
    public static void fuelBurnTime(FurnaceFuelBurnTimeEvent event) {
        if (event.getItemStack().getItem() instanceof BlockItem pillarItem
                && (pillarItem.getBlock() == ModBlocks.RED_LACQUERED_WOOD_PILLAR.get()
                || ModBlocks.WOOD_PILLAR_FAMILIES.stream().anyMatch(family ->
                family.flammable() && family.pillar().get() == pillarItem.getBlock()))) {
            event.setBurnTime(300);
        }
        if (event.getItemStack().getItem() instanceof BlockItem item && item.getBlock() instanceof WoodPostBlock) {
            event.setBurnTime(100);
        }
    }

    @SubscribeEvent
    public static void onDataMapsUpdated(DataMapsUpdatedEvent event) {
        BonsaiTreeResolver.onDataMapsUpdated(event);
        SandExcavationLootPool.onDataMapsUpdated(event);
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        RockeryCarving.removeEndedSessions();
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        RockeryCarving.clearSessions();
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity().getVehicle() instanceof SeatEntity seat) {
            // This event precedes PlayerList.save: persist a safe standing position.
            event.getEntity().stopRiding();
            if (seat.getPassengers().isEmpty()) {
                seat.discard();
            }
        }
    }
}
