package net.larsmans.infinitybuttons.compat.eternalstarlight;

import net.larsmans.infinitybuttons.util.AnimationMath;

/**
 * Pure-math nonlinear easing curves, starlight crystal harmonic resonance, eclipse core
 * orbital spin, and blazing starcore pulse kinematics for Eternal Starlight buttons.
 * Kept strictly free of client imports so it can be verified directly in headless unit tests.
 */
public final class EternalStarlightAnimation {

    /** Base button footprint half-extent in block units ({@code 4 / 16}). */
    public static final float BASE_HALF_EXTENT_BLOCKS = 4.0f / 16.0f;

    private EternalStarlightAnimation() {
    }

    /**
     * Computes the vertical lift compensation (in block units) so the tilted button base
     * never dips below {@code y = 0} into the mounting surface.
     */
    public static float computeBaseLiftBlocks(EternalStarlightPose pose) {
        return AnimationMath.computeTiltLiftCompensation(
                BASE_HALF_EXTENT_BLOCKS, BASE_HALF_EXTENT_BLOCKS,
                pose.tiltXDeg(), pose.tiltZDeg(), pose.scaleXZ()
        );
    }

    public static float clamp01(float t) {
        return AnimationMath.clamp01(t);
    }

    public static float easeOutBack(float t, float overshoot) {
        return AnimationMath.easeOutBack(t, overshoot);
    }

    public static float easeInOutCubic(float t) {
        return AnimationMath.easeInOutCubic(t);
    }

    public static float dampedSpringImpulse(float elapsedTicks, float frequency, float damping) {
        return AnimationMath.dampedSpringImpulse(elapsedTicks, frequency, damping);
    }

    public static float breathingWave(float ticks, float periodTicks) {
        return AnimationMath.breathingWave(ticks, periodTicks);
    }

    /**
     * Solves the animated pose for an Eternal Starlight crystal or core button using constant-rate fallback phases.
     */
    public static EternalStarlightPose solvePose(
            EternalStarlightButton.Variant variant,
            float progress,
            float phaseTicks,
            float ambientTicks,
            boolean pressed,
            float afterglowFactor
    ) {
        float amb = Float.isFinite(ambientTicks) ? Math.max(0.0f, ambientTicks) : 0.0f;
        return solvePose(variant, progress, phaseTicks, amb, pressed, afterglowFactor, amb * 2.2f, 0.0f);
    }

    /**
     * Solves the animated pose for an Eternal Starlight crystal or core button using continuous integrated phases.
     */
    public static EternalStarlightPose solvePose(
            EternalStarlightButton.Variant variant,
            float progress,
            float phaseTicks,
            float ambientTicks,
            boolean pressed,
            float afterglowFactor,
            float spinPhaseDeg,
            float wavePhaseCycles
    ) {
        float p = clamp01(progress);
        float t = Float.isFinite(phaseTicks) ? Math.max(0.0f, phaseTicks) : 0.0f;
        float amb = Float.isFinite(ambientTicks) ? Math.max(0.0f, ambientTicks) : 0.0f;
        float glowTail = clamp01(afterglowFactor);

        return switch (variant) {
            case BLUE_STARLIGHT_CRYSTAL, RED_STARLIGHT_CRYSTAL -> solveCrystalPose(p, t, amb, pressed, glowTail);
            case ECLIPSE_CORE -> solveEclipseCorePose(p, t, amb, pressed, glowTail, spinPhaseDeg);
            case BLAZING_STARCORE -> solveBlazingStarcorePose(p, t, amb, pressed, glowTail);
        };
    }

    private static EternalStarlightPose solveCrystalPose(
            float p, float t, float amb, boolean pressed, float glowTail
    ) {
        float breath = breathingWave(amb, 44.0f);
        float easedPress = pressed ? easeOutBack(p, 1.45f) : easeInOutCubic(p);
        float crystalSpring = dampedSpringImpulse(t, 1.65f, 0.30f);

        float heightPx = Math.max(
                0.85f,
                2.3f - 1.00f * easedPress
                        + (pressed ? -0.10f * crystalSpring : 0.13f * crystalSpring)
                        + 0.05f * breath * (1.0f - 0.5f * p)
        );
        float scaleY = Math.max(0.84f, 1.0f + (pressed ? -0.042f : 0.032f) * crystalSpring);
        float scaleXZ = Math.max(0.90f, 1.0f + (pressed ? 0.024f : -0.016f) * crystalSpring);
        float tiltX = (pressed ? 1.5f : -1.1f) * crystalSpring;
        float tiltZ = (pressed ? -1.1f : 0.8f) * dampedSpringImpulse(t, 1.55f, 0.32f);

        float glowAlpha = clamp01(0.36f + 0.20f * breath + 0.44f * p + 0.22f * glowTail);
        float accentLiftPx = 0.10f * breath + 0.34f * easeInOutCubic(p) + 0.14f * glowTail;
        float accentSpinDeg = (amb * 2.4f + p * 90.0f) % 360.0f;

        return new EternalStarlightPose(heightPx, scaleXZ, scaleY, tiltX, tiltZ, glowAlpha, accentLiftPx, accentSpinDeg);
    }

