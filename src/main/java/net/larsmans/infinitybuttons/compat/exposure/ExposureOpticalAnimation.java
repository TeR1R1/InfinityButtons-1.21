package net.larsmans.infinitybuttons.compat.exposure;

/**
 * Pure mathematical easing curves and pose solvers for Exposure optical-mechanical buttons.
 * Free of any client-only imports so it can be unit-tested headlessly and shared safely.
 */
public final class ExposureOpticalAnimation {

    public record OpticalPose(
            float platenDepressPx,
            float safelightGlow
    ) {
        public static OpticalPose restFor(ExposureOpticalButton.Variant variant) {
            return staticFor(variant, false);
        }

        public static OpticalPose staticFor(ExposureOpticalButton.Variant variant, boolean pressed) {
            return new OpticalPose(pressed ? 1.35f : 0.0f, pressed ? 1.0f : 0.12f);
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

    public static OpticalPose solvePose(
            ExposureOpticalButton.Variant variant,
            float progress,
            float phaseTicks,
            boolean pressed,
            float afterglow
    ) {
        float clampedProgress = clamp01(progress);
        float clampedAfterglow = clamp01(afterglow);
        float easedPress = easeOutCubic(clampedProgress);

        float platenDepressPx = easeInOutSine(clampedProgress) * 1.35f;
        float safelightGlow = clamp01(0.12f + easedPress * 0.88f + clampedAfterglow * 0.35f);
        return new OpticalPose(platenDepressPx, safelightGlow);
    }
}
