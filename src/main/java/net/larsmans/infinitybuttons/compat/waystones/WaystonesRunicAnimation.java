package net.larsmans.infinitybuttons.compat.waystones;

import net.larsmans.infinitybuttons.util.AnimationMath;

/**
 * Pure-math nonlinear easing curves, runic breathing oscillators, lock rotation curves,
 * and pose solver for Waystones arcane runic buttons.
 * Kept strictly free of client imports so it can be verified directly in headless unit tests.
 */
public final class WaystonesRunicAnimation {

    /** Outer runic overlay half-extent in block units ({@code 4.08 / 16}). */
    public static final float OVERLAY_HALF_EXTENT_BLOCKS = 4.08f / 16.0f;

    private WaystonesRunicAnimation() {
    }

    /**
     * Computes the vertical lift compensation (in block units) so the tilted runic button base
     * and glowing overlay never dip below {@code y = 0} into the mounting surface.
     */
    public static float computeBaseLiftBlocks(RunicButtonPose pose) {
        float halfExtent = OVERLAY_HALF_EXTENT_BLOCKS * Math.max(1.0f, pose.glowScale());
        return AnimationMath.computeTiltLiftCompensation(
                halfExtent, halfExtent, pose.tiltXDeg(), pose.tiltZDeg(), pose.scaleXZ()
        );
    }

    /**
     * Clamps {@code t} into {@code [0, 1]}.
     */
    public static float clamp01(float t) {
        return AnimationMath.clamp01(t);
    }

    /**
     * Nonlinear ease-out-back curve producing a crisp arcane tactile overshoot before settling at 1.
     */
    public static float easeOutBack(float t, float overshoot) {
        return AnimationMath.easeOutBack(t, overshoot);
    }

    public static float easeOutBack(float t) {
        return AnimationMath.easeOutBack(t);
    }

    /**
     * Smooth cubic ease-in-out curve for release rebound and lock rotation.
     */
    public static float easeInOutCubic(float t) {
        return AnimationMath.easeInOutCubic(t);
    }

    /**
     * Damped harmonic spring impulse {@code exp(-damping * t) * sin(frequency * t)}.
     */
    public static float dampedSpringImpulse(float elapsedTicks, float frequency, float damping) {
        return AnimationMath.dampedSpringImpulse(elapsedTicks, frequency, damping);
    }

    /**
     * Smooth nonlinear breathing wave in {@code [0, 1]} for ambient runic glow.
     */
    public static float breathingWave(float ticks, float periodTicks) {
        return AnimationMath.breathingWave(ticks, periodTicks);
    }

    /**
     * Solves the animated pose for a Waystones arcane runic button.
     *
     * @param variant         runic button variant
     * @param progress        smoothly interpolated press/toggle progress in {@code [0, 1]}
     * @param phaseTicks      ticks elapsed since the most recent press or release edge (with partialTick)
     * @param ambientTicks    continuous world/client tick counter (with partialTick)
     * @param pressed         current logical pressed state
     * @param afterglowFactor post-release afterglow decay in {@code [0, 1]}
     * @return immutable pose describing body depression, squash/stretch, tilt, rune glow, and accent motion
     */
    public static RunicButtonPose solvePose(
            WaystonesRunicButton.Variant variant,
            float progress,
            float phaseTicks,
            float ambientTicks,
            boolean pressed,
            float afterglowFactor
    ) {
        return solvePose(variant, progress, phaseTicks, ambientTicks, pressed, afterglowFactor, 0.0f, 0.0f);
    }

