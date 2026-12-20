package com.sshakusora.shadowsandpetals.client.renderer.box;

import com.sshakusora.shadowsandpetals.client.model.box.BoxModelBounds;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.FaceBakery;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;

import java.util.*;

/**
 * Classifies content before it is submitted to either rendering path.
 */
public final class BoxContentResolver {
    public enum RenderPath {EMPTY, STATIC, DYNAMIC}

    /**
     * Resolved geometry and render-path information shared by all box renderers.
     */
    public record ResolvedContent(BakedModel model, @Nullable BlockState blockState,
                                  @Nullable BoxModelBounds bounds, RenderPath path) {
        public boolean usesBlockGeometry() {
            return this.blockState != null && this.bounds != null;
        }

        public BlockState blockStateOrThrow() {
            return Objects.requireNonNull(this.blockState, "Block geometry has no block state");
        }

        public BoxModelBounds boundsOrThrow() {
            return Objects.requireNonNull(this.bounds, "Block geometry has no measured bounds");
        }
    }

    private static final Map<BakedModel, Map<BlockState, BoxModelBounds>> BLOCK_BOUNDS_CACHE =
            Collections.synchronizedMap(new WeakHashMap<>());

    private BoxContentResolver() {
    }

    public static RenderPath path(ItemStack stack) {
        return resolve(stack, null).path();
    }

    public static ResolvedContent resolve(ItemStack stack, @Nullable Level level) {
        if (stack.isEmpty()) {
            return new ResolvedContent(Minecraft.getInstance().getModelManager().getMissingModel(),
                    null, null, RenderPath.EMPTY);
        }

        BakedModel itemModel = Minecraft.getInstance().getItemRenderer().getModel(stack, level, null, 0);
        RenderPath path = itemModel.isCustomRenderer() || stack.hasFoil()
                || stack.is(Items.CLOCK) || stack.is(Items.COMPASS)
                || stack.is(Items.RECOVERY_COMPASS)
                ? RenderPath.DYNAMIC
                : RenderPath.STATIC;

        if (stack.getItem() instanceof BlockItem blockItem
                && itemModel.isGui3d()
                && !itemModel.isCustomRenderer()) {
            BlockState state = blockItem.getBlock().defaultBlockState();
            if (state.getRenderShape() == RenderShape.MODEL) {
                Minecraft minecraft = Minecraft.getInstance();
                BakedModel blockModel = minecraft.getBlockRenderer().getBlockModel(state);
                if (blockModel != minecraft.getModelManager().getMissingModel()) {
                    return new ResolvedContent(blockModel, state, bounds(blockModel, state, stack), path);
                }
            }
        }

        return new ResolvedContent(itemModel, null, null, path);
    }

    private static BoxModelBounds bounds(BakedModel model, BlockState state, ItemStack stack) {
        synchronized (BLOCK_BOUNDS_CACHE) {
            Map<BlockState, BoxModelBounds> states = BLOCK_BOUNDS_CACHE.computeIfAbsent(model, ignored -> new java.util.HashMap<>());
            return states.computeIfAbsent(state, ignored -> measureBounds(model, state, stack));
        }
    }

    private static BoxModelBounds measureBounds(BakedModel model, BlockState state, ItemStack stack) {
        float[] bounds = {
                Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY,
                Float.NEGATIVE_INFINITY, Float.NEGATIVE_INFINITY, Float.NEGATIVE_INFINITY
        };

        for (BakedModel pass : model.getRenderPasses(stack, false)) {
            List<RenderType> renderTypes = pass.getRenderTypes(state, RandomSource.create(42L), ModelData.EMPTY).asList();
            if (renderTypes.isEmpty()) {
                includeQuads(pass, state, null, bounds);
            } else {
                for (RenderType renderType : renderTypes) {
                    includeQuads(pass, state, renderType, bounds);
                }
            }
        }

        if (!Float.isFinite(bounds[0])) {
            return new BoxModelBounds(0.0F, 0.0F, 0.0F, 1.0F, 1.0F, 1.0F);
        }
        return new BoxModelBounds(bounds[0], bounds[1], bounds[2], bounds[3], bounds[4], bounds[5]);
    }

    private static void includeQuads(BakedModel model, BlockState state, @Nullable RenderType renderType,
                                     float[] bounds) {
        for (Direction direction : Direction.values()) {
            includeQuads(model.getQuads(state, direction, RandomSource.create(42L), ModelData.EMPTY, renderType), bounds);
        }
        includeQuads(model.getQuads(state, null, RandomSource.create(42L), ModelData.EMPTY, renderType), bounds);
    }

    private static void includeQuads(List<BakedQuad> quads, float[] bounds) {
        for (BakedQuad quad : quads) {
            includeQuad(quad, bounds);
        }
    }

    private static void includeQuad(BakedQuad quad, float[] bounds) {
        // FaceBakery stores each BakedQuad vertex as eight ints. This compact array stride
        // differs from DefaultVertexFormat.BLOCK's GPU vertex stride.
        int[] vertices = quad.getVertices();
        for (int index = 0; index + 2 < vertices.length; index += FaceBakery.VERTEX_INT_SIZE) {
            float x = Float.intBitsToFloat(vertices[index]);
            float y = Float.intBitsToFloat(vertices[index + 1]);
            float z = Float.intBitsToFloat(vertices[index + 2]);
            bounds[0] = Math.min(bounds[0], x);
            bounds[1] = Math.min(bounds[1], y);
            bounds[2] = Math.min(bounds[2], z);
            bounds[3] = Math.max(bounds[3], x);
            bounds[4] = Math.max(bounds[4], y);
            bounds[5] = Math.max(bounds[5], z);
        }
    }
}
