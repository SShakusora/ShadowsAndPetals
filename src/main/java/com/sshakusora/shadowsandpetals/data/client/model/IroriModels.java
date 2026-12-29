package com.sshakusora.shadowsandpetals.data.client.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.irori.IroriBlock;
import com.sshakusora.shadowsandpetals.common.block.irori.IroriGrillBlock;
import com.sshakusora.shadowsandpetals.common.block.irori.IroriGrillPart;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.resources.Resource;
import net.neoforged.neoforge.client.model.generators.*;

import java.io.IOException;
import java.io.Reader;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.Map;

public final class IroriModels {
    private static final double GRILL_Y_OFFSET = -6.0D;
    private static final double EPSILON = 1.0E-6D;

    private IroriModels() {
    }

    public static void generateIrori(BlockStateProvider provider, IroriBlock block) {
        provider.getVariantBuilder(block).forAllStates(state -> {
            boolean north = state.getValue(IroriBlock.NORTH);
            boolean east = state.getValue(IroriBlock.EAST);
            boolean south = state.getValue(IroriBlock.SOUTH);
            boolean west = state.getValue(IroriBlock.WEST);
            int edges = (north ? 0 : 1) + (east ? 0 : 1) + (south ? 0 : 1) + (west ? 0 : 1);
            String modelName = switch (edges) {
                case 0 -> "center";
                case 1 -> "single_edge";
                case 2 -> north == south || east == west ? "double_edge" : "corner";
                case 3 -> "end";
                case 4 -> "block";
                default -> throw new IllegalStateException("Unexpected irori edge count: " + edges);
            };
            ModelFile model = provider.models().getExistingFile(
                    ShadowsAndPetals.asResource("block/irori/" + modelName));
            return ConfiguredModel.builder()
                    .modelFile(model)
                    .rotationY(iroriRotation(!north, !east, !south, !west, edges))
                    .build();
        });
        provider.itemModels().withExistingParent(
                BuiltInRegistries.BLOCK.getKey(block).getPath(),
                ShadowsAndPetals.asResource("block/irori/block")
        );
    }

    public static void generateIroriGrill(BlockStateProvider provider, IroriGrillBlock block) {
        Map<IroriGrillPart, ModelFile> grillPartModels = generateGrillPartModels(provider.models());
        provider.getVariantBuilder(block).forAllStatesExcept(state -> {
            IroriGrillPart part = state.getValue(IroriGrillBlock.GRILL_PART);
            return ConfiguredModel.builder()
                    .modelFile(grillPartModels.get(part))
                    .rotationY(part == IroriGrillPart.STRIP_WEST || part == IroriGrillPart.STRIP_EAST ? 90 : 0)
                    .build();
        }, IroriGrillBlock.WATERLOGGED);
    }

    private static Map<IroriGrillPart, ModelFile> generateGrillPartModels(BlockModelProvider models) {
        Map<IroriGrillPart, ModelFile> output = new EnumMap<>(IroriGrillPart.class);
        Map<String, JsonObject> sourceCache = new LinkedHashMap<>();
        for (IroriGrillPart part : IroriGrillPart.values()) {
            String sourceName = grillSourceName(part);
            JsonObject source = sourceCache.computeIfAbsent(sourceName, name -> readGrillSource(models, name));
            IroriGrillPart geometryPart = grillGeometryPart(part);
            output.put(part, buildGrillPartModel(models, source, part, geometryPart));
        }
        return Map.copyOf(output);
    }

    private static ModelFile buildGrillPartModel(
            BlockModelProvider models,
            JsonObject source,
            IroriGrillPart targetPart,
            IroriGrillPart geometryPart
    ) {
        BlockModelBuilder builder = models.getBuilder("block/grill/part/" + targetPart.modelName()).ao(false);
        if (source.has("textures") && source.get("textures").isJsonObject()) {
            for (Map.Entry<String, JsonElement> texture : source.getAsJsonObject("textures").entrySet()) {
                builder.texture(texture.getKey(), texture.getValue().getAsString());
            }
        }
        for (JsonElement elementValue : source.getAsJsonArray("elements")) {
            addClippedGrillElement(builder, elementValue.getAsJsonObject(), geometryPart);
        }
        return builder;
    }

