package com.sshakusora.shadowsandpetals.data.client;

import com.google.common.hash.Hashing;
import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;

/**
 * Crops the base and isolated item sprites; connected sheets are used directly without padding.
 */
public final class RawConcreteTextureProvider implements DataProvider {
    private final PackOutput.PathProvider paths;
    private final ExistingFileHelper files;

    public RawConcreteTextureProvider(PackOutput output, ExistingFileHelper files) {
        paths = output.createPathProvider(PackOutput.Target.RESOURCE_PACK, "textures");
        this.files = files;
        track("block/raw_concrete/base");
        track("item/isolated_raw_concrete");
    }

    static BufferedImage firstTile(BufferedImage source) {
        int size = tileSize(source);
        BufferedImage result = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
        result.setRGB(0, 0, size, size, source.getRGB(0, 0, size, size, null, 0, size), 0, size);
        return result;
    }

    private static int tileSize(BufferedImage image) {
        if (image.getWidth() != image.getHeight() || image.getWidth() % 8 != 0) {
            throw new IllegalArgumentException("Raw concrete sheets must be square with a size divisible by 8");
        }
        return image.getWidth() / 8;
    }

    private void track(String path) {
        files.trackGenerated(ShadowsAndPetals.asResource(path), PackType.CLIENT_RESOURCES, ".png", "textures");
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        return CompletableFuture.runAsync(() -> {
            try {
                crop(cache, "connected", "block/raw_concrete/base");
                crop(cache, "connected_dense_hole", "item/isolated_raw_concrete");
            } catch (IOException e) {
                throw new CompletionException(e);
            }
        });
    }

    private void crop(CachedOutput cache, String source, String target) throws IOException {
        ResourceLocation id = ShadowsAndPetals.asResource("block/raw_concrete/" + source);
        BufferedImage image;
        try (var input = files.getResource(id, PackType.CLIENT_RESOURCES, ".png", "textures").open()) {
            image = ImageIO.read(input);
        }
        if (image == null) {
            throw new IOException("Unsupported raw concrete texture: " + id);
        }
        write(cache, ShadowsAndPetals.asResource(target), firstTile(image));
    }

    private void write(CachedOutput cache, ResourceLocation id, BufferedImage image) throws IOException {
        var output = new ByteArrayOutputStream();
        ImageIO.write(image, "png", output);
        byte[] bytes = output.toByteArray();
        cache.writeIfNeeded(paths.file(id, "png"), bytes, Hashing.sha256().hashBytes(bytes));
    }

    @Override
    public String getName() {
        return "Shadows and Petals raw concrete textures";
    }
}
