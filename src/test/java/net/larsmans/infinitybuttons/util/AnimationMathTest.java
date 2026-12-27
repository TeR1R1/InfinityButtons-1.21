package net.larsmans.infinitybuttons.util;

import net.larsmans.infinitybuttons.client.animation.EasingCurves;
import net.larsmans.infinitybuttons.compat.bop.BopFantasyAnimation;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightKitchenAnimation;
import net.larsmans.infinitybuttons.compat.supplementaries.MechanismAnimationCurves;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesRunicAnimation;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class AnimationMathTest {

    private static final float EPSILON = 1.0e-5f;

    @Test
    void testClamp01HandlesBoundariesOutOfRangeNaNAndInfinities() {
        assertEquals(0.0f, AnimationMath.clamp01(0.0f), EPSILON);
        assertEquals(1.0f, AnimationMath.clamp01(1.0f), EPSILON);
        assertEquals(0.37f, AnimationMath.clamp01(0.37f), EPSILON);
        assertEquals(0.0f, AnimationMath.clamp01(-0.001f), EPSILON);
        assertEquals(0.0f, AnimationMath.clamp01(-500.0f), EPSILON);
        assertEquals(1.0f, AnimationMath.clamp01(1.001f), EPSILON);
        assertEquals(1.0f, AnimationMath.clamp01(500.0f), EPSILON);
        assertEquals(0.0f, AnimationMath.clamp01(Float.NaN), EPSILON);
        assertEquals(0.0f, AnimationMath.clamp01(Float.NEGATIVE_INFINITY), EPSILON);
        assertEquals(1.0f, AnimationMath.clamp01(Float.POSITIVE_INFINITY), EPSILON);
    }

    @Test
    void testEaseOutCubicBoundariesClampingAndMonotonicity() {
        assertEquals(0.0f, AnimationMath.easeOutCubic(-2.0f), EPSILON);
        assertEquals(0.0f, AnimationMath.easeOutCubic(0.0f), EPSILON);
        assertEquals(1.0f, AnimationMath.easeOutCubic(1.0f), EPSILON);
        assertEquals(1.0f, AnimationMath.easeOutCubic(3.0f), EPSILON);
        assertEquals(0.0f, AnimationMath.easeOutCubic(Float.NaN), EPSILON);
        assertEquals(0.0f, AnimationMath.easeOutCubic(Float.NEGATIVE_INFINITY), EPSILON);
        assertEquals(1.0f, AnimationMath.easeOutCubic(Float.POSITIVE_INFINITY), EPSILON);

        float previous = -1.0f;
        for (int i = 0; i <= 100; i++) {
            float t = i / 100.0f;
            float value = AnimationMath.easeOutCubic(t);
            assertTrue(value >= previous, "easeOutCubic must be monotonically non-decreasing at t=" + t);
            assertTrue(value >= 0.0f && value <= 1.0f, "easeOutCubic must stay in [0, 1] at t=" + t);
            previous = value;
        }
        assertEquals(0.875f, AnimationMath.easeOutCubic(0.5f), EPSILON);
    }

    @Test
    void testEaseInOutCubicBoundariesClampingMonotonicityAndSymmetry() {
        assertEquals(0.0f, AnimationMath.easeInOutCubic(-1.5f), EPSILON);
        assertEquals(0.0f, AnimationMath.easeInOutCubic(0.0f), EPSILON);
        assertEquals(0.5f, AnimationMath.easeInOutCubic(0.5f), EPSILON);
        assertEquals(1.0f, AnimationMath.easeInOutCubic(1.0f), EPSILON);
        assertEquals(1.0f, AnimationMath.easeInOutCubic(2.5f), EPSILON);
        assertEquals(0.0f, AnimationMath.easeInOutCubic(Float.NaN), EPSILON);
        assertEquals(0.0f, AnimationMath.easeInOutCubic(Float.NEGATIVE_INFINITY), EPSILON);
        assertEquals(1.0f, AnimationMath.easeInOutCubic(Float.POSITIVE_INFINITY), EPSILON);

        float previous = -1.0f;
        for (int i = 0; i <= 100; i++) {
            float t = i / 100.0f;
            float value = AnimationMath.easeInOutCubic(t);
            assertTrue(value >= previous, "easeInOutCubic must be monotonically non-decreasing at t=" + t);
            assertTrue(value >= 0.0f && value <= 1.0f, "easeInOutCubic must stay in [0, 1] at t=" + t);
            assertEquals(1.0f, value + AnimationMath.easeInOutCubic(1.0f - t), EPSILON);
            previous = value;
        }
    }

    @Test
    void testEaseOutBackBoundariesOvershootAndNegativeOrNaNOvershootGuard() {
        assertEquals(0.0f, AnimationMath.easeOutBack(-0.5f), EPSILON);
        assertEquals(0.0f, AnimationMath.easeOutBack(0.0f), EPSILON);
        assertEquals(1.0f, AnimationMath.easeOutBack(1.0f), EPSILON);
        assertEquals(1.0f, AnimationMath.easeOutBack(4.0f), EPSILON);
        assertEquals(0.0f, AnimationMath.easeOutBack(Float.NaN), EPSILON);
        assertEquals(0.0f, AnimationMath.easeOutBack(Float.NEGATIVE_INFINITY), EPSILON);
        assertEquals(1.0f, AnimationMath.easeOutBack(Float.POSITIVE_INFINITY), EPSILON);

        float maxVal = Float.NEGATIVE_INFINITY;
        for (int i = 1; i < 100; i++) {
            float value = AnimationMath.easeOutBack(i / 100.0f);
            if (value > maxVal) {
                maxVal = value;
            }
        }
        assertTrue(maxVal > 1.05f, "easeOutBack must overshoot above 1.0, peak was " + maxVal);

        // Negative overshoot is clamped to 0, degenerating to easeOutCubic.
        assertEquals(AnimationMath.easeOutCubic(0.5f), AnimationMath.easeOutBack(0.5f, 0.0f), EPSILON);
        assertEquals(AnimationMath.easeOutCubic(0.5f), AnimationMath.easeOutBack(0.5f, -2.5f), EPSILON);
        assertEquals(AnimationMath.easeOutCubic(0.5f), AnimationMath.easeOutBack(0.5f, Float.NEGATIVE_INFINITY), EPSILON);

        // NaN overshoot falls back to DEFAULT_BACK_OVERSHOOT.
        assertEquals(
                AnimationMath.easeOutBack(0.5f, AnimationMath.DEFAULT_BACK_OVERSHOOT),
                AnimationMath.easeOutBack(0.5f, Float.NaN),
                EPSILON
        );
    }

    @Test
    void testDampedSpringImpulseGuardsOscillationAndDecay() {
        assertEquals(0.0f, AnimationMath.dampedSpringImpulse(0.0f, 1.5f, 0.3f), EPSILON);
        assertEquals(0.0f, AnimationMath.dampedSpringImpulse(-3.0f, 1.5f, 0.3f), EPSILON);
        assertEquals(0.0f, AnimationMath.dampedSpringImpulse(Float.NaN, 1.5f, 0.3f), EPSILON);
        assertEquals(0.0f, AnimationMath.dampedSpringImpulse(Float.NEGATIVE_INFINITY, 1.5f, 0.3f), EPSILON);

        float firstQuarter = AnimationMath.dampedSpringImpulse((float) (Math.PI / 2.0), 1.0f, 0.25f);
        float thirdQuarter = AnimationMath.dampedSpringImpulse((float) (3.0 * Math.PI / 2.0), 1.0f, 0.25f);
        float latePeak = AnimationMath.dampedSpringImpulse((float) (5.0 * Math.PI / 2.0), 1.0f, 0.25f);

        assertTrue(firstQuarter > 0.0f, "Expected positive impulse at pi/2");
        assertTrue(thirdQuarter < 0.0f, "Expected negative impulse at 3*pi/2");
        assertTrue(Math.abs(thirdQuarter) < Math.abs(firstQuarter), "Expected amplitude to decay over time");
        assertTrue(Math.abs(latePeak) < Math.abs(thirdQuarter), "Expected amplitude to continue decaying");
    }

    @Test
    void testBreathingWaveBoundsPeriodGuardAndNaNSafety() {
        assertEquals(0.0f, AnimationMath.breathingWave(0.0f, 40.0f), EPSILON);
        assertEquals(1.0f, AnimationMath.breathingWave(20.0f, 40.0f), EPSILON);
        assertEquals(0.0f, AnimationMath.breathingWave(40.0f, 40.0f), EPSILON);

        for (int i = 0; i <= 80; i++) {
            float value = AnimationMath.breathingWave(i * 0.5f, 40.0f);
            assertFalse(Float.isNaN(value), "breathingWave must never return NaN for finite inputs");
            assertTrue(value >= 0.0f && value <= 1.0f, "breathingWave must stay in [0, 1], got " + value);
        }

        // Period values below 1.0f or NaN are guarded to 1.0f.
        assertEquals(AnimationMath.breathingWave(0.5f, 1.0f), AnimationMath.breathingWave(0.5f, 0.0f), EPSILON);
        assertEquals(AnimationMath.breathingWave(0.5f, 1.0f), AnimationMath.breathingWave(0.5f, -10.0f), EPSILON);
        assertEquals(AnimationMath.breathingWave(0.5f, 1.0f), AnimationMath.breathingWave(0.5f, Float.NaN), EPSILON);

        // Non-finite tick inputs safely clamp to 0.0f.
        assertEquals(0.0f, AnimationMath.breathingWave(Float.NaN, 40.0f), EPSILON);
        assertEquals(0.0f, AnimationMath.breathingWave(Float.POSITIVE_INFINITY, 40.0f), EPSILON);
        assertEquals(0.0f, AnimationMath.breathingWave(Float.NEGATIVE_INFINITY, 40.0f), EPSILON);
    }

    @Test
    void testAllDelegatingAnimationClassesShareConsistentNaNAndOvershootGuards() {
        assertEquals(0.0f, EasingCurves.clamp01(Float.NaN), EPSILON);
        assertEquals(0.0f, BopFantasyAnimation.clamp01(Float.NaN), EPSILON);
        assertEquals(0.0f, WaystonesRunicAnimation.clamp01(Float.NaN), EPSILON);
        assertEquals(0.0f, FarmersDelightKitchenAnimation.clamp01(Float.NaN), EPSILON);
        assertEquals(0.0f, MechanismAnimationCurves.clamp01(Float.NaN), EPSILON);

        float expectedZeroOvershoot = AnimationMath.easeOutCubic(0.5f);
        assertEquals(expectedZeroOvershoot, EasingCurves.easeOutBack(0.5f, -2.0f), EPSILON);
        assertEquals(expectedZeroOvershoot, BopFantasyAnimation.easeOutBack(0.5f, -2.0f), EPSILON);
        assertEquals(expectedZeroOvershoot, WaystonesRunicAnimation.easeOutBack(0.5f, -2.0f), EPSILON);
        assertEquals(expectedZeroOvershoot, FarmersDelightKitchenAnimation.easeOutBack(0.5f, -2.0f), EPSILON);
        assertEquals(expectedZeroOvershoot, MechanismAnimationCurves.easeOutBack(0.5f, -2.0f), EPSILON);

        assertEquals(0.0f, BopFantasyAnimation.dampedSpringImpulse(Float.NaN, 1.2f, 0.3f), EPSILON);
        assertEquals(0.0f, WaystonesRunicAnimation.dampedSpringImpulse(Float.NaN, 1.2f, 0.3f), EPSILON);
        assertEquals(0.0f, FarmersDelightKitchenAnimation.dampedSpringImpulse(Float.NaN, 1.2f, 0.3f), EPSILON);
    }

    @Test
    void testTiltLiftCompensationAndMinTransformedBoxYGuardsAndBounds() {
        assertEquals(0.0f, AnimationMath.computeTiltLiftCompensation(0.5f, 0.5f, 0.0f, 0.0f, 1.0f), EPSILON);
        assertEquals(0.0f, AnimationMath.computeTiltLiftCompensation(Float.NaN, -1.0f, 15.0f, 15.0f, 1.0f), EPSILON);
        assertEquals(0.0f, AnimationMath.computeTiltLiftCompensation(0.5f, 0.5f, Float.NaN, Float.NaN, Float.NaN), EPSILON);

        float lift = AnimationMath.computeTiltLiftCompensation(0.4375f, 0.4375f, 5.0f, 10.0f, 1.05f);
        assertTrue(lift > 0.0f, "Non-zero tilt must require positive lift compensation");

        AnimationMath.LocalBox box = AnimationMath.LocalBox.fromPixels(1.0f, 0.0f, 1.0f, 15.0f, 1.5f, 15.0f);
        float minRotXZ = AnimationMath.computeMinTransformedYRotXZ(box, 0.5f, 0.5f, 5.0f, 10.0f, 1.05f, 1.0f);
        float minRotZX = AnimationMath.computeMinTransformedYRotZX(box, 0.5f, 0.5f, 5.0f, 10.0f, 1.05f, 1.0f);
        assertTrue(minRotXZ < 0.0f && minRotZX < 0.0f, "Tilted box around y=0 must dip negative before lift");
        assertTrue(lift + minRotXZ >= -EPSILON, "Tilt lift must keep RotXZ minimum corner >= 0");
        assertTrue(lift + minRotZX >= -EPSILON, "Tilt lift must keep RotZX minimum corner >= 0");
    }
}
