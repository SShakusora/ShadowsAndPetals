package com.sshakusora.shadowsandpetals.data.server;

import com.google.gson.JsonArray;
import com.sshakusora.shadowsandpetals.common.block.rockery.RockeryDimensions;
import com.sshakusora.shadowsandpetals.common.block.rockery.RockeryShapes;
import com.sshakusora.shadowsandpetals.data.common.RockeryObjModel;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

import java.util.concurrent.CompletableFuture;

/**
 * Generates the box around every part from the whole OBJ model of each rockery.
 */
public final class RockeryShapeProvider implements DataProvider {
    private static final double PRECISION = 1.0E5D;

    private final PackOutput output;
    private final ExistingFileHelper files;

    public RockeryShapeProvider(PackOutput output, ExistingFileHelper files) {
        this.output = output;
        this.files = files;
    }

    private static JsonArray numbers(double... values) {
        JsonArray array = new JsonArray();
        for (double value : values) {
            array.add(Math.round(value * PRECISION) / PRECISION);
        }
        return array;
    }

    @Override
    public CompletableFuture<?> run(CachedOutput cache) {
        return CompletableFuture.allOf(RockeryDimensions.ALL.stream().map(dimensions -> {
            RockeryObjModel model = RockeryObjModel.load(files, dimensions);
            JsonArray parts = new JsonArray();
            for (int part = 0; part < dimensions.partCount(); part++) {
                AABB box = model.bounds(dimensions.localPos(part));
                parts.add(numbers(box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ));
            }
            return DataProvider.saveStable(cache, parts,
                    output.getOutputFolder().resolve(RockeryShapes.path(dimensions)));
        }).toArray(CompletableFuture[]::new));
    }

    @Override
    public String getName() {
        return "Shadows and Petals rockery shapes";
    }
}
