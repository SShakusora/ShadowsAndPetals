package com.sshakusora.shadowsandpetals.common;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FireBlock;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

@EventBusSubscriber(modid = ShadowsAndPetals.MOD_ID)
public final class ModCommonEvents {
    private ModCommonEvents() {
    }

    @SubscribeEvent
    public static void commonSetup(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            FireBlock fire = (FireBlock) Blocks.FIRE;
            ModBlocks.TREE_FAMILIES.forEach(family -> {
                fire.setFlammable(family.leaves().get(), 30, 60);
                family.getLeafDecorations().forEach(block -> fire.setFlammable(block.get(), 30, 60));
            });
            ModBlocks.WOOD_FAMILIES.forEach(family -> {
                family.getLogs().forEach(log -> fire.setFlammable(log.get(), 5, 5));
                fire.setFlammable(family.planks().get(), 5, 20);
                fire.setFlammable(family.slab().get(), 5, 20);
                fire.setFlammable(family.stairs().get(), 5, 20);
                fire.setFlammable(family.fence().get(), 5, 20);
                fire.setFlammable(family.fenceGate().get(), 5, 20);
            });
        });
    }
}
