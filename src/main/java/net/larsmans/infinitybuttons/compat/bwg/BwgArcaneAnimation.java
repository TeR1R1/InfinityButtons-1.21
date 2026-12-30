package net.larsmans.infinitybuttons.compat.bwg;

import net.larsmans.infinitybuttons.util.AnimationMath;

/**
 * Pure-math nonlinear easing curves, enchanted rune levitation harmonics, and frosted amber
 * crystal resonance kinematics for Oh The Biomes We've Gone buttons.
 * Kept strictly free of client imports so it can be verified directly in headless unit tests.
 */
public final class BwgArcaneAnimation {

    /** Base button footprint half-extent in block units ({@code 4 / 16}). */
    public static final float BASE_HALF_EXTENT_BLOCKS = 4.0f / 16.0f;

    private BwgArcaneAnimation() {
    }

    /**
     * Computes the vertical lift compensation (in block units) so the tilted button base
     * never dips below {@code y = 0} into the mounting surface.
     */
    public static float computeBaseLiftBlocks(BwgArcanePose pose) {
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
     * Solves the animated pose for a BWG enchanted imbued or frosted amber button using constant-rate fallback phases.
     */
    public static BwgArcanePose solvePose(
            BwgArcaneButton.Variant variant,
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
     * Solves the animated pose for a BWG enchanted imbued or frosted amber button using continuous integrated phases.
     */
    public static BwgArcanePose solvePose(
            BwgArcaneButton.Variant variant,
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
            case BLUE_ENCHANTED_IMBUED, GREEN_ENCHANTED_IMBUED ->
                    solveEnchantedImbuedPose(p, t, amb, pressed, glowTail, spinPhaseDeg);
            case FROSTED_AMBER -> solveFrostedAmberPose(p, t, amb, pressed, glowTail);
        };
    }

    private static BwgArcanePose solveEnchantedImbuedPose(
            float p, float t, float amb, boolean pressed, float glowTail, float spinPhaseDeg
    ) {
        float breath = breathingWave(amb, 46.0f);
        float easedPress = pressed ? easeOutBack(p, 1.35f) : easeInOutCubic(p);
        float runeSpring = dampedSpringImpulse(t, 1.50f, 0.28f);

        float heightPx = Math.max(
                0.88f,
                2.30f - 0.98f * easedPress
                        + (pressed ? -0.10f * runeSpring : 0.12f * runeSpring)
                        + 0.05f * breath * (1.0f - 0.4f * p)
        );
        float scaleY = Math.max(0.85f, 1.0f + (pressed ? -0.038f : 0.030f) * runeSpring);
        float scaleXZ = Math.max(0.90f, 1.0f + (pressed ? 0.022f : -0.015f) * runeSpring);
        float tiltX = (pressed ? 1.4f : -1.0f) * runeSpring;
        float tiltZ = (pressed ? -1.0f : 0.8f) * dampedSpringImpulse(t, 1.45f, 0.30f);

        float glowAlpha = clamp01(0.38f + 0.22f * breath + 0.42f * p + 0.20f * glowTail);
        float accentLiftPx = 0.16f * breath + 0.42f * easeInOutCubic(p) + 0.16f * glowTail;
        float accentSpinDeg = AnimationMath.wrapDegrees360(spinPhaseDeg + p * 75.0f);

        return new BwgArcanePose(heightPx, scaleXZ, scaleY, tiltX, tiltZ, glowAlpha, accentLiftPx, accentSpinDeg);
    }

    private static BwgArcanePose solveFrostedAmberPose(
            float p, float t, float amb, boolean pressed, float glowTail
    ) {
        float breath = breathingWave(amb, 40.0f);
        float easedPress = pressed ? easeOutBack(p, 1.50f) : easeInOutCubic(p);
        float frostSpring = dampedSpringImpulse(t, 1.70f, 0.30f);

        float heightPx = Math.max(
                0.86f,
                2.35f - 1.02f * easedPress
                        + (pressed ? -0.11f * frostSpring : 0.13f * frostSpring)
                        + 0.06f * breath * (1.0f - 0.5f * p)
        );
        float scaleY = Math.max(0.84f, 1.0f + (pressed ? -0.042f : 0.032f) * frostSpring);
        float scaleXZ = Math.max(0.90f, 1.0f + (pressed ? 0.024f : -0.016f) * frostSpring);
        float tiltX = (pressed ? 1.5f : -1.1f) * frostSpring;
        float tiltZ = (pressed ? -1.1f : 0.8f) * dampedSpringImpulse(t, 1.60f, 0.32f);

        float glowAlpha = clamp01(0.36f + 0.20f * breath + 0.44f * p + 0.22f * glowTail);
        float accentLiftPx = 0.12f * breath + 0.38f * easeInOutCubic(p) + 0.14f * glowTail;
        float accentSpinDeg = (amb * 2.8f + p * 90.0f) % 360.0f;

        return new BwgArcanePose(heightPx, scaleXZ, scaleY, tiltX, tiltZ, glowAlpha, accentLiftPx, accentSpinDeg);
    }

    /**
     * Immutable animation pose for a BWG animated compatibility button.
     */
    public record BwgArcanePose(
            float buttonHeightPx,
            float scaleXZ,
            float scaleY,
            float tiltXDeg,
            float tiltZDeg,
            float glowAlpha,
            float accentLiftPx,
            float accentSpinDeg
    ) {
        public static BwgArcanePose restFor(BwgArcaneButton.Variant variant) {
            return staticFor(variant, false);
        }

        public static BwgArcanePose staticFor(BwgArcaneButton.Variant variant, boolean pressed) {
            return switch (variant) {
                case BLUE_ENCHANTED_IMBUED, GREEN_ENCHANTED_IMBUED -> new BwgArcanePose(
                        pressed ? 1.32f : 2.30f,
                        1.0f,
                        1.0f,
                        0.0f,
                        0.0f,
                        pressed ? 0.90f : 0.42f,
                        pressed ? 0.42f : 0.10f,
                        0.0f
                );
                case FROSTED_AMBER -> new BwgArcanePose(
                        pressed ? 1.33f : 2.35f,
                        1.0f,
                        1.0f,
                        0.0f,
                        0.0f,
                        pressed ? 0.90f : 0.40f,
                        pressed ? 0.38f : 0.08f,
                        0.0f
                );
            };
        }
    }
}
