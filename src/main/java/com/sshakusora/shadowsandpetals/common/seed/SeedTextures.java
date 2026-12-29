package com.sshakusora.shadowsandpetals.common.seed;

import net.minecraft.resources.ResourceLocation;

import java.util.Objects;

/**
 * Derives seed texture locations from item registry names.
 *
 * <p>{@code <namespace>:carrot_seed} resolves to the texture
 * {@code <namespace>:item/seeds/carrot}, i.e.
 * {@code assets/<namespace>/textures/item/seeds/carrot.png}.</p>
 */
public final class SeedTextures {
    private static final String SEED_SUFFIX = "_seed";

    private SeedTextures() {
    }

    public static ResourceLocation textureFor(ResourceLocation seedId) {
        Objects.requireNonNull(seedId, "seedId");
        String path = seedId.getPath();
        String name = path.endsWith(SEED_SUFFIX)
                ? path.substring(0, path.length() - SEED_SUFFIX.length())
                : path;
        if (name.isEmpty()) {
            throw new IllegalArgumentException("Seed path cannot consist only of the '_seed' suffix: " + seedId);
        }
        return ResourceLocation.fromNamespaceAndPath(seedId.getNamespace(), "item/seeds/" + name);
    }
}
