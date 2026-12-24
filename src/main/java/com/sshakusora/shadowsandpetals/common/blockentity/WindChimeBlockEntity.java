package com.sshakusora.shadowsandpetals.common.blockentity;

import com.sshakusora.shadowsandpetals.common.block.windchime.WindChimeColors;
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
    private static final float BODY_SPRING = 0.055F;
    private static final float BODY_DAMPING = 0.92F;
    private static final float MAIN_SPRING = 0.08F;
    private static final float MAIN_DAMPING = 0.90F;
    private static final float BODY_SOFT_LIMIT = 25.0F;
    private static final float MAIN_SOFT_LIMIT = 35.0F;
    private static final float BODY_LIMIT_STRENGTH = 0.006F;
    private static final float MAIN_LIMIT_STRENGTH = 0.004F;
    private static final float BODY_MAX_VELOCITY = 7.0F;
    private static final float MAIN_MAX_VELOCITY = 10.0F;
    private static final float BODY_Y_DAMPING = 0.97F;
    private static final float MAIN_Y_DAMPING = 0.95F;
    private static final float INTERACTION_BLEND_IN = 0.35F;
    private static final float INTERACTION_BLEND_OUT = 0.06F;
    private static final float MAX_NATURAL_MOTION_SUPPRESSION = 0.75F;
    private static final float REST_ANGLE_EPSILON = 0.01F;
    private static final float REST_VELOCITY_EPSILON = 0.01F;
    private static final float REST_INFLUENCE_EPSILON = 0.001F;

    private float bodyX;
    private float bodyY;
    private float bodyZ;
    private float bodyXOld;
    private float bodyYOld;
    private float bodyZOld;
    private float bodyVelocityX;
    private float bodyVelocityY;
    private float bodyVelocityZ;
    private float mainX;
    private float mainY;
    private float mainZ;
    private float mainXOld;
    private float mainYOld;
    private float mainZOld;
    private float mainVelocityX;
    private float mainVelocityY;
    private float mainVelocityZ;
    private float interactionInfluence;
    private float interactionInfluenceOld;
    private boolean physicsActive;
    private long lastSoundGameTime = -SOUND_COOLDOWN_TICKS;
    private WindChimeColors colors = WindChimeColors.DEFAULT;

    public WindChimeBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.WIND_CHIME.get(), pos, blockState);
    }

    public static void clientTick(Level level, BlockPos pos, BlockState state, WindChimeBlockEntity blockEntity) {
        if (!blockEntity.physicsActive) {
            return;
        }
        blockEntity.savePreviousAngles();
        blockEntity.integratePhysics();
        blockEntity.trySleepPhysics();
    }

    private static boolean isNearZero(float value, float epsilon) {
        return Math.abs(value) < epsilon;
    }

    private static float integrateSwingVelocity(
            float velocity, float angle, float spring, float damping,
            float softLimit, float limitStrength, float maxVelocity
    ) {
        float excess = Math.max(Math.abs(angle) - softLimit, 0.0F);
        float limitForce = Math.copySign(excess * excess * limitStrength, angle);
        return Mth.clamp(
                (velocity - angle * spring - limitForce) * damping,
                -maxVelocity, maxVelocity
        );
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
        sendImpulse(level, IMPULSE_X_EVENT, impulse.x);
        sendImpulse(level, IMPULSE_Y_EVENT, impulse.y);
        sendImpulse(level, IMPULSE_Z_EVENT, impulse.z);
        long gameTime = level.getGameTime();
        if (gameTime - lastSoundGameTime >= SOUND_COOLDOWN_TICKS) {
            playSound(level, 0.8F, 0.95F, 1.05F);
            lastSoundGameTime = gameTime;
        }
    }

    public void playAmbientSound(Level level) {
        long gameTime = level.getGameTime();
        if (gameTime - lastSoundGameTime >= SOUND_COOLDOWN_TICKS) {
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
            addAngularImpulse(impulse);
        }
        return true;
    }

    private void sendImpulse(Level level, int event, double value) {
        int packed = packImpulse(value);
        if (packed != 0) {
            level.blockEvent(worldPosition, getBlockState().getBlock(), event, packed);
        }
    }

    public float getBodyX(float partialTick) {
        return Mth.lerp(partialTick, bodyXOld, bodyX);
    }

    public float getBodyY(float partialTick) {
        return Mth.lerp(partialTick, bodyYOld, bodyY);
    }

    public float getBodyZ(float partialTick) {
        return Mth.lerp(partialTick, bodyZOld, bodyZ);
    }

    public float getMainX(float partialTick) {
        return Mth.lerp(partialTick, mainXOld, mainX);
    }

    public float getMainY(float partialTick) {
        return Mth.lerp(partialTick, mainYOld, mainY);
    }

    public float getMainZ(float partialTick) {
        return Mth.lerp(partialTick, mainZOld, mainZ);
    }

    public float getNaturalMotionWeight(float partialTick) {
        float influence = Mth.lerp(partialTick, interactionInfluenceOld, interactionInfluence);
        float smoothInfluence = influence * influence * (3.0F - 2.0F * influence);
        return 1.0F - smoothInfluence * MAX_NATURAL_MOTION_SUPPRESSION;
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

    private void addAngularImpulse(Vec3 impulse) {
        physicsActive = true;
        bodyVelocityX = Mth.clamp(
                bodyVelocityX + (float) impulse.x, -BODY_MAX_VELOCITY, BODY_MAX_VELOCITY);
        bodyVelocityY = Mth.clamp(
                bodyVelocityY + (float) impulse.y, -BODY_MAX_VELOCITY, BODY_MAX_VELOCITY);
        bodyVelocityZ = Mth.clamp(
                bodyVelocityZ + (float) impulse.z, -BODY_MAX_VELOCITY, BODY_MAX_VELOCITY);
        mainVelocityX = Mth.clamp(
                mainVelocityX + (float) impulse.x * 1.45F, -MAIN_MAX_VELOCITY, MAIN_MAX_VELOCITY);
        mainVelocityY = Mth.clamp(
                mainVelocityY + (float) impulse.y * 1.7F, -MAIN_MAX_VELOCITY, MAIN_MAX_VELOCITY);
        mainVelocityZ = Mth.clamp(
                mainVelocityZ + (float) impulse.z * 1.45F, -MAIN_MAX_VELOCITY, MAIN_MAX_VELOCITY);
        float impulseInfluence = Mth.clamp((float) (impulse.length() / MAX_IMPULSE), 0.0F, 1.0F);
        interactionInfluence = Math.max(interactionInfluence, impulseInfluence);
    }

    private void savePreviousAngles() {
        bodyXOld = bodyX;
        bodyYOld = bodyY;
        bodyZOld = bodyZ;
        mainXOld = mainX;
        mainYOld = mainY;
        mainZOld = mainZ;
        interactionInfluenceOld = interactionInfluence;
    }

    private void integratePhysics() {
        bodyVelocityX = integrateSwingVelocity(
                bodyVelocityX, bodyX, BODY_SPRING, BODY_DAMPING,
                BODY_SOFT_LIMIT, BODY_LIMIT_STRENGTH, BODY_MAX_VELOCITY);
        bodyVelocityY = integrateSwingVelocity(
                bodyVelocityY, bodyY, BODY_SPRING * 0.5F, BODY_Y_DAMPING,
                BODY_SOFT_LIMIT, BODY_LIMIT_STRENGTH, BODY_MAX_VELOCITY);
        bodyVelocityZ = integrateSwingVelocity(
                bodyVelocityZ, bodyZ, BODY_SPRING, BODY_DAMPING,
                BODY_SOFT_LIMIT, BODY_LIMIT_STRENGTH, BODY_MAX_VELOCITY);
        bodyX += bodyVelocityX;
        bodyY += bodyVelocityY;
        bodyZ += bodyVelocityZ;

        mainVelocityX = integrateSwingVelocity(
                mainVelocityX, mainX, MAIN_SPRING, MAIN_DAMPING,
                MAIN_SOFT_LIMIT, MAIN_LIMIT_STRENGTH, MAIN_MAX_VELOCITY);
        mainVelocityY = integrateSwingVelocity(
                mainVelocityY, mainY, MAIN_SPRING * 0.5F, MAIN_Y_DAMPING,
                MAIN_SOFT_LIMIT, MAIN_LIMIT_STRENGTH, MAIN_MAX_VELOCITY);
        mainVelocityZ = integrateSwingVelocity(
                mainVelocityZ, mainZ, MAIN_SPRING, MAIN_DAMPING,
                MAIN_SOFT_LIMIT, MAIN_LIMIT_STRENGTH, MAIN_MAX_VELOCITY);
        mainX += mainVelocityX;
        mainY += mainVelocityY;
        mainZ += mainVelocityZ;

        float targetInfluence = calculateInteractionInfluence();
        float blendSpeed = targetInfluence > interactionInfluence
                ? INTERACTION_BLEND_IN
                : INTERACTION_BLEND_OUT;
        interactionInfluence = Mth.lerp(blendSpeed, interactionInfluence, targetInfluence);
        if (interactionInfluence < 0.001F && targetInfluence == 0.0F) {
            interactionInfluence = 0.0F;
        }
    }

    private void trySleepPhysics() {
        if (!isNearZero(bodyX, REST_ANGLE_EPSILON)
                || !isNearZero(bodyY, REST_ANGLE_EPSILON)
                || !isNearZero(bodyZ, REST_ANGLE_EPSILON)
                || !isNearZero(mainX, REST_ANGLE_EPSILON)
                || !isNearZero(mainY, REST_ANGLE_EPSILON)
                || !isNearZero(mainZ, REST_ANGLE_EPSILON)
                || !isNearZero(bodyVelocityX, REST_VELOCITY_EPSILON)
                || !isNearZero(bodyVelocityY, REST_VELOCITY_EPSILON)
                || !isNearZero(bodyVelocityZ, REST_VELOCITY_EPSILON)
                || !isNearZero(mainVelocityX, REST_VELOCITY_EPSILON)
                || !isNearZero(mainVelocityY, REST_VELOCITY_EPSILON)
                || !isNearZero(mainVelocityZ, REST_VELOCITY_EPSILON)
                || interactionInfluence >= REST_INFLUENCE_EPSILON) {
            return;
        }

        bodyX = bodyY = bodyZ = 0.0F;
        bodyXOld = bodyYOld = bodyZOld = 0.0F;
        bodyVelocityX = bodyVelocityY = bodyVelocityZ = 0.0F;
        mainX = mainY = mainZ = 0.0F;
        mainXOld = mainYOld = mainZOld = 0.0F;
        mainVelocityX = mainVelocityY = mainVelocityZ = 0.0F;
        interactionInfluence = interactionInfluenceOld = 0.0F;
        physicsActive = false;
    }

    private float calculateInteractionInfluence() {
        float bodyMotion = Math.max(
                Math.max(Math.abs(bodyX), Math.abs(bodyZ)) / BODY_SOFT_LIMIT,
                Math.max(Math.abs(bodyVelocityX), Math.abs(bodyVelocityZ)) / BODY_MAX_VELOCITY
        );
        float mainMotion = Math.max(
                Math.max(Math.abs(mainX), Math.abs(mainZ)) / MAIN_SOFT_LIMIT,
                Math.max(Math.abs(mainVelocityX), Math.abs(mainVelocityZ)) / MAIN_MAX_VELOCITY
        );
        return Mth.clamp(Math.max(bodyMotion, mainMotion), 0.0F, 1.0F);
    }
}
