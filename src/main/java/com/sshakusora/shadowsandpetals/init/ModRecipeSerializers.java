package com.sshakusora.shadowsandpetals.init;

import com.sshakusora.registration.RegistryHub;
import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.recipe.HedgeRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.neoforged.neoforge.registries.DeferredHolder;

public final class ModRecipeSerializers {
    private static final RegistryHub REGISTRIES = ShadowsAndPetals.getRegistries();

    public static final DeferredHolder<RecipeSerializer<?>, RecipeSerializer<HedgeRecipe>> HEDGE_CRAFTING =
            REGISTRIES.<HedgeRecipe>recipe("hedge_crafting", () -> HedgeRecipe.SERIALIZER).register().serializer();

    private ModRecipeSerializers() {
    }

    public static void init() {
    }
}
