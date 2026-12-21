package com.sshakusora.shadowsandpetals.init;

import com.sshakusora.registration.RegistryHub;
import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.recipe.BoxRecipe;
import com.sshakusora.shadowsandpetals.common.recipe.HedgeRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ModRecipeSerializers {
    private static final RegistryHub REGISTRIES = ShadowsAndPetals.getRegistries();

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<BoxRecipe>> BOX_CRAFTING =
            REGISTRIES.recipe("box_crafting", () -> BoxRecipe.SERIALIZER).register().serializer();

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<HedgeRecipe>> HEDGE_CRAFTING =
            REGISTRIES.recipe("hedge_crafting", () -> HedgeRecipe.SERIALIZER).register().serializer();

    private ModRecipeSerializers() {
    }

    public static void init() {
    }
}
