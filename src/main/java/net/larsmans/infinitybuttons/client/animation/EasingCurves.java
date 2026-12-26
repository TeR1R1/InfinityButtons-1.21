package net.larsmans.infinitybuttons.client.animation;

/**
 * Pure mathematical easing curves for client-side button and mechanism animations.
 * Has zero Minecraft client dependencies so it can be verified with pure JUnit tests.
 */
public final class EasingCurves {

    public static final float DEFAULT_BACK_OVERSHOOT = 1.70158f;
    public static final float DEFAULT_SPRING_DAMPING = 6.0f;
    public static final float DEFAULT_SPRING_ANGULAR_FREQUENCY = (float) (2.5d * Math.PI);

    private EasingCurves() {
    }

    public enum EasingType {
        LINEAR {
            @Override
            public float evaluate(float t) {
                return clamp01(t);
            }
        },
        EASE_OUT_CUBIC {
            @Override
            public float evaluate(float t) {
                return easeOutCubic(t);
            }
        },
        EASE_OUT_BACK {
            @Override
            public float evaluate(float t) {
                return easeOutBack(t);
            }
        },
        SPRING {
            @Override
            public float evaluate(float t) {
                return spring(t);
            }
        };

        public abstract float evaluate(float t);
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
     * Cubic ease-out with tactile overshoot using {@link #DEFAULT_BACK_OVERSHOOT}.
     */
    public static float easeOutBack(float t) {
        return easeOutBack(t, DEFAULT_BACK_OVERSHOOT);
    }

    /**
     * Cubic ease-out with configurable overshoot factor (negative values are clamped to {@code 0}).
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
     * Underdamped spring curve with exact endpoint continuity {@code spring(0) = 0} and {@code spring(1) = 1}.
     */
    public static float spring(float t) {
        return spring(t, DEFAULT_SPRING_DAMPING, DEFAULT_SPRING_ANGULAR_FREQUENCY);
    }

    /**
     * Underdamped spring curve with configurable damping and angular frequency.
     */
    public static float spring(float t, float damping, float angularFrequency) {
        float clamped = clamp01(t);
        if (clamped == 0.0f) {
            return 0.0f;
        }
        if (clamped == 1.0f) {
            return 1.0f;
        }
        double safeDamping = Float.isNaN(damping) || damping <= 0.0f ? DEFAULT_SPRING_DAMPING : damping;
        double safeOmega = Float.isNaN(angularFrequency) || angularFrequency <= 0.0f
                ? DEFAULT_SPRING_ANGULAR_FREQUENCY
                : angularFrequency;
        double raw = 1.0d - Math.exp(-safeDamping * clamped) * Math.cos(safeOmega * clamped);
        double endResidual = 1.0d - (1.0d - Math.exp(-safeDamping) * Math.cos(safeOmega));
        return (float) (raw + clamped * endResidual);
    }
}
