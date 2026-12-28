package net.larsmans.infinitybuttons.compat.deeperdarker;

import net.larsmans.infinitybuttons.util.AnimationMath;

/**
 * Pure-math nonlinear easing curves, sonic pulse oscillators, bioluminescent gleam
 * frame mapper, and pose solver for Deeper and Darker interactive sculk mechanisms.
 * Kept strictly free of client imports so it can be verified directly in headless unit tests.
 */
public final class DeeperDarkerAnimation {

    private static final float DEFAULT_OVERSHOOT = 1.70158f;
    private static final int GLEAM_FRAME_COUNT = 7;
    /** Outer sculk button / gleam veil half-extent in block units ({@code 4.08 / 16}). */
    public static final float SCULK_OVERLAY_HALF_EXTENT_BLOCKS = 4.08f / 16.0f;
    /** Ancient vase body half-extent in block units ({@code 3.2 / 16}). */
    public static final float ANCIENT_VASE_HALF_EXTENT_BLOCKS = 3.2f / 16.0f;

    private DeeperDarkerAnimation() {
    }

    /**
     * Computes the vertical lift compensation (in block units) so the tilted sculk button or
     * ancient vase base never dips below {@code y = 0} into the mounting surface.
     */
    public static float computeBaseLiftBlocks(DeeperDarkerButton.Variant variant, DeeperDarkerPose pose) {
        float halfExtent = variant == DeeperDarkerButton.Variant.ANCIENT_VASE
                ? ANCIENT_VASE_HALF_EXTENT_BLOCKS
                : SCULK_OVERLAY_HALF_EXTENT_BLOCKS * Math.max(1.0f, pose.glowScale());
        return AnimationMath.computeTiltLiftCompensation(
                halfExtent, halfExtent, pose.tiltXDeg(), pose.tiltZDeg(), pose.scaleXZ()
        );
    }

    /**
     * Clamps {@code t} into {@code [0, 1]}, returning {@code 0} for NaN.
     */
    public static float clamp01(float t) {
        if (Float.isNaN(t) || t <= 0.0f) {
            return 0.0f;
        }
        return Math.min(t, 1.0f);
    }

    /**
     * Nonlinear ease-out-back curve producing a crisp tactile overshoot before settling at 1.
     */
    public static float easeOutBack(float t, float overshoot) {
        float x = clamp01(t);
        float c1 = Math.max(0.0f, Float.isNaN(overshoot) ? 0.0f : overshoot);
        float c3 = c1 + 1.0f;
        float shifted = x - 1.0f;
        return 1.0f + c3 * shifted * shifted * shifted + c1 * shifted * shifted;
    }

    public static float easeOutBack(float t) {
        return easeOutBack(t, DEFAULT_OVERSHOOT);
    }

    /**
     * Smooth cubic ease-out curve.
     */
    public static float easeOutCubic(float t) {
        float x = clamp01(t);
        float inv = 1.0f - x;
        return 1.0f - inv * inv * inv;
    }

    /**
     * Smooth cubic ease-in-out curve for organic settle transitions.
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
        if (Float.isNaN(elapsedTicks) || elapsedTicks <= 0.0f) {
            return 0.0f;
        }
        double decay = Math.exp(-Math.max(0.0f, damping) * elapsedTicks);
        return (float) (decay * Math.sin(frequency * elapsedTicks));
    }

    /**
     * Smooth nonlinear breathing wave in {@code [0, 1]} for bioluminescent sculk gleam.
     */
    public static float breathingWave(float ticks, float periodTicks) {
        float safeTicks = Float.isFinite(ticks) ? ticks : 0.0f;
        float period = Math.max(1.0f, Float.isFinite(periodTicks) ? periodTicks : 1.0f);
        double phase = (safeTicks / period) * Math.PI * 2.0;
        double base = 0.5 - 0.5 * Math.cos(phase);
        return clamp01((float) (base * base * (3.0 - 2.0 * base)));
    }

    /**
     * Resonant sonic pulse envelope in {@code [0, 1]} that surges on activation and ripples outward.
     */
    public static float sonicPulseWave(float elapsedTicks, float periodTicks) {
        if (!Float.isFinite(elapsedTicks) || elapsedTicks <= 0.0f) {
            return 0.0f;
        }
        float period = Math.max(1.0f, Float.isFinite(periodTicks) ? periodTicks : 1.0f);
        double envelope = Math.exp(-0.14 * elapsedTicks);
        double wave = 0.5 + 0.5 * Math.sin((elapsedTicks / period) * Math.PI * 2.0);
        return clamp01((float) (envelope * wave));
    }

    /**
     * Maps breathing wave and press progress to a porous sculk gleam texture frame in {@code [0, 6]}.
     */
    public static int gleamFrameIndex(float breathWave, float pressProgress) {
        float combined = clamp01(0.15f + 0.45f * clamp01(breathWave) + 0.45f * clamp01(pressProgress));
        int index = Math.round(combined * (GLEAM_FRAME_COUNT - 1));
        return Math.max(0, Math.min(GLEAM_FRAME_COUNT - 1, index));
    }

