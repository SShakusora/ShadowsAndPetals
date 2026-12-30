package com.sshakusora.shadowsandpetals.compat.jei;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.hedge.HedgeContents;
import com.sshakusora.shadowsandpetals.common.block.rockery.RockeryDimensions;
import com.sshakusora.shadowsandpetals.common.block.windchime.WindChimeColors;
import com.sshakusora.shadowsandpetals.common.item.RockeryBlockItem;
import com.sshakusora.shadowsandpetals.common.item.barrel.WoodenBarrelItemFluid;
import com.sshakusora.shadowsandpetals.common.recipe.HedgeRecipe;
import com.sshakusora.shadowsandpetals.common.recipe.WindChimeDyeRecipe;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import com.sshakusora.shadowsandpetals.init.ModItems;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.ingredients.subtypes.IIngredientSubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.registration.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

@JeiPlugin
@SuppressWarnings("removal")
public final class ShadowsAndPetalsJeiPlugin implements IModPlugin {
    @Override
    public ResourceLocation getPluginUid() {
        return ShadowsAndPetals.asResource("jei");
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        IIngredientSubtypeInterpreter<ItemStack> subtype = (stack, context) -> {
            HedgeContents.Materials materials = HedgeContents.get(stack);
            return materials.leavesBlockId() + ":" + materials.trunkBlockId();
        };
        registration.registerSubtypeInterpreter(ModBlocks.HEDGE.get().asItem(), subtype);
        registration.registerSubtypeInterpreter(ModBlocks.TALL_HEDGE.get().asItem(), subtype);
        registration.registerSubtypeInterpreter(ModBlocks.ROCKERY.get().asItem(),
                (stack, context) -> RockeryBlockItem.getSize(stack).suffix());
        registration.registerSubtypeInterpreter(ModBlocks.WIND_CHIME.get().asItem(), (stack, context) -> {
            WindChimeColors colors = WindChimeColors.fromStack(stack);
            return colors.ribbon().getName() + ":" + colors.vane().getName();
        });
        registration.registerSubtypeInterpreter(ModBlocks.WOODEN_BARREL.get().asItem(), (stack, context) -> {
            if (context == UidContext.Recipe) {
                return IIngredientSubtypeInterpreter.NONE;
            }
            return WoodenBarrelItemFluid.read(stack)
                    .map(fluid -> BuiltInRegistries.FLUID.getKey(fluid.getFluid()).toString())
                    .orElse("empty");
        });
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(new RockeryCarvingCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(RockeryCarvingCategory.TYPE, RockeryDimensions.ALL);
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addRecipeCatalysts(RockeryCarvingCategory.TYPE, ModItems.HAMMER.get(), ModItems.CHISEL.get());
    }

    @Override
    public void registerVanillaCategoryExtensions(IVanillaCategoryExtensionRegistration registration) {
        registration.getCraftingCategory().addExtension(HedgeRecipe.class, HedgeRecipeExtension.INSTANCE);
        registration.getCraftingCategory().addExtension(WindChimeDyeRecipe.class, WindChimeDyeRecipeExtension.INSTANCE);
    }
}
