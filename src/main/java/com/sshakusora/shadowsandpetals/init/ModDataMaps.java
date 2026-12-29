package com.sshakusora.shadowsandpetals.init;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.datamap.BonsaiTree;
import com.sshakusora.shadowsandpetals.common.datamap.SandExcavationDropData;
import com.sshakusora.shadowsandpetals.common.datamap.ShishiOdoshiFluidProperties;
import com.sshakusora.shadowsandpetals.common.datamap.ShishiOdoshiSource;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.registries.datamaps.DataMapType;
import net.neoforged.neoforge.registries.datamaps.RegisterDataMapTypesEvent;

public final class ModDataMaps {
    public static final DataMapType<Block, ShishiOdoshiSource> SHISHI_ODOSHI_SOURCES = DataMapType
            .builder(ShadowsAndPetals.asResource("shishi_odoshi_sources"), Registries.BLOCK, ShishiOdoshiSource.CODEC)
            .synced(ShishiOdoshiSource.CODEC, true)
            .build();
    public static final DataMapType<Fluid, ShishiOdoshiFluidProperties> SHISHI_ODOSHI_FLUIDS = DataMapType
            .builder(ShadowsAndPetals.asResource("shishi_odoshi_fluids"), Registries.FLUID, ShishiOdoshiFluidProperties.CODEC)
            .synced(ShishiOdoshiFluidProperties.CODEC, true)
            .build();
    public static final DataMapType<Block, BonsaiTree> BONSAI_TREES = DataMapType
            .builder(ShadowsAndPetals.asResource("bonsai_trees"), Registries.BLOCK, BonsaiTree.CODEC)
            .build();
    public static final DataMapType<Item, SandExcavationDropData> SAND_EXCAVATION_DROPS = DataMapType
            .builder(ShadowsAndPetals.asResource("sand_excavation_drops"), Registries.ITEM, SandExcavationDropData.CODEC)
            .build();

    private ModDataMaps() {
    }

    public static void register(RegisterDataMapTypesEvent event) {
        event.register(SHISHI_ODOSHI_SOURCES);
        event.register(SHISHI_ODOSHI_FLUIDS);
        event.register(BONSAI_TREES);
        event.register(SAND_EXCAVATION_DROPS);
    }
}
