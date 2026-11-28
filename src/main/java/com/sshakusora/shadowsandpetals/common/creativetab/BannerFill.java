package com.sshakusora.shadowsandpetals.common.creativetab;

import com.google.gson.JsonObject;
import net.minecraft.util.GsonHelper;

import java.util.Locale;

/**
 * Colors use ARGB, independently of the small background behind the title.
 */
public record BannerFill(Type type, int topColor, int bottomColor) {
    public static final BannerFill NONE = new BannerFill(Type.NONE, 0, 0);
    public static final BannerFill DEFAULT = new BannerFill(Type.GRADIENT, 0xFF61C3C7, 0xFFB8FFE0);

    public static BannerFill parse(JsonObject json) {
        return switch (GsonHelper.getAsString(json, "type")) {
            case "none" -> NONE;
            case "solid" -> {
                int color = color(json, "color");
                yield new BannerFill(Type.SOLID, color, color);
            }
            case "gradient" -> new BannerFill(Type.GRADIENT,
                    color(json, "top_color"), color(json, "bottom_color"));
            default -> throw new IllegalArgumentException("fill.type must be none, solid or gradient");
        };
    }

    public JsonObject toJson() {
        JsonObject json = new JsonObject();
        json.addProperty("type", type.name().toLowerCase(Locale.ROOT));
        switch (type) {
            case NONE -> {
            }
            case SOLID -> json.addProperty("color", CreativeTabSection.colorString(topColor));
            case GRADIENT -> {
                json.addProperty("top_color", CreativeTabSection.colorString(topColor));
                json.addProperty("bottom_color", CreativeTabSection.colorString(bottomColor));
            }
        }
        return json;
    }

    private static int color(JsonObject json, String key) {
        // Required fields must fail during reload rather than silently becoming transparent.
        GsonHelper.getAsString(json, key);
        return CreativeTabSection.parseColor(json, key, 0);
    }

    public enum Type {
        NONE, SOLID, GRADIENT
    }
}
