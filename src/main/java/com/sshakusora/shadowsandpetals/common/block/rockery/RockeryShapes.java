package com.sshakusora.shadowsandpetals.common.block.rockery;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.logging.LogUtils;
import com.sshakusora.shadowsandpetals.ShadowsAndPetals;
import com.sshakusora.shadowsandpetals.common.util.VoxelShapeUtils;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.fml.ModList;
import org.slf4j.Logger;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * The box around each part, generated from the whole models. The boxes are read from the
 * mod file instead of a resource manager because both sides need them before any pack is loaded.
 */
public final class RockeryShapes {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Map<RockeryDimensions, List<Map<Direction, VoxelShape>>> CACHE = new ConcurrentHashMap<>();

    private RockeryShapes() {
    }

    public static String path(RockeryDimensions dimensions) {
        return "data/" + ShadowsAndPetals.MOD_ID + "/rockery_shapes/" + dimensions.suffix() + ".json";
    }

    public static VoxelShape get(RockeryPart part, Direction facing) {
        // rotateHorizontal expects a shape facing north, but the models face south.
        return CACHE.computeIfAbsent(part.dimensions(), RockeryShapes::load).get(part.index())
                .get(facing.getOpposite());
    }

    private static List<Map<Direction, VoxelShape>> load(RockeryDimensions dimensions) {
        Path file = ModList.get().getModFileById(ShadowsAndPetals.MOD_ID).getFile()
                .findResource(path(dimensions).split("/"));
        List<VoxelShape> parts = new ArrayList<>();
        try (var reader = Files.newBufferedReader(file)) {
            for (JsonElement element : JsonParser.parseReader(reader).getAsJsonArray()) {
                JsonArray box = element.getAsJsonArray();
                parts.add(Shapes.box(box.get(0).getAsDouble(), box.get(1).getAsDouble(), box.get(2).getAsDouble(),
                        box.get(3).getAsDouble(), box.get(4).getAsDouble(), box.get(5).getAsDouble()));
            }
            if (parts.size() != dimensions.partCount()) {
                throw new IllegalStateException("Expected " + dimensions.partCount() + " parts, found " + parts.size());
            }
        } catch (IOException | RuntimeException e) {
            LOGGER.warn("Cannot load rockery shapes {}, using full blocks", file, e);
            parts = Collections.nCopies(dimensions.partCount(), Shapes.block());
        }
        return parts.stream().map(VoxelShapeUtils::rotateHorizontal).toList();
    }
}
