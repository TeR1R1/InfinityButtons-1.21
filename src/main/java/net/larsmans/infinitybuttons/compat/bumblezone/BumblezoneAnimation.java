package net.larsmans.infinitybuttons.compat.bumblezone;

import net.larsmans.infinitybuttons.util.AnimationMath;

/**
 * Pure-math nonlinear easing curves for The Bumblezone compatibility buttons:
 * resonant glistering honey crystal pulses, viscous royal jelly compression and slow rebound,
 * and luminescent wax toggle glow kinematics.
 * Kept strictly free of client imports so it can be verified directly in headless unit tests.
 */
public final class BumblezoneAnimation {

    /** Base button footprint half-extent in block units ({@code 4 / 16}). */
    public static final float BASE_HALF_EXTENT_BLOCKS = 4.0f / 16.0f;

    private BumblezoneAnimation() {
    }

    /**
     * Computes vertical lift compensation (in block units) so the tilted button base
     * never dips below {@code y = 0} into the mounting surface.
     */
    public static float computeBaseLiftBlocks(BumblezonePose pose) {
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
     * Solves the animated pose for a Bumblezone animated button using constant-rate fallback phases.
     */
    public static BumblezonePose solvePose(
            BumblezoneAnimatedButton.Variant variant,
            float progress,
            float phaseTicks,
            float ambientTicks,
            boolean pressed,
            float afterglowFactor
    ) {
        float amb = Float.isFinite(ambientTicks) ? Math.max(0.0f, ambientTicks) : 0.0f;
        return solvePose(variant, progress, phaseTicks, amb, pressed, afterglowFactor, amb * 1.4f, amb / 52.0f);
    }

    /**
     * Solves the animated pose for a Bumblezone animated button using continuous integrated phases.
     */
    public static BumblezonePose solvePose(
            BumblezoneAnimatedButton.Variant variant,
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
            case GLISTERING_HONEY_CRYSTAL -> solveHoneyCrystalPose(p, t, amb, pressed, glowTail, spinPhaseDeg);
            case ROYAL_JELLY -> solveRoyalJellyPose(p, t, amb, pressed, glowTail);
            case LUMINESCENT_WAX -> solveLuminescentWaxPose(p, t, pressed, glowTail, wavePhaseCycles);
        };
    }

    private static BumblezonePose solveHoneyCrystalPose(
            float p, float t, float amb, boolean pressed, float glowTail, float spinPhaseDeg
    ) {
        float shimmer = breathingWave(amb, 42.0f);
        float easedPress = pressed ? easeOutBack(p, 1.40f) : easeInOutCubic(p);
        float chimeRing = dampedSpringImpulse(t, 1.75f, 0.28f);

        float heightPx = Math.max(
                0.85f,
                2.3f - 0.95f * easedPress + (pressed ? -0.10f * chimeRing : 0.09f * chimeRing)
        );
        float scaleY = 1.0f + (pressed ? -0.045f : 0.032f) * chimeRing;
        float scaleXZ = 1.0f + (pressed ? 0.028f : -0.020f) * chimeRing;
        float tiltX = (pressed ? 1.5f : -1.1f) * chimeRing;
        float tiltZ = (pressed ? -1.2f : 0.9f) * dampedSpringImpulse(t, 1.65f, 0.30f);

        float glowAlpha = clamp01(0.34f + 0.18f * shimmer + 0.44f * p + 0.20f * glowTail
                + 0.10f * Math.abs(chimeRing));
        float accentLiftPx = 0.10f * shimmer + 0.36f * easeInOutCubic(p) + 0.14f * glowTail;
        float accentSpinDeg = AnimationMath.wrapDegrees360(spinPhaseDeg);

        return new BumblezonePose(
                heightPx, scaleXZ, scaleY, tiltX, tiltZ, glowAlpha, accentLiftPx, accentSpinDeg
        );
    }

