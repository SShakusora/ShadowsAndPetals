package com.sshakusora.shadowsandpetals.client.model.curtain;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.mojang.math.Transformation;
import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.curtain.AbstractCurtainBlock;
import com.sshakusora.shadowsandpetals.common.block.curtain.CurtainKinematics;
import com.sshakusora.shadowsandpetals.common.block.curtain.CurtainSide;
import com.sshakusora.shadowsandpetals.common.block.curtain.LargeCurtainBlock;
import net.minecraft.client.renderer.block.model.*;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.*;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.neoforged.neoforge.client.RenderTypeGroup;
import net.neoforged.neoforge.client.model.IQuadTransformer;
import net.neoforged.neoforge.client.model.QuadTransformers;
import net.neoforged.neoforge.client.model.geometry.IGeometryBakingContext;
import net.neoforged.neoforge.client.model.geometry.IGeometryLoader;
import net.neoforged.neoforge.client.model.geometry.IUnbakedGeometry;
import org.joml.Matrix4f;

import java.util.*;
import java.util.function.Function;

/**
 * Custom NeoForge geometry loader that bakes all 16 curtain colors, static closed/open
 * cell meshes, item models, and BER bone rigs directly from the 7 authored Blockbench
 * JSON models—eliminating the DataGen JSON compiler and runtime sprite remapping.
 */
public final class CurtainGeometryLoader implements IGeometryLoader<CurtainGeometryLoader.CurtainGeometry> {
    public static final ResourceLocation ID = ShadowsAndPetals.asResource("curtain");
    public static final CurtainGeometryLoader INSTANCE = new CurtainGeometryLoader();

    private static final ResourceLocation WHITE_TEXTURE = ShadowsAndPetals.asResource("block/curtain/white");
    private static final ResourceLocation LONG_RIGHT_UPPER = ShadowsAndPetals.asResource("block/long_curtain/right/upper");
    private static final ResourceLocation LONG_LEFT_UPPER = ShadowsAndPetals.asResource("block/long_curtain/left/upper");
    private static final ResourceLocation LONG_RIGHT_LOWER = ShadowsAndPetals.asResource("block/long_curtain/right/lower");
    private static final ResourceLocation LONG_LEFT_LOWER = ShadowsAndPetals.asResource("block/long_curtain/left/lower");
    private static final ResourceLocation LONG_ITEM = ShadowsAndPetals.asResource("block/long_curtain/item");
    private static final ResourceLocation LARGE_RIGHT = ShadowsAndPetals.asResource("block/large_curtain/right/model");
    private static final ResourceLocation LARGE_LEFT = ShadowsAndPetals.asResource("block/large_curtain/left/model");

    private static final float PIXELS_PER_BLOCK = 16.0F;
    private static final float CURTAIN_ITEM_DZ = -6.0F / PIXELS_PER_BLOCK;
    private static final float CLIP_EPSILON = 1.0E-5F;
    private static final int VERTEX_COUNT = 4;

    private CurtainGeometryLoader() {
    }

    @Override
    public CurtainGeometry read(JsonObject json, JsonDeserializationContext context) throws JsonParseException {
        String sizeName = GsonHelper.getAsString(json, "size");
        AbstractCurtainBlock.Size size = AbstractCurtainBlock.Size.byName(sizeName);
        if (size == null) {
            throw new JsonParseException("Unknown curtain size: " + sizeName);
        }
        String colorName = GsonHelper.getAsString(json, "color");
        DyeColor color = DyeColor.byName(colorName, null);
        if (color == null) {
            throw new JsonParseException("Unknown curtain color: " + colorName);
        }
        boolean item = GsonHelper.getAsBoolean(json, "item", false);
        return new CurtainGeometry(size, color, item);
    }

    private static BlockModel requireBlockModel(ModelBaker baker, ResourceLocation location) {
        UnbakedModel unbaked = baker.getModel(location);
        if (!(unbaked instanceof BlockModel blockModel)) {
            throw new IllegalStateException("Expected BlockModel at " + location);
        }
        return blockModel;
    }

