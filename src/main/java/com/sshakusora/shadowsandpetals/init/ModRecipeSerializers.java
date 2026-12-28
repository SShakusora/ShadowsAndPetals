package com.sshakusora.shadowsandpetals.init;

import com.sshakusora.registration.RegistryHub;
import com.sshakusora.registration.builder.RecipeBuilder;
import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.recipe.HedgeRecipe;
import com.sshakusora.shadowsandpetals.common.recipe.WindChimeDyeRecipe;
import com.sshakusora.shadowsandpetals.common.recipe.teapot.TeapotRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ModRecipeSerializers {
    private static final RegistryHub REGISTRIES = ShadowsAndPetals.getRegistries();

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<HedgeRecipe>> HEDGE_CRAFTING =
            REGISTRIES.recipe("hedge_crafting", () -> HedgeRecipe.SERIALIZER).register().serializer();

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<WindChimeDyeRecipe>> WIND_CHIME_DYEING =
            REGISTRIES.recipe("wind_chime_dyeing", () -> WindChimeDyeRecipe.SERIALIZER).register().serializer();

    private static final RecipeBuilder.RegisteredRecipe<TeapotRecipe> TEAPOT_BREWING_RECIPE =
            REGISTRIES.recipe("teapot_brewing", () -> TeapotRecipe.SERIALIZER).type().register();

    public static final DeferredHolder<RecipeType<?>, RecipeType<TeapotRecipe>> TEAPOT_BREWING_TYPE =
            TEAPOT_BREWING_RECIPE.type().orElseThrow();

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<TeapotRecipe>> TEAPOT_BREWING_SERIALIZER =
            TEAPOT_BREWING_RECIPE.serializer();

    private ModRecipeSerializers() {
    }

    public static void init() {
    }
}