    private static BumblezonePose solveRoyalJellyPose(
            float p, float t, float amb, boolean pressed, float glowTail
    ) {
        float oozeWave = breathingWave(amb, 56.0f);
        float viscousCurve = easeInOutCubic(p);
        float heavySpring = dampedSpringImpulse(t, 0.95f, 0.34f);

        float heightPx = Math.max(
                0.75f,
                2.4f - 1.15f * viscousCurve
                        + (pressed ? -0.12f * heavySpring : 0.14f * heavySpring)
                        + 0.06f * oozeWave * (1.0f - 0.5f * p)
        );
        float squash = (pressed ? -0.09f : 0.06f) * heavySpring
                - 0.08f * viscousCurve
                + 0.02f * (oozeWave - 0.5f);
        float scaleY = Math.max(0.76f, 1.0f + squash);
        float scaleXZ = Math.max(0.88f, 1.0f - squash * 0.62f);
        float tiltX = (pressed ? 1.8f : -1.2f) * dampedSpringImpulse(t, 1.05f, 0.36f);
        float tiltZ = (pressed ? -1.4f : 1.0f) * dampedSpringImpulse(t, 0.98f, 0.38f);

        float glowAlpha = clamp01(0.24f + 0.12f * oozeWave + 0.48f * p + 0.22f * glowTail);
        float accentLiftPx = 0.05f * oozeWave + 0.14f * p + 0.08f * glowTail;
        float accentSpinDeg = (float) (Math.sin(amb * 0.05) * 3.0);

        return new BumblezonePose(
                heightPx, scaleXZ, scaleY, tiltX, tiltZ, glowAlpha, accentLiftPx, accentSpinDeg
        );
    }

    private static BumblezonePose solveLuminescentWaxPose(
            float p, float t, boolean pressed, float glowTail, float wavePhaseCycles
    ) {
        float pulse = AnimationMath.breathingWaveFromCycles(wavePhaseCycles);
        float easedPress = pressed ? easeOutBack(p, 1.25f) : easeInOutCubic(p);
        float toggleSnap = dampedSpringImpulse(t, 1.55f, 0.32f);

        float heightPx = Math.max(
                0.90f,
                2.2f - 0.90f * easedPress + (pressed ? -0.08f * toggleSnap : 0.07f * toggleSnap)
        );
        float scaleY = 1.0f + (pressed ? -0.035f : 0.025f) * toggleSnap;
        float scaleXZ = 1.0f + (pressed ? 0.022f : -0.016f) * toggleSnap;
        float tiltX = (pressed ? 1.1f : -0.9f) * toggleSnap;
        float tiltZ = (pressed ? -0.9f : 0.7f) * dampedSpringImpulse(t, 1.45f, 0.34f);

        float glowAlpha = clamp01(0.32f + 0.18f * pulse + 0.46f * p + 0.14f * glowTail);
        float accentLiftPx = 0.08f * pulse + 0.22f * easeInOutCubic(p);
        float accentSpinDeg = 0.0f;

        return new BumblezonePose(
                heightPx, scaleXZ, scaleY, tiltX, tiltZ, glowAlpha, accentLiftPx, accentSpinDeg
        );
    }

    /**
     * Immutable animation pose for a Bumblezone animated button.
     */
    public record BumblezonePose(
            float buttonHeightPx,
            float scaleXZ,
            float scaleY,
            float tiltXDeg,
            float tiltZDeg,
            float glowAlpha,
            float accentLiftPx,
            float accentSpinDeg
    ) {
        public static BumblezonePose restFor(BumblezoneAnimatedButton.Variant variant) {
            return staticFor(variant, false);
        }

        public static BumblezonePose staticFor(BumblezoneAnimatedButton.Variant variant, boolean pressed) {
            return switch (variant) {
                case GLISTERING_HONEY_CRYSTAL -> new BumblezonePose(
                        pressed ? 1.35f : 2.3f, 1.0f, 1.0f, 0.0f, 0.0f,
                        pressed ? 0.82f : 0.34f, pressed ? 0.36f : 0.0f, 0.0f
                );
                case ROYAL_JELLY -> new BumblezonePose(
                        pressed ? 1.25f : 2.4f, 1.0f, 1.0f, 0.0f, 0.0f,
                        pressed ? 0.76f : 0.24f, pressed ? 0.14f : 0.0f, 0.0f
                );
                case LUMINESCENT_WAX -> new BumblezonePose(
                        pressed ? 1.30f : 2.2f, 1.0f, 1.0f, 0.0f, 0.0f,
                        pressed ? 0.88f : 0.32f, pressed ? 0.22f : 0.0f, 0.0f
                );
            };
        }
    }
}