    private static List<BakedQuad> bakeElement(
            BlockModel source,
            BlockElement element,
            Function<Material, TextureAtlasSprite> spriteGetter,
            TextureAtlasSprite fabricSprite
    ) {
        List<BakedQuad> quads = new ArrayList<>(element.faces.size());
        for (Map.Entry<Direction, BlockElementFace> entry : element.faces.entrySet()) {
            BlockElementFace face = entry.getValue();
            Material material = source.getMaterial(face.texture());
            TextureAtlasSprite sprite = WHITE_TEXTURE.equals(material.texture())
                    ? fabricSprite
                    : spriteGetter.apply(material);
            quads.add(BlockModel.bakeFace(element, face, sprite, entry.getKey(), BlockModelRotation.X0_Y0));
        }
        return quads;
    }

    private static List<BakedQuad> bakeAllElements(
            BlockModel source,
            Function<Material, TextureAtlasSprite> spriteGetter,
            TextureAtlasSprite fabricSprite
    ) {
        List<BakedQuad> quads = new ArrayList<>();
        for (BlockElement element : source.getElements()) {
            quads.addAll(bakeElement(source, element, spriteGetter, fabricSprite));
        }
        return quads;
    }

    private static Transformation panelOpenTransform(CurtainKinematics.PanelSpec panel, boolean rotateFabric) {
        float tx = (float) (panel.openTx() / PIXELS_PER_BLOCK);
        Matrix4f matrix = new Matrix4f().translate(tx, 0.0F, 0.0F);
        if (rotateFabric && panel.openRy() != 0.0D) {
            float px = (float) (panel.pivotX() / PIXELS_PER_BLOCK);
            float py = (float) (panel.pivotY() / PIXELS_PER_BLOCK);
            float pz = (float) (panel.pivotZ() / PIXELS_PER_BLOCK);
            matrix.translate(px, py, pz)
                    .rotateY((float) Math.toRadians(panel.openRy()))
                    .translate(-px, -py, -pz);
        }
        return new Transformation(matrix);
    }

    private static Transformation facingTransform(Direction facing) {
        int yRot = switch (facing) {
            case EAST -> 90;
            case SOUTH -> 180;
            case WEST -> 270;
            default -> 0;
        };
        if (yRot == 0) {
            return Transformation.identity();
        }
        return new Transformation(new Matrix4f()
                .translate(0.5F, 0.5F, 0.5F)
                .rotateY((float) Math.toRadians(-yRot))
                .translate(-0.5F, -0.5F, -0.5F));
    }

    private static List<BakedQuad> transformQuads(List<BakedQuad> quads, Transformation transform) {
        if (quads.isEmpty() || transform.isIdentity()) {
            return quads;
        }
        IQuadTransformer transformer = QuadTransformers.applying(transform);
        List<BakedQuad> result = new ArrayList<>(quads.size());
        for (BakedQuad quad : quads) {
            BakedQuad copy = transformer.process(quad);
            Direction facing = FaceBakery.calculateFacing(copy.getVertices());
            result.add(new BakedQuad(
                    copy.getVertices(), copy.getTintIndex(), facing,
                    copy.getSprite(), copy.isShade(), copy.hasAmbientOcclusion()));
        }
        return result;
    }

