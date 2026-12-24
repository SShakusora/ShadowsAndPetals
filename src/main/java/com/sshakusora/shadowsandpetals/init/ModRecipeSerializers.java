package com.sshakusora.shadowsandpetals.init;

import com.sshakusora.registration.RegistryHub;
import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.recipe.HedgeRecipe;
import com.sshakusora.shadowsandpetals.common.recipe.WindChimeDyeRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ModRecipeSerializers {
    private static final RegistryHub REGISTRIES = ShadowsAndPetals.getRegistries();

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<HedgeRecipe>> HEDGE_CRAFTING =
            REGISTRIES.recipe("hedge_crafting", () -> HedgeRecipe.SERIALIZER).register().serializer();

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<WindChimeDyeRecipe>> WIND_CHIME_DYEING =
            REGISTRIES.recipe("wind_chime_dyeing", () -> WindChimeDyeRecipe.SERIALIZER).register().serializer();

    private ModRecipeSerializers() {
    }

    public static void init() {
    }
}
