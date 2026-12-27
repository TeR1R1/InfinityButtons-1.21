package net.larsmans.infinitybuttons.compat.aether;

import net.larsmans.infinitybuttons.util.AnimationMath;

/**
 * Pure-math nonlinear easing curves, elastic aercloud bounce, altar breathing pulse,
 * and chest mimic lid opening kinematics for The Aether celestial buttons.
 * Kept strictly free of client imports so it can be verified directly in headless unit tests.
 */
public final class AetherCelestialAnimation {

    private static final float DEFAULT_OVERSHOOT = 1.70158f;
    private static final float TWO_PI = (float) (Math.PI * 2.0);
    /** Base button footprint half-extent in block units ({@code 4 / 16}). */
    public static final float BASE_HALF_EXTENT_BLOCKS = 4.0f / 16.0f;

    private AetherCelestialAnimation() {
    }

    /**
     * Computes the vertical lift compensation (in block units) so the tilted celestial button base
     * never dips below {@code y = 0} into the mounting surface.
     */
    public static float computeBaseLiftBlocks(AetherCelestialPose pose) {
        return AnimationMath.computeTiltLiftCompensation(
                BASE_HALF_EXTENT_BLOCKS, BASE_HALF_EXTENT_BLOCKS,
                pose.tiltXDeg(), pose.tiltZDeg(), pose.scaleXZ()
        );
    }

    /**
     * Clamps {@code t} into {@code [0, 1]}.
     */
    public static float clamp01(float t) {
        if (Float.isNaN(t) || t <= 0.0f) {
            return 0.0f;
        }
        return Math.min(t, 1.0f);
    }

    /**
     * Nonlinear ease-out-back curve producing tactile overshoot before settling at 1.
     */
    public static float easeOutBack(float t, float overshoot) {
        float x = clamp01(t);
        float c1 = Math.max(0.0f, overshoot);
        float c3 = c1 + 1.0f;
        float shifted = x - 1.0f;
        return 1.0f + c3 * shifted * shifted * shifted + c1 * shifted * shifted;
    }

    public static float easeOutBack(float t) {
        return easeOutBack(t, DEFAULT_OVERSHOOT);
    }

    /**
     * Damped elastic ease-out curve for bouncy Blue Aercloud compression and rebound.
     */
    public static float easeOutElastic(float t, float amplitude, float period) {
        float x = clamp01(t);
        if (x <= 0.0f) {
            return 0.0f;
        }
        if (x >= 1.0f) {
            return 1.0f;
        }
        float p = Math.max(0.05f, period);
        float a = Math.max(1.0f, amplitude);
        float s = (float) (p / TWO_PI * Math.asin(1.0f / a));
        return (float) (a * Math.pow(2.0, -10.0 * x) * Math.sin((x - s) * TWO_PI / p) + 1.0);
    }

    /**
     * Smooth cubic ease-in-out curve for celestial settle transitions.
     */
    public static float easeInOutCubic(float t) {
        float x = clamp01(t);
        if (x < 0.5f) {
            return 4.0f * x * x * x;
        }
        float inv = -2.0f * x + 2.0f;
        return 1.0f - (inv * inv * inv) * 0.5f;
    }

    /**
     * Damped harmonic spring impulse {@code exp(-damping * t) * sin(frequency * t)}.
     */
    public static float dampedSpringImpulse(float elapsedTicks, float frequency, float damping) {
        if (elapsedTicks <= 0.0f) {
            return 0.0f;
        }
        double decay = Math.exp(-damping * elapsedTicks);
        return (float) (decay * Math.sin(frequency * elapsedTicks));
    }

    /**
     * Smooth celestial breathing wave in {@code [0, 1]} for Aether Altar luminance pulsing.
     */
    public static float breathingWave(float ticks, float periodTicks) {
        float period = Math.max(1.0f, periodTicks);
        double phase = (ticks / period) * Math.PI * 2.0;
        double base = 0.5 - 0.5 * Math.cos(phase);
        return clamp01((float) (base * base * (3.0 - 2.0 * base)));
    }