    /**
     * Solves the animated pose for a Deeper and Darker interactive sculk mechanism.
     */
    public static DeeperDarkerPose solvePose(
            DeeperDarkerButton.Variant variant,
            float progress,
            float phaseTicks,
            float ambientTicks,
            boolean pressed,
            float afterglowFactor
    ) {
        float p = clamp01(progress);
        float t = Float.isFinite(phaseTicks) ? Math.max(0.0f, phaseTicks) : 0.0f;
        float amb = Float.isFinite(ambientTicks) ? Math.max(0.0f, ambientTicks) : 0.0f;
        float glowTail = clamp01(afterglowFactor);

        return switch (variant) {
            case SCULK_JAW -> solveSculkJawPose(p, t, amb, pressed, glowTail);
            case SCULK_TRANSMITTER -> solveSculkTransmitterPose(p, t, amb, pressed, glowTail);
            case POROUS_SCULK_GLEAM -> solvePorousSculkGleamPose(p, t, amb, pressed, glowTail);
            case ANCIENT_VASE -> solveAncientVasePose(p, t, amb, pressed, glowTail);
        };
    }

    private static DeeperDarkerPose solveSculkJawPose(
            float p, float t, float amb, boolean pressed, float glowTail
    ) {
        float idleBreath = breathingWave(amb, 60.0f);
        float snapCurve = pressed ? easeOutBack(p, 2.25f) : easeInOutCubic(p);
        float biteRecoil = dampedSpringImpulse(t, 1.85f, 0.32f);

        float heightPx = Math.max(0.75f, 2.0f - 0.95f * snapCurve
                + (pressed ? -0.18f * biteRecoil : 0.14f * biteRecoil));
        float jawChomp = clamp01(p + (pressed ? 0.25f * Math.max(0.0f, biteRecoil) : 0.0f));
        float scaleXZ = 1.0f + 0.055f * jawChomp + 0.015f * idleBreath;
        float scaleY = Math.max(0.78f, 1.0f - 0.06f * jawChomp + (pressed ? -0.05f * biteRecoil : 0.04f * biteRecoil));
        float tiltX = (pressed ? 3.2f : -2.1f) * biteRecoil;
        float tiltZ = (pressed ? -2.2f : 1.5f) * dampedSpringImpulse(t, 1.65f, 0.34f);

        float glowAlpha = clamp01(0.22f + 0.14f * idleBreath + 0.52f * p + 0.16f * glowTail);
        float glowScale = 1.0f + 0.02f * idleBreath + 0.05f * p;
        // Jaw fang / inner maw closure offset in pixels
        float accentLiftPx = 0.04f * idleBreath + 0.34f * easeOutCubic(p) + 0.12f * Math.max(0.0f, biteRecoil);
        float accentSpinDeg = (pressed ? 14.0f : 0.0f) * easeOutBack(p, 1.4f);

        return new DeeperDarkerPose(
                heightPx, scaleXZ, scaleY, tiltX, tiltZ, glowAlpha, glowScale, accentLiftPx, accentSpinDeg, 0
        );
    }

    private static DeeperDarkerPose solveSculkTransmitterPose(
            float p, float t, float amb, boolean pressed, float glowTail
    ) {
        float idlePulse = breathingWave(amb, 40.0f);
        float sonicRipple = sonicPulseWave(t, 6.0f);
        float easedPress = pressed ? easeOutBack(p, 1.65f) : easeInOutCubic(p);
        float resonance = dampedSpringImpulse(t, 2.35f, 0.30f);

        float heightPx = Math.max(0.8f, 2.0f - 0.95f * easedPress
                + (pressed ? -0.10f * resonance : 0.08f * resonance));
        float pulseScale = 0.035f * sonicRipple + 0.025f * p;
        float scaleXZ = 1.0f + pulseScale;
        float scaleY = 1.0f + (pressed ? -0.03f : 0.02f) * resonance + 0.02f * sonicRipple;
        float tiltX = (pressed ? 1.8f : -1.2f) * resonance;
        float tiltZ = (pressed ? -1.5f : 1.0f) * dampedSpringImpulse(t, 2.15f, 0.32f);

        float glowAlpha = clamp01(0.36f + 0.18f * idlePulse + 0.42f * p + 0.20f * sonicRipple + 0.14f * glowTail);
        float glowScale = 1.0f + 0.03f * idlePulse + 0.08f * sonicRipple + 0.05f * p;
        float accentLiftPx = 0.08f * idlePulse + 0.36f * easeOutCubic(p) + 0.16f * sonicRipple;
        float accentSpinDeg = p * ((amb * 2.4f) % 360.0f) + (1.0f - p) * (float) Math.sin(amb * 0.06) * 5.0f;

        return new DeeperDarkerPose(
                heightPx, scaleXZ, scaleY, tiltX, tiltZ, glowAlpha, glowScale, accentLiftPx, accentSpinDeg, 0
        );
    }

