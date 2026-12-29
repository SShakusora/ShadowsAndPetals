package com.sshakusora.shadowsandpetals.common.block.windchime;

import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;

/**
 * A breeze shared by every wind chime a client shows, so that gusts visibly travel from one chime to the next.
 */
final class WindField {
    /**
     * Blocks per tick.
     */
    private static final double DRIFT_SPEED = 0.35D;
    private static final double GUST_SIZE = 14.0D;
    private static final double TURBULENCE_SIZE = 2.5D;
    private static final double SWIRL_SIZE = 9.0D;
    private static final double DIRECTION_PERIOD = 2400.0D;
    private static final float TURBULENCE = 0.25F;

    private static final int GUST_SEED = 1;
    private static final int DIRECTION_SEED = 2;

    private static long lastGameTime = Long.MIN_VALUE;
    private static long age;
    private static double offsetX;
    private static double offsetZ;
    private static float directionX = 1.0F;
    private static float directionZ;
    private static float breeze;
    private static float gust;

    private WindField() {
    }

    /**
     * Moves the wind on by one tick. Only the first call in each tick has an effect.
     */
    static void advance(Level level) {
        long gameTime = level.getGameTime();
        if (gameTime == lastGameTime) {
            return;
        }
        lastGameTime = gameTime;
        // The drift is accumulated instead of derived from the game time, which the server may correct at any moment.
        age++;
        float angle = noise(age / DIRECTION_PERIOD, 0.0D, DIRECTION_SEED) * Mth.TWO_PI;
        directionX = Mth.cos(angle);
        directionZ = Mth.sin(angle);
        offsetX += directionX * DRIFT_SPEED;
        offsetZ += directionZ * DRIFT_SPEED;

        float rain = level.getRainLevel(1.0F);
        float thunder = level.getThunderLevel(1.0F);
        breeze = 1.5F + rain * 1.5F + thunder * 2.0F;
        gust = 8.0F + rain * 5.0F + thunder * 7.0F;
    }

    static float directionX() {
        return directionX;
    }

    static float directionZ() {
        return directionZ;
    }

    /**
     * The wind strength at a position, including lulls and gusts.
     */
    static float strength(double x, double z) {
        float noise = noise((x - offsetX) / GUST_SIZE, (z - offsetZ) / GUST_SIZE, GUST_SEED) * 0.5F + 0.5F;
        float gustiness = Mth.clamp((noise - 0.35F) / 0.6F, 0.0F, 1.0F);
        return breeze + gust * gustiness * gustiness * (3.0F - 2.0F * gustiness);
    }

    /**
     * Fast, small-scale variation relative to the wind strength. Different seeds give independent values.
     */
    static float turbulence(double x, double z, int seed) {
        return TURBULENCE * noise((x - offsetX) / TURBULENCE_SIZE, (z - offsetZ) / TURBULENCE_SIZE, seed);
    }

    /**
     * Slow turning of the air between -1 and 1, lasting long enough to wind up a hanging part.
     */
    static float swirl(double x, double z, int seed) {
        return noise((x - offsetX) / SWIRL_SIZE, (z - offsetZ) / SWIRL_SIZE, seed);
    }

    /**
     * Smooth value noise between -1 and 1.
     */
    private static float noise(double x, double z, int seed) {
        int cellX = Mth.floor(x);
        int cellZ = Mth.floor(z);
        float alongX = smooth((float) (x - cellX));
        float alongZ = smooth((float) (z - cellZ));
        float value = (float) Mth.lerp2(alongX, alongZ,
                corner(cellX, cellZ, seed), corner(cellX + 1, cellZ, seed),
                corner(cellX, cellZ + 1, seed), corner(cellX + 1, cellZ + 1, seed));
        return value * 2.0F - 1.0F;
    }

    private static float smooth(float value) {
        return value * value * (3.0F - 2.0F * value);
    }

    private static float corner(int x, int z, int seed) {
        int hash = Mth.murmurHash3Mixer(x * 0x1F1F1F1F ^ Mth.murmurHash3Mixer(z + seed * 0x9E3779B9));
        return (hash >>> 8) / (float) 0xFFFFFF;
    }
}
