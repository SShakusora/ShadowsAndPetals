package com.sshakusora.shadowsandpetals.data.client.model;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.windchime.WindChimeBlock;
import com.sshakusora.shadowsandpetals.common.block.windchime.WindChimeColors;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.DyeColor;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;

public final class WindChimeModels {
    private WindChimeModels() {
    }

    public static void generate(BlockStateProvider provider, WindChimeBlock block) {
        for (DyeColor color : DyeColor.values()) {
            ResourceLocation ribbon = texture("ribbon", color);
            ResourceLocation vane = texture("vane", color);
            var body = provider.models().withExistingParent(path("body", color), parent("block"))
                    .texture("2", ribbon)
                    .texture("particle", ResourceLocation.withDefaultNamespace("block/glass"));
            provider.models().withExistingParent(path("main_ribbon", color), parent("main_ribbon"))
                    .texture("2", ribbon)
                    .texture("particle", ribbon);
            provider.models().withExistingParent(path("vane", color), parent("vane"))
                    .texture("windchime0", vane)
                    .texture("particle", vane);
            // Placed chimes are drawn by their renderer; the block model only supplies particles.
            if (color == WindChimeColors.DEFAULT_COLOR) {
                provider.simpleBlock(block, body);
            }
        }
    }

    private static String path(String part, DyeColor color) {
        return "block/wind_chime/" + part + "_" + color.getName();
    }

    private static ResourceLocation parent(String part) {
        return ShadowsAndPetals.asResource("block/wind_chime/" + part);
    }

    private static ResourceLocation texture(String part, DyeColor color) {
        return ShadowsAndPetals.asResource("block/wind_chime/" + part + "/" + color.getName());
    }
}
