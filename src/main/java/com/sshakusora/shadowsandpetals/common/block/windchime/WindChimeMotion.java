package com.sshakusora.shadowsandpetals.common.block.windchime;

import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;

/**
 * The client-side swing of one wind chime: a bell hanging from the block above, and a vane hanging from the bell.
 * <p>
 * Tilts are world-space angles in degrees. The bell drags the vane along, but the light vane does not pull back, which
 * keeps the simulation stable. Chimes that have not been drawn recently are not simulated.
 */
public final class WindChimeMotion {
    private static final int SLEEP_DELAY = 10;
    private static final int SHELTER_CHECK_INTERVAL = 40;
    private static final float MIN_EXPOSURE = 0.15F;

    private static final float BODY_SPEED = Mth.TWO_PI / 30.0F;
    private static final float BODY_DAMPING = 0.055F;
    private static final float BODY_LIMIT = 22.0F;
    private static final float BODY_MAX_VELOCITY = 7.0F;
    private static final float BODY_WIND = 0.7F;
    private static final float BODY_IMPULSE = 0.85F;

    private static final float VANE_SPEED = Mth.TWO_PI / 23.0F;
    private static final float VANE_DAMPING = 0.09F;
    private static final float VANE_LIMIT = 30.0F;
    private static final float VANE_MAX_VELOCITY = 9.0F;
    private static final float VANE_WIND = 1.15F;
    /**
     * How strongly the vane lags behind when the bell it hangs from accelerates.
     */
    private static final float VANE_DRAG = 0.4F;
    private static final float LIMIT_STRENGTH = 0.006F;

    private static final float BODY_TWIST_SPEED = Mth.TWO_PI / 60.0F;
    private static final float BODY_TWIST_DAMPING = 0.12F;
    private static final float BODY_TWIST_MAX_VELOCITY = 12.0F;
    private static final float BODY_TWIST_WIND = 3.0F;

    private static final float VANE_TWIST_SPEED = Mth.TWO_PI / 60.0F;
    private static final float VANE_TWIST_DAMPING = 0.1F;
    private static final float VANE_TWIST_MAX_VELOCITY = 18.0F;
    private static final float VANE_TWIST_WIND = 6.0F;
    private static final float VANE_SWIRL_WIND = 16.0F;

    private static final int GUST_TURBULENCE = 11;
    private static final int CROSSWIND_TURBULENCE = 12;
    private static final int TWIST_TURBULENCE = 13;

    private final Swing bodyX = new Swing();
    private final Swing bodyZ = new Swing();
    private final Swing bodyTwist = new Swing();
    private final Swing vaneX = new Swing();
    private final Swing vaneZ = new Swing();
    private final Swing vaneTwist = new Swing();

    /**
     * Slightly different for every position, so neighboring chimes drift out of step.
     */
    private final float speed;
    private final int shelterCheckOffset;
    private final int swirlSeed;
    private int ticks;
    private int ticksSinceDrawn;
    private float exposure = -1.0F;
    private float targetExposure;

    public WindChimeMotion(BlockPos pos) {
        int hash = Mth.murmurHash3Mixer(pos.hashCode());
        speed = 0.92F + 0.16F * (hash >>> 24) / 255.0F;
        shelterCheckOffset = (hash & 0xFFFF) % SHELTER_CHECK_INTERVAL;
        swirlSeed = hash;
    }

    private static float acceleration(Swing swing, float target, float speed, float damping, float limit) {
        float excess = Math.max(Math.abs(swing.angle) - limit, 0.0F);
        return speed * speed * (target - swing.angle)
                - 2.0F * damping * speed * swing.velocity
                - Math.copySign(excess * excess * LIMIT_STRENGTH, swing.angle);
    }

    public void markDrawn() {
        ticksSinceDrawn = 0;
    }

    public void push(Vec3 impulse) {
        if (isAsleep()) {
            // Otherwise the swing would start whenever the chime next comes into view.
            return;
        }
        bodyX.push((float) impulse.x * BODY_IMPULSE, BODY_MAX_VELOCITY);
        bodyZ.push((float) impulse.z * BODY_IMPULSE, BODY_MAX_VELOCITY);
        bodyTwist.push((float) impulse.y, BODY_TWIST_MAX_VELOCITY);
        vaneX.push((float) impulse.x, VANE_MAX_VELOCITY);
        vaneZ.push((float) impulse.z, VANE_MAX_VELOCITY);
        vaneTwist.push((float) impulse.y * 1.7F, VANE_TWIST_MAX_VELOCITY);
    }

