package com.sshakusora.shadowsandpetals.common.block.seat.sofa;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.saveddata.SavedData;
import org.jetbrains.annotations.Nullable;

import java.util.*;

/**
 * Bridges the pure sofa planner with a live server level.
 */
final class SofaConnectionManager {
    private static final int SHAPE_UPDATE_FLAGS =
            Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE;
    private static final Map<ServerLevel, Map<BlockPos, PendingPlacement>> PENDING_PLACEMENTS =
            new WeakHashMap<>();
    private static final Map<ServerLevel, Map<BlockPos, Long>> ISOLATED_PLACEMENTS =
            new WeakHashMap<>();

    private SofaConnectionManager() {
    }

    static void reconcileAfterPlacement(ServerLevel level, BlockPos placedPos) {
        BlockState state = level.getBlockState(placedPos);
        if (!(state.getBlock() instanceof SofaBlock)) {
            return;
        }
        // A repair closes unmatched ports without creating new connections.
        reconcile(level, placedPos, takeIsolatedPlacement(level, placedPos)
                ? MutationKind.REPAIR : MutationKind.PLACEMENT);
        BlockState reconciledState = level.getBlockState(placedPos);
        if (reconciledState.getBlock() instanceof SofaBlock) {
            rememberPlacement(level, placedPos, reconciledState);
        }
    }

    /**
     * Completes the item-placement lifecycle. NeoForge captures player item
     * placements and invokes onPlace after setPlacedBy, so an isolated placement
     * is only recorded here. When BlockItem is placed without capturing, onPlace
     * has already run and a matching state needs no further reconciliation.
     */
    static void reconcileAfterItemPlacement(
            ServerLevel level,
            BlockPos placedPos,
            BlockState placedState,
            boolean isolated
    ) {
        PendingPlacement pending = takePendingPlacement(level, placedPos);
        if (pending != null && pending.matches(placedState)) {
            return;
        }
        if (pending == null && isolated) {
            isolatedFor(level).put(placedPos.immutable(), level.getGameTime());
            return;
        }
        reconcile(level, placedPos);
    }

    static void reconcileAfterRemoval(ServerLevel level, BlockPos removedPos) {
        takePendingPlacement(level, removedPos);
        takeIsolatedPlacement(level, removedPos);
        // A retry tick belongs to a block type and disappears if its anchor is removed.
        // Move affected retries before repairing this removal.
        for (var entry : new ArrayList<>(deferredFor(level).entrySet())) {
            if (entry.getValue().anchor().equals(removedPos)) {
                removeDeferred(level, entry.getKey());
                reconcile(level, entry.getKey(), entry.getKey().equals(removedPos)
                        ? MutationKind.REMOVAL : entry.getValue().kind());
            }
        }
        reconcile(level, removedPos, MutationKind.REMOVAL);
    }

    private static void reconcile(ServerLevel level, BlockPos placedPos) {
        reconcile(level, placedPos, MutationKind.PLACEMENT);
    }

    private static void reconcile(ServerLevel level, BlockPos pos, MutationKind kind) {
        try {
            SofaConnectionPlanner.SofaLayout layout = layout(level);
            Map<BlockPos, SofaBlock.SofaShape> shapes = switch (kind) {
                case PLACEMENT -> SofaConnectionPlanner.planPlacement(layout, pos);
                case REMOVAL -> SofaConnectionPlanner.planRemoval(layout, pos);
                case REPAIR -> SofaConnectionPlanner.planRepair(layout, pos);
            };
            apply(level, shapes);
            removeDeferred(level, pos);
        } catch (UnloadedBoundary ignored) {
            // Unknown chunks are not air. Keep the whole component unchanged and retry
            // from a loaded sofa; scheduled block ticks also survive world saves.
            BlockPos anchor = findLoadedAnchor(level, pos);
            if (anchor != null) {
                deferredData(level).mutations.put(pos.immutable(), new DeferredMutation(anchor, kind));
                deferredData(level).setDirty();
                level.scheduleTick(anchor, level.getBlockState(anchor).getBlock(), 20);
            } else {
                removeDeferred(level, pos);
            }
        }
    }

    static void retryDeferred(ServerLevel level, BlockPos anchor) {
        List<Map.Entry<BlockPos, DeferredMutation>> mutations = new ArrayList<>(deferredFor(level).entrySet());
        boolean found = false;
        for (var entry : mutations) {
            if (entry.getValue().anchor().equals(anchor)) {
                found = true;
                MutationKind kind = entry.getValue().kind();
                if (kind == MutationKind.PLACEMENT
                        && isLoaded(level, entry.getKey())
                        && !(level.getBlockState(entry.getKey()).getBlock() instanceof SofaBlock)) {
                    kind = MutationKind.REMOVAL;
                }
                reconcile(level, entry.getKey(), kind);
            }
        }
        if (!found) {
            reconcile(level, anchor, MutationKind.REPAIR);
        }
    }

    private static Map<BlockPos, DeferredMutation> deferredFor(ServerLevel level) {
        return deferredData(level).mutations;
    }

    private static DeferredConnections deferredData(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(DeferredConnections.FACTORY, "shadowsandpetals_sofa_connections");
    }

    private static void removeDeferred(ServerLevel level, BlockPos pos) {
        if (deferredFor(level).remove(pos) != null) {
            deferredData(level).setDirty();
        }
    }

    private static boolean isLoaded(ServerLevel level, BlockPos pos) {
        return level.getChunkSource().getChunkNow(pos.getX() >> 4, pos.getZ() >> 4) != null;
    }

