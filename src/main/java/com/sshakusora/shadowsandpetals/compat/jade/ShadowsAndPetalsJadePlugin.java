package com.sshakusora.shadowsandpetals.compat.jade;

import com.sshakusora.shadowsandpetals.common.block.lamp.RecessedLampCompositeBlock;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin
public final class ShadowsAndPetalsJadePlugin implements IWailaPlugin {
    @Override
    public void registerClient(IWailaClientRegistration registration) {
        registration.usePickedResult(ModBlocks.HEDGE.get());
        registration.usePickedResult(ModBlocks.TALL_HEDGE.get());
        registration.registerBlockComponent(new RecessedLampHarvestComponentProvider(registration),
                RecessedLampCompositeBlock.class);
    }
}
