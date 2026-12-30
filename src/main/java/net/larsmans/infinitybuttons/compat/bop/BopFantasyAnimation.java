package net.larsmans.infinitybuttons.compat.bop;

import net.larsmans.infinitybuttons.util.AnimationMath;

/**
 * Pure-math nonlinear easing curves, organic breathing/heartbeat oscillators,
 * and pose solver for Biomes O' Plenty fantasy biome buttons.
 * Kept strictly free of client imports so it can be verified directly in headless unit tests.
 */
public final class BopFantasyAnimation {

    /** Outer emissive overlay half-extent in block units ({@code 4.08 / 16}). */
    public static final float OVERLAY_HALF_EXTENT_BLOCKS = 4.08f / 16.0f;

    private BopFantasyAnimation() {
    }

    /**
     * Computes the vertical lift compensation (in block units) so the tilted button base and
     * emissive overlay never dip below {@code y = 0} into the mounting surface.
     */
    public static float computeBaseLiftBlocks(FantasyButtonPose pose) {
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
     * Nonlinear ease-out-back curve producing a lively tactile overshoot before settling at 1.
     */
    public static float easeOutBack(float t, float overshoot) {
        return AnimationMath.easeOutBack(t, overshoot);
    }

    public static float easeOutBack(float t) {
        return AnimationMath.easeOutBack(t);
    }

    /**
     * Damped elastic ease-out curve for squishy organic rebound (glowshroom cap & porous flesh).
     */
    public static float easeOutElastic(float t, float amplitude, float period) {
        return AnimationMath.easeOutElastic(t, amplitude, period);
    }

    /**
     * Smooth cubic ease-in-out curve for organic settle transitions.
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
     * Smooth nonlinear breathing wave in {@code [0, 1]} with gentle harmonic warmth.
     */
    public static float breathingWave(float ticks, float periodTicks) {
        return AnimationMath.breathingWave(ticks, periodTicks);
    }

    /**
     * Double-beat visceral heartbeat wave ("lub-dub") in {@code [0, 1]}.
     */
    public static float heartbeatWave(float ticks, float periodTicks) {
        float period = Float.isNaN(periodTicks) ? 1.0f : Math.max(1.0f, periodTicks);
        return heartbeatWaveFromCycles(ticks / period);
    }

    /**
     * Double-beat visceral heartbeat wave ("lub-dub") in {@code [0, 1]} evaluated from
     * a continuous phase measured in cycles ({@code 1.0f} equals one complete heartbeat cycle).
     */
    public static float heartbeatWaveFromCycles(float phaseCycles) {
        if (!Float.isFinite(phaseCycles)) {
            return 0.0f;
        }
        double cycle = phaseCycles - Math.floor(phaseCycles);
        double beat1 = Math.exp(-Math.pow((cycle - 0.16) / 0.055, 2.0));
        double beat2 = 0.68 * Math.exp(-Math.pow((cycle - 0.32) / 0.065, 2.0));
        return clamp01((float) Math.max(beat1, beat2));
    }

    /**
     * Solves the animated pose for a Biomes O' Plenty fantasy biome button.
     *
     * @param variant         fantasy button variant
     * @param progress        smoothly interpolated press progress in {@code [0, 1]}
     * @param phaseTicks      ticks elapsed since the most recent press or release edge (with partialTick)
     * @param ambientTicks    continuous world/client tick counter (with partialTick)
     * @param pressed         current logical pressed state
     * @param afterglowFactor post-release afterglow decay in {@code [0, 1]}
     * @return immutable pose describing body depression, squash/stretch, tilt, emissive glow, and 3D accent
     */
    public static FantasyButtonPose solvePose(
            BopFantasyButton.Variant variant,
            float progress,
            float phaseTicks,
            float ambientTicks,
            boolean pressed,
            float afterglowFactor
    ) {
        float amb = Float.isFinite(ambientTicks) ? Math.max(0.0f, ambientTicks) : 0.0f;
        return solvePose(variant, progress, phaseTicks, amb, pressed, afterglowFactor, 0.0f, amb / 36.0f);
    }

    /**
     * Solves the animated pose for a Biomes O' Plenty fantasy biome button using continuous integrated phases.
     */
    public static FantasyButtonPose solvePose(
            BopFantasyButton.Variant variant,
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
            case GLOWSHROOM -> solveGlowshroomPose(p, t, amb, pressed, glowTail);
            case ROSE_QUARTZ -> solveRoseQuartzPose(p, t, amb, pressed, glowTail, spinPhaseDeg);
            case FLESH -> solveFleshPose(p, t, amb, pressed, glowTail, wavePhaseCycles);
            case BRIMSTONE_FUMAROLE -> solveBrimstonePose(p, t, amb, pressed, glowTail);
        };
    }

