package com.sshakusora.shadowsandpetals.compat.jade;

import com.sshakusora.shadowsandpetals.common.block.irori.IroriBlock;
import com.sshakusora.shadowsandpetals.common.block.lamp.RecessedLampCompositeBlock;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import net.minecraft.world.level.block.Block;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin
public final class ShadowsAndPetalsJadePlugin implements IWailaPlugin {
    @Override
    public void register(IWailaCommonRegistration registration) {
        registration.registerBlockDataProvider(RockeryCarvingProgress.INSTANCE, Block.class);
        registration.registerBlockDataProvider(SandExcavationCooldownServerDataProvider.INSTANCE, Block.class);
        registration.registerBlockDataProvider(IroriBurnTimeServerDataProvider.INSTANCE, IroriBlock.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.usePickedResult(ModBlocks.HEDGE.get());
        registration.usePickedResult(ModBlocks.TALL_HEDGE.get());
        registration.usePickedResult(ModBlocks.ROCKERY.get());
        registration.registerBlockComponent(new RecessedLampHarvestComponentProvider(registration),
                RecessedLampCompositeBlock.class);
        registration.registerBlockComponent(SandExcavationCooldownComponentProvider.INSTANCE, Block.class);
        registration.registerBlockComponent(IroriBurnTimeComponentProvider.INSTANCE, IroriBlock.class);
        registration.addTooltipCollectedCallback(RockeryCarvingProgress::onTooltipCollected);
    }
}