    private static void addClippedGrillElement(
            BlockModelBuilder builder,
            JsonObject source,
            IroriGrillPart part
    ) {
        double[] from = vector(source.getAsJsonArray("from"));
        double[] to = vector(source.getAsJsonArray("to"));
        double x0 = from[0];
        double x1 = to[0];
        double z0 = from[2];
        double z1 = to[2];

        double layoutOffsetX = usesTwoWideLayout(part) ? 8.0D : 0.0D;
        double layoutOffsetZ = usesTwoDeepLayout(part) ? 8.0D : 0.0D;
        x0 += layoutOffsetX;
        x1 += layoutOffsetX;
        z0 += layoutOffsetZ;
        z1 += layoutOffsetZ;

        double tileMinX = part.offsetX() * 16.0D;
        double tileMaxX = tileMinX + 16.0D;
        double tileMinZ = part.offsetZ() * 16.0D;
        double tileMaxZ = tileMinZ + 16.0D;
        double clippedX0 = Math.max(x0, tileMinX);
        double clippedX1 = Math.min(x1, tileMaxX);
        double clippedZ0 = Math.max(z0, tileMinZ);
        double clippedZ1 = Math.min(z1, tileMaxZ);
        if (clippedX0 >= clippedX1 - EPSILON || clippedZ0 >= clippedZ1 - EPSILON) {
            return;
        }

        double clippedY0 = from[1];
        double clippedY1 = to[1];

        BlockModelBuilder.ElementBuilder elementBuilder = builder.element()
                .from(
                        (float) clean(clippedX0 - tileMinX),
                        (float) clean(clippedY0 + GRILL_Y_OFFSET),
                        (float) clean(clippedZ0 - tileMinZ)
                )
                .to(
                        (float) clean(clippedX1 - tileMinX),
                        (float) clean(clippedY1 + GRILL_Y_OFFSET),
                        (float) clean(clippedZ1 - tileMinZ)
                );
        if (source.has("shade") && !source.get("shade").getAsBoolean()) {
            elementBuilder.shade(false);
        }

        if (!source.has("faces")) {
            return;
        }
        JsonObject sourceFaces = source.getAsJsonObject("faces");
        for (Map.Entry<String, JsonElement> faceEntry : sourceFaces.entrySet()) {
            String originalFace = faceEntry.getKey();
            if (!shouldKeepFace(
                    originalFace,
                    from,
                    to,
                    x0,
                    x1,
                    z0,
                    z1,
                    clippedX0,
                    clippedX1,
                    clippedZ0,
                    clippedZ1,
                    clippedY0,
                    clippedY1
            )) {
                continue;
            }
            Direction direction = Direction.byName(originalFace);
            if (direction == null) {
                throw grillFailure("unknown face direction: " + originalFace);
            }
            JsonObject face = faceEntry.getValue().getAsJsonObject();
            BlockModelBuilder.ElementBuilder.FaceBuilder faceBuilder = elementBuilder.face(direction);
            if (face.has("texture")) {
                faceBuilder.texture(face.get("texture").getAsString());
            }
            if (face.has("uv")) {
                double[] uv = clippedUv(
                        face.getAsJsonArray("uv"),
                        originalFace,
                        false,
                        from,
                        to,
                        x0,
                        x1,
                        z0,
                        z1,
                        clippedX0,
                        clippedX1,
                        clippedZ0,
                        clippedZ1,
                        clippedY0,
                        clippedY1
                );
                faceBuilder.uvs((float) uv[0], (float) uv[1], (float) uv[2], (float) uv[3]);
            }
            if (face.has("rotation")) {
                faceBuilder.rotation(faceRotation(face.get("rotation").getAsInt()));
            }
            if (face.has("cullface")) {
                String cullfaceName = face.get("cullface").getAsString();
                Direction cullface = Direction.byName(cullfaceName);
                if (cullface == null) {
                    throw grillFailure("unknown cullface direction: " + cullfaceName);
                }
                faceBuilder.cullface(cullface);
            }
            if (face.has("tintindex")) {
                faceBuilder.tintindex(face.get("tintindex").getAsInt());
            }
        }
    }

    /**
     * The old BER rotated the depth-oriented 1x2 mesh for an east/west strip.
     * Keep that rotation in the baked block-model state so Minecraft also
     * rotates the face winding and UVs. West is the old south tile and east
     * is the old north tile after a clockwise quarter-turn.
     */
    private static IroriGrillPart grillGeometryPart(IroriGrillPart part) {
        return switch (part) {
            case STRIP_WEST -> IroriGrillPart.STRIP_SOUTH;
            case STRIP_EAST -> IroriGrillPart.STRIP_NORTH;
            default -> part;
        };
    }

