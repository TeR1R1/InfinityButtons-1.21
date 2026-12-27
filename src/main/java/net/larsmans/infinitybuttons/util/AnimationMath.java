package net.larsmans.infinitybuttons.util;

/**
 * Pure-Java mathematical easing curves and damped waveforms shared across
 * core client animations and mod-compatibility animation solvers.
 * Contains zero Minecraft or optional mod dependencies so it is safe on both
 * logical sides and directly verifiable in headless JUnit tests.
 */
public final class AnimationMath {

    public static final float DEFAULT_BACK_OVERSHOOT = 1.70158f;

    private AnimationMath() {
    }

    /**
     * Clamps {@code t} into {@code [0.0f, 1.0f]}. {@code NaN} is treated as {@code 0.0f}.
     */
    public static float clamp01(float t) {
        if (Float.isNaN(t) || t <= 0.0f) {
            return 0.0f;
        }
        if (t >= 1.0f) {
            return 1.0f;
        }
        return t;
    }

    /**
     * Smoothly decelerating cubic ease-out curve, strictly monotonic on {@code [0, 1]}.
     */
    public static float easeOutCubic(float t) {
        float clamped = clamp01(t);
        if (clamped == 0.0f) {
            return 0.0f;
        }
        if (clamped == 1.0f) {
            return 1.0f;
        }
        float inv = 1.0f - clamped;
        return 1.0f - (inv * inv * inv);
    }

    /**
     * Smooth piecewise cubic ease-in-out curve on {@code [0, 1]}.
     */
    public static float easeInOutCubic(float t) {
        float clamped = clamp01(t);
        if (clamped == 0.0f) {
            return 0.0f;
        }
        if (clamped == 1.0f) {
            return 1.0f;
        }
        if (clamped < 0.5f) {
            return 4.0f * clamped * clamped * clamped;
        }
        float inv = -2.0f * clamped + 2.0f;
        return 1.0f - (inv * inv * inv) * 0.5f;
    }

    /**
     * Cubic ease-out with tactile overshoot using {@link #DEFAULT_BACK_OVERSHOOT}.
     */
    public static float easeOutBack(float t) {
        return easeOutBack(t, DEFAULT_BACK_OVERSHOOT);
    }

    /**
     * Cubic ease-out with configurable overshoot factor (negative values are clamped to {@code 0},
     * and {@code NaN} falls back to {@link #DEFAULT_BACK_OVERSHOOT}).
     */
    public static float easeOutBack(float t, float overshoot) {
        float clamped = clamp01(t);
        if (clamped == 0.0f) {
            return 0.0f;
        }
        if (clamped == 1.0f) {
            return 1.0f;
        }
        float c1 = Math.max(0.0f, Float.isNaN(overshoot) ? DEFAULT_BACK_OVERSHOOT : overshoot);
        float c3 = c1 + 1.0f;
        float shifted = clamped - 1.0f;
        return 1.0f + c3 * shifted * shifted * shifted + c1 * shifted * shifted;
    }

    /**
     * Damped harmonic spring impulse {@code exp(-damping * t) * sin(frequency * t)}.
     * Returns {@code 0.0f} when {@code elapsedTicks} is {@code NaN} or {@code <= 0.0f}.
     */
    public static float dampedSpringImpulse(float elapsedTicks, float frequency, float damping) {
        if (Float.isNaN(elapsedTicks) || elapsedTicks <= 0.0f) {
            return 0.0f;
        }
        double decay = Math.exp(-damping * elapsedTicks);
        return (float) (decay * Math.sin(frequency * elapsedTicks));
    }

    /**
     * Smoothstep-shaped nonlinear breathing wave in {@code [0, 1]}.
     * Protects {@code periodTicks} with a lower bound of {@code 1.0f}.
     */
    public static float breathingWave(float ticks, float periodTicks) {
        float period = Float.isNaN(periodTicks) ? 1.0f : Math.max(1.0f, periodTicks);
        double phase = (ticks / period) * Math.PI * 2.0;
        double base = 0.5 - 0.5 * Math.cos(phase);
        return clamp01((float) (base * base * (3.0 - 2.0 * base)));
    }
}