    /**
     * Computes the chest mimic lid opening angle in degrees in {@code [0, 95]} with a snappy
     * pop-open curve and damped spring rebound.
     */
    public static float mimicLidAngleDeg(float progress, float phaseTicks, boolean pressed) {
        float p = clamp01(progress);
        float t = Math.max(0.0f, phaseTicks);
        float baseCurve = pressed ? easeOutBack(p, 2.05f) : easeInOutCubic(p);
        float bounce = pressed
                ? 11.5f * dampedSpringImpulse(t, 1.35f, 0.24f)
                : -4.5f * dampedSpringImpulse(t, 1.85f, 0.36f);
        float raw = 68.0f * baseCurve + bounce * (pressed ? Math.max(0.25f, p) : (1.0f - p));
        return Math.max(0.0f, Math.min(95.0f, raw));
    }

    /**
     * Solves the animated pose for an Aether celestial button.
     */
    public static AetherCelestialPose solvePose(
            AetherCelestialButton.Variant variant,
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
            case BLUE_AERCLOUD -> solveBlueAercloudPose(p, t, amb, pressed, glowTail);
            case AETHER_ALTAR -> solveAltarPose(p, t, amb, pressed, glowTail);
            case CHEST_MIMIC -> solveChestMimicPose(p, t, amb, pressed, glowTail);
        };
    }

    private static AetherCelestialPose solveBlueAercloudPose(
            float p, float t, float amb, boolean pressed, float glowTail
    ) {
        float floatWave = breathingWave(amb, 44.0f);
        float elastic = pressed ? easeOutElastic(p, 1.24f, 0.36f) : easeInOutCubic(p);
        float bounceSpring = dampedSpringImpulse(t, 1.25f, 0.22f);

        float heightPx = Math.max(
                0.70f,
                2.5f - 1.15f * elastic
                        + (pressed ? -0.24f * bounceSpring : 0.28f * bounceSpring)
                        + 0.10f * floatWave * (1.0f - 0.5f * p)
        );
        float squash = (pressed ? -0.11f : 0.085f) * bounceSpring
                - 0.06f * p
                + 0.025f * (floatWave - 0.5f);
        float scaleY = Math.max(0.72f, 1.0f + squash);
        float scaleXZ = Math.max(0.85f, 1.0f - squash * 0.58f);
        float tiltX = (pressed ? 2.6f : -2.2f) * dampedSpringImpulse(t, 1.40f, 0.26f);
        float tiltZ = (pressed ? -2.0f : 1.7f) * dampedSpringImpulse(t, 1.30f, 0.28f);

        float glowAlpha = clamp01(0.30f + 0.16f * floatWave + 0.42f * p + 0.16f * glowTail
                + 0.10f * Math.abs(bounceSpring));
        float accentLiftPx = 0.08f * floatWave + 0.20f * p + Math.max(0.0f, bounceSpring) * 0.18f;
        float accentSpinDeg = (float) (Math.sin(amb * 0.06) * 4.0);

        return new AetherCelestialPose(
                heightPx, scaleXZ, scaleY, tiltX, tiltZ, glowAlpha, accentLiftPx, accentSpinDeg, 0.0f
        );
    }

    private static AetherCelestialPose solveAltarPose(
            float p, float t, float amb, boolean pressed, float glowTail
    ) {
        float breath = breathingWave(amb, 48.0f);
        float easedPress = pressed ? easeOutBack(p, 1.45f) : easeInOutCubic(p);
        float pulseSpring = dampedSpringImpulse(t, 1.65f, 0.32f);

        float heightPx = Math.max(
                0.90f,
                2.2f - 0.85f * easedPress + (pressed ? -0.09f * pulseSpring : 0.08f * pulseSpring)
        );
        float scaleY = 1.0f + (pressed ? -0.032f : 0.024f) * pulseSpring;
        float scaleXZ = 1.0f + (pressed ? 0.020f : -0.014f) * pulseSpring;
        float tiltX = (pressed ? 1.2f : -0.9f) * pulseSpring;
        float tiltZ = (pressed ? -1.0f : 0.8f) * dampedSpringImpulse(t, 1.55f, 0.34f);

        float glowAlpha = clamp01(0.36f + 0.22f * breath + 0.42f * p + 0.20f * glowTail
                + 0.08f * Math.abs(pulseSpring));
        float accentLiftPx = 0.14f * breath + 0.55f * easeInOutCubic(p) + 0.18f * glowTail;
        float accentSpinDeg = (amb * (1.8f + 2.4f * p)) % 360.0f;

        return new AetherCelestialPose(
                heightPx, scaleXZ, scaleY, tiltX, tiltZ, glowAlpha, accentLiftPx, accentSpinDeg, 0.0f
        );
    }

    private static AetherCelestialPose solveChestMimicPose(
            float p, float t, float amb, boolean pressed, float glowTail
    ) {
        float lidAngleDeg = mimicLidAngleDeg(p, t, pressed);
        float snapSpring = dampedSpringImpulse(t, 1.85f, 0.28f);
        float chatter = pressed
                ? (float) (Math.sin(amb * 0.45) * 1.4)
                : 0.0f;

        float heightPx = 3.0f;
        float squash = (pressed ? 0.06f : -0.05f) * snapSpring;
        float scaleY = Math.max(0.85f, 1.0f + squash);
        float scaleXZ = Math.max(0.88f, 1.0f - squash * 0.45f);
        float tiltX = (pressed ? -2.8f : 2.0f) * snapSpring + chatter * 0.35f;
        float tiltZ = (pressed ? 1.9f : -1.4f) * dampedSpringImpulse(t, 1.70f, 0.30f);

        float glowAlpha = clamp01(0.18f + 0.52f * p + 0.16f * glowTail);
        float accentLiftPx = 0.12f * p;
        float accentSpinDeg = chatter;

        return new AetherCelestialPose(
                heightPx, scaleXZ, scaleY, tiltX, tiltZ, glowAlpha, accentLiftPx, accentSpinDeg, lidAngleDeg
        );
    }

    /**
     * Immutable animation pose for an Aether celestial button.
     */
    public record AetherCelestialPose(
            float buttonHeightPx,
            float scaleXZ,
            float scaleY,
            float tiltXDeg,
            float tiltZDeg,
            float glowAlpha,
            float accentLiftPx,
            float accentSpinDeg,
            float lidAngleDeg
    ) {
        public static AetherCelestialPose restFor(AetherCelestialButton.Variant variant) {
            return staticFor(variant, false);
        }

        public static AetherCelestialPose staticFor(AetherCelestialButton.Variant variant, boolean pressed) {
            return switch (variant) {
                case BLUE_AERCLOUD -> new AetherCelestialPose(
                        pressed ? 1.35f : 2.5f, 1.0f, 1.0f, 0.0f, 0.0f,
                        pressed ? 0.72f : 0.30f, pressed ? 0.20f : 0.0f, 0.0f, 0.0f
                );
                case AETHER_ALTAR -> new AetherCelestialPose(
                        pressed ? 1.35f : 2.2f, 1.0f, 1.0f, 0.0f, 0.0f,
                        pressed ? 0.85f : 0.36f, pressed ? 0.55f : 0.0f, 0.0f, 0.0f
                );
                case CHEST_MIMIC -> new AetherCelestialPose(
                        3.0f, 1.0f, 1.0f, 0.0f, 0.0f,
                        pressed ? 0.70f : 0.18f, pressed ? 0.12f : 0.0f, 0.0f, pressed ? 68.0f : 0.0f
                );
            };
        }
    }
}
