package com.sshakusora.shadowsandpetals.common.seed;

import com.sshakusora.registration.RegistryHub;
import com.sshakusora.registration.datagen.DatagenRegistries;
import com.sshakusora.shadowsandpetals.common.seed.planting.PlantingInterceptor;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredItem;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

/**
 * Fluent, component-oriented builder for seed items.
 *
 * <p>A registered seed gets its item, auto-derived seed texture model, language fallback
 * and planting interceptor chain from the components attached here. Example:</p>
 *
 * <pre>{@code
 * ModItems.seedBuilder("carrot_seed")
 *         .crop(Blocks.CARROTS)
 *         .soil(Blocks.FARMLAND)
 *         .register();
 * }</pre>
 */
public final class SeedBuilder {
    private final RegistryHub registries;
    private final DatagenRegistries datagen;
    private final String name;
    private final ResourceLocation id;
    private final Map<SeedComponentType<?>, Object> components = new LinkedHashMap<>();
    private UnaryOperator<Item.Properties> properties = UnaryOperator.identity();
    private boolean registered;

    public SeedBuilder(RegistryHub registries, DatagenRegistries datagen, String name) {
        this.registries = Objects.requireNonNull(registries, "registries");
        this.datagen = Objects.requireNonNull(datagen, "datagen");
        Objects.requireNonNull(name, "name");
        if (name.isBlank()) {
            throw new IllegalArgumentException("seed name cannot be blank");
        }
        this.name = name;
        this.id = registries.context().id(name);
    }

    public SeedBuilder crop(Block block) {
        Objects.requireNonNull(block, "block");
        return crop(() -> block);
    }

    public SeedBuilder crop(Supplier<? extends Block> block) {
        return with(SeedComponents.CROP, new CropComponent(block));
    }

    public SeedBuilder soil(Block... blocks) {
        return soil(SoilRequirement.blocks(blocks));
    }

    public SeedBuilder soil(TagKey<Block> tag) {
        return soil(SoilRequirement.tag(tag));
    }

    public SeedBuilder soil(SoilRequirement requirement) {
        Objects.requireNonNull(requirement, "requirement");
        SoilRequirement combined = getComponent(SeedComponents.SOIL)
                .map(existing -> existing.or(requirement))
                .orElse(requirement);
        return with(SeedComponents.SOIL, combined);
    }

    public SeedBuilder aquatic() {
        return with(SeedComponents.AQUATIC, Boolean.TRUE);
    }

    /**
     * Attaches a custom component. Custom interceptors can read it through
     * {@link SeedDefinition#get(SeedComponentType)}.
     */
    public <T> SeedBuilder with(SeedComponentType<T> type, T value) {
        ensureUnregistered();
        Objects.requireNonNull(type, "type");
        Objects.requireNonNull(value, "value");
        components.put(type, value);
        return this;
    }

    /**
     * Appends a custom planting rule after the component-derived rules.
     */
    public SeedBuilder interceptor(PlantingInterceptor interceptor) {
        ensureUnregistered();
        Objects.requireNonNull(interceptor, "interceptor");
        List<PlantingInterceptor> rules = new ArrayList<>(
                getComponent(SeedComponents.INTERCEPTORS).orElseGet(List::of));
        rules.add(interceptor);
        components.put(SeedComponents.INTERCEPTORS, List.copyOf(rules));
        return this;
    }

    public SeedBuilder properties(UnaryOperator<Item.Properties> configurator) {
        ensureUnregistered();
        this.properties = Objects.requireNonNull(configurator, "configurator");
        return this;
    }

    public DeferredItem<SeedItem> register() {
        ensureUnregistered();
        if (!components.containsKey(SeedComponents.CROP)) {
            throw new IllegalStateException("Seed " + name + " must declare a crop block before registration");
        }
        SeedDefinition definition = new SeedDefinition(id, components);
        DeferredItem<SeedItem> item = registries.<SeedItem>item(name, props -> new SeedItem(props, definition))
                .properties(properties)
                .register();
        datagen.itemModels().add(item, provider -> provider
                .withExistingParent(item.getId().getPath(), "item/generated")
                .texture("layer0", SeedTextures.textureFor(item.getId())));
        datagen.languages().addFallback("item." + id.getNamespace() + "." + id.getPath(), id.getPath());
        registered = true;
        return item;
    }

    private <T> Optional<T> getComponent(SeedComponentType<T> type) {
        return Optional.ofNullable(type.cast(components.get(type)));
    }

    private void ensureUnregistered() {
        if (registered) {
            throw new IllegalStateException("Seed " + name + " has already been registered");
        }
    }
}