    private static EternalStarlightPose solveEclipseCorePose(
            float p, float t, float amb, boolean pressed, float glowTail, float spinPhaseDeg
    ) {
        float breath = breathingWave(amb, 48.0f);
        float easedPress = pressed ? easeOutBack(p, 1.30f) : easeInOutCubic(p);
        float coreSpring = dampedSpringImpulse(t, 1.40f, 0.26f);

        float heightPx = Math.max(
                0.90f,
                2.4f - 0.95f * easedPress
                        + (pressed ? -0.11f * coreSpring : 0.11f * coreSpring)
                        + 0.06f * breath * (1.0f - 0.3f * p)
        );
        float scaleY = Math.max(0.85f, 1.0f + (pressed ? -0.036f : 0.028f) * coreSpring + 0.014f * (breath - 0.5f));
        float scaleXZ = Math.max(0.90f, 1.0f + (pressed ? 0.022f : -0.015f) * coreSpring);
        float tiltX = (pressed ? 1.3f : -0.9f) * coreSpring;
        float tiltZ = (pressed ? -1.0f : 0.7f) * dampedSpringImpulse(t, 1.35f, 0.28f);

        float glowAlpha = clamp01(0.40f + 0.22f * breath + 0.42f * p + 0.18f * glowTail);
        float accentLiftPx = 0.18f * breath + 0.55f * easeInOutCubic(p) + 0.16f * glowTail;
        float accentSpinDeg = AnimationMath.wrapDegrees360(spinPhaseDeg);

        return new EternalStarlightPose(heightPx, scaleXZ, scaleY, tiltX, tiltZ, glowAlpha, accentLiftPx, accentSpinDeg);
    }

    private static EternalStarlightPose solveBlazingStarcorePose(
            float p, float t, float amb, boolean pressed, float glowTail
    ) {
        float breath = breathingWave(amb, 34.0f);
        float easedPress = pressed ? easeOutBack(p, 1.55f) : easeInOutCubic(p);
        float flareSpring = dampedSpringImpulse(t, 1.70f, 0.28f);

        float heightPx = Math.max(
                0.88f,
                2.4f - 0.98f * easedPress
                        + (pressed ? -0.13f * flareSpring : 0.14f * flareSpring)
                        + 0.07f * breath * (1.0f - 0.4f * p)
        );
        float scaleY = Math.max(0.84f, 1.0f + (pressed ? -0.044f : 0.034f) * flareSpring + 0.018f * (breath - 0.5f));
        float scaleXZ = Math.max(0.90f, 1.0f + (pressed ? 0.026f : -0.018f) * flareSpring);
        float tiltX = (pressed ? 1.6f : -1.1f) * flareSpring;
        float tiltZ = (pressed ? -1.2f : 0.9f) * dampedSpringImpulse(t, 1.60f, 0.30f);

        float glowAlpha = clamp01(0.46f + 0.24f * breath + 0.38f * p + 0.22f * glowTail);
        float accentLiftPx = 0.16f * breath + 0.46f * easeInOutCubic(p) + 0.18f * glowTail;
        float accentSpinDeg = (amb * 3.8f + p * 120.0f) % 360.0f;

        return new EternalStarlightPose(heightPx, scaleXZ, scaleY, tiltX, tiltZ, glowAlpha, accentLiftPx, accentSpinDeg);
    }

    /**
     * Immutable animation pose for an Eternal Starlight compatibility button.
     */
    public record EternalStarlightPose(
            float buttonHeightPx,
            float scaleXZ,
            float scaleY,
            float tiltXDeg,
            float tiltZDeg,
            float glowAlpha,
            float accentLiftPx,
            float accentSpinDeg
    ) {
        public static EternalStarlightPose restFor(EternalStarlightButton.Variant variant) {
            return staticFor(variant, false);
        }

        public static EternalStarlightPose staticFor(EternalStarlightButton.Variant variant, boolean pressed) {
            return switch (variant) {
                case BLUE_STARLIGHT_CRYSTAL, RED_STARLIGHT_CRYSTAL -> new EternalStarlightPose(
                        pressed ? 1.30f : 2.30f,
                        1.0f,
                        1.0f,
                        0.0f,
                        0.0f,
                        pressed ? 0.88f : 0.40f,
                        pressed ? 0.34f : 0.08f,
                        0.0f
                );
                case ECLIPSE_CORE -> new EternalStarlightPose(
                        pressed ? 1.45f : 2.40f,
                        1.0f,
                        1.0f,
                        0.0f,
                        0.0f,
                        pressed ? 0.94f : 0.44f,
                        pressed ? 0.55f : 0.12f,
                        0.0f
                );
                case BLAZING_STARCORE -> new EternalStarlightPose(
                        pressed ? 1.42f : 2.40f,
                        1.0f,
                        1.0f,
                        0.0f,
                        0.0f,
                        pressed ? 0.95f : 0.50f,
                        pressed ? 0.46f : 0.12f,
                        0.0f
                );
            };
        }
    }
}
