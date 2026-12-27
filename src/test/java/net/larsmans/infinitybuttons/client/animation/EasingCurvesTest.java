package net.larsmans.infinitybuttons.client.animation;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EasingCurvesTest {

    private static final float EPSILON = 1.0e-5f;

    @Test
    void testClamp01HandlesBoundariesOutOfRangeAndNaN() {
        assertEquals(0.0f, EasingCurves.clamp01(0.0f), EPSILON);
        assertEquals(1.0f, EasingCurves.clamp01(1.0f), EPSILON);
        assertEquals(0.42f, EasingCurves.clamp01(0.42f), EPSILON);
        assertEquals(0.0f, EasingCurves.clamp01(-0.001f), EPSILON);
        assertEquals(0.0f, EasingCurves.clamp01(-999.0f), EPSILON);
        assertEquals(1.0f, EasingCurves.clamp01(1.001f), EPSILON);
        assertEquals(1.0f, EasingCurves.clamp01(999.0f), EPSILON);
        assertEquals(0.0f, EasingCurves.clamp01(Float.NaN), EPSILON);
        assertEquals(0.0f, EasingCurves.clamp01(Float.NEGATIVE_INFINITY), EPSILON);
        assertEquals(1.0f, EasingCurves.clamp01(Float.POSITIVE_INFINITY), EPSILON);
    }

    @Test
    void testEaseOutCubicBoundariesClampingAndMonotonicity() {
        assertEquals(0.0f, EasingCurves.easeOutCubic(-1.0f), EPSILON);
        assertEquals(0.0f, EasingCurves.easeOutCubic(0.0f), EPSILON);
        assertEquals(1.0f, EasingCurves.easeOutCubic(1.0f), EPSILON);
        assertEquals(1.0f, EasingCurves.easeOutCubic(2.5f), EPSILON);
        assertEquals(0.0f, EasingCurves.easeOutCubic(Float.NaN), EPSILON);

        float previous = -1.0f;
        for (int i = 0; i <= 100; i++) {
            float t = i / 100.0f;
            float value = EasingCurves.easeOutCubic(t);
            assertTrue(value >= previous, "easeOutCubic must be monotonically non-decreasing at t=" + t);
            assertTrue(value >= 0.0f && value <= 1.0f, "easeOutCubic must stay in [0, 1] at t=" + t);
            previous = value;
        }
        // Deceleration property: midpoint is already well past 0.5 (exact value is 0.875).
        assertEquals(0.875f, EasingCurves.easeOutCubic(0.5f), EPSILON);
    }

    @Test
    void testEaseOutBackBoundariesClampingAndOvershoot() {
        assertEquals(0.0f, EasingCurves.easeOutBack(-0.5f), EPSILON);
        assertEquals(0.0f, EasingCurves.easeOutBack(0.0f), EPSILON);
        assertEquals(1.0f, EasingCurves.easeOutBack(1.0f), EPSILON);
        assertEquals(1.0f, EasingCurves.easeOutBack(3.0f), EPSILON);
        assertEquals(0.0f, EasingCurves.easeOutBack(Float.NaN), EPSILON);

        float maxVal = Float.NEGATIVE_INFINITY;
        for (int i = 1; i < 100; i++) {
            float value = EasingCurves.easeOutBack(i / 100.0f);
            if (value > maxVal) {
                maxVal = value;
            }
        }
        assertTrue(maxVal > 1.05f, "easeOutBack must overshoot above 1.0, peak was " + maxVal);
        assertEquals(1.0f, EasingCurves.easeOutBack(1.0f, 0.0f), EPSILON);
        assertEquals(EasingCurves.easeOutCubic(0.5f), EasingCurves.easeOutBack(0.5f, 0.0f), EPSILON);
    }

    @Test
    void testSpringBoundariesClampingOvershootAndDamping() {
        assertEquals(0.0f, EasingCurves.spring(-2.0f), EPSILON);
        assertEquals(0.0f, EasingCurves.spring(0.0f), EPSILON);
        assertEquals(1.0f, EasingCurves.spring(1.0f), EPSILON);
        assertEquals(1.0f, EasingCurves.spring(5.0f), EPSILON);
        assertEquals(0.0f, EasingCurves.spring(Float.NaN), EPSILON);

        float maxVal = Float.NEGATIVE_INFINITY;
        boolean dippedBelowOneAfterOvershoot = false;
        boolean sawOvershoot = false;
        for (int i = 1; i < 100; i++) {
            float value = EasingCurves.spring(i / 100.0f);
            if (value > maxVal) {
                maxVal = value;
            }
            if (value > 1.0f) {
                sawOvershoot = true;
            } else if (sawOvershoot && value < 1.0f) {
                dippedBelowOneAfterOvershoot = true;
            }
        }
        assertTrue(maxVal > 1.02f, "spring curve must overshoot above 1.0, peak was " + maxVal);
        assertTrue(dippedBelowOneAfterOvershoot, "spring curve should oscillate and settle back toward 1.0");
    }

    @Test
    void testEasingTypeEnumDelegatesToCurves() {
        for (EasingCurves.EasingType type : EasingCurves.EasingType.values()) {
            assertEquals(0.0f, type.evaluate(0.0f), EPSILON);
            assertEquals(1.0f, type.evaluate(1.0f), EPSILON);
            assertEquals(0.0f, type.evaluate(-1.0f), EPSILON);
            assertEquals(1.0f, type.evaluate(2.0f), EPSILON);
        }
        assertEquals(EasingCurves.easeOutCubic(0.4f), EasingCurves.EasingType.EASE_OUT_CUBIC.evaluate(0.4f), EPSILON);
        assertEquals(EasingCurves.easeOutBack(0.6f), EasingCurves.EasingType.EASE_OUT_BACK.evaluate(0.6f), EPSILON);
        assertEquals(EasingCurves.spring(0.4f), EasingCurves.EasingType.SPRING.evaluate(0.4f), EPSILON);
        assertEquals(EasingCurves.woodSpringRebound(0.4f), EasingCurves.EasingType.WOOD_SPRING_REBOUND.evaluate(0.4f), EPSILON);
        assertEquals(EasingCurves.heavyStonePress(0.4f), EasingCurves.EasingType.HEAVY_STONE_PRESS.evaluate(0.4f), EPSILON);
        assertEquals(EasingCurves.heavyStoneSettle(0.4f), EasingCurves.EasingType.HEAVY_STONE_SETTLE.evaluate(0.4f), EPSILON);
        assertEquals(EasingCurves.twoStageDetent(0.4f), EasingCurves.EasingType.TWO_STAGE_DETENT.evaluate(0.4f), EPSILON);
        assertEquals(EasingCurves.metalDetentRelease(0.4f), EasingCurves.EasingType.METAL_DETENT_RELEASE.evaluate(0.4f), EPSILON);
        assertEquals(EasingCurves.emergencySlam(0.4f), EasingCurves.EasingType.EMERGENCY_SLAM.evaluate(0.4f), EPSILON);
        assertEquals(EasingCurves.secretSmoothSlide(0.4f), EasingCurves.EasingType.SECRET_SMOOTH_SLIDE.evaluate(0.4f), EPSILON);
    }
}