    private static void storeAllFacings(
            Map<CurtainBakedModel.SectionKey, List<BakedQuad>> sections,
            CurtainSide side,
            boolean open,
            DoubleBlockHalf half,
            LargeCurtainBlock.Column column,
            List<BakedQuad> northQuads
    ) {
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            List<BakedQuad> rotated = transformQuads(northQuads, facingTransform(facing));
            sections.put(new CurtainBakedModel.SectionKey(facing, side, open, half, column), List.copyOf(rotated));
        }
    }

    /**
     * Clips a quad in LargeCurtain model space along the single internal X=0 cell boundary,
     * offsetting surviving vertices into the target cell's local [0, 1] coordinates.
     */
    private static void clipX0(BakedQuad quad, boolean positiveSide, float dx, float dy, List<BakedQuad> output) {
        List<int[]> polygon = new ArrayList<>(VERTEX_COUNT);
        boolean allOnPlane = true;
        for (int vertex = 0; vertex < VERTEX_COUNT; vertex++) {
            int start = vertex * IQuadTransformer.STRIDE;
            int[] copy = Arrays.copyOfRange(quad.getVertices(), start, start + IQuadTransformer.STRIDE);
            if (Math.abs(readFloat(copy, IQuadTransformer.POSITION)) > CLIP_EPSILON) {
                allOnPlane = false;
            }
            polygon.add(copy);
        }
        // Assign quads coplanar on X=0 exclusively to the negative side to prevent Z-fighting.
        if (positiveSide && allOnPlane) {
            return;
        }

        float sign = positiveSide ? 1.0F : -1.0F;
        List<int[]> clipped = new ArrayList<>(polygon.size() + 1);
        for (int i = 0; i < polygon.size(); i++) {
            int[] current = polygon.get(i);
            int[] next = polygon.get((i + 1) % polygon.size());
            float currentDist = readFloat(current, IQuadTransformer.POSITION) * sign;
            float nextDist = readFloat(next, IQuadTransformer.POSITION) * sign;
            if (currentDist >= -CLIP_EPSILON) {
                clipped.add(current);
            }
            if ((currentDist > CLIP_EPSILON && nextDist < -CLIP_EPSILON)
                    || (currentDist < -CLIP_EPSILON && nextDist > CLIP_EPSILON)) {
                clipped.add(interpolateVertex(current, next, currentDist / (currentDist - nextDist)));
            }
        }
        if (clipped.size() < 3) {
            return;
        }

        for (int[] vertex : clipped) {
            if (dx != 0.0F) {
                writeFloat(vertex, IQuadTransformer.POSITION, readFloat(vertex, IQuadTransformer.POSITION) + dx);
            }
            if (dy != 0.0F) {
                writeFloat(vertex, IQuadTransformer.POSITION + 1, readFloat(vertex, IQuadTransformer.POSITION + 1) + dy);
            }
        }
        for (int i = 1; i < clipped.size() - 1; i += 2) {
            int[] vertices = new int[VERTEX_COUNT * IQuadTransformer.STRIDE];
            int[] corners = {0, i, i + 1, Math.min(i + 2, clipped.size() - 1)};
            for (int v = 0; v < VERTEX_COUNT; v++) {
                System.arraycopy(clipped.get(corners[v]), 0, vertices,
                        v * IQuadTransformer.STRIDE, IQuadTransformer.STRIDE);
            }
            output.add(new BakedQuad(vertices, quad.getTintIndex(), quad.getDirection(),
                    quad.getSprite(), quad.isShade(), quad.hasAmbientOcclusion()));
        }
    }

    private static int[] interpolateVertex(int[] from, int[] to, float delta) {
        int[] result = from.clone();
        for (int offset = IQuadTransformer.POSITION; offset < IQuadTransformer.POSITION + 3; offset++) {
            writeFloat(result, offset, Mth.lerp(delta, readFloat(from, offset), readFloat(to, offset)));
        }
        for (int offset = IQuadTransformer.UV0; offset < IQuadTransformer.UV0 + 2; offset++) {
            writeFloat(result, offset, Mth.lerp(delta, readFloat(from, offset), readFloat(to, offset)));
        }
        return result;
    }

    private static float readFloat(int[] vertex, int offset) {
        return Float.intBitsToFloat(vertex[offset]);
    }

    private static void writeFloat(int[] vertex, int offset, float value) {
        vertex[offset] = Float.floatToRawIntBits(value);
    }

    public record CurtainGeometry(
            AbstractCurtainBlock.Size size,
            DyeColor color,
            boolean item
    ) implements IUnbakedGeometry<CurtainGeometry> {
        @Override
        public void resolveParents(Function<ResourceLocation, UnbakedModel> modelGetter, IGeometryBakingContext context) {
            if (item) {
                switch (size) {
                    case CURTAIN -> modelGetter.apply(LONG_RIGHT_UPPER);
                    case LONG -> modelGetter.apply(LONG_ITEM);
                    case LARGE -> modelGetter.apply(LARGE_RIGHT);
                }
                return;
            }
            switch (size) {
                case CURTAIN -> {
                    modelGetter.apply(LONG_RIGHT_UPPER);
                    modelGetter.apply(LONG_LEFT_UPPER);
                }
                case LONG -> {
                    modelGetter.apply(LONG_RIGHT_UPPER);
                    modelGetter.apply(LONG_LEFT_UPPER);
                    modelGetter.apply(LONG_RIGHT_LOWER);
                    modelGetter.apply(LONG_LEFT_LOWER);
                }
                case LARGE -> {
                    modelGetter.apply(LARGE_RIGHT);
                    modelGetter.apply(LARGE_LEFT);
                }
            }
        }

        @Override
        public BakedModel bake(
                IGeometryBakingContext context,
                ModelBaker baker,
                Function<Material, TextureAtlasSprite> spriteGetter,
                ModelState modelState,
                ItemOverrides overrides
        ) {
            Material fabricMaterial = new Material(TextureAtlas.LOCATION_BLOCKS,
                    ShadowsAndPetals.asResource("block/curtain/" + color.getName()));
            TextureAtlasSprite fabricSprite = spriteGetter.apply(fabricMaterial);
            Material particleMaterial = new Material(TextureAtlas.LOCATION_BLOCKS,
                    ResourceLocation.withDefaultNamespace("block/" + color.getName() + "_wool"));
            TextureAtlasSprite particleSprite = spriteGetter.apply(particleMaterial);
            var renderTypeHint = context.getRenderTypeHint();
            RenderTypeGroup renderTypes = renderTypeHint != null
                    ? context.getRenderType(renderTypeHint)
                    : RenderTypeGroup.EMPTY;

            if (item) {
                return bakeItem(context, baker, spriteGetter, fabricSprite, particleSprite, overrides, renderTypes);
            }

            Map<CurtainBakedModel.SectionKey, List<BakedQuad>> sections = new HashMap<>();
            CurtainBakedModel.CurtainRig leftRig = bakeSide(
                    CurtainSide.LEFT, baker, spriteGetter, fabricSprite, particleSprite, sections);
            CurtainBakedModel.CurtainRig rightRig = bakeSide(
                    CurtainSide.RIGHT, baker, spriteGetter, fabricSprite, particleSprite, sections);

            return new CurtainBakedModel(
                    size, sections, leftRig, rightRig, particleSprite,
                    context.useAmbientOcclusion(), context.useBlockLight(), context.isGui3d(),
                    context.getTransforms(), renderTypes);
        }

        private BakedModel bakeItem(
                IGeometryBakingContext context,
                ModelBaker baker,
                Function<Material, TextureAtlasSprite> spriteGetter,
                TextureAtlasSprite fabricSprite,
                TextureAtlasSprite particleSprite,
                ItemOverrides overrides,
                RenderTypeGroup renderTypes
        ) {
            ResourceLocation sourceId = switch (size) {
                case CURTAIN -> LONG_RIGHT_UPPER;
                case LONG -> LONG_ITEM;
                case LARGE -> LARGE_RIGHT;
            };
            BlockModel source = requireBlockModel(baker, sourceId);
            List<BakedQuad> quads = bakeAllElements(source, spriteGetter, fabricSprite);
            if (size == AbstractCurtainBlock.Size.CURTAIN) {
                quads = transformQuads(quads, new Transformation(new Matrix4f().translate(0.0F, 0.0F, CURTAIN_ITEM_DZ)));
            }

            ItemTransforms transforms = size == AbstractCurtainBlock.Size.CURTAIN
                    ? context.getTransforms()
                    : source.getTransforms();
            boolean usesBlockLight = size == AbstractCurtainBlock.Size.CURTAIN
                    ? context.useBlockLight()
                    : source.getGuiLight().lightLikeBlock();

            SimpleBakedModel.Builder builder = new SimpleBakedModel.Builder(
                    context.useAmbientOcclusion(), usesBlockLight, context.isGui3d(), transforms, overrides)
                    .particle(particleSprite);
            for (BakedQuad quad : quads) {
                builder.addUnculledFace(quad);
            }
            return builder.build(renderTypes);
        }

        private CurtainBakedModel.CurtainRig bakeSide(
                CurtainSide side,
                ModelBaker baker,
                Function<Material, TextureAtlasSprite> spriteGetter,
                TextureAtlasSprite fabricSprite,
                TextureAtlasSprite particleSprite,
                Map<CurtainBakedModel.SectionKey, List<BakedQuad>> sections
        ) {
            boolean left = side == CurtainSide.LEFT;
            return switch (size) {
                case CURTAIN ->
                        bakeSmallSide(side, left, false, baker, spriteGetter, fabricSprite, particleSprite, sections);
                case LONG ->
                        bakeSmallSide(side, left, true, baker, spriteGetter, fabricSprite, particleSprite, sections);
                case LARGE -> bakeLargeSide(side, left, baker, spriteGetter, fabricSprite, particleSprite, sections);
            };
        }

        private CurtainBakedModel.CurtainRig bakeSmallSide(
                CurtainSide side,
                boolean left,
                boolean withLower,
                ModelBaker baker,
                Function<Material, TextureAtlasSprite> spriteGetter,
                TextureAtlasSprite fabricSprite,
                TextureAtlasSprite particleSprite,
                Map<CurtainBakedModel.SectionKey, List<BakedQuad>> sections
        ) {
            BlockModel upperModel = requireBlockModel(baker, left ? LONG_LEFT_UPPER : LONG_RIGHT_UPPER);
            List<BlockElement> upperElements = upperModel.getElements();
            if (upperElements.size() != CurtainKinematics.UPPER_ELEMENT_COUNT) {
                throw new IllegalStateException("Expected " + CurtainKinematics.UPPER_ELEMENT_COUNT
                        + " elements in " + upperModel.name + ", found " + upperElements.size());
            }

            BlockModel lowerModel = withLower
                    ? requireBlockModel(baker, left ? LONG_LEFT_LOWER : LONG_RIGHT_LOWER)
                    : null;
            List<BlockElement> lowerElements = lowerModel != null ? lowerModel.getElements() : List.of();
            if (lowerModel != null && lowerElements.size() != CurtainKinematics.LOWER_ELEMENT_COUNT) {
                throw new IllegalStateException("Expected " + CurtainKinematics.LOWER_ELEMENT_COUNT
                        + " elements in " + lowerModel.name + ", found " + lowerElements.size());
            }

            List<BakedQuad> railQuads = new ArrayList<>();
            railQuads.addAll(bakeElement(upperModel, upperElements.get(8), spriteGetter, fabricSprite));
            railQuads.addAll(bakeElement(upperModel, upperElements.get(9), spriteGetter, fabricSprite));

            List<BakedQuad> upperClosed = new ArrayList<>(railQuads);
            List<BakedQuad> upperOpen = new ArrayList<>(railQuads);
            List<BakedQuad> lowerClosed = new ArrayList<>();
            List<BakedQuad> lowerOpen = new ArrayList<>();

            List<CurtainKinematics.PanelSpec> specs = CurtainKinematics.smallPanels(left);
            List<CurtainBakedModel.CurtainRig.PanelModels> panelModels = new ArrayList<>(specs.size());

            for (int i = 0; i < specs.size(); i++) {
                CurtainKinematics.PanelSpec spec = specs.get(i);
                List<BakedQuad> fabricQuads = bakeElement(upperModel, upperElements.get(i * 2), spriteGetter, fabricSprite);
                List<BakedQuad> anchorQuads = bakeElement(upperModel, upperElements.get(i * 2 + 1), spriteGetter, fabricSprite);

                Transformation anchorOpen = panelOpenTransform(spec, false);
                Transformation fabricOpen = panelOpenTransform(spec, true);

                upperClosed.addAll(fabricQuads);
                upperClosed.addAll(anchorQuads);
                upperOpen.addAll(transformQuads(fabricQuads, fabricOpen));
                upperOpen.addAll(transformQuads(anchorQuads, anchorOpen));

                BakedModel lowerBone = null;
                if (withLower) {
                    List<BakedQuad> lowerQuads = bakeElement(lowerModel, lowerElements.get(i), spriteGetter, fabricSprite);
                    lowerClosed.addAll(lowerQuads);
                    lowerOpen.addAll(transformQuads(lowerQuads, fabricOpen));
                    lowerBone = new CurtainBakedModel.QuadListModel(lowerQuads, particleSprite);
                }

                panelModels.add(new CurtainBakedModel.CurtainRig.PanelModels(
                        spec,
                        new CurtainBakedModel.QuadListModel(anchorQuads, particleSprite),
                        new CurtainBakedModel.QuadListModel(fabricQuads, particleSprite),
                        lowerBone));
            }

            DoubleBlockHalf upperKey = withLower ? DoubleBlockHalf.UPPER : DoubleBlockHalf.LOWER;
            storeAllFacings(sections, side, false, upperKey, LargeCurtainBlock.Column.OUTER, upperClosed);
            storeAllFacings(sections, side, true, upperKey, LargeCurtainBlock.Column.OUTER, upperOpen);
            if (withLower) {
                storeAllFacings(sections, side, false, DoubleBlockHalf.LOWER, LargeCurtainBlock.Column.OUTER, lowerClosed);
                storeAllFacings(sections, side, true, DoubleBlockHalf.LOWER, LargeCurtainBlock.Column.OUTER, lowerOpen);
            }

            return new CurtainBakedModel.CurtainRig(
                    new CurtainBakedModel.QuadListModel(railQuads, particleSprite),
                    List.copyOf(panelModels));
        }

        private CurtainBakedModel.CurtainRig bakeLargeSide(
                CurtainSide side,
                boolean left,
                ModelBaker baker,
                Function<Material, TextureAtlasSprite> spriteGetter,
                TextureAtlasSprite fabricSprite,
                TextureAtlasSprite particleSprite,
                Map<CurtainBakedModel.SectionKey, List<BakedQuad>> sections
        ) {
            BlockModel source = requireBlockModel(baker, left ? LARGE_LEFT : LARGE_RIGHT);
            List<BlockElement> elements = source.getElements();
            if (elements.size() != CurtainKinematics.LARGE_ELEMENT_COUNT) {
                throw new IllegalStateException("Expected " + CurtainKinematics.LARGE_ELEMENT_COUNT
                        + " elements in " + source.name + ", found " + elements.size());
            }

            List<BakedQuad> railQuads = new ArrayList<>();
            for (int index = 24; index < 27; index++) {
                railQuads.addAll(bakeElement(source, elements.get(index), spriteGetter, fabricSprite));
            }

            List<BakedQuad> lowerClosed = new ArrayList<>();
            List<BakedQuad> lowerOpen = new ArrayList<>();
            List<BakedQuad> upperClosed = new ArrayList<>(railQuads);
            List<BakedQuad> upperOpen = new ArrayList<>(railQuads);

            List<CurtainKinematics.PanelSpec> specs = CurtainKinematics.largePanels(left);
            List<CurtainBakedModel.CurtainRig.PanelModels> panelModels = new ArrayList<>(specs.size());

            for (int i = 0; i < specs.size(); i++) {
                CurtainKinematics.PanelSpec spec = specs.get(i);
                List<BakedQuad> lowerPart = bakeElement(source, elements.get(i * 3), spriteGetter, fabricSprite);
                List<BakedQuad> upperPart = bakeElement(source, elements.get(i * 3 + 1), spriteGetter, fabricSprite);
                List<BakedQuad> anchorPart = bakeElement(source, elements.get(i * 3 + 2), spriteGetter, fabricSprite);

                Transformation anchorOpen = panelOpenTransform(spec, false);
                Transformation fabricOpen = panelOpenTransform(spec, true);

                lowerClosed.addAll(lowerPart);
                lowerOpen.addAll(transformQuads(lowerPart, fabricOpen));

                upperClosed.addAll(upperPart);
                upperClosed.addAll(anchorPart);
                upperOpen.addAll(transformQuads(upperPart, fabricOpen));
                upperOpen.addAll(transformQuads(anchorPart, anchorOpen));

                List<BakedQuad> combinedFabric = new ArrayList<>(lowerPart.size() + upperPart.size());
                combinedFabric.addAll(lowerPart);
                combinedFabric.addAll(upperPart);

                panelModels.add(new CurtainBakedModel.CurtainRig.PanelModels(
                        spec,
                        new CurtainBakedModel.QuadListModel(anchorPart, particleSprite),
                        new CurtainBakedModel.QuadListModel(combinedFabric, particleSprite),
                        null));
            }

            sliceAndStoreLarge(sections, side, left, false, lowerClosed, upperClosed);
            sliceAndStoreLarge(sections, side, left, true, lowerOpen, upperOpen);

            return new CurtainBakedModel.CurtainRig(
                    new CurtainBakedModel.QuadListModel(railQuads, particleSprite),
                    List.copyOf(panelModels));
        }

        private static void sliceAndStoreLarge(
                Map<CurtainBakedModel.SectionKey, List<BakedQuad>> sections,
                CurtainSide side,
                boolean left,
                boolean open,
                List<BakedQuad> lowerQuads,
                List<BakedQuad> upperQuads
        ) {
            // In raw model space X spans [-1, +1] with internal boundary X=0:
            // RIGHT: X>=0 is OUTER (dx=0), X<=0 is INNER (dx=+1).
            // LEFT:  X<=0 is OUTER (dx=+1), X>=0 is INNER (dx=0).
            List<BakedQuad> lowerNeg = new ArrayList<>();
            List<BakedQuad> lowerPos = new ArrayList<>();
            for (BakedQuad quad : lowerQuads) {
                clipX0(quad, false, 1.0F, 0.0F, lowerNeg);
                clipX0(quad, true, 0.0F, 0.0F, lowerPos);
            }

            List<BakedQuad> upperNeg = new ArrayList<>();
            List<BakedQuad> upperPos = new ArrayList<>();
            for (BakedQuad quad : upperQuads) {
                clipX0(quad, false, 1.0F, -1.0F, upperNeg);
                clipX0(quad, true, 0.0F, -1.0F, upperPos);
            }

            LargeCurtainBlock.Column negColumn = left ? LargeCurtainBlock.Column.OUTER : LargeCurtainBlock.Column.INNER;
            LargeCurtainBlock.Column posColumn = left ? LargeCurtainBlock.Column.INNER : LargeCurtainBlock.Column.OUTER;

            storeAllFacings(sections, side, open, DoubleBlockHalf.LOWER, negColumn, lowerNeg);
            storeAllFacings(sections, side, open, DoubleBlockHalf.LOWER, posColumn, lowerPos);
            storeAllFacings(sections, side, open, DoubleBlockHalf.UPPER, negColumn, upperNeg);
            storeAllFacings(sections, side, open, DoubleBlockHalf.UPPER, posColumn, upperPos);
        }
    }
}
