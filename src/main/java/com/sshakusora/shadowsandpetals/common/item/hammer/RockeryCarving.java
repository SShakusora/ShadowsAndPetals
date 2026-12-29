package com.sshakusora.shadowsandpetals.common.item.hammer;

import com.sshakusora.shadowsandpetals.common.block.rockery.RockeryDimensions;
import com.sshakusora.shadowsandpetals.common.block.rockery.RockeryPlacement;
import com.sshakusora.shadowsandpetals.init.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.Nullable;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Server-side progress of players carving rockeries. Progress is kept out of the
 * hammer's components because changing them would restart its use animation.
 */
public final class RockeryCarving {
    private static final int BASE_DURATION = 15;
    private static final int TICKS_PER_PART = 10;
    /**
     * Strike timing of the hammer animation: a 0.45833 s intro, then a 0.75 s loop that lands at 0.625 s.
     */
    private static final int FIRST_STRIKE_TICK = 22;
    private static final int STRIKE_INTERVAL = 15;
    private static final int CRACK_STAGES = 10;

    private static final Map<UUID, Session> SESSIONS = new HashMap<>();
    // Vanilla mining uses entity ids, which are positive, so the overlays never replace each other.
    private static int nextBreakerId = -1;

    private RockeryCarving() {
    }

    public static int duration(RockeryDimensions dimensions) {
        return BASE_DURATION + dimensions.partCount() * TICKS_PER_PART;
    }

    /**
     * Returns the progress from 0 to 1 at a block the player is carving, or -1 for any other block.
     */
    public static float progress(ServerPlayer player, BlockPos pos) {
        Session session = SESSIONS.get(player.getUUID());
        return session != null && session.level == player.level() && session.positions.contains(pos)
                ? session.progress() : -1.0F;
    }

    static boolean mayCarve(Level level, Player player, RockeryPlacement placement) {
        return placement.positions().stream().allMatch(pos -> level.mayInteract(player, pos)
                && player.mayUseItemAt(pos.above(), Direction.UP, player.getMainHandItem()));
    }

    static void start(ServerPlayer player, RockeryPlacement placement) {
        stop(player.getUUID());
        SESSIONS.put(player.getUUID(), new Session(player, placement));
    }

    static void tick(ServerPlayer player) {
        Session session = SESSIONS.get(player.getUUID());
        BlockPos target = targetedStone(player);
        if (session == null || session.level != player.level() || target == null
                || !player.getOffhandItem().is(ModItems.CHISEL)) {
            player.stopUsingItem();
            stop(player.getUUID());
            return;
        }
        ServerLevel level = session.level;
        if (!session.positions.contains(target) || !session.placement.isStone(level)) {
            RockeryPlacement placement = RockeryPlacement.find(level, target, HammerItem.preferredFacing(player));
            if (placement == null || !mayCarve(level, player, placement)) {
                player.stopUsingItem();
                stop(player.getUUID());
                return;
            }
            start(player, placement);
            session = SESSIONS.get(player.getUUID());
        }

        session.ticks++;
        int strikeTick = player.getTicksUsingItem() - FIRST_STRIKE_TICK;
        if (strikeTick >= 0 && strikeTick % STRIKE_INTERVAL == 0) {
            strike(level, target);
        }
        if (session.progress() < 1.0F) {
            session.showCracks();
            return;
        }
        player.stopUsingItem();
        stop(player.getUUID());
        if (mayCarve(level, player, session.placement) && session.placement.carve(level, player)) {
            finish(level, target, session.positions);
        }
    }

    @Nullable
    private static BlockPos targetedStone(ServerPlayer player) {
        return player.pick(player.blockInteractionRange(), 1.0F, false) instanceof BlockHitResult hit
                && hit.getType() == HitResult.Type.BLOCK
                && player.level().getBlockState(hit.getBlockPos()).is(Blocks.STONE) ? hit.getBlockPos() : null;
    }

    private static void strike(ServerLevel level, BlockPos pos) {
        var random = level.getRandom();
        level.playSound(null, pos, SoundEvents.ANVIL_PLACE, SoundSource.PLAYERS,
                0.55F, 1.45F + random.nextFloat() * 0.25F);
        level.playSound(null, pos, SoundEvents.STONE_HIT, SoundSource.PLAYERS,
                0.7F, 0.8F + random.nextFloat() * 0.3F);
        level.sendParticles(stoneDust(), pos.getX() + 0.5D, pos.getY() + 0.6D, pos.getZ() + 0.5D,
                5, 0.2D, 0.1D, 0.2D, 0.05D);
    }

    private static void finish(ServerLevel level, BlockPos target, List<BlockPos> positions) {
        level.playSound(null, target, SoundEvents.STONE_HIT, SoundSource.BLOCKS, 0.9F, 0.65F);
        level.playSound(null, target, SoundEvents.GRINDSTONE_USE, SoundSource.BLOCKS, 0.8F, 1.25F);
        level.playSound(null, target, SoundEvents.STONE_BREAK, SoundSource.BLOCKS, 0.55F, 1.15F);
        level.playSound(null, target, SoundEvents.STONE_PLACE, SoundSource.BLOCKS, 0.8F, 0.9F);
        for (BlockPos pos : positions) {
            level.sendParticles(stoneDust(), pos.getX() + 0.5D, pos.getY() + 0.65D, pos.getZ() + 0.5D,
                    18, 0.38D, 0.45D, 0.38D, 0.08D);
        }
    }

    private static BlockParticleOption stoneDust() {
        return new BlockParticleOption(ParticleTypes.BLOCK, Blocks.STONE.defaultBlockState());
    }

    private static void stop(UUID player) {
        Session session = SESSIONS.remove(player);
        if (session != null) {
            session.clearCracks();
        }
    }

    /**
     * Ends sessions however the use ended: release, item switch, death, logout or dimension change.
     */
    public static void removeEndedSessions() {
        SESSIONS.values().removeIf(session -> {
            ServerPlayer player = session.player;
            boolean ended = player.isRemoved() || !player.isAlive() || player.hasDisconnected()
                    || player.level() != session.level || !(player.getUseItem().getItem() instanceof HammerItem);
            if (ended) {
                session.clearCracks();
            }
            return ended;
        });
    }

    public static void clearSessions() {
        SESSIONS.clear();
    }

    private static final class Session {
        private final ServerPlayer player;
        private final ServerLevel level;
        private final RockeryPlacement placement;
        private final List<BlockPos> positions;
        private final int firstBreakerId;
        private int ticks;
        private int crackStage = -1;

        private Session(ServerPlayer player, RockeryPlacement placement) {
            this.player = player;
            level = player.serverLevel();
            this.placement = placement;
            positions = placement.positions();
            // Each breaker id shows cracks on a single block.
            firstBreakerId = nextBreakerId;
            nextBreakerId -= positions.size();
        }

        private float progress() {
            return Math.min(1.0F, (float) ticks / duration(placement.dimensions()));
        }

        private void showCracks() {
            int stage = (int) (progress() * CRACK_STAGES);
            if (stage != crackStage) {
                crackStage = stage;
                sendCracks(stage);
            }
        }

        private void clearCracks() {
            sendCracks(-1);
        }

        private void sendCracks(int stage) {
            for (int part = 0; part < positions.size(); part++) {
                level.destroyBlockProgress(firstBreakerId - part, positions.get(part), stage);
            }
        }
    }
}
