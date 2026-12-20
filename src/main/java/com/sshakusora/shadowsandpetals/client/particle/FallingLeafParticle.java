package com.sshakusora.shadowsandpetals.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;

public class FallingLeafParticle extends TextureSheetParticle {
    private static final float ACCELERATION_SCALE = 0.0025F;
    private static final int LIFETIME = 300;

    private float rotationSpeed;
    private final float spinAcceleration;
    private final float sideAcceleration;
    private final boolean swirl;
    private final boolean flowAway;
    private final double flowX;
    private final double flowZ;
    private final double swirlPeriod;

    private FallingLeafParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites,
                                float fallAcceleration, float sideAcceleration, boolean swirl,
                                boolean flowAway, float scale, float startVelocity) {
        super(level, x, y, z);
        this.setSprite(sprites.get(level.random));
        this.rotationSpeed = (float) Math.toRadians(this.random.nextBoolean() ? -30.0F : 30.0F);
        this.spinAcceleration = (float) Math.toRadians(this.random.nextBoolean() ? -5.0F : 5.0F);
        this.sideAcceleration = sideAcceleration;
        this.swirl = swirl;
        this.flowAway = flowAway;
        this.lifetime = LIFETIME;
        this.gravity = fallAcceleration * 1.2F * ACCELERATION_SCALE;
        float size = scale * (this.random.nextBoolean() ? 0.05F : 0.075F);
        this.quadSize = size;
        this.setSize(size, size);
        this.friction = 1.0F;
        this.yd = -startVelocity;

        float particleRandom = this.random.nextFloat();
        this.flowX = Math.cos(Math.toRadians(particleRandom * 60.0F)) * this.sideAcceleration;
        this.flowZ = Math.sin(Math.toRadians(particleRandom * 60.0F)) * this.sideAcceleration;
        this.swirlPeriod = Math.toRadians(1000.0F + particleRandom * 3000.0F);
    }

    @Override
    public void tick() {
        this.xo = this.x;
        this.yo = this.y;
        this.zo = this.z;
        if (this.lifetime-- <= 0) {
            this.remove();
            return;
        }

        float aliveTicks = LIFETIME - this.lifetime;
        float relativeAge = Math.min(aliveTicks / LIFETIME, 1.0F);
        double accelerationX = 0.0D;
        double accelerationZ = 0.0D;
        if (this.flowAway) {
            accelerationX += this.flowX * Math.pow(relativeAge, 1.25D);
            accelerationZ += this.flowZ * Math.pow(relativeAge, 1.25D);
        }
        if (this.swirl) {
            accelerationX += relativeAge * Math.cos(relativeAge * this.swirlPeriod) * this.sideAcceleration;
            accelerationZ += relativeAge * Math.sin(relativeAge * this.swirlPeriod) * this.sideAcceleration;
        }

        this.xd += accelerationX * ACCELERATION_SCALE;
        this.zd += accelerationZ * ACCELERATION_SCALE;
        this.yd -= this.gravity;
        this.rotationSpeed += this.spinAcceleration / 20.0F;
        this.oRoll = this.roll;
        this.roll += this.rotationSpeed / 20.0F;
        this.move(this.xd, this.yd, this.zd);
        if (this.onGround || this.lifetime < LIFETIME - 1 && (this.xd == 0.0D || this.zd == 0.0D)) {
            this.remove();
            return;
        }

        this.xd *= this.friction;
        this.yd *= this.friction;
        this.zd *= this.friction;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }

    private static Particle create(SpriteSet sprites, ClientLevel level, double x, double y, double z,
                                   float fallAcceleration, float sideAcceleration, boolean swirl,
                                   boolean flowAway, float scale, float startVelocity) {
        return new FallingLeafParticle(level, x, y, z, sprites, fallAcceleration, sideAcceleration,
                swirl, flowAway, scale, startVelocity);
    }

    public static class GinkgoProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public GinkgoProvider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                                       double speedX, double speedY, double speedZ) {
            return create(this.sprites, level, x, y, z, 0.06F, 9.0F, true, false, 2.2F, 0.018F);
        }
    }

    public static class MapleProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public MapleProvider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                                       double speedX, double speedY, double speedZ) {
            return create(this.sprites, level, x, y, z, 0.09F, 8.5F, true, false, 1.8F, 0.024F);
        }
    }

    public static class SakuraProvider implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public SakuraProvider(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z,
                                       double speedX, double speedY, double speedZ) {
            return create(this.sprites, level, x, y, z, 0.25F, 2.0F, false, true, 1.0F, 0.0F);
        }
    }
}