    public void tick(Level level, BlockPos pos) {
        if (isAsleep()) {
            return;
        }
        if (++ticksSinceDrawn > SLEEP_DELAY) {
            settle();
            return;
        }

        WindField.advance(level);
        updateExposure(level, pos);
        double x = pos.getX();
        double z = pos.getZ();
        float strength = WindField.strength(x, z) * exposure;
        float along = strength * (1.0F + WindField.turbulence(x, z, GUST_TURBULENCE));
        float across = strength * WindField.turbulence(x, z, CROSSWIND_TURBULENCE);
        float twist = strength * WindField.turbulence(x, z, TWIST_TURBULENCE);
        float swirl = strength * WindField.swirl(x, z, swirlSeed);
        // Hanging parts move towards +z when rotated by a negative angle around x, and towards +x around z.
        float windX = -(along * WindField.directionZ() + across * WindField.directionX());
        float windZ = along * WindField.directionX() - across * WindField.directionZ();

        swing(bodyX, vaneX, windX);
        swing(bodyZ, vaneZ, windZ);
        bodyTwist.step(acceleration(bodyTwist, twist * BODY_TWIST_WIND, BODY_TWIST_SPEED * speed,
                BODY_TWIST_DAMPING, Float.MAX_VALUE), BODY_TWIST_MAX_VELOCITY);
        float vaneTwistTarget = bodyTwist.angle + twist * VANE_TWIST_WIND + swirl * VANE_SWIRL_WIND;
        vaneTwist.step(acceleration(vaneTwist, vaneTwistTarget, VANE_TWIST_SPEED * speed,
                VANE_TWIST_DAMPING, Float.MAX_VALUE), VANE_TWIST_MAX_VELOCITY);
    }

    public float bodyX(float partialTick) {
        return bodyX.at(partialTick);
    }

    public float bodyZ(float partialTick) {
        return bodyZ.at(partialTick);
    }

    public float bodyTwist(float partialTick) {
        return bodyTwist.at(partialTick);
    }

    public float vaneX(float partialTick) {
        return vaneX.at(partialTick);
    }

    public float vaneZ(float partialTick) {
        return vaneZ.at(partialTick);
    }

    public float vaneTwist(float partialTick) {
        return vaneTwist.at(partialTick);
    }

    private void swing(Swing body, Swing vane, float wind) {
        float bodyAcceleration = acceleration(
                body, wind * BODY_WIND, BODY_SPEED * speed, BODY_DAMPING, BODY_LIMIT);
        body.step(bodyAcceleration, BODY_MAX_VELOCITY);
        float vaneAcceleration = acceleration(
                vane, wind * VANE_WIND, VANE_SPEED * speed, VANE_DAMPING, VANE_LIMIT);
        vane.step(vaneAcceleration - bodyAcceleration * VANE_DRAG, VANE_MAX_VELOCITY);
    }

    private void updateExposure(Level level, BlockPos pos) {
        if (exposure < 0.0F || (ticks + shelterCheckOffset) % SHELTER_CHECK_INTERVAL == 0) {
            float skyLight = level.getBrightness(LightLayer.SKY, pos) / 15.0F;
            targetExposure = Mth.lerp(skyLight * skyLight, MIN_EXPOSURE, 1.0F);
        }
        ticks++;
        exposure = exposure < 0.0F ? targetExposure : Mth.lerp(0.05F, exposure, targetExposure);
    }

    private boolean isAsleep() {
        return ticksSinceDrawn > SLEEP_DELAY;
    }

    private void settle() {
        // Keep the pose steady for the frames drawn before the next tick wakes the chime up.
        for (Swing swing : new Swing[]{bodyX, bodyZ, bodyTwist, vaneX, vaneZ, vaneTwist}) {
            swing.oldAngle = swing.angle;
        }
    }

    private static final class Swing {
        private float angle;
        private float oldAngle;
        private float velocity;

        private void push(float amount, float maxVelocity) {
            velocity = Mth.clamp(velocity + amount, -maxVelocity, maxVelocity);
        }

        private void step(float acceleration, float maxVelocity) {
            oldAngle = angle;
            push(acceleration, maxVelocity);
            angle += velocity;
        }

        private float at(float partialTick) {
            return Mth.lerp(partialTick, oldAngle, angle);
        }
    }
}
