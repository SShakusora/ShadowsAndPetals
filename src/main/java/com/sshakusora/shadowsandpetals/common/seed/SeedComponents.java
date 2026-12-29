package com.sshakusora.shadowsandpetals.common.seed;

import com.sshakusora.shadowsandpetals.common.seed.planting.PlantingInterceptor;

import java.util.List;

/**
 * Built-in component keys understood by {@link SeedBuilder} and {@link SeedDefinition}.
 *
 * <p>Additional component keys can be created with {@link SeedComponentType#create(String)}
 * and attached through {@link SeedBuilder#with(SeedComponentType, Object)}. Custom
 * {@link PlantingInterceptor}s can read them from the planting context.</p>
 */
public final class SeedComponents {
    public static final SeedComponentType<CropComponent> CROP =
            SeedComponentType.create("crop");
    public static final SeedComponentType<SoilRequirement> SOIL =
            SeedComponentType.create("soil");
    public static final SeedComponentType<Boolean> AQUATIC =
            SeedComponentType.create("aquatic");
    public static final SeedComponentType<List<PlantingInterceptor>> INTERCEPTORS =
            SeedComponentType.create("interceptors");

    private SeedComponents() {
    }
}
