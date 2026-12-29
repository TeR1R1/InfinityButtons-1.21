package net.larsmans.infinitybuttons.compat.regionsunexplored;

import net.larsmans.infinitybuttons.util.AnimationMath;

/**
 * Pure-math nonlinear easing curves, ash vent snappy rebound, brimwood magma thermal pulse,
 * and glowing bioshroom bioluminescent breathing kinematics for Regions Unexplored biome buttons.
 * Kept strictly free of client imports so it can be verified directly in headless unit tests.
 */
public final class RegionsUnexploredBiomeAnimation {

    /** Base button footprint half-extent in block units ({@code 4 / 16}). */
    public static final float BASE_HALF_EXTENT_BLOCKS = 4.0f / 16.0f;

    private RegionsUnexploredBiomeAnimation() {
    }

    /**
     * Computes the vertical lift compensation (in block units) so the tilted button base
     * never dips below {@code y = 0} into the mounting surface.
     */
    public static float computeBaseLiftBlocks(RegionsUnexploredBiomePose pose) {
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
     * Solves the animated pose for a Regions Unexplored biome button.
     */
    public static RegionsUnexploredBiomePose solvePose(
            RegionsUnexploredBiomeButton.Variant variant,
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

        return switch (variant) {
            case ASH_VENT -> solveAshVentPose(p, t, amb, pressed, glowTail);
            case BRIMWOOD_MAGMA -> solveBrimwoodMagmaPose(p, t, amb, pressed, glowTail);
            case GLOWING_BLUE_BIOSHROOM, GLOWING_GREEN_BIOSHROOM, GLOWING_PINK_BIOSHROOM, GLOWING_YELLOW_BIOSHROOM ->
                    solveBioshroomPose(p, t, amb, pressed, glowTail);
        };
    }

    private static RegionsUnexploredBiomePose solveAshVentPose(
            float p, float t, float amb, boolean pressed, float glowTail
    ) {
        float tremor = breathingWave(amb, 30.0f);
        float easedPress = pressed ? easeOutBack(p, 1.70f) : easeInOutCubic(p);
        float ventSpring = dampedSpringImpulse(t, 1.95f, 0.34f);

        float heightPx = Math.max(
                0.85f,
                2.30f - 1.05f * easedPress
                        + (pressed ? -0.14f * ventSpring : 0.16f * ventSpring)
                        + 0.03f * tremor * (1.0f - 0.5f * p)
        );
        float scaleY = Math.max(0.82f, 1.0f + (pressed ? -0.048f : 0.038f) * ventSpring);
        float scaleXZ = Math.max(0.90f, 1.0f + (pressed ? 0.028f : -0.018f) * ventSpring);
        float tiltX = (pressed ? 1.7f : -1.2f) * ventSpring;
        float tiltZ = (pressed ? -1.2f : 0.9f) * dampedSpringImpulse(t, 1.80f, 0.36f);

        float glowAlpha = clamp01(0.16f + 0.10f * tremor + 0.42f * p + 0.24f * glowTail);
        float accentLiftPx = 0.06f * tremor + 0.38f * easeInOutCubic(p) + 0.20f * glowTail;

        return new RegionsUnexploredBiomePose(heightPx, scaleXZ, scaleY, tiltX, tiltZ, glowAlpha, accentLiftPx);
    }

    private static RegionsUnexploredBiomePose solveBrimwoodMagmaPose(
            float p, float t, float amb, boolean pressed, float glowTail
    ) {
        float emberPulse = breathingWave(amb, 36.0f);
        float easedPress = pressed ? easeOutBack(p, 1.40f) : easeInOutCubic(p);
        float magmaSpring = dampedSpringImpulse(t, 1.45f, 0.28f);

        float heightPx = Math.max(
                0.90f,
                2.40f - 0.96f * easedPress
                        + (pressed ? -0.12f * magmaSpring : 0.12f * magmaSpring)
                        + 0.06f * emberPulse * (1.0f - 0.35f * p)
        );
        float scaleY = Math.max(0.84f, 1.0f + (pressed ? -0.040f : 0.030f) * magmaSpring + 0.016f * (emberPulse - 0.5f));
        float scaleXZ = Math.max(0.90f, 1.0f + (pressed ? 0.024f : -0.016f) * magmaSpring);
        float tiltX = (pressed ? 1.4f : -1.0f) * magmaSpring;
        float tiltZ = (pressed ? -1.0f : 0.8f) * dampedSpringImpulse(t, 1.40f, 0.30f);

        float glowAlpha = clamp01(0.42f + 0.26f * emberPulse + 0.40f * p + 0.20f * glowTail);
        float accentLiftPx = 0.12f * emberPulse + 0.42f * easeInOutCubic(p) + 0.16f * glowTail;

        return new RegionsUnexploredBiomePose(heightPx, scaleXZ, scaleY, tiltX, tiltZ, glowAlpha, accentLiftPx);
    }

    private static RegionsUnexploredBiomePose solveBioshroomPose(
            float p, float t, float amb, boolean pressed, float glowTail
    ) {
        float sporeBreath = breathingWave(amb, 52.0f);
        float easedPress = pressed ? easeOutBack(p, 1.35f) : easeInOutCubic(p);
        float capSpring = dampedSpringImpulse(t, 1.50f, 0.26f);

        float heightPx = Math.max(
                0.88f,
                2.35f - 0.98f * easedPress
                        + (pressed ? -0.10f * capSpring : 0.13f * capSpring)
                        + 0.07f * sporeBreath * (1.0f - 0.4f * p)
        );
        float scaleY = Math.max(0.84f, 1.0f + (pressed ? -0.038f : 0.030f) * capSpring + 0.014f * (sporeBreath - 0.5f));
        float scaleXZ = Math.max(0.90f, 1.0f + (pressed ? 0.026f : -0.016f) * capSpring);
        float tiltX = (pressed ? 1.3f : -0.9f) * capSpring;
        float tiltZ = (pressed ? -0.9f : 0.7f) * dampedSpringImpulse(t, 1.45f, 0.28f);

        float glowAlpha = clamp01(0.38f + 0.22f * sporeBreath + 0.42f * p + 0.20f * glowTail);
        float accentLiftPx = 0.14f * sporeBreath + 0.36f * easeInOutCubic(p) + 0.14f * glowTail;

        return new RegionsUnexploredBiomePose(heightPx, scaleXZ, scaleY, tiltX, tiltZ, glowAlpha, accentLiftPx);
    }

    /**
     * Immutable animation pose for a Regions Unexplored biome compatibility button.
     */
    public record RegionsUnexploredBiomePose(
            float buttonHeightPx,
            float scaleXZ,
            float scaleY,
            float tiltXDeg,
            float tiltZDeg,
            float glowAlpha,
            float accentLiftPx
    ) {
        public static RegionsUnexploredBiomePose restFor(RegionsUnexploredBiomeButton.Variant variant) {
            return staticFor(variant, false);
        }

        public static RegionsUnexploredBiomePose staticFor(RegionsUnexploredBiomeButton.Variant variant, boolean pressed) {
            return switch (variant) {
                case ASH_VENT -> new RegionsUnexploredBiomePose(
                        pressed ? 1.25f : 2.30f,
                        1.0f,
                        1.0f,
                        0.0f,
                        0.0f,
                        pressed ? 0.58f : 0.18f,
                        pressed ? 0.38f : 0.06f
                );
                case BRIMWOOD_MAGMA -> new RegionsUnexploredBiomePose(
                        pressed ? 1.44f : 2.40f,
                        1.0f,
                        1.0f,
                        0.0f,
                        0.0f,
                        pressed ? 0.94f : 0.46f,
                        pressed ? 0.42f : 0.10f
                );
                case GLOWING_BLUE_BIOSHROOM, GLOWING_GREEN_BIOSHROOM, GLOWING_PINK_BIOSHROOM, GLOWING_YELLOW_BIOSHROOM ->
                        new RegionsUnexploredBiomePose(
                                pressed ? 1.37f : 2.35f,
                                1.0f,
                                1.0f,
                                0.0f,
                                0.0f,
                                pressed ? 0.90f : 0.42f,
                                pressed ? 0.36f : 0.10f
                        );
            };
        }
    }
}
