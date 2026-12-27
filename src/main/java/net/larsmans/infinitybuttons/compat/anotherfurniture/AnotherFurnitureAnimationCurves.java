package net.larsmans.infinitybuttons.compat.anotherfurniture;

/**
 * Pure-math nonlinear easing and animation curve evaluator for Another Furniture
 * interactive furniture mechanism buttons. Kept strictly in common code with zero client-only
 * imports so curves can be deterministically unit-tested across all Stonecutter targets.
 */
public final class AnotherFurnitureAnimationCurves {

    public static final float SERVICE_BELL_PRESS_DURATION = 6.0f;
    public static final float SERVICE_BELL_RELEASE_DURATION = 10.0f;
    public static final float CLOCK_PENDULUM_DURATION = 36.0f;
    public static final float CLOCK_RELEASE_DURATION = 14.0f;
    public static final float LAMP_PULL_PRESS_DURATION = 7.0f;
    public static final float LAMP_PULL_RELEASE_DURATION = 12.0f;
    public static final float CURTAIN_SLIDE_DURATION = 10.0f;
    public static final float CURTAIN_RELEASE_DURATION = 14.0f;

    private AnotherFurnitureAnimationCurves() {
    }

    public static float clamp01(float t) {
        if (t <= 0.0f) {
            return 0.0f;
        }
        return Math.min(t, 1.0f);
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
        float c3 = overshoot + 1.0f;
        float xm1 = x - 1.0f;
        return 1.0f + c3 * xm1 * xm1 * xm1 + overshoot * xm1 * xm1;
    }

    /**
     * Evaluates the service bell plunger downward depression in pixels ({@code 0px} rest to {@code 1.15px} pressed).
     */
    public static float evaluateServiceBellPlungePx(boolean pressed, float activeTicks, float releaseTicks) {
        if (pressed) {
            float t = clamp01(activeTicks / SERVICE_BELL_PRESS_DURATION);
            return 1.15f * easeOutBack(t, 1.8f);
        }
        float t = clamp01(releaseTicks / SERVICE_BELL_RELEASE_DURATION);
        return 1.15f * (1.0f - easeOutBack(t, 1.6f));
    }

    /**
     * Evaluates the subtle high-frequency metallic ring tilt wobble in degrees on the service bell dome.
     */
    public static float evaluateServiceBellRingWobbleDeg(boolean pressed, float activeTicks) {
        if (!pressed || activeTicks <= 0.0f) {
            return 0.0f;
        }
        float decay = (float) Math.exp(-activeTicks * 0.18);
        return (float) (Math.sin(activeTicks * 2.1) * decay * 3.8);
    }

    /**
     * Evaluates the grandfather clock pendulum swing angle in degrees around its upper pivot.
     * Driven by an energetic damped harmonic oscillation while active, settling cleanly to {@code 0°} on release.
     */
    public static float evaluateClockPendulumAngleDeg(boolean pressed, float activeTicks, float releaseTicks) {
        if (pressed) {
            if (activeTicks <= 0.0f) {
                return 0.0f;
            }
            float ramp = easeOutCubic(activeTicks / 4.0f);
            float decay = (float) Math.exp(-activeTicks * 0.045);
            return (float) (Math.sin(activeTicks * 0.62) * 24.0 * ramp * decay);
        }
        if (releaseTicks >= CLOCK_RELEASE_DURATION) {
            return 0.0f;
        }
        float t = clamp01(releaseTicks / CLOCK_RELEASE_DURATION);
        float decay = (1.0f - t) * (1.0f - t);
        return (float) (Math.sin(releaseTicks * 0.55) * 6.0 * decay);
    }

    /**
     * Evaluates the subtle brass clock-face hand advance angle in degrees during activation.
     */
    public static float evaluateClockHandAdvanceDeg(boolean pressed, float activeTicks, float releaseTicks) {
        if (pressed) {
            float t = clamp01(activeTicks / CLOCK_PENDULUM_DURATION);
            return 30.0f * easeInOutSine(t);
        }
        float t = clamp01(releaseTicks / CLOCK_RELEASE_DURATION);
        return 30.0f * (1.0f - easeOutCubic(t));
    }

    /**
     * Evaluates the table lamp pull-cord downward stretch in pixels ({@code 0px} at rest to {@code 1.6px} pulled).
     */
    public static float evaluateLampPullDropPx(boolean pressed, float activeTicks, float releaseTicks) {
        if (pressed) {
            float t = clamp01(activeTicks / LAMP_PULL_PRESS_DURATION);
            return 1.6f * easeOutBack(t, 2.0f);
        }
        float t = clamp01(releaseTicks / LAMP_PULL_RELEASE_DURATION);
        return 1.6f * (1.0f - easeOutBack(t, 1.7f));
    }

    /**
     * Evaluates the pull-cord damped sway angle in degrees after being tugged.
     */
    public static float evaluateLampPullSwayDeg(boolean pressed, float activeTicks, float releaseTicks) {
        float ticks = pressed ? activeTicks : releaseTicks;
        if (ticks <= 0.0f || (!pressed && releaseTicks >= LAMP_PULL_RELEASE_DURATION)) {
            return 0.0f;
        }
        float amplitude = pressed ? 11.0f : 5.5f;
        float decay = (float) Math.exp(-ticks * 0.22);
        return (float) (Math.sin(ticks * 1.15) * amplitude * decay);
    }

    /**
     * Evaluates the lampshade warm glow intensity {@code [0..1]}.
     */
    public static float evaluateLampGlowIntensity(boolean pressed, float activeTicks, float releaseTicks) {
        if (pressed) {
            float ramp = easeOutCubic(activeTicks / 5.0f);
            float pulse = (float) (0.92 + 0.08 * Math.sin(activeTicks * 0.45));
            return clamp01(ramp * pulse);
        }
        return clamp01(1.0f - easeOutCubic(releaseTicks / LAMP_PULL_RELEASE_DURATION));
    }

    /**
     * Evaluates the curtain horizontal pleat gather offset in pixels ({@code 0px} closed to {@code 1.75px} gathered).
     */
    public static float evaluateCurtainGatherPx(boolean pressed, float activeTicks, float releaseTicks) {
        if (pressed) {
            float t = clamp01(activeTicks / CURTAIN_SLIDE_DURATION);
            return 1.75f * easeOutCubic(t);
        }
        float t = clamp01(releaseTicks / CURTAIN_RELEASE_DURATION);
        return 1.75f * (1.0f - easeInOutSine(t));
    }

    /**
     * Evaluates the gentle fabric sway angle in degrees when the curtain is brushed aside.
     */
    public static float evaluateCurtainSwayDeg(boolean pressed, float activeTicks, float releaseTicks) {
        float ticks = pressed ? activeTicks : releaseTicks;
        if (ticks <= 0.0f || (!pressed && releaseTicks >= CURTAIN_RELEASE_DURATION)) {
            return 0.0f;
        }
        float amplitude = pressed ? 7.5f : 4.0f;
        float decay = (float) Math.exp(-ticks * 0.16);
        return (float) (Math.sin(ticks * 0.85) * amplitude * decay);
    }
}
