package com.sshakusora.shadowsandpetals.common.seed;

import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Arrays;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.function.Predicate;

/**
 * Predicate over the support block below a planting position.
 */
@FunctionalInterface
public interface SoilRequirement {
    boolean test(BlockState state);

    static SoilRequirement blocks(Block... blocks) {
        Objects.requireNonNull(blocks, "blocks");
        if (blocks.length == 0) {
            throw new IllegalArgumentException("At least one soil block is required");
        }
        Set<Block> accepted = Collections.unmodifiableSet(
                new LinkedHashSet<>(Arrays.asList(blocks)));
        if (accepted.contains(null)) {
            throw new NullPointerException("soil blocks cannot contain null");
        }
        return state -> accepted.contains(state.getBlock());
    }

    static SoilRequirement tag(TagKey<Block> tag) {
        Objects.requireNonNull(tag, "tag");
        return state -> state.is(tag);
    }

    static SoilRequirement of(Predicate<BlockState> predicate) {
        Objects.requireNonNull(predicate, "predicate");
        return predicate::test;
    }

    default SoilRequirement and(SoilRequirement other) {
        Objects.requireNonNull(other, "other");
        return state -> this.test(state) && other.test(state);
    }

    default SoilRequirement or(SoilRequirement other) {
        Objects.requireNonNull(other, "other");
        return state -> this.test(state) || other.test(state);
    }
}
