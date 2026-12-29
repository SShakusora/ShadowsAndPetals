package com.sshakusora.shadowsandpetals.common.seed;

import java.util.Objects;

/**
 * Typed identity for one component attached to a {@link SeedDefinition}.
 *
 * <p>Seed behavior is assembled from these components instead of a class hierarchy:
 * a seed is an entity made of data components, and planting interceptors are systems
 * that read those components when needed.</p>
 */
public final class SeedComponentType<T> {
    private final String name;

    private SeedComponentType(String name) {
        this.name = requireName(name);
    }

    public static <T> SeedComponentType<T> create(String name) {
        return new SeedComponentType<>(name);
    }

    public String name() {
        return name;
    }

    @SuppressWarnings("unchecked")
    T cast(Object value) {
        return (T) value;
    }

    @Override
    public String toString() {
        return name;
    }

    private static String requireName(String name) {
        Objects.requireNonNull(name, "name");
        if (name.isBlank()) {
            throw new IllegalArgumentException("component name cannot be blank");
        }
        return name;
    }
}
