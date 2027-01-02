package net.larsmans.infinitybuttons.util;

import net.larsmans.infinitybuttons.CompatDiscoveryHelper;
import net.larsmans.infinitybuttons.client.animation.EasingCurves;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.List;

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
    void testEaseOutElasticBoundariesOvershootAndNonFiniteGuards() {
        assertEquals(0.0f, AnimationMath.easeOutElastic(-0.5f, 1.24f, 0.36f), EPSILON);
        assertEquals(0.0f, AnimationMath.easeOutElastic(0.0f, 1.24f, 0.36f), EPSILON);
        assertEquals(1.0f, AnimationMath.easeOutElastic(1.0f, 1.24f, 0.36f), EPSILON);
        assertEquals(1.0f, AnimationMath.easeOutElastic(2.5f, 1.24f, 0.36f), EPSILON);
        assertEquals(0.0f, AnimationMath.easeOutElastic(Float.NaN, 1.24f, 0.36f), EPSILON);
        assertEquals(0.0f, AnimationMath.easeOutElastic(Float.NEGATIVE_INFINITY, 1.24f, 0.36f), EPSILON);
        assertEquals(1.0f, AnimationMath.easeOutElastic(Float.POSITIVE_INFINITY, 1.24f, 0.36f), EPSILON);

        assertTrue(AnimationMath.easeOutElastic(0.15f, 1.24f, 0.36f) > 1.0f,
                "easeOutElastic must overshoot above 1.0 on initial rebound");

        // Amplitude below 1.0 or non-finite is guarded to 1.0f; period below 0.05 or non-finite is guarded to 0.05f.
        float expectedGuarded = AnimationMath.easeOutElastic(0.3f, 1.0f, 0.05f);
        assertTrue(Float.isFinite(expectedGuarded), "Guarded easeOutElastic output must be finite");
        assertEquals(expectedGuarded, AnimationMath.easeOutElastic(0.3f, 0.2f, 0.01f), EPSILON);
        assertEquals(expectedGuarded, AnimationMath.easeOutElastic(0.3f, -3.0f, -1.0f), EPSILON);
        assertEquals(expectedGuarded, AnimationMath.easeOutElastic(0.3f, Float.NaN, Float.NaN), EPSILON);
        assertEquals(expectedGuarded, AnimationMath.easeOutElastic(0.3f, Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY), EPSILON);
        assertEquals(expectedGuarded, AnimationMath.easeOutElastic(0.3f, Float.NEGATIVE_INFINITY, Float.NEGATIVE_INFINITY), EPSILON);
    }

    @Test
    void testEaseInOutSineBoundariesClampingMonotonicityAndSymmetry() {
        assertEquals(0.0f, AnimationMath.easeInOutSine(-1.0f), EPSILON);
        assertEquals(0.0f, AnimationMath.easeInOutSine(0.0f), EPSILON);
        assertEquals(0.5f, AnimationMath.easeInOutSine(0.5f), EPSILON);
        assertEquals(1.0f, AnimationMath.easeInOutSine(1.0f), EPSILON);
        assertEquals(1.0f, AnimationMath.easeInOutSine(2.0f), EPSILON);
        assertEquals(0.0f, AnimationMath.easeInOutSine(Float.NaN), EPSILON);
        assertEquals(0.0f, AnimationMath.easeInOutSine(Float.NEGATIVE_INFINITY), EPSILON);
        assertEquals(1.0f, AnimationMath.easeInOutSine(Float.POSITIVE_INFINITY), EPSILON);

        float previous = -1.0f;
        for (int i = 0; i <= 100; i++) {
            float t = i / 100.0f;
            float value = AnimationMath.easeInOutSine(t);
            assertTrue(value >= previous, "easeInOutSine must be monotonically non-decreasing at t=" + t);
            assertTrue(value >= 0.0f && value <= 1.0f, "easeInOutSine must stay in [0, 1] at t=" + t);
            assertEquals(1.0f, value + AnimationMath.easeInOutSine(1.0f - t), EPSILON);
            previous = value;
        }
    }

    @Test
    void testDampedSpringImpulseGuardsOscillationAndDecay() {
        assertEquals(0.0f, AnimationMath.dampedSpringImpulse(0.0f, 1.5f, 0.3f), EPSILON);
        assertEquals(0.0f, AnimationMath.dampedSpringImpulse(-3.0f, 1.5f, 0.3f), EPSILON);
        assertEquals(0.0f, AnimationMath.dampedSpringImpulse(Float.NaN, 1.5f, 0.3f), EPSILON);
        assertEquals(0.0f, AnimationMath.dampedSpringImpulse(Float.NEGATIVE_INFINITY, 1.5f, 0.3f), EPSILON);
        assertEquals(0.0f, AnimationMath.dampedSpringImpulse(Float.POSITIVE_INFINITY, 1.5f, 0.3f), EPSILON);
        assertEquals(0.0f, AnimationMath.dampedSpringImpulse(2.0f, Float.NaN, 0.3f), EPSILON);
        assertEquals(0.0f, AnimationMath.dampedSpringImpulse(2.0f, Float.POSITIVE_INFINITY, 0.3f), EPSILON);
        assertEquals(0.0f, AnimationMath.dampedSpringImpulse(2.0f, Float.NEGATIVE_INFINITY, 0.3f), EPSILON);

        float firstQuarter = AnimationMath.dampedSpringImpulse((float) (Math.PI / 2.0), 1.0f, 0.25f);
        float thirdQuarter = AnimationMath.dampedSpringImpulse((float) (3.0 * Math.PI / 2.0), 1.0f, 0.25f);
        float latePeak = AnimationMath.dampedSpringImpulse((float) (5.0 * Math.PI / 2.0), 1.0f, 0.25f);

        assertTrue(firstQuarter > 0.0f, "Expected positive impulse at pi/2");
        assertTrue(thirdQuarter < 0.0f, "Expected negative impulse at 3*pi/2");
        assertTrue(Math.abs(thirdQuarter) < Math.abs(firstQuarter), "Expected amplitude to decay over time");
        assertTrue(Math.abs(latePeak) < Math.abs(thirdQuarter), "Expected amplitude to continue decaying");

        // Negative or non-finite damping is clamped to 0.0f so the spring never exponentially diverges.
        float undamped = AnimationMath.dampedSpringImpulse(10.0f, 1.2f, 0.0f);
        assertTrue(Float.isFinite(undamped) && Math.abs(undamped) <= 1.0f,
                "Undamped spring impulse must stay finite in [-1, 1]");
        assertEquals(undamped, AnimationMath.dampedSpringImpulse(10.0f, 1.2f, -0.5f), EPSILON);
        assertEquals(undamped, AnimationMath.dampedSpringImpulse(10.0f, 1.2f, -5.0f), EPSILON);
        assertEquals(undamped, AnimationMath.dampedSpringImpulse(10.0f, 1.2f, Float.NaN), EPSILON);
        assertEquals(undamped, AnimationMath.dampedSpringImpulse(10.0f, 1.2f, Float.NEGATIVE_INFINITY), EPSILON);
        assertEquals(undamped, AnimationMath.dampedSpringImpulse(10.0f, 1.2f, Float.POSITIVE_INFINITY), EPSILON);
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
    void testBreathingWaveFromCyclesAndWrapDegrees360() {
        assertEquals(0.0f, AnimationMath.breathingWaveFromCycles(0.0f), EPSILON);
        assertEquals(1.0f, AnimationMath.breathingWaveFromCycles(0.5f), EPSILON);
        assertEquals(0.0f, AnimationMath.breathingWaveFromCycles(1.0f), EPSILON);
        assertEquals(1.0f, AnimationMath.breathingWaveFromCycles(12.5f), EPSILON);
        assertEquals(1.0f, AnimationMath.breathingWaveFromCycles(-0.5f), EPSILON);
        assertEquals(AnimationMath.breathingWave(13.0f, 52.0f),
                AnimationMath.breathingWaveFromCycles(13.0f / 52.0f), EPSILON);
        assertEquals(0.0f, AnimationMath.breathingWaveFromCycles(Float.NaN), EPSILON);
        assertEquals(0.0f, AnimationMath.breathingWaveFromCycles(Float.POSITIVE_INFINITY), EPSILON);
        assertEquals(0.0f, AnimationMath.breathingWaveFromCycles(Float.NEGATIVE_INFINITY), EPSILON);

        assertEquals(0.0f, AnimationMath.wrapDegrees360(0.0f), EPSILON);
        assertEquals(0.0f, AnimationMath.wrapDegrees360(360.0f), EPSILON);
        assertEquals(45.0f, AnimationMath.wrapDegrees360(405.0f), EPSILON);
        assertEquals(358.0f, AnimationMath.wrapDegrees360(-2.0f), EPSILON);
        assertEquals(0.0f, AnimationMath.wrapDegrees360(-360.0f), EPSILON);
        assertEquals(0.0f, AnimationMath.wrapDegrees360(Float.NaN), EPSILON);
        assertEquals(0.0f, AnimationMath.wrapDegrees360(Float.POSITIVE_INFINITY), EPSILON);
        assertEquals(0.0f, AnimationMath.wrapDegrees360(Float.NEGATIVE_INFINITY), EPSILON);
    }

    @Test
    void testAllDelegatingAnimationClassesShareConsistentNaNAndOvershootGuards()
            throws IOException, ClassNotFoundException, ReflectiveOperationException {
        List<Class<?>> compatAnimationClasses = CompatDiscoveryHelper.discoverCompatAnimationClasses();
        assertTrue(
                compatAnimationClasses.size() >= CompatDiscoveryHelper.MIN_COMPAT_ANIMATION_CLASS_COUNT,
                "Expected at least " + CompatDiscoveryHelper.MIN_COMPAT_ANIMATION_CLASS_COUNT
                        + " compat animation classes, discovered " + compatAnimationClasses.size()
        );

        List<Class<?>> classesToCheck = new ArrayList<>();
        classesToCheck.add(EasingCurves.class);
        classesToCheck.addAll(compatAnimationClasses);

        int clamp01Count = 0;
        int easeOutBack2Count = 0;
        int dampedSpringCount = 0;
        int easeOutElasticCount = 0;
        int easeInOutSineCount = 0;
        int breathingWaveCount = 0;

        float expectedZeroOvershoot = AnimationMath.easeOutCubic(0.5f);
        float expectedDefaultOvershoot = AnimationMath.easeOutBack(0.5f, AnimationMath.DEFAULT_BACK_OVERSHOOT);
        float expectedUndamped = AnimationMath.dampedSpringImpulse(4.0f, 1.2f, 0.0f);
        float expectedElasticGuarded = AnimationMath.easeOutElastic(0.3f, 1.0f, 0.05f);

        for (Class<?> animClass : classesToCheck) {
            String name = animClass.getSimpleName();

            Method clamp01 = findStaticMethod(animClass, "clamp01", float.class);
            if (clamp01 != null) {
                clamp01Count++;
                assertEquals(0.0f, invokeFloat(clamp01, Float.NaN), EPSILON, name + ".clamp01(NaN)");
                assertEquals(0.0f, invokeFloat(clamp01, -2.0f), EPSILON, name + ".clamp01(-2)");
                assertEquals(1.0f, invokeFloat(clamp01, 2.0f), EPSILON, name + ".clamp01(2)");
            }

            Method easeOutBack2 = findStaticMethod(animClass, "easeOutBack", float.class, float.class);
            if (easeOutBack2 != null) {
                easeOutBack2Count++;
                assertEquals(expectedZeroOvershoot, invokeFloat(easeOutBack2, 0.5f, -2.0f), EPSILON,
                        name + ".easeOutBack(0.5, -2)");
                assertEquals(expectedDefaultOvershoot, invokeFloat(easeOutBack2, 0.5f, Float.NaN), EPSILON,
                        name + ".easeOutBack(0.5, NaN)");
            }

            Method easeOutBack1 = findStaticMethod(animClass, "easeOutBack", float.class);
            if (easeOutBack1 != null) {
                assertEquals(0.0f, invokeFloat(easeOutBack1, Float.NaN), EPSILON, name + ".easeOutBack(NaN)");
            }

            Method dampedSpring = findStaticMethod(
                    animClass, "dampedSpringImpulse", float.class, float.class, float.class
            );
            if (dampedSpring != null) {
                dampedSpringCount++;
                assertEquals(0.0f, invokeFloat(dampedSpring, Float.NaN, 1.2f, 0.3f), EPSILON,
                        name + ".dampedSpringImpulse(NaN)");
                assertEquals(expectedUndamped, invokeFloat(dampedSpring, 4.0f, 1.2f, -0.5f), EPSILON,
                        name + ".dampedSpringImpulse(4, 1.2, -0.5)");
            }

            Method easeOutElastic = findStaticMethod(
                    animClass, "easeOutElastic", float.class, float.class, float.class
            );
            if (easeOutElastic != null) {
                easeOutElasticCount++;
                assertEquals(0.0f, invokeFloat(easeOutElastic, Float.NaN, 1.24f, 0.36f), EPSILON,
                        name + ".easeOutElastic(NaN)");
                assertEquals(expectedElasticGuarded, invokeFloat(easeOutElastic, 0.3f, Float.NaN, Float.NaN), EPSILON,
                        name + ".easeOutElastic(0.3, NaN, NaN)");
            }

            Method easeInOutSine = findStaticMethod(animClass, "easeInOutSine", float.class);
            if (easeInOutSine != null) {
                easeInOutSineCount++;
                assertEquals(0.0f, invokeFloat(easeInOutSine, Float.NaN), EPSILON, name + ".easeInOutSine(NaN)");
                assertEquals(0.5f, invokeFloat(easeInOutSine, 0.5f), EPSILON, name + ".easeInOutSine(0.5)");
            }

            Method easeOutCubic = findStaticMethod(animClass, "easeOutCubic", float.class);
            if (easeOutCubic != null) {
                assertEquals(0.0f, invokeFloat(easeOutCubic, Float.NaN), EPSILON, name + ".easeOutCubic(NaN)");
            }

            Method easeInOutCubic = findStaticMethod(animClass, "easeInOutCubic", float.class);
            if (easeInOutCubic != null) {
                assertEquals(0.0f, invokeFloat(easeInOutCubic, Float.NaN), EPSILON, name + ".easeInOutCubic(NaN)");
            }

            Method breathingWave = findStaticMethod(animClass, "breathingWave", float.class, float.class);
            if (breathingWave != null) {
                breathingWaveCount++;
                assertEquals(0.0f, invokeFloat(breathingWave, Float.NaN, 40.0f), EPSILON,
                        name + ".breathingWave(NaN, 40)");
                assertEquals(AnimationMath.breathingWave(0.5f, 1.0f), invokeFloat(breathingWave, 0.5f, 0.0f), EPSILON,
                        name + ".breathingWave(0.5, 0)");
            }
        }

        assertTrue(clamp01Count >= 14, "Expected >= 14 classes with clamp01, checked " + clamp01Count);
        assertTrue(easeOutBack2Count >= 13, "Expected >= 13 classes with easeOutBack, checked " + easeOutBack2Count);
        assertTrue(dampedSpringCount >= 10, "Expected >= 10 classes with dampedSpringImpulse, checked " + dampedSpringCount);
        assertTrue(easeOutElasticCount >= 2, "Expected >= 2 classes with easeOutElastic, checked " + easeOutElasticCount);
        assertTrue(easeInOutSineCount >= 3, "Expected >= 3 classes with easeInOutSine, checked " + easeInOutSineCount);
        assertTrue(breathingWaveCount >= 9, "Expected >= 9 classes with breathingWave, checked " + breathingWaveCount);
    }

    private static Method findStaticMethod(Class<?> type, String name, Class<?>... parameterTypes) {
        try {
            Method method = type.getDeclaredMethod(name, parameterTypes);
            if (Modifier.isPublic(method.getModifiers()) && Modifier.isStatic(method.getModifiers())) {
                return method;
            }
            return null;
        } catch (NoSuchMethodException ignored) {
            return null;
        }
    }

    private static float invokeFloat(Method method, Object... args) throws ReflectiveOperationException {
        return ((Number) method.invoke(null, args)).floatValue();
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