    private static DeeperDarkerPose solvePorousSculkGleamPose(
            float p, float t, float amb, boolean pressed, float glowTail
    ) {
        float breath = breathingWave(amb, 56.0f);
        float easedPress = pressed ? easeOutBack(p, 1.45f) : easeInOutCubic(p);
        float spring = dampedSpringImpulse(t, 1.25f, 0.28f);

        float heightPx = Math.max(0.8f, 2.0f - 0.95f * easedPress
                + 0.08f * breath * (1.0f - 0.4f * p)
                + (pressed ? -0.12f * spring : 0.12f * spring));
        float swell = 0.035f * (breath - 0.5f) + (pressed ? -0.045f : 0.035f) * spring;
        float scaleY = 1.0f + swell;
        float scaleXZ = 1.0f - swell * 0.45f;
        float tiltX = (pressed ? 1.6f : -1.2f) * spring;
        float tiltZ = (pressed ? -1.4f : 1.0f) * dampedSpringImpulse(t, 1.15f, 0.30f);

        float glowAlpha = clamp01(0.40f + 0.24f * breath + 0.34f * p + 0.16f * glowTail);
        float glowScale = 1.0f + 0.035f * breath + 0.04f * p;
        float accentLiftPx = 0.08f * breath + 0.14f * p;
        float accentSpinDeg = (float) Math.sin(amb * 0.045) * 3.5f;
        int gleamFrame = gleamFrameIndex(breath, p);

        return new DeeperDarkerPose(
                heightPx, scaleXZ, scaleY, tiltX, tiltZ, glowAlpha, glowScale, accentLiftPx, accentSpinDeg, gleamFrame
        );
    }

    private static DeeperDarkerPose solveAncientVasePose(
            float p, float t, float amb, boolean pressed, float glowTail
    ) {
        float easedPress = pressed ? easeOutBack(p, 1.35f) : easeInOutCubic(p);
        float wobble = dampedSpringImpulse(t, 1.60f, 0.24f);
        float crossWobble = dampedSpringImpulse(t, 1.45f, 0.26f);

        // Miniature ancient vase sinks subtly from 8.0px to 7.0px and rocks gently on press
        float heightPx = Math.max(6.4f, 8.0f - 1.0f * easedPress
                + (pressed ? -0.16f * wobble : 0.14f * wobble));
        float squash = (pressed ? -0.035f : 0.025f) * wobble;
        float scaleY = 1.0f + squash;
        float scaleXZ = 1.0f - squash * 0.5f;
        float tiltX = (pressed ? 4.8f : -3.2f) * wobble;
        float tiltZ = (pressed ? -3.6f : 2.4f) * crossWobble;

        float glowAlpha = clamp01(0.18f + 0.45f * p + 0.18f * glowTail);
        float glowScale = 1.0f + 0.02f * p;
        float accentLiftPx = 0.22f * p + 0.10f * glowTail;
        float accentSpinDeg = (pressed ? 2.5f : -1.5f) * wobble;

        return new DeeperDarkerPose(
                heightPx, scaleXZ, scaleY, tiltX, tiltZ, glowAlpha, glowScale, accentLiftPx, accentSpinDeg, 0
        );
    }

    /**
     * Immutable animation pose for a Deeper and Darker interactive sculk mechanism.
     */
    public record DeeperDarkerPose(
            float buttonHeightPx,
            float scaleXZ,
            float scaleY,
            float tiltXDeg,
            float tiltZDeg,
            float glowAlpha,
            float glowScale,
            float accentLiftPx,
            float accentSpinDeg,
            int gleamFrame
    ) {
        public static DeeperDarkerPose restFor(DeeperDarkerButton.Variant variant) {
            return staticFor(variant, false);
        }

        public static DeeperDarkerPose staticFor(DeeperDarkerButton.Variant variant, boolean pressed) {
            return switch (variant) {
                case SCULK_JAW -> new DeeperDarkerPose(
                        pressed ? 1.05f : 2.0f, 1.0f, 1.0f, 0.0f, 0.0f,
                        pressed ? 0.74f : 0.25f, 1.0f, pressed ? 0.34f : 0.0f, 0.0f, 0
                );
                case SCULK_TRANSMITTER -> new DeeperDarkerPose(
                        pressed ? 1.05f : 2.0f, 1.0f, 1.0f, 0.0f, 0.0f,
                        pressed ? 0.78f : 0.25f, 1.0f, pressed ? 0.36f : 0.0f, 0.0f, 0
                );
                case POROUS_SCULK_GLEAM -> new DeeperDarkerPose(
                        pressed ? 1.05f : 2.0f, 1.0f, 1.0f, 0.0f, 0.0f,
                        pressed ? 0.74f : 0.42f, 1.0f, pressed ? 0.14f : 0.0f, 0.0f, pressed ? 4 : 0
                );
                case ANCIENT_VASE -> new DeeperDarkerPose(
                        pressed ? 7.0f : 8.0f, 1.0f, 1.0f, 0.0f, 0.0f,
                        pressed ? 0.63f : 0.25f, 1.0f, pressed ? 0.22f : 0.0f, 0.0f, 0
                );
            };
        }
    }
}
