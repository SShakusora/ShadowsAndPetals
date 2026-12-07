package com.sshakusora.shadowsandpetals.common.creativetab;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.mojang.serialization.JsonOps;
import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.world.level.ItemLike;

import javax.annotation.Nullable;
import java.util.*;

public record CreativeTabSection(ResourceLocation id, ResourceLocation tab, int priority, Component title,
                                 BannerFill fill, List<ResourceLocation> frames, int frameTime, boolean animateOnHover,
                                 int color, int secondaryColor, int background, @Nullable Integer shadowColor,
                                 Set<ResourceLocation> items) {
    public CreativeTabSection {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(tab, "tab");
        Objects.requireNonNull(title, "title");
        frames = List.copyOf(frames);
        items.forEach(item -> Objects.requireNonNull(item, "item"));
        items = Collections.unmodifiableSet(new LinkedHashSet<>(items));
        Objects.requireNonNull(fill, "fill");
        if (frameTime < 1) {
            throw new IllegalArgumentException("A banner needs a positive frame_time");
        }
    }

    public static CreativeTabSection fallback(ResourceLocation tab) {
        return new CreativeTabSection(ShadowsAndPetals.asResource("other"), tab, Integer.MAX_VALUE,
                Component.translatable("shadowsandpetals.creative_tab.other"),
                BannerFill.DEFAULT, List.of(), 1, false,
                0xFFFFE8F3, 0xFFCFA9DD, 0xAA201A2B, null, Set.of());
    }

    public static CreativeTabSection parse(ResourceLocation id, JsonElement element) {
        JsonObject json = element.getAsJsonObject();
        ResourceLocation tab = ResourceLocation.parse(GsonHelper.getAsString(json, "tab"));
        Component title = ComponentSerialization.CODEC.parse(JsonOps.INSTANCE, json.get("title"))
                .getOrThrow(message -> new IllegalArgumentException("Invalid title: " + message));
        List<ResourceLocation> frames = new ArrayList<>();
        if (json.has("frames")) {
            GsonHelper.getAsJsonArray(json, "frames").forEach(frame -> frames.add(ResourceLocation.parse(frame.getAsString())));
            if (frames.isEmpty()) {
                throw new IllegalArgumentException("frames must not be empty; omit it for a fill-only banner");
            }
        } else if (json.has("sprite")) {
            frames.add(ResourceLocation.parse(GsonHelper.getAsString(json, "sprite")));
        }
        BannerFill fill = json.has("fill") ? BannerFill.parse(GsonHelper.getAsJsonObject(json, "fill"))
                : frames.isEmpty() ? BannerFill.DEFAULT : BannerFill.NONE;
        Set<ResourceLocation> items = new LinkedHashSet<>();
        GsonHelper.getAsJsonArray(json, "items").forEach(item -> items.add(ResourceLocation.parse(item.getAsString())));
        int color = parseColor(json, "color", 0xFFFFE8F3);
        return new CreativeTabSection(id, tab, GsonHelper.getAsInt(json, "priority", 0), title, fill, frames,
                GsonHelper.getAsInt(json, "frame_time", 3),
                GsonHelper.getAsBoolean(json, "only_animate_on_hover", false), color,
                parseColor(json, "secondary_color", color), parseColor(json, "background", 0xAA201A2B),
                json.has("shadow_color") ? parseColor(json, "shadow_color", 0) : null, items);
    }

    static int parseColor(JsonObject json, String key, int fallback) {
        if (!json.has(key)) {
            return fallback;
        }
        String value = GsonHelper.getAsString(json, key);
        if (!value.matches("#[0-9a-fA-F]{8}")) {
            throw new IllegalArgumentException(key + " must use #AARRGGBB");
        }
        return (int) Long.parseLong(value.substring(1), 16);
    }

    public static Builder builder() {
        return new Builder();
    }

    static String colorString(int color) {
        return String.format(Locale.ROOT, "#%08X", color);
    }

    public JsonObject toJson() {
        JsonObject json = new JsonObject();
        json.addProperty("tab", tab.toString());
        json.addProperty("priority", priority);
        json.add("title", ComponentSerialization.CODEC.encodeStart(JsonOps.INSTANCE, title)
                .getOrThrow(message -> new IllegalArgumentException("Invalid title: " + message)));
        // Preserve explicit no-fill instead of falling back to the default solid color.
        json.add("fill", fill.toJson());
        if (frames.size() == 1) {
            json.addProperty("sprite", frames.getFirst().toString());
        } else if (!frames.isEmpty()) {
            JsonArray array = new JsonArray();
            frames.forEach(frame -> array.add(frame.toString()));
            json.add("frames", array);
        }
        json.addProperty("frame_time", frameTime);
        json.addProperty("only_animate_on_hover", animateOnHover);
        json.addProperty("color", colorString(color));
        json.addProperty("secondary_color", colorString(secondaryColor));
        json.addProperty("background", colorString(background));
        if (shadowColor != null) {
            json.addProperty("shadow_color", colorString(shadowColor));
        }
        JsonArray array = new JsonArray();
        items.forEach(item -> array.add(item.toString()));
        json.add("items", array);
        return json;
    }

    public static final class Builder {
        private final Set<ResourceLocation> items = new LinkedHashSet<>();
        private ResourceLocation id;
        private ResourceLocation tab;
        private Component title;
        private int priority;
        private ResourceLocation sprite;
        private List<ResourceLocation> frames;
        private BannerFill fill;
        private int frameTime = 3;
        private boolean onlyAnimateOnHover;
        private int color = 0xFFFFE8F3;
        private Integer secondaryColor;
        private int background = 0xAA201A2B;
        private Integer shadowColor;

        private Builder() {
        }

        public Builder id(ResourceLocation id) {
            this.id = Objects.requireNonNull(id, "id");
            return this;
        }

        public Builder tab(ResourceLocation tab) {
            this.tab = Objects.requireNonNull(tab, "tab");
            return this;
        }

        public Builder priority(int priority) {
            this.priority = priority;
            return this;
        }

        public Builder title(Component title) {
            this.title = Objects.requireNonNull(title, "title").copy();
            return this;
        }

        public Builder sprite(ResourceLocation sprite) {
            if (frames != null) {
                throw new IllegalStateException("sprite and frames are mutually exclusive");
            }
            this.sprite = Objects.requireNonNull(sprite, "sprite");
            return this;
        }

        public Builder frames(ResourceLocation... frames) {
            if (sprite != null) {
                throw new IllegalStateException("sprite and frames are mutually exclusive");
            }
            if (frames.length == 0) {
                throw new IllegalArgumentException("frames must not be empty; use a fill-only banner instead");
            }
            this.frames = List.of(frames);
            return this;
        }

        /**
         * Explicitly disables filling, including the default color for banners without imagery.
         */
        public Builder noFill() {
            fill = BannerFill.NONE;
            return this;
        }

        /**
         * With no sprite or frames, this produces a fill-only banner.
         */
        public Builder solidFill(int color) {
            fill = new BannerFill(BannerFill.Type.SOLID, color, color);
            return this;
        }

        /**
         * A fill may also be combined with a sprite or animated frames.
         */
        public Builder gradientFill(int topColor, int bottomColor) {
            fill = new BannerFill(BannerFill.Type.GRADIENT, topColor, bottomColor);
            return this;
        }

        public Builder frameTime(int frameTime) {
            if (frameTime < 1) {
                throw new IllegalArgumentException("frame_time must be positive");
            }
            this.frameTime = frameTime;
            return this;
        }

        public Builder onlyAnimateOnHover(boolean onlyAnimateOnHover) {
            this.onlyAnimateOnHover = onlyAnimateOnHover;
            return this;
        }

        public Builder color(int color) {
            this.color = color;
            return this;
        }

        public Builder secondaryColor(int secondaryColor) {
            this.secondaryColor = secondaryColor;
            return this;
        }

        public Builder background(int background) {
            this.background = background;
            return this;
        }

        /**
         * Uses an explicit shadow color instead of vanilla's darkened text color.
         */
        public Builder shadowColor(int shadowColor) {
            this.shadowColor = shadowColor;
            return this;
        }

        public Builder items(ItemLike... items) {
            for (ItemLike item : items) {
                ResourceLocation id = BuiltInRegistries.ITEM.getResourceKey(item.asItem())
                        .orElseThrow(() -> new IllegalArgumentException("Cannot generate an unregistered item"))
                        .location();
                this.items.add(id);
            }
            return this;
        }

        /**
         * Allows resource IDs for items that are not available as Java objects.
         */
        public Builder itemIds(ResourceLocation... items) {
            for (ResourceLocation item : items) {
                this.items.add(Objects.requireNonNull(item, "item"));
            }
            return this;
        }

        public CreativeTabSection build() {
            Objects.requireNonNull(id, "A section needs an id");
            Objects.requireNonNull(tab, "A section needs a tab");
            Objects.requireNonNull(title, "A section needs a title");
            List<ResourceLocation> resolvedFrames;
            if (frames != null) {
                resolvedFrames = frames;
            } else if (sprite != null) {
                resolvedFrames = List.of(sprite);
            } else {
                resolvedFrames = List.of();
            }
            BannerFill resolvedFill = fill != null ? fill
                    : resolvedFrames.isEmpty() ? BannerFill.DEFAULT : BannerFill.NONE;
            return new CreativeTabSection(id, tab, priority, title.copy(),
                    resolvedFill, resolvedFrames, frameTime, onlyAnimateOnHover,
                    color, secondaryColor == null ? color : secondaryColor, background, shadowColor, items);
        }
    }
}
