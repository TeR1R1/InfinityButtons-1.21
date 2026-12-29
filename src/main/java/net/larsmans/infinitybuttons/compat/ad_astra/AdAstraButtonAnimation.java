package net.larsmans.infinitybuttons.compat.ad_astra;

import net.larsmans.infinitybuttons.util.AnimationMath;

/**
 * Pure-math nonlinear easing curves, pneumatic airlock depressurization rebound, and
 * glowing alloy pillar breathing pulse kinematics for Ad Astra compatibility buttons.
 * Kept strictly free of client imports so it can be verified directly in headless unit tests.
 */
public final class AdAstraButtonAnimation {

    /** Base button footprint half-extent in block units ({@code 4 / 16}). */
    public static final float BASE_HALF_EXTENT_BLOCKS = 4.0f / 16.0f;

    private AdAstraButtonAnimation() {
    }

    /**
     * Computes the vertical lift compensation (in block units) so the tilted button base
     * never dips below {@code y = 0} into the mounting surface.
     */
    public static float computeBaseLiftBlocks(AdAstraButtonPose pose) {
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
     * Solves the animated pose for an Ad Astra airlock console or glowing pillar button.
     */
    public static AdAstraButtonPose solvePose(
            AdAstraButton.Variant variant,
            float progress,
            float phaseTicks,
            float ambientTicks,
            boolean pressed,
            float afterglowFactor
    ) {
        float p = clamp01(progress);
        float t = Math.max(0.0f, phaseTicks);
        float amb = Math.max(0.0f, ambientTicks);
        float glowTail = clamp01(afterglowFactor);

        return variant.isAirlockConsole()
                ? solveAirlockConsolePose(p, t, amb, pressed, glowTail)
                : solveGlowingPillarPose(p, t, amb, pressed, glowTail);
    }

    private static AdAstraButtonPose solveAirlockConsolePose(
            float p, float t, float amb, boolean pressed, float glowTail
    ) {
        float easedPress = pressed ? easeOutBack(p, 1.35f) : easeInOutCubic(p);
        float pneumaticSpring = dampedSpringImpulse(t, 1.75f, 0.34f);

        float heightPx = Math.max(
                0.85f,
                2.2f - 0.95f * easedPress + (pressed ? -0.10f * pneumaticSpring : 0.14f * pneumaticSpring)
        );
        float scaleY = Math.max(0.84f, 1.0f + (pressed ? -0.045f : 0.036f) * pneumaticSpring);
        float scaleXZ = Math.max(0.90f, 1.0f + (pressed ? 0.025f : -0.018f) * pneumaticSpring);
        float tiltX = (pressed ? 1.6f : -1.2f) * pneumaticSpring;
        float tiltZ = (pressed ? -1.1f : 0.9f) * dampedSpringImpulse(t, 1.60f, 0.36f);

        float pulseScan = breathingWave(amb, 56.0f);
        float indicatorAlpha = clamp01(0.28f + 0.10f * pulseScan + 0.56f * p + 0.22f * glowTail);
        float accentLiftPx = 0.06f + 0.18f * p + Math.max(0.0f, pneumaticSpring) * 0.08f;

        return new AdAstraButtonPose(heightPx, scaleXZ, scaleY, tiltX, tiltZ, indicatorAlpha, accentLiftPx);
    }

    private static AdAstraButtonPose solveGlowingPillarPose(
            float p, float t, float amb, boolean pressed, float glowTail
    ) {
        float breath = breathingWave(amb, 40.0f);
        float easedPress = pressed ? easeOutBack(p, 1.50f) : easeInOutCubic(p);
        float energySpring = dampedSpringImpulse(t, 1.55f, 0.28f);

        float heightPx = Math.max(
                0.90f,
                2.4f - 0.95f * easedPress
                        + (pressed ? -0.12f * energySpring : 0.12f * energySpring)
                        + 0.06f * breath * (1.0f - 0.4f * p)
        );
        float scaleY = Math.max(0.84f, 1.0f + (pressed ? -0.040f : 0.030f) * energySpring + 0.015f * (breath - 0.5f));
        float scaleXZ = Math.max(0.90f, 1.0f + (pressed ? 0.024f : -0.016f) * energySpring);
        float tiltX = (pressed ? 1.4f : -1.0f) * energySpring;
        float tiltZ = (pressed ? -1.1f : 0.8f) * dampedSpringImpulse(t, 1.45f, 0.30f);

        float indicatorAlpha = clamp01(0.42f + 0.24f * breath + 0.38f * p + 0.20f * glowTail
                + 0.08f * Math.abs(energySpring));
        float accentLiftPx = 0.14f * breath + 0.38f * easeInOutCubic(p) + 0.16f * glowTail;

        return new AdAstraButtonPose(heightPx, scaleXZ, scaleY, tiltX, tiltZ, indicatorAlpha, accentLiftPx);
    }

    /**
     * Immutable animation pose for an Ad Astra compatibility button.
     */
    public record AdAstraButtonPose(
            float buttonHeightPx,
            float scaleXZ,
            float scaleY,
            float tiltXDeg,
            float tiltZDeg,
            float indicatorAlpha,
            float accentLiftPx
    ) {
        public static AdAstraButtonPose restFor(AdAstraButton.Variant variant) {
            return staticFor(variant, false);
        }

        public static AdAstraButtonPose staticFor(AdAstraButton.Variant variant, boolean pressed) {
            if (variant.isAirlockConsole()) {
                return new AdAstraButtonPose(
                        pressed ? 1.25f : 2.2f,
                        1.0f,
                        1.0f,
                        0.0f,
                        0.0f,
                        pressed ? 0.88f : 0.32f,
                        pressed ? 0.24f : 0.06f
                );
            }
            return new AdAstraButtonPose(
                    pressed ? 1.45f : 2.4f,
                    1.0f,
                    1.0f,
                    0.0f,
                    0.0f,
                    pressed ? 0.92f : 0.48f,
                    pressed ? 0.40f : 0.10f
            );
        }
    }
}
