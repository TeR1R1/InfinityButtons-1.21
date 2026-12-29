package net.larsmans.infinitybuttons.particle;

import net.larsmans.infinitybuttons.client.RecordingClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.util.RandomSource;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DiamondSparkleParticleTest {

    private static final SpriteSet EMPTY_SPRITE_SET = new SpriteSet() {
        @Override
        public TextureAtlasSprite get(int age, int lifetime) {
            return null;
        }

        @Override
        public TextureAtlasSprite get(RandomSource random) {
            return null;
        }
    };

    @Test
    void testFactoryPreservesInitialVelocityAndKeepsAmbientParticlesStationary() {
        RecordingClientLevel level = RecordingClientLevel.create();
        DiamondSparkleParticle.Factory factory = new DiamondSparkleParticle.Factory(EMPTY_SPRITE_SET);

        Particle burstParticle = factory.createParticle(null, level, 1.0d, 2.0d, 3.0d, 0.08d, 0.12d, -0.05d);
        DiamondSparkleParticle burst = assertInstanceOf(DiamondSparkleParticle.class, burstParticle);
        assertEquals(0.08d, burst.velocityX(), 1.0e-9d);
        assertEquals(0.12d, burst.velocityY(), 1.0e-9d);
        assertEquals(-0.05d, burst.velocityZ(), 1.0e-9d);

        Particle ambientParticle = factory.createParticle(null, level, 1.0d, 2.0d, 3.0d, 0.0d, 0.0d, 0.0d);
        DiamondSparkleParticle ambient = assertInstanceOf(DiamondSparkleParticle.class, ambientParticle);
        assertEquals(0.0d, ambient.velocityX(), 1.0e-9d);
        assertEquals(0.0d, ambient.velocityY(), 1.0e-9d);
        assertEquals(0.0d, ambient.velocityZ(), 1.0e-9d);
    }

    @Test
    void testComputeAlphaFadeInPlateauFadeOutAndClamping() {
        int lifetime = 20;

        // Fade-in start and ramp (fadeInAge = 4.0f)
        assertEquals(0.0f, DiamondSparkleParticle.computeAlpha(0, lifetime), 1e-6f);
        assertEquals(0.5f, DiamondSparkleParticle.computeAlpha(2, lifetime), 1e-6f);
        assertEquals(1.0f, DiamondSparkleParticle.computeAlpha(4, lifetime), 1e-6f);

        // Plateau [4, 12]
        assertEquals(1.0f, DiamondSparkleParticle.computeAlpha(8, lifetime), 1e-6f);
        assertEquals(1.0f, DiamondSparkleParticle.computeAlpha(12, lifetime), 1e-6f);

        // Fade-out midpoint (fadeOutAge = 12.0f, remaining = 8.0f -> age 16 is 0.5f)
        assertEquals(0.5f, DiamondSparkleParticle.computeAlpha(16, lifetime), 1e-6f);

        // Lifetime end reaches 0.0f smoothly instead of 0.333f
        assertEquals(0.0f, DiamondSparkleParticle.computeAlpha(20, lifetime), 1e-6f);

        // Monotonic non-increasing fade-out across [12, 20] and always within [0.0f, 1.0f]
        float previous = 1.0f;
        for (int age = 12; age <= 20; age++) {
            float alpha = DiamondSparkleParticle.computeAlpha(age, lifetime);
            assertTrue(alpha >= 0.0f && alpha <= 1.0f, "Alpha out of [0, 1] at age=" + age + ": " + alpha);
            assertTrue(alpha <= previous + 1e-6f, "Fade-out alpha should not increase at age=" + age);
            previous = alpha;
        }
    }

    @Test
    void testComputeAlphaHandlesOutOfBoundsAgeAndNonPositiveLifetimeSafely() {
        assertEquals(0.0f, DiamondSparkleParticle.computeAlpha(-5, 20), 1e-6f);
        assertEquals(0.0f, DiamondSparkleParticle.computeAlpha(21, 20), 1e-6f);
        assertEquals(0.0f, DiamondSparkleParticle.computeAlpha(100, 20), 1e-6f);

        assertEquals(0.0f, DiamondSparkleParticle.computeAlpha(0, 0), 1e-6f);
        assertEquals(0.0f, DiamondSparkleParticle.computeAlpha(5, 0), 1e-6f);
        assertEquals(0.0f, DiamondSparkleParticle.computeAlpha(5, -10), 1e-6f);
        assertEquals(0.0f, DiamondSparkleParticle.computeAlpha(-1, -10), 1e-6f);
    }

    @Test
    void testTickAdvancesAgeUpdatesAlphaAndMarksRemovedAtLifetime() {
        RecordingClientLevel level = RecordingClientLevel.create();
        int lifetime = 20;
        DiamondSparkleParticle.Factory factory = new DiamondSparkleParticle.Factory(EMPTY_SPRITE_SET);
        DiamondSparkleParticle particle = assertInstanceOf(
                DiamondSparkleParticle.class,
                factory.createParticle(null, level, 1.0d, 2.0d, 3.0d, 0.0d, 0.0d, 0.0d)
        );
        particle.setLifetime(lifetime);

        assertEquals(0, particle.currentAge());
        assertEquals(0.0f, particle.currentAlpha(), 1e-6f);
        assertFalse(particle.isRemoved());
        assertTrue(particle.isAlive());

        for (int expectedAge = 1; expectedAge <= lifetime; expectedAge++) {
            particle.tick();
            assertEquals(expectedAge, particle.currentAge(), "Expected age to advance on tick " + expectedAge);
            assertEquals(
                    DiamondSparkleParticle.computeAlpha(expectedAge, lifetime),
                    particle.currentAlpha(),
                    1e-6f,
                    "Expected instance alpha to match computeAlpha at age " + expectedAge
            );
            assertFalse(particle.isRemoved(), "Particle should remain alive through age " + expectedAge);
        }

        // Next tick reaches super.tick()'s `this.age++ >= this.lifetime` removal threshold
        particle.tick();
        assertTrue(particle.isRemoved(), "Particle should be marked removed once age exceeds lifetime");
        assertFalse(particle.isAlive(), "Particle should report not alive once removed");
        assertEquals(0.0f, particle.currentAlpha(), 1e-6f);
    }
}