    private static FantasyButtonPose solveGlowshroomPose(
            float p, float t, float amb, boolean pressed, float glowTail
    ) {
        float breath = breathingWave(amb, 52.0f);
        float easedPress = pressed ? easeOutBack(p, 1.85f) : easeInOutCubic(p);
        float spring = dampedSpringImpulse(t, 1.15f, 0.28f);

        float heightPx = Math.max(0.75f, 2.0f - 1.0f * easedPress
                + (pressed ? -0.14f * spring : 0.16f * spring)
                + 0.06f * breath * (1.0f - 0.5f * p));
        float squash = (pressed ? -0.075f : 0.055f) * dampedSpringImpulse(t, 1.10f, 0.34f)
                + 0.025f * (breath - 0.5f);
        float scaleY = 1.0f + squash;
        float scaleXZ = 1.0f - squash * 0.5f;
        float tiltX = (pressed ? 2.4f : -1.8f) * dampedSpringImpulse(t, 1.35f, 0.30f);
        float tiltZ = (pressed ? -1.9f : 1.4f) * dampedSpringImpulse(t, 1.25f, 0.32f);

        float glowAlpha = clamp01(0.42f + 0.18f * breath + 0.36f * p + 0.14f * glowTail
                + (pressed ? 0.10f * Math.max(0.0f, spring) : 0.0f));
        float glowScale = 1.0f + 0.025f * breath + 0.03f * p;
        float accentLiftPx = 0.06f * breath + 0.10f * p + (pressed ? 0.08f * Math.max(0.0f, spring) : 0.0f);
        float accentSpinDeg = (float) (Math.sin(amb * 0.04) * 3.0);

        return new FantasyButtonPose(
                heightPx, scaleXZ, scaleY, tiltX, tiltZ, glowAlpha, glowScale, accentLiftPx, accentSpinDeg
        );
    }

    private static FantasyButtonPose solveRoseQuartzPose(
            float p, float t, float amb, boolean pressed, float glowTail, float spinPhaseDeg
    ) {
        float shimmer = breathingWave(amb, 38.0f);
        float easedPress = pressed ? easeOutBack(p, 1.25f) : easeInOutCubic(p);
        float chimeRing = dampedSpringImpulse(t, 2.20f, 0.42f);

        float heightPx = Math.max(0.85f, 2.0f - 0.95f * easedPress
                + (pressed ? -0.08f * chimeRing : 0.08f * chimeRing));
        float scaleY = 1.0f + (pressed ? -0.028f : 0.022f) * chimeRing;
        float scaleXZ = 1.0f + (pressed ? 0.015f : -0.012f) * chimeRing;
        float tiltX = (pressed ? 1.4f : -1.1f) * chimeRing;
        float tiltZ = (pressed ? 1.1f : -0.9f) * dampedSpringImpulse(t, 2.0f, 0.44f);

        float glowAlpha = clamp01(0.35f + 0.16f * shimmer + 0.44f * p + 0.12f * glowTail
                + 0.08f * Math.abs(chimeRing));
        float glowScale = 1.0f + 0.018f * shimmer + 0.025f * p;
        // Faceted central crystal levitates gently when toggled ON
        float accentLiftPx = 0.05f * shimmer + 0.32f * easeInOutCubic(p)
                + p * (float) Math.sin(amb * 0.11) * 0.09f;
        float accentSpinDeg = AnimationMath.wrapDegrees360(
                45.0f + spinPhaseDeg + (1.0f - p) * (float) Math.sin(amb * 0.05) * 4.0f
        );

        return new FantasyButtonPose(
                heightPx, scaleXZ, scaleY, tiltX, tiltZ, glowAlpha, glowScale, accentLiftPx, accentSpinDeg
        );
    }

