package com.sshakusora.shadowsandpetals.common.seed;

import com.sshakusora.shadowsandpetals.common.seed.planting.PlantingChain;
import com.sshakusora.shadowsandpetals.common.seed.planting.PlantingInterceptor;
import com.sshakusora.shadowsandpetals.common.seed.planting.PlantingInterceptors;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/**
 * Immutable seed entity describing its components and resulting planting chain.
 */
public final class SeedDefinition {
    private final ResourceLocation id;
    private final Map<SeedComponentType<?>, Object> components;
    private final PlantingChain plantingChain;

    SeedDefinition(ResourceLocation id, Map<SeedComponentType<?>, Object> components) {
        this.id = Objects.requireNonNull(id, "id");
        Objects.requireNonNull(components, "components");
        if (!components.containsKey(SeedComponents.CROP)) {
            throw new IllegalStateException("Seed " + id + " must declare a crop block");
        }
        Map<SeedComponentType<?>, Object> copy = new LinkedHashMap<>();
        components.forEach((type, value) -> {
            Objects.requireNonNull(type, "component type");
            Objects.requireNonNull(value, "component value for " + type);
            copy.put(type, value);
        });
        this.components = Collections.unmodifiableMap(copy);
        this.plantingChain = PlantingChain.of(buildInterceptors());
    }

    private List<PlantingInterceptor> buildInterceptors() {
        List<PlantingInterceptor> rules = new ArrayList<>();
        rules.add(PlantingInterceptors.placement());
        if (isAquatic()) {
            rules.add(PlantingInterceptors.waterSource());
        }
        get(SeedComponents.SOIL).ifPresent(soil -> rules.add(PlantingInterceptors.soil(soil)));
        get(SeedComponents.INTERCEPTORS).ifPresent(rules::addAll);
        return rules;
    }

    public ResourceLocation id() {
        return id;
    }

    public Map<SeedComponentType<?>, Object> components() {
        return components;
    }

    public <T> Optional<T> get(SeedComponentType<T> type) {
        Objects.requireNonNull(type, "type");
        return Optional.ofNullable(type.cast(components.get(type)));
    }

    public <T> T require(SeedComponentType<T> type) {
        Objects.requireNonNull(type, "type");
        return get(type).orElseThrow(() ->
                new IllegalStateException("Seed " + id + " is missing component '" + type + "'"));
    }

    public boolean has(SeedComponentType<?> type) {
        Objects.requireNonNull(type, "type");
        return components.containsKey(type);
    }

    public CropComponent crop() {
        return require(SeedComponents.CROP);
    }

    public boolean isAquatic() {
        return get(SeedComponents.AQUATIC).orElse(false);
    }

    public PlantingChain plantingChain() {
        return plantingChain;
    }
}