    private static String grillSourceName(IroriGrillPart part) {
        return switch (part) {
            case SINGLE -> "1_1";
            case STRIP_NORTH, STRIP_SOUTH, STRIP_WEST, STRIP_EAST -> "1_2";
            case QUAD_NORTH_WEST, QUAD_NORTH_EAST, QUAD_SOUTH_WEST, QUAD_SOUTH_EAST -> "2_2";
        };
    }

    private static JsonObject readGrillSource(BlockModelProvider models, String name) {
        ResourceLocation location = ShadowsAndPetals.asResource("block/grill/" + name);
        try {
            Resource resource = models.existingFileHelper.getResource(
                    location,
                    PackType.CLIENT_RESOURCES,
                    ".json",
                    "models"
            );
            try (Reader reader = resource.openAsReader()) {
                JsonElement parsed = JsonParser.parseReader(reader);
                if (!parsed.isJsonObject()) {
                    throw grillFailure("source is not an object: " + location);
                }
                JsonObject source = parsed.getAsJsonObject();
                validateGrillSource(source, location);
                return source;
            }
        } catch (IOException | RuntimeException exception) {
            if (exception instanceof IllegalStateException illegalStateException
                    && illegalStateException.getMessage() != null
                    && illegalStateException.getMessage().startsWith("irori grill asset compiler:")) {
                throw illegalStateException;
            }
            throw grillFailure("failed to read source: " + location + " (" + exception.getMessage() + ")");
        }
    }

    private static void validateGrillSource(JsonObject source, ResourceLocation location) {
        if (!source.has("elements") || !source.get("elements").isJsonArray()) {
            throw grillFailure("missing elements array: " + location);
        }
        for (JsonElement elementValue : source.getAsJsonArray("elements")) {
            JsonObject element = elementValue.getAsJsonObject();
            if (!element.has("from") || !element.has("to")) {
                throw grillFailure("element is missing from/to: " + location);
            }
            if (element.has("rotation") && hasNonZeroRotation(element.getAsJsonObject("rotation"))) {
                throw grillFailure("rotated source elements are not supported: " + location);
            }
        }
    }

    private static boolean hasNonZeroRotation(JsonObject rotation) {
        if (rotation.has("angle") && Math.abs(rotation.get("angle").getAsDouble()) > EPSILON) {
            return true;
        }
        return number(rotation, "x") != 0.0D
                || number(rotation, "y") != 0.0D
                || number(rotation, "z") != 0.0D;
    }

    private static ModelBuilder.FaceRotation faceRotation(int degrees) {
        return switch (degrees) {
            case 0 -> ModelBuilder.FaceRotation.ZERO;
            case 90 -> ModelBuilder.FaceRotation.CLOCKWISE_90;
            case 180 -> ModelBuilder.FaceRotation.UPSIDE_DOWN;
            case 270 -> ModelBuilder.FaceRotation.COUNTERCLOCKWISE_90;
            default -> throw grillFailure("unsupported face rotation: " + degrees);
        };
    }

    private static boolean shouldKeepFace(
            String face,
            double[] sourceFrom,
            double[] sourceTo,
            double x0,
            double x1,
            double z0,
            double z1,
            double clippedX0,
            double clippedX1,
            double clippedZ0,
            double clippedZ1,
            double clippedY0,
            double clippedY1
    ) {
        return switch (face) {
            case "up" -> nearlyEqual(sourceTo[1], clippedY1);
            case "down" -> nearlyEqual(sourceFrom[1], clippedY0);
            case "north" -> nearlyEqual(z0, clippedZ0) || nearlyEqual(z0, clippedZ1);
            case "south" -> nearlyEqual(z1, clippedZ0) || nearlyEqual(z1, clippedZ1);
            case "west" -> nearlyEqual(x0, clippedX0) || nearlyEqual(x0, clippedX1);
            case "east" -> nearlyEqual(x1, clippedX0) || nearlyEqual(x1, clippedX1);
            default -> true;
        };
    }

