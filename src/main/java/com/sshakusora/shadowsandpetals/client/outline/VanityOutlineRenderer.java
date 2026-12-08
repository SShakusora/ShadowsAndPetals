package com.sshakusora.shadowsandpetals.client.outline;

import com.google.gson.JsonParser;
import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.block.vanity.VanityBlock;
import com.sshakusora.shadowsandpetals.common.blockentity.VanityBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.Direction;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderHighlightEvent;

import java.io.IOException;
import java.util.EnumMap;
import java.util.Map;

public final class VanityOutlineRenderer extends SimplePreparableReloadListener<Map<String, Map<Direction, OutlineGeometry>>> {
    public static final VanityOutlineRenderer INSTANCE = new VanityOutlineRenderer();
    private volatile Map<String, Map<Direction, OutlineGeometry>> geometry = Map.of();

    private VanityOutlineRenderer() {
    }

    @Override
    protected Map<String, Map<Direction, OutlineGeometry>> prepare(ResourceManager manager, ProfilerFiller profiler) {
        var result = new java.util.HashMap<String, Map<Direction, OutlineGeometry>>();
        for (String part : new String[]{"lower", "upper", "drawer"}) {
            var id = ShadowsAndPetals.asResource("models/block/vanity/vanity_" + part + ".json");
            try (var reader = manager.getResourceOrThrow(id).openAsReader()) {
                var outline = ModelOutlineGeometry.fromModel(JsonParser.parseReader(reader).getAsJsonObject());
                if (outline == null || outline.lines().isEmpty()) {
                    throw new IllegalArgumentException("Empty vanity outline: " + id);
                }
                Map<Direction, OutlineGeometry> directions = new EnumMap<>(Direction.class);
                for (Direction facing : new Direction[]{Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST}) {
                    directions.put(facing, outline);
                    outline = ModelOutlineGeometry.rotateClockwise(outline);
                }
                result.put(part, Map.copyOf(directions));
            } catch (IOException exception) {
                throw new IllegalArgumentException("Cannot read vanity outline: " + id, exception);
            }
        }
        return Map.copyOf(result);
    }

    @Override
    protected void apply(Map<String, Map<Direction, OutlineGeometry>> prepared, ResourceManager manager, ProfilerFiller profiler) {
        geometry = prepared;
    }

    public static boolean render(BlockState state, RenderHighlightEvent.Block event) {
        var level = Minecraft.getInstance().level;
        var outlines = INSTANCE.geometry;
        if (level == null || outlines.isEmpty()) {
            return false;
        }
        var pos = event.getTarget().getBlockPos();
        var camera = event.getCamera().getPosition();
        var facing = state.getValue(VanityBlock.FACING);
        var origin = new Vec3(pos.getX() - camera.x, pos.getY() - camera.y, pos.getZ() - camera.z);
        boolean lower = state.getValue(VanityBlock.HALF) == DoubleBlockHalf.LOWER;
        draw(outlines.get(lower ? "lower" : "upper").get(facing), origin, event);
        if (lower && level.getBlockEntity(pos) instanceof VanityBlockEntity vanity) {
            double distance = vanity.drawerDistance(event.getDeltaTracker().getGameTimeDeltaPartialTick(false));
            draw(outlines.get("drawer").get(facing), origin.add(facing.getStepX() * distance, 0,
                    facing.getStepZ() * distance), event);
        }
        return true;
    }

    private static void draw(OutlineGeometry outline, Vec3 offset, RenderHighlightEvent.Block event) {
        var pose = event.getPoseStack().last();
        var buffer = event.getMultiBufferSource().getBuffer(RenderType.lines());
        for (var line : outline.lines()) {
            Vec3 from = line.from().scale(1.0 / 16).add(offset);
            Vec3 to = line.to().scale(1.0 / 16).add(offset);
            Vec3 normal = to.subtract(from).normalize();
            buffer.addVertex(pose, (float) from.x, (float) from.y, (float) from.z)
                    .setColor(0, 0, 0, 0.4F).setNormal(pose, (float) normal.x, (float) normal.y, (float) normal.z);
            buffer.addVertex(pose, (float) to.x, (float) to.y, (float) to.z)
                    .setColor(0, 0, 0, 0.4F).setNormal(pose, (float) normal.x, (float) normal.y, (float) normal.z);
        }
    }
}
