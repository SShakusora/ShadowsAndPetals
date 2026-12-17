package com.sshakusora.shadowsandpetals.compat.jei;

import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.hedge.HedgeContents;
import com.sshakusora.shadowsandpetals.common.recipe.BoxRecipe;
import com.sshakusora.shadowsandpetals.common.recipe.HedgeRecipe;
import com.sshakusora.shadowsandpetals.common.util.BoxContents;
import com.sshakusora.shadowsandpetals.init.ModBlocks;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.ingredients.subtypes.IIngredientSubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.ISubtypeInterpreter;
import mezz.jei.api.ingredients.subtypes.UidContext;
import mezz.jei.api.registration.ISubtypeRegistration;
import mezz.jei.api.registration.IVanillaCategoryExtensionRegistration;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

@JeiPlugin
@SuppressWarnings("removal")
public final class ShadowsAndPetalsJeiPlugin implements IModPlugin {
    @Override
    public ResourceLocation getPluginUid() {
        return ShadowsAndPetals.asResource("jei");
    }

    @Override
    public void registerItemSubtypes(ISubtypeRegistration registration) {
        registration.registerSubtypeInterpreter(ModBlocks.BOX.get().asItem(), BoxContentSubtypeInterpreter.INSTANCE);
        IIngredientSubtypeInterpreter<ItemStack> subtype = (stack, context) -> {
            HedgeContents.Materials materials = HedgeContents.get(stack);
            return materials.leavesBlockId() + ":" + materials.trunkBlockId();
        };
        registration.registerSubtypeInterpreter(ModBlocks.HEDGE.get().asItem(), subtype);
        registration.registerSubtypeInterpreter(ModBlocks.TALL_HEDGE.get().asItem(), subtype);
    }

    private enum BoxContentSubtypeInterpreter implements ISubtypeInterpreter<ItemStack> {
        INSTANCE;

        @Nullable
        @Override
        public Object getSubtypeData(ItemStack stack, UidContext context) {
            String content = BoxContents.contentId(stack);
            String topContent = BoxContents.topContentId(stack);
            if (content == null && topContent == null) {
                return null;
            }
            return (content != null ? content : "") + '|' + (topContent != null ? topContent : "");
        }

        @SuppressWarnings("deprecation")
        @Override
        public String getLegacyStringSubtypeInfo(ItemStack stack, UidContext context) {
            Object data = getSubtypeData(stack, context);
            return data == null ? "" : data.toString();
        }
    }

    @Override
    public void registerVanillaCategoryExtensions(IVanillaCategoryExtensionRegistration registration) {
        registration.getCraftingCategory().addExtension(BoxRecipe.class, BoxRecipeExtension.INSTANCE);
        registration.getCraftingCategory().addExtension(HedgeRecipe.class, HedgeRecipeExtension.INSTANCE);
    }
}
