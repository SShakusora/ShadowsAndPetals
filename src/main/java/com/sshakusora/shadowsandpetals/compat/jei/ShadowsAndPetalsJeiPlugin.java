package com.sshakusora.shadowsandpetals.compat.jei;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.hedge.HedgeContents;
import com.sshakusora.shadowsandpetals.common.recipe.BoxRecipe;
import com.sshakusora.shadowsandpetals.common.recipe.HedgeRecipe;
import com.sshakusora.shadowsandpetals.compat.jei.box.BoxContentSubtypeInterpreter;
import com.sshakusora.shadowsandpetals.compat.jei.box.BoxRecipeExtension;
import com.sshakusora.shadowsandpetals.compat.jei.box.BoxRecipeManagerPlugin;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.registration.IAdvancedRegistration;
import mezz.jei.api.registration.ISubtypeRegistration;
import mezz.jei.api.registration.IVanillaCategoryExtensionRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

@JeiPlugin
public final class ShadowsAndPetalsJeiPlugin implements IModPlugin {
    @Override
    public ResourceLocation getPluginUid() {
        return ShadowsAndPetals.asResource("jei");
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        registration.registerSubtypeInterpreter(ModBlocks.BOX.get().asItem(), BoxContentSubtypeInterpreter.INSTANCE);
        ISubtypeInterpreter<ItemStack> subtype = new ISubtypeInterpreter<>() {
            @Override
            public Object getSubtypeData(ItemStack stack, UidContext context) {
                HedgeContents.Materials materials = HedgeContents.get(stack);
                return materials.leavesBlockId() + ":" + materials.trunkBlockId();
            }

            @Override
            public String getLegacyStringSubtypeInfo(ItemStack stack, UidContext context) {
                return getSubtypeData(stack, context).toString();
            }
        };
        registration.registerSubtypeInterpreter(ModBlocks.HEDGE.get().asItem(), subtype);
        registration.registerSubtypeInterpreter(ModBlocks.TALL_HEDGE.get().asItem(), subtype);
    }

    @Override
    public void registerVanillaCategoryExtensions(IVanillaCategoryExtensionRegistration registration) {
        registration.getCraftingCategory().addExtension(BoxRecipe.class, BoxRecipeExtension.INSTANCE);
        registration.getCraftingCategory().addExtension(HedgeRecipe.class, HedgeRecipeExtension.INSTANCE);
    }

    @Override
    public void registerAdvanced(IAdvancedRegistration registration) {
        registration.addRecipeManagerPlugin(BoxRecipeManagerPlugin.INSTANCE);
    }
}