    /**
     * Solves the animated pose for a Waystones arcane runic button using continuous integrated phases.
     */
    public static RunicButtonPose solvePose(
            WaystonesRunicButton.Variant variant,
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
            case WAYSTONE, DEEPSLATE_WAYSTONE, BLACKSTONE_WAYSTONE, END_STONE_WAYSTONE ->
                    solveWaystonePose(p, t, amb, pressed, glowTail);
            case WARP_PLATE_LOCK ->
                    solveWarpPlateLockPose(p, t, amb, pressed, glowTail);
            case SHARESTONE, PORTSTONE ->
                    solveResonanceStonePose(p, t, amb, pressed, glowTail, spinPhaseDeg);
        };
    }

    private static RunicButtonPose solveWaystonePose(
            float p, float t, float amb, boolean pressed, float glowTail
    ) {
        float breath = breathingWave(amb, 56.0f);
        float easedPress = pressed ? easeOutBack(p, 1.45f) : easeInOutCubic(p);
        float spring = dampedSpringImpulse(t, 1.55f, 0.34f);

        float heightPx = Math.max(0.82f, 2.0f - 0.98f * easedPress
                + (pressed ? -0.10f * spring : 0.11f * spring));
        float squash = (pressed ? -0.045f : 0.032f) * spring;
        float scaleY = 1.0f + squash;
        float scaleXZ = 1.0f - squash * 0.45f;
        float tiltX = (pressed ? 1.8f : -1.3f) * spring;
        float tiltZ = (pressed ? -1.4f : 1.0f) * dampedSpringImpulse(t, 1.45f, 0.36f);

        float glowAlpha = clamp01(0.32f + 0.18f * breath + 0.44f * p + 0.18f * glowTail
                + (pressed ? 0.10f * Math.max(0.0f, spring) : 0.0f));
        float glowScale = 1.0f + 0.018f * breath + 0.028f * p + 0.012f * glowTail;
        float accentLiftPx = 0.04f * breath + 0.10f * p + 0.05f * glowTail;
        float accentSpinDeg = (float) (Math.sin(amb * 0.035) * 2.0);

        return new RunicButtonPose(
                heightPx, scaleXZ, scaleY, tiltX, tiltZ, glowAlpha, glowScale, accentLiftPx, accentSpinDeg
        );
    }

    private static RunicButtonPose solveWarpPlateLockPose(
            float p, float t, float amb, boolean pressed, float glowTail
    ) {
        float breath = breathingWave(amb, 44.0f);
        float easedToggle = easeInOutCubic(p);
        float detentSpring = dampedSpringImpulse(t, 1.85f, 0.38f);

        // Lock button depresses modestly while its central arcane lock lifts and rotates 90 degrees
        float heightPx = Math.max(0.95f, 2.0f - 0.72f * easedToggle
                + (pressed ? -0.07f * detentSpring : 0.07f * detentSpring));
        float scaleY = 1.0f + (pressed ? -0.025f : 0.020f) * detentSpring;
        float scaleXZ = 1.0f + (pressed ? 0.015f : -0.012f) * detentSpring;
        float tiltX = (pressed ? 1.2f : -1.0f) * detentSpring;
        float tiltZ = (pressed ? -0.9f : 0.8f) * detentSpring;

        float glowAlpha = clamp01(0.30f + 0.16f * breath + 0.48f * easedToggle + 0.14f * glowTail);
        float glowScale = 1.0f + 0.015f * breath + 0.024f * easedToggle;
        float accentLiftPx = 0.04f * breath + 0.38f * easedToggle
                + easedToggle * (float) Math.sin(amb * 0.10) * 0.07f;
        // Smooth 90-degree lock rotation with subtle tactile detent overshoot on state transitions
        float accentSpinDeg = 90.0f * easedToggle + (pressed ? 5.0f : -4.0f) * detentSpring;

        return new RunicButtonPose(
                heightPx, scaleXZ, scaleY, tiltX, tiltZ, glowAlpha, glowScale, accentLiftPx, accentSpinDeg
        );
    }

    private static RunicButtonPose solveResonanceStonePose(
            float p, float t, float amb, boolean pressed, float glowTail, float spinPhaseDeg
    ) {
        float harmonic = breathingWave(amb, 36.0f);
        float easedPress = pressed ? easeOutBack(p, 1.65f) : easeInOutCubic(p);
        float chimeRing = dampedSpringImpulse(t, 2.35f, 0.38f);

        float heightPx = Math.max(0.78f, 2.0f - 1.02f * easedPress
                + (pressed ? -0.12f * chimeRing : 0.10f * chimeRing));
        float scaleY = 1.0f + (pressed ? -0.040f : 0.028f) * chimeRing;
        float scaleXZ = 1.0f + (pressed ? 0.024f : -0.016f) * chimeRing;
        float tiltX = (pressed ? 2.0f : -1.5f) * chimeRing;
        float tiltZ = (pressed ? 1.5f : -1.1f) * dampedSpringImpulse(t, 2.10f, 0.40f);

        float glowAlpha = clamp01(0.38f + 0.18f * harmonic + 0.42f * p + 0.20f * glowTail
                + 0.08f * Math.abs(chimeRing));
        float glowScale = 1.0f + 0.022f * harmonic + 0.032f * p + 0.016f * glowTail;
        float accentLiftPx = 0.06f * harmonic + 0.24f * easeInOutCubic(p) + 0.10f * glowTail
                + p * (float) Math.sin(amb * 0.14) * 0.08f;
        float accentSpinDeg = AnimationMath.wrapDegrees360(
                spinPhaseDeg + (1.0f - p) * (float) Math.sin(amb * 0.06) * 4.5f
        );

        return new RunicButtonPose(
                heightPx, scaleXZ, scaleY, tiltX, tiltZ, glowAlpha, glowScale, accentLiftPx, accentSpinDeg
        );
    }

    /**
     * Immutable animation pose for a Waystones arcane runic button.
     */
    public record RunicButtonPose(
            float buttonHeightPx,
            float scaleXZ,
            float scaleY,
            float tiltXDeg,
            float tiltZDeg,
            float glowAlpha,
            float glowScale,
            float accentLiftPx,
            float accentSpinDeg
    ) {
        public static final RunicButtonPose REST = new RunicButtonPose(
                2.0f, 1.0f, 1.0f, 0.0f, 0.0f, 0.35f, 1.0f, 0.0f, 0.0f
        );

        public static RunicButtonPose restFor(WaystonesRunicButton.Variant variant) {
            return staticFor(variant, false);
        }

        public static RunicButtonPose staticFor(WaystonesRunicButton.Variant variant, boolean pressed) {
            return switch (variant) {
                case WAYSTONE, DEEPSLATE_WAYSTONE, BLACKSTONE_WAYSTONE, END_STONE_WAYSTONE -> new RunicButtonPose(
                        pressed ? 1.02f : 2.0f, 1.0f, 1.0f, 0.0f, 0.0f,
                        pressed ? 0.76f : 0.32f, 1.0f, pressed ? 0.10f : 0.0f, 0.0f
                );
                case WARP_PLATE_LOCK -> new RunicButtonPose(
                        pressed ? 1.28f : 2.0f, 1.0f, 1.0f, 0.0f, 0.0f,
                        pressed ? 0.78f : 0.30f, 1.0f, pressed ? 0.38f : 0.0f, pressed ? 90.0f : 0.0f
                );
                case SHARESTONE, PORTSTONE -> new RunicButtonPose(
                        pressed ? 0.98f : 2.0f, 1.0f, 1.0f, 0.0f, 0.0f,
                        pressed ? 0.80f : 0.38f, 1.0f, pressed ? 0.24f : 0.0f, 0.0f
                );
            };
        }
    }
}
