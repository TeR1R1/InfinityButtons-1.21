package net.larsmans.infinitybuttons.particle;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DiamondSparkleParticleTest {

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
}