    private static FantasyButtonPose solveFleshPose(
            float p, float t, float amb, boolean pressed, float glowTail, float wavePhaseCycles
    ) {
        float heartbeat = heartbeatWaveFromCycles(wavePhaseCycles);
        float easedPress = pressed ? easeOutElastic(p, 1.18f, 0.42f) : easeInOutCubic(p);
        float squishSpring = dampedSpringImpulse(t, 0.85f, 0.22f);

        float heightPx = Math.max(0.68f, 2.0f - 1.08f * easedPress
                + 0.14f * heartbeat + (pressed ? -0.16f * squishSpring : 0.18f * squishSpring));
        float bulge = 0.055f * heartbeat + (pressed ? 0.085f : -0.055f) * squishSpring + 0.045f * p;
        float scaleXZ = 1.0f + bulge;
        float scaleY = Math.max(0.75f, 1.0f - bulge * 0.65f + 0.06f * heartbeat);
        float tiltX = (pressed ? 3.0f : -2.2f) * dampedSpringImpulse(t, 0.95f, 0.24f);
        float tiltZ = (float) Math.sin(amb * 0.14) * 0.8f * (0.3f + 0.7f * p);

        float glowAlpha = clamp01(0.28f + 0.34f * heartbeat + 0.32f * p + 0.12f * glowTail);
        float glowScale = 1.0f + 0.04f * heartbeat + 0.025f * p;
        float accentLiftPx = 0.14f * heartbeat + 0.08f * p;
        float accentSpinDeg = (float) Math.sin(amb * 0.08) * 2.5f;

        return new FantasyButtonPose(
                heightPx, scaleXZ, scaleY, tiltX, tiltZ, glowAlpha, glowScale, accentLiftPx, accentSpinDeg
        );
    }

    private static FantasyButtonPose solveBrimstonePose(
            float p, float t, float amb, boolean pressed, float glowTail
    ) {
        float smolder = breathingWave(amb, 28.0f);
        float easedPress = pressed ? easeOutBack(p, 2.15f) : easeInOutCubic(p);
        float recoil = dampedSpringImpulse(t, 1.95f, 0.34f);
        float heatTremor = (p > 0.02f || glowTail > 0.02f)
                ? (p + 0.45f * glowTail) * (float) (Math.sin(amb * 2.7) * 1.35 + Math.sin(amb * 4.9) * 0.65)
                : 0.0f;

        float heightPx = Math.max(0.72f, 2.0f - 1.05f * easedPress
                + (pressed ? -0.18f * recoil : 0.14f * recoil));
        float squash = (pressed ? -0.065f : 0.045f) * recoil;
        float scaleY = 1.0f + squash;
        float scaleXZ = 1.0f - squash * 0.45f;
        float tiltX = (pressed ? 3.2f : -2.0f) * recoil + heatTremor;
        float tiltZ = (pressed ? -2.4f : 1.5f) * dampedSpringImpulse(t, 2.15f, 0.36f) + heatTremor * 0.7f;

        float glowAlpha = clamp01(0.38f + 0.20f * smolder + 0.42f * p + 0.22f * glowTail);
        float glowScale = 1.0f + 0.02f * smolder + 0.04f * p + 0.02f * glowTail;
        float accentLiftPx = 0.04f * smolder + 0.18f * p + 0.08f * glowTail;
        float accentSpinDeg = heatTremor * 1.2f;

        return new FantasyButtonPose(
                heightPx, scaleXZ, scaleY, tiltX, tiltZ, glowAlpha, glowScale, accentLiftPx, accentSpinDeg
        );
    }

    /**
     * Immutable animation pose for a Biomes O' Plenty fantasy biome button.
     */
    public record FantasyButtonPose(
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
        public static final FantasyButtonPose REST = new FantasyButtonPose(
                2.0f, 1.0f, 1.0f, 0.0f, 0.0f, 0.4f, 1.0f, 0.0f, 0.0f
        );

        public static FantasyButtonPose restFor(BopFantasyButton.Variant variant) {
            return staticFor(variant, false);
        }

        public static FantasyButtonPose staticFor(BopFantasyButton.Variant variant, boolean pressed) {
            return switch (variant) {
                case GLOWSHROOM -> new FantasyButtonPose(
                        pressed ? 1.0f : 2.0f, 1.0f, 1.0f, 0.0f, 0.0f,
                        pressed ? 0.78f : 0.42f, 1.0f, pressed ? 0.10f : 0.0f, 0.0f
                );
                case ROSE_QUARTZ -> new FantasyButtonPose(
                        pressed ? 1.05f : 2.0f, 1.0f, 1.0f, 0.0f, 0.0f,
                        pressed ? 0.79f : 0.35f, 1.0f, pressed ? 0.32f : 0.0f, 0.0f
                );
                case FLESH -> new FantasyButtonPose(
                        pressed ? 0.92f : 2.0f, 1.0f, 1.0f, 0.0f, 0.0f,
                        pressed ? 0.60f : 0.28f, 1.0f, pressed ? 0.08f : 0.0f, 0.0f
                );
                case BRIMSTONE_FUMAROLE -> new FantasyButtonPose(
                        pressed ? 0.95f : 2.0f, 1.0f, 1.0f, 0.0f, 0.0f,
                        pressed ? 0.80f : 0.38f, 1.0f, pressed ? 0.18f : 0.0f, 0.0f
                );
            };
        }
    }
}