    private static @Nullable BlockPos findLoadedAnchor(ServerLevel level, BlockPos pos) {
        if (isLoaded(level, pos) && level.getBlockState(pos).getBlock() instanceof SofaBlock) {
            return pos.immutable();
        }
        for (Direction direction : Direction.Plane.HORIZONTAL) {
            BlockPos neighbour = pos.relative(direction);
            if (isLoaded(level, neighbour) && level.getBlockState(neighbour).getBlock() instanceof SofaBlock) {
                return neighbour;
            }
        }
        return null;
    }

    private static void rememberPlacement(
            ServerLevel level,
            BlockPos pos,
            BlockState state
    ) {
        Map<BlockPos, PendingPlacement> pending = pendingFor(level);
        pending.put(pos.immutable(), new PendingPlacement(
                level.getGameTime(),
                state.getValue(SofaBlock.FACING),
                state.getValue(SofaBlock.SHAPE)));
    }

    private static @Nullable PendingPlacement takePendingPlacement(
            ServerLevel level,
            BlockPos pos
    ) {
        return pendingFor(level).remove(pos);
    }

    private static Map<BlockPos, PendingPlacement> pendingFor(ServerLevel level) {
        Map<BlockPos, PendingPlacement> pending = PENDING_PLACEMENTS.computeIfAbsent(
                level,
                ignored -> new HashMap<>());
        long currentTick = level.getGameTime();
        pending.entrySet().removeIf(entry -> entry.getValue().tick() != currentTick);
        return pending;
    }

    private static boolean takeIsolatedPlacement(ServerLevel level, BlockPos pos) {
        return isolatedFor(level).remove(pos) != null;
    }

    private static Map<BlockPos, Long> isolatedFor(ServerLevel level) {
        Map<BlockPos, Long> isolated = ISOLATED_PLACEMENTS.computeIfAbsent(
                level,
                ignored -> new HashMap<>());
        long currentTick = level.getGameTime();
        isolated.values().removeIf(tick -> tick != currentTick);
        return isolated;
    }

    private static SofaConnectionPlanner.SofaLayout layout(ServerLevel level) {
        return pos -> {
            if (!isLoaded(level, pos)) {
                throw new UnloadedBoundary();
            }
            BlockState state = level.getBlockState(pos);
            if (!(state.getBlock() instanceof SofaBlock)) {
                return null;
            }
            return new SofaConnectionPlanner.SofaState(
                    state.getValue(SofaBlock.FACING),
                    state.getValue(SofaBlock.SHAPE));
        };
    }

    private static void apply(
            ServerLevel level,
            Map<BlockPos, SofaBlock.SofaShape> shapes
    ) {
        shapes.entrySet().stream()
                .sorted(Map.Entry.comparingByKey(Comparator.comparingLong(BlockPos::asLong)))
                .forEach(entry -> {
                    BlockPos pos = entry.getKey();
                    BlockState state = level.getBlockState(pos);
                    if (state.getBlock() instanceof SofaBlock
                            && state.getValue(SofaBlock.SHAPE) != entry.getValue()) {
                        level.setBlock(
                                pos,
                                state.setValue(SofaBlock.SHAPE, entry.getValue()),
                                SHAPE_UPDATE_FLAGS);
                    }
                });
    }

    private enum MutationKind {
        PLACEMENT, REMOVAL, REPAIR
    }

    private record PendingPlacement(
            long tick,
            Direction facing,
            SofaBlock.SofaShape shape
    ) {
        private boolean matches(BlockState state) {
            return state.getBlock() instanceof SofaBlock
                    && state.getValue(SofaBlock.FACING) == facing
                    && state.getValue(SofaBlock.SHAPE) == shape;
        }
    }

    private record DeferredMutation(BlockPos anchor, MutationKind kind) {
    }

    private static final class UnloadedBoundary extends RuntimeException {
        private UnloadedBoundary() {
            super(null, null, false, false);
        }
    }

    /**
     * Persist the original mutation, including placement/removal semantics, across restarts.
     */
    static final class DeferredConnections extends SavedData {
        static final SavedData.Factory<DeferredConnections> FACTORY = new SavedData.Factory<>(
                DeferredConnections::new, DeferredConnections::load);
        private final Map<BlockPos, DeferredMutation> mutations = new HashMap<>();

        private static DeferredConnections load(CompoundTag tag, HolderLookup.Provider registries) {
            DeferredConnections data = new DeferredConnections();
            for (Tag element : tag.getList("mutations", Tag.TAG_COMPOUND)) {
                CompoundTag mutation = (CompoundTag) element;
                data.mutations.put(BlockPos.of(mutation.getLong("pos")), new DeferredMutation(
                        BlockPos.of(mutation.getLong("anchor")), MutationKind.valueOf(mutation.getString("kind"))));
            }
            return data;
        }

        @Override
        public CompoundTag save(CompoundTag tag, HolderLookup.Provider registries) {
            ListTag entries = new ListTag();
            mutations.entrySet().stream().sorted(Map.Entry.comparingByKey(Comparator.comparingLong(BlockPos::asLong)))
                    .forEach(entry -> {
                        CompoundTag mutation = new CompoundTag();
                        mutation.putLong("pos", entry.getKey().asLong());
                        mutation.putLong("anchor", entry.getValue().anchor().asLong());
                        mutation.putString("kind", entry.getValue().kind().name());
                        entries.add(mutation);
                    });
            tag.put("mutations", entries);
            return tag;
        }
    }
}
