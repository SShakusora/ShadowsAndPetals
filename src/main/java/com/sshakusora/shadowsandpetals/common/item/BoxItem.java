package com.sshakusora.shadowsandpetals.common.item;

import com.sshakusora.shadowsandpetals.client.model.box.BoxItemClientExtensions;
import com.sshakusora.shadowsandpetals.common.block.box.BoxContents;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/**
 * Block item whose display name reflects the content stored on the stack.
 */
public class BoxItem extends BlockItem {
    public BoxItem(Block block, Properties properties) {
        super(block, properties);
    }

    @Override
    public Component getName(ItemStack stack) {
        RegistryAccess registries = nameRegistries();
        ItemStack bottom = BoxContents.firstContentStack(stack, false, registries);
        ItemStack top = BoxContents.isDoubleBox(stack) ? BoxContents.firstContentStack(stack, true, registries) : null;

        if (bottom != null && top != null) {
            return Component.translatable(
                    "item.shadowsandpetals.box.double_name",
                    bottom.getHoverName(),
                    top.getHoverName()
            );
        }

        ItemStack content = bottom != null ? bottom : top;
        if (content == null) {
            return super.getName(stack);
        }

        return Component.translatable(
                "item.shadowsandpetals.box.content_name",
                content.getHoverName()
        );
    }

    private static RegistryAccess nameRegistries() {
        MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
        if (server != null) {
            return server.registryAccess();
        }
        if (FMLEnvironment.dist.isClient()) {
            RegistryAccess client = BoxItemClientExtensions.levelRegistries();
            if (client != null) {
                return client;
            }
        }
        return RegistryAccess.fromRegistryOfRegistries(BuiltInRegistries.REGISTRY);
    }
}
