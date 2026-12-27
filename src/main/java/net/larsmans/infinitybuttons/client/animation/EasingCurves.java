package net.larsmans.infinitybuttons.client.animation;

import net.larsmans.infinitybuttons.util.AnimationMath;

/**
 * Pure mathematical easing curves for client-side button and mechanism animations.
 * Has zero Minecraft client dependencies so it can be verified with pure JUnit tests.
 */
public final class EasingCurves {

    public static final float DEFAULT_BACK_OVERSHOOT = AnimationMath.DEFAULT_BACK_OVERSHOOT;
    public static final float DEFAULT_SPRING_DAMPING = 6.0f;
    public static final float DEFAULT_SPRING_ANGULAR_FREQUENCY = (float) (2.5d * Math.PI);
    public static final float WOOD_SPRING_DAMPING = 5.4f;
    public static final float WOOD_SPRING_ANGULAR_FREQUENCY = (float) (2.2d * Math.PI);
    public static final float HEAVY_STONE_DAMPING = 5.5f;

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
        },
        WOOD_SPRING_REBOUND {
            @Override
            public float evaluate(float t) {
                return woodSpringRebound(t);
            }
        },
        HEAVY_STONE_PRESS {
            @Override
            public float evaluate(float t) {
                return heavyStonePress(t);
            }
        },
        HEAVY_STONE_SETTLE {
            @Override
            public float evaluate(float t) {
                return heavyStoneSettle(t);
            }
        },
        TWO_STAGE_DETENT {
            @Override
            public float evaluate(float t) {
                return twoStageDetent(t);
            }
        },
        METAL_DETENT_RELEASE {
            @Override
            public float evaluate(float t) {
                return metalDetentRelease(t);
            }
        },
        EMERGENCY_SLAM {
            @Override
            public float evaluate(float t) {
                return emergencySlam(t);
            }
        },
        SECRET_SMOOTH_SLIDE {
            @Override
            public float evaluate(float t) {
                return secretSmoothSlide(t);
            }
        };

        public abstract float evaluate(float t);
    }

    /**
     * Clamps {@code t} into {@code [0.0f, 1.0f]}. {@code NaN} is treated as {@code 0.0f}.
     */
    public static float clamp01(float t) {
        return AnimationMath.clamp01(t);
    }

    /**
     * Smoothly decelerating cubic ease-out curve, strictly monotonic on {@code [0, 1]}.
     */
    public static float easeOutCubic(float t) {
        return AnimationMath.easeOutCubic(t);
    }

    /**
     * Cubic ease-out with tactile overshoot using {@link #DEFAULT_BACK_OVERSHOOT}.
     */
    public static float easeOutBack(float t) {
        return AnimationMath.easeOutBack(t);
    }

    /**
     * Cubic ease-out with configurable overshoot factor (negative values are clamped to {@code 0}).
     */
    public static float easeOutBack(float t, float overshoot) {
        return AnimationMath.easeOutBack(t, overshoot);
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

    /**
     * Light, snappy underdamped spring rebound for wooden buttons with restrained overshoot (~8.7%).
     */
    public static float woodSpringRebound(float t) {
        return spring(t, WOOD_SPRING_DAMPING, WOOD_SPRING_ANGULAR_FREQUENCY);
    }

    /**
     * Weighted inertial press curve for stone and mineral buttons: exhibits noticeable initial resistance
     * followed by a solid, strictly monotonic drop into place with zero overshoot.
     */
    public static float heavyStonePress(float t) {
        float clamped = clamp01(t);
        if (clamped == 0.0f) {
            return 0.0f;
        }
        if (clamped == 1.0f) {
            return 1.0f;
        }
        double weighted = Math.pow(clamped, 1.35d);
        return (float) (weighted * weighted * (3.0d - 2.0d * weighted));
    }

    /**
     * Critically-damped monotonic settle curve for heavy stone and emergency button releases:
     * normalized step response {@code 1 - (1 + k*t) * exp(-k*t)} with exact endpoint continuity and zero overshoot.
     */
    public static float heavyStoneSettle(float t) {
        float clamped = clamp01(t);
        if (clamped == 0.0f) {
            return 0.0f;
        }
        if (clamped == 1.0f) {
            return 1.0f;
        }
        double k = HEAVY_STONE_DAMPING;
        double raw = 1.0d - (1.0d + k * clamped) * Math.exp(-k * clamped);
        double norm = 1.0d - (1.0d + k) * Math.exp(-k);
        return (float) (raw / norm);
    }

    /**
     * Crisp two-stage mechanical detent press curve for metal and precision controls:
     * rapid pre-travel to a tactile detent shoulder, brief contact hesitation plateau, and decisive snap-through.
     * Strictly monotonic in {@code [0, 1]} with zero soft bounce.
     */
    public static float twoStageDetent(float t) {
        float clamped = clamp01(t);
        if (clamped == 0.0f) {
            return 0.0f;
        }
        if (clamped == 1.0f) {
            return 1.0f;
        }
        if (clamped < 0.38f) {
            return 0.42f * easeOutCubic(clamped / 0.38f);
        }
        if (clamped < 0.56f) {
            float plateauProgress = (clamped - 0.38f) / 0.18f;
            return 0.42f + 0.04f * plateauProgress;
        }
        float snapProgress = (clamped - 0.56f) / 0.44f;
        return 0.46f + 0.54f * easeOutCubic(snapProgress);
    }

    /**
     * Crisp two-stage mechanical release curve for metal and precision controls:
     * quick breakaway past the detent followed by a clean, bounce-free snap back to rest.
     */
    public static float metalDetentRelease(float t) {
        float clamped = clamp01(t);
        if (clamped == 0.0f) {
            return 0.0f;
        }
        if (clamped == 1.0f) {
            return 1.0f;
        }
        if (clamped < 0.30f) {
            return 0.34f * easeOutCubic(clamped / 0.30f);
        }
        if (clamped < 0.44f) {
            float plateauProgress = (clamped - 0.30f) / 0.14f;
            return 0.34f + 0.04f * plateauProgress;
        }
        float snapProgress = (clamped - 0.44f) / 0.56f;
        return 0.38f + 0.62f * easeOutCubic(snapProgress);
    }

    /**
     * High-impact quartic deceleration curve for emergency palm-slam lock-in,
     * strictly monotonic in {@code [0, 1]} with zero rebound.
     */
    public static float emergencySlam(float t) {
        float clamped = clamp01(t);
        if (clamped == 0.0f) {
            return 0.0f;
        }
        if (clamped == 1.0f) {
            return 1.0f;
        }
        float inv = 1.0f - clamped;
        float inv2 = inv * inv;
        return 1.0f - (inv2 * inv2);
    }

    /**
     * High-damped smooth S-curve for secret camouflaged panels and granular falling buttons:
     * zero initial jerk, strictly monotonic progression, and completely damped stop with zero overshoot.
     */
    public static float secretSmoothSlide(float t) {
        return AnimationMath.easeInOutCubic(t);
    }
}
