package com.sshakusora.shadowsandpetals.common.blockentity;

import com.sshakusora.shadowsandpetals.common.block.windchime.WindChimeColors;
import com.sshakusora.shadowsandpetals.common.block.windchime.WindChimeMotion;
import com.sshakusora.shadowsandpetals.init.ModBlockEntities;
import com.sshakusora.shadowsandpetals.init.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class WindChimeBlockEntity extends BlockEntity {
    // Block event parameters are sent as single bytes, so each impulse axis needs its own event.
    private static final int IMPULSE_X_EVENT = 1;
    private static final int IMPULSE_Y_EVENT = 2;
    private static final int IMPULSE_Z_EVENT = 3;
    private static final double MAX_IMPULSE = 6.0D;
    private static final int SOUND_COOLDOWN_TICKS = 40;
    private static final double AMBIENT_IMPULSE = 3.0D;

    private long lastSoundGameTime = -SOUND_COOLDOWN_TICKS;
    private WindChimeColors colors = WindChimeColors.DEFAULT;
    /**
     * Only created on clients.
     */
    private @Nullable WindChimeMotion motion;

    public WindChimeBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.WIND_CHIME.get(), pos, blockState);
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, WindChimeBlockEntity blockEntity) {
        blockEntity.getMotion().tick(level, pos);
    }

    private static int packImpulse(double value) {
        return (int) Math.round(value / MAX_IMPULSE * Byte.MAX_VALUE) & 0xFF;
    }

    private static double unpackImpulse(int packed) {
        return (byte) packed * MAX_IMPULSE / Byte.MAX_VALUE;
    }

    public void strike(Vec3 hitLocation, Vec3 pushDirection) {
        if (level == null || level.isClientSide()) {
            return;
        }
        Vec3 impulse = calculateAngularImpulse(hitLocation, pushDirection.normalize(), 7.5D);
        sendImpulse(level, impulse);
        long gameTime = level.getGameTime();
        if (gameTime - lastSoundGameTime >= SOUND_COOLDOWN_TICKS) {
            playSound(level, 0.8F, 0.95F, 1.05F);
            lastSoundGameTime = gameTime;
        }
    }

    public void playAmbientSound(Level level) {
        long gameTime = level.getGameTime();
        if (gameTime - lastSoundGameTime >= SOUND_COOLDOWN_TICKS) {
            // A chime that rings by itself is caught by a small gust.
            float angle = level.getRandom().nextFloat() * Mth.TWO_PI;
            sendImpulse(level, new Vec3(Mth.cos(angle) * AMBIENT_IMPULSE, 0.0D, Mth.sin(angle) * AMBIENT_IMPULSE));
            playSound(level, 0.45F, 0.92F, 1.08F);
            lastSoundGameTime = gameTime;
        }
    }

    private void playSound(Level level, float volume, float minPitch, float maxPitch) {
        float pitch = minPitch + level.getRandom().nextFloat() * (maxPitch - minPitch);
        level.playSound(
                null, worldPosition, ModSounds.WIND_CHIME.get(), SoundSource.BLOCKS,
                volume, pitch
        );
    }

    @Override
    public boolean triggerEvent(int id, int type) {
        double value = unpackImpulse(type);
        Vec3 impulse = switch (id) {
            case IMPULSE_X_EVENT -> new Vec3(value, 0.0D, 0.0D);
            case IMPULSE_Y_EVENT -> new Vec3(0.0D, value, 0.0D);
            case IMPULSE_Z_EVENT -> new Vec3(0.0D, 0.0D, value);
            default -> null;
        };
        if (impulse == null) {
            return super.triggerEvent(id, type);
        }
        // The server only relays the event; the swing is simulated by clients.
        if (level != null && level.isClientSide()) {
            getMotion().push(impulse);
        }
        return true;
    }

    private void sendImpulse(Level level, Vec3 impulse) {
        sendImpulse(level, IMPULSE_X_EVENT, impulse.x);
        sendImpulse(level, IMPULSE_Y_EVENT, impulse.y);
        sendImpulse(level, IMPULSE_Z_EVENT, impulse.z);
    }

    private void sendImpulse(Level level, int event, double value) {
        int packed = packImpulse(value);
        if (packed != 0) {
            level.blockEvent(worldPosition, getBlockState().getBlock(), event, packed);
        }
    }

    public WindChimeMotion getMotion() {
        if (motion == null) {
            motion = new WindChimeMotion(worldPosition);
        }
        return motion;
    }

    public WindChimeColors getColors() {
        return colors;
    }

    /**
     * Copies the colors and any extra item components, such as a custom name.
     */
    public void copyToStack(ItemStack stack) {
        stack.applyComponents(components());
        colors.applyToStack(stack);
    }

    @Override
    protected void applyImplicitComponents(DataComponentInput components) {
        super.applyImplicitComponents(components);
        colors = WindChimeColors.fromTag(
                components.getOrDefault(DataComponents.BLOCK_ENTITY_DATA, CustomData.EMPTY).copyTag());
    }

    @Override
    protected void saveAdditional(CompoundTag output, HolderLookup.Provider registries) {
        super.saveAdditional(output, registries);
        colors.saveToTag(output);
    }

    @Override
    protected void loadAdditional(CompoundTag input, HolderLookup.Provider registries) {
        super.loadAdditional(input, registries);
        colors = WindChimeColors.fromTag(input);
    }

    @Override
    public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveCustomOnly(registries);
    }

    private Vec3 calculateAngularImpulse(Vec3 contact, Vec3 force, double strength) {
        Vec3 pivot = Vec3.atLowerCornerOf(worldPosition).add(0.5D, 1.0D, 0.5D);
        Vec3 lever = contact.subtract(pivot);
        Vec3 torque = lever.cross(force).scale(strength);
        return new Vec3(
                Mth.clamp(torque.x, -MAX_IMPULSE, MAX_IMPULSE),
                Mth.clamp(torque.y * 1.35D, -MAX_IMPULSE, MAX_IMPULSE),
                Mth.clamp(torque.z, -MAX_IMPULSE, MAX_IMPULSE)
        );
    }
}