    private static double[] clippedUv(
            JsonArray sourceUv,
            String originalFace,
            boolean rotate,
            double[] sourceFrom,
            double[] sourceTo,
            double x0,
            double x1,
            double z0,
            double z1,
            double clippedX0,
            double clippedX1,
            double clippedZ0,
            double clippedZ1,
            double clippedY0,
            double clippedY1
    ) {
        double uAxisMin;
        double uAxisMax;
        double uClipMin;
        double uClipMax;
        double vAxisMin;
        double vAxisMax;
        double vClipMin;
        double vClipMax;

        if ("up".equals(originalFace) || "down".equals(originalFace)) {
            if (rotate) {
                uAxisMin = z0;
                uAxisMax = z1;
                uClipMin = clippedZ0;
                uClipMax = clippedZ1;
                vAxisMin = x0;
                vAxisMax = x1;
                vClipMin = clippedX0;
                vClipMax = clippedX1;
            } else {
                uAxisMin = x0;
                uAxisMax = x1;
                uClipMin = clippedX0;
                uClipMax = clippedX1;
                vAxisMin = z0;
                vAxisMax = z1;
                vClipMin = clippedZ0;
                vClipMax = clippedZ1;
            }
        } else if ("north".equals(originalFace) || "south".equals(originalFace)) {
            uAxisMin = rotate ? z0 : x0;
            uAxisMax = rotate ? z1 : x1;
            uClipMin = rotate ? clippedZ0 : clippedX0;
            uClipMax = rotate ? clippedZ1 : clippedX1;
            vAxisMin = sourceFrom[1];
            vAxisMax = sourceTo[1];
            vClipMin = clippedY0;
            vClipMax = clippedY1;
        } else {
            uAxisMin = rotate ? x0 : z0;
            uAxisMax = rotate ? x1 : z1;
            uClipMin = rotate ? clippedX0 : clippedZ0;
            uClipMax = rotate ? clippedX1 : clippedZ1;
            vAxisMin = sourceFrom[1];
            vAxisMax = sourceTo[1];
            vClipMin = clippedY0;
            vClipMax = clippedY1;
        }

        double u0 = sourceUv.get(0).getAsDouble();
        double v0 = sourceUv.get(1).getAsDouble();
        double u1 = sourceUv.get(2).getAsDouble();
        double v1 = sourceUv.get(3).getAsDouble();
        double uFraction0 = fraction(uClipMin, uAxisMin, uAxisMax);
        double uFraction1 = fraction(uClipMax, uAxisMin, uAxisMax);
        double vFraction0 = fraction(vClipMin, vAxisMin, vAxisMax);
        double vFraction1 = fraction(vClipMax, vAxisMin, vAxisMax);

        return new double[]{
                clean(u0 + (u1 - u0) * uFraction0),
                clean(v0 + (v1 - v0) * vFraction0),
                clean(u0 + (u1 - u0) * uFraction1),
                clean(v0 + (v1 - v0) * vFraction1)
        };
    }

    private static double fraction(double value, double min, double max) {
        if (Math.abs(max - min) < EPSILON) {
            return 0.0D;
        }
        return Math.max(0.0D, Math.min(1.0D, (value - min) / (max - min)));
    }

    private static boolean usesTwoWideLayout(IroriGrillPart part) {
        return part == IroriGrillPart.STRIP_WEST
                || part == IroriGrillPart.STRIP_EAST
                || part.name().startsWith("QUAD_");
    }

    private static boolean usesTwoDeepLayout(IroriGrillPart part) {
        return part == IroriGrillPart.STRIP_NORTH
                || part == IroriGrillPart.STRIP_SOUTH
                || part.name().startsWith("QUAD_");
    }

    private static double[] vector(JsonArray array) {
        return new double[]{array.get(0).getAsDouble(), array.get(1).getAsDouble(), array.get(2).getAsDouble()};
    }

    private static double clean(double value) {
        return Math.abs(value - Math.rint(value)) < EPSILON ? Math.rint(value) : value;
    }

    private static double number(JsonObject object, String key) {
        return object.has(key) ? object.get(key).getAsDouble() : 0.0D;
    }

    private static boolean nearlyEqual(double first, double second) {
        return Math.abs(first - second) < EPSILON;
    }

    private static IllegalStateException grillFailure(String message) {
        return new IllegalStateException("irori grill asset compiler: " + message);
    }

    private static int iroriRotation(boolean north, boolean east, boolean south, boolean west, int edges) {
        return switch (edges) {
            case 0, 4 -> 0;
            case 1 -> east ? 0 : south ? 90 : west ? 180 : 270;
            case 2 -> {
                if (east && west) yield 0;
                if (north && south) yield 90;
                if (north && east) yield 0;
                if (east && south) yield 90;
                if (south && west) yield 180;
                yield 270;
            }
            case 3 -> !south ? 0 : !west ? 90 : !north ? 180 : 270;
            default -> throw new IllegalStateException("Unexpected irori edge count: " + edges);
        };
    }
}
