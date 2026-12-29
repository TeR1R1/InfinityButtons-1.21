package net.larsmans.infinitybuttons.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;

public class DiamondSparkleParticle extends TextureSheetParticle {
    protected DiamondSparkleParticle(ClientLevel level, double x, double y, double z, SpriteSet sprites) {
        this(level, x, y, z, 0.0d, 0.0d, 0.0d, sprites);
    }

    protected DiamondSparkleParticle(
            ClientLevel level,
            double x,
            double y,
            double z,
            double xd,
            double yd,
            double zd,
            SpriteSet sprites
    ) {
        super(level, x, y, z);
        this.xd = xd;
        this.yd = yd;
        this.zd = zd;
        this.friction = 0.96f;
        this.quadSize *= 0.75f;
        this.hasPhysics = false;
        this.pickSprite(sprites);
    }

    @Override
    public void tick() {
        super.tick();
        setAlpha(computeAlpha(this.age, this.getLifetime()));
    }

    public static float computeAlpha(int age, int lifetime) {
        if (lifetime <= 0 || age <= 0 || age >= lifetime) {
            return 0.0f;
        }
        float fadeInAge = lifetime * 0.2f;
        float fadeOutAge = lifetime * 0.6f;
        float rawAlpha;
        if (age <= fadeInAge) {
            rawAlpha = age / fadeInAge;
        } else if (age >= fadeOutAge) {
            rawAlpha = 1.0f - (age - fadeOutAge) / (lifetime - fadeOutAge);
        } else {
            rawAlpha = 1.0f;
        }
        return Math.max(0.0f, Math.min(1.0f, rawAlpha));
    }

    @Override
    protected int getLightColor(float partialTick) {
        return 0xF000F0;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    double velocityX() {
        return this.xd;
    }

    double velocityY() {
        return this.yd;
    }

    double velocityZ() {
        return this.zd;
    }

    int currentAge() {
        return this.age;
    }

    float currentAlpha() {
        return this.alpha;
    }

    boolean isRemoved() {
        return this.removed;
    }

    public static class Factory implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet sprites;

        public Factory(SpriteSet sprites) {
            this.sprites = sprites;
        }

        @Override
        public Particle createParticle(SimpleParticleType type, ClientLevel level, double x, double y, double z, double xd, double yd, double zd) {
            DiamondSparkleParticle particle = new DiamondSparkleParticle(level, x, y, z, xd, yd, zd, this.sprites);
            particle.setLifetime(level.random.nextInt(30) + 10);
            particle.setAlpha(0);
            return particle;
        }
    }
}
