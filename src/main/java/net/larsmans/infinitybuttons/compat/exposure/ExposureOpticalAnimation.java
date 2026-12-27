package net.larsmans.infinitybuttons.compat.exposure;

/**
 * Pure mathematical easing curves and pose solvers for Exposure optical-mechanical buttons.
 * Free of any client-only imports so it can be unit-tested headlessly and shared safely.
 */
public final class ExposureOpticalAnimation {

    public static final float FLASH_PULSE_TICKS = 6.0f;

    public record OpticalPose(
            float shutterDepressPx,
            float leverAngleDeg,
            float flashIntensity,
            float platenDepressPx,
            float safelightGlow,
            float frameTiltDeg
    ) {
        public static OpticalPose restFor(ExposureOpticalButton.Variant variant) {
            return switch (variant) {
                case CAMERA_SHUTTER -> new OpticalPose(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f);
                case LIGHTROOM_PRINT -> new OpticalPose(0.0f, 0.0f, 0.0f, 0.0f, 0.12f, 0.0f);
                case PHOTOGRAPH_FRAME_SECRET -> new OpticalPose(0.0f, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f);
            };
        }
    }

    private ExposureOpticalAnimation() {
    }

    public static float clamp01(float value) {
        if (value <= 0.0f) {
            return 0.0f;
        }
        return Math.min(value, 1.0f);
    }

    public static float easeOutCubic(float t) {
        float x = clamp01(t);
        float inv = 1.0f - x;
        return 1.0f - inv * inv * inv;
    }

    public static float easeInOutSine(float t) {
        float x = clamp01(t);
        return (float) (-(Math.cos(Math.PI * x) - 1.0) * 0.5);
    }

    public static float easeOutBack(float t, float overshoot) {
        float x = clamp01(t);
        float c1 = Math.max(0.0f, overshoot);
        float c3 = c1 + 1.0f;
        float u = x - 1.0f;
        return 1.0f + c3 * u * u * u + c1 * u * u;
    }

    public static float dampedSpringImpulse(float ticks, float frequency, float damping) {
        if (ticks <= 0.0f) {
            return 0.0f;
        }
        double env = Math.exp(-Math.max(0.0f, damping) * ticks);
        return (float) (env * Math.sin(frequency * ticks));
    }

    /**
     * Evaluates the camera flash intensity curve in {@code [0, 1]}: peaks rapidly within the first
     * tick of shutter activation and decays cleanly over {@link #FLASH_PULSE_TICKS}.
     */
    public static float evaluateFlashPulse(float flashTicksRemaining) {
        if (flashTicksRemaining <= 0.0f) {
            return 0.0f;
        }
        float normalized = clamp01(flashTicksRemaining / FLASH_PULSE_TICKS);
        return normalized * normalized;
    }

    public static OpticalPose solvePose(
            ExposureOpticalButton.Variant variant,
            float progress,
            float phaseTicks,
            float flashTicksRemaining,
            boolean pressed,
            float afterglow
    ) {
        float clampedProgress = clamp01(progress);
        float clampedAfterglow = clamp01(afterglow);
        float easedPress = easeOutCubic(clampedProgress);

        return switch (variant) {
            case CAMERA_SHUTTER -> {
                float shutterDepressPx = easedPress * 1.15f
                        + (pressed ? dampedSpringImpulse(phaseTicks, 1.8f, 0.45f) * 0.14f : 0.0f);
                float leverSwing = pressed
                        ? easeOutBack(clamp01(phaseTicks / 7.0f), 1.6f) * 42.0f
                        : easedPress * 42.0f + dampedSpringImpulse(phaseTicks, 1.35f, 0.32f) * 8.0f * clampedAfterglow;
                float flashIntensity = evaluateFlashPulse(flashTicksRemaining);
                yield new OpticalPose(
                        Math.max(0.0f, shutterDepressPx),
                        leverSwing,
                        flashIntensity,
                        0.0f,
                        0.0f,
                        0.0f
                );
            }
            case LIGHTROOM_PRINT -> {
                float platenDepressPx = easeInOutSine(clampedProgress) * 1.35f;
                float safelightGlow = clamp01(0.12f + easedPress * 0.88f + clampedAfterglow * 0.35f);
                yield new OpticalPose(
                        0.0f,
                        0.0f,
                        0.0f,
                        platenDepressPx,
                        safelightGlow,
                        0.0f
                );
            }
            case PHOTOGRAPH_FRAME_SECRET -> {
                float baseTilt = pressed
                        ? easeOutBack(clampedProgress, 1.4f) * 11.5f
                        : easeInOutSine(clampedProgress) * 11.5f;
                float pendulumRipple = pressed
                        ? dampedSpringImpulse(phaseTicks, 1.1f, 0.28f) * 2.2f
                        : dampedSpringImpulse(phaseTicks, 1.25f, 0.26f) * 3.4f * clampedAfterglow;
                yield new OpticalPose(
                        0.0f,
                        0.0f,
                        0.0f,
                        0.0f,
                        0.0f,
                        baseTilt + pendulumRipple
                );
            }
        };
    }
}
