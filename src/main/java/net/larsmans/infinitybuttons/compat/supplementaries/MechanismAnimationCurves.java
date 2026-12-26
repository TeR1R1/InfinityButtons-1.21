package net.larsmans.infinitybuttons.compat.supplementaries;

/**
 * Pure-math nonlinear easing and animation curve evaluator for Supplementaries
 * decorative mechanism buttons. Kept strictly in common code with zero client-only
 * imports so curves can be deterministically unit-tested across all targets.
 */
public final class MechanismAnimationCurves {

    public static final float DEFAULT_BACK_OVERSHOOT = 1.70158f;
    public static final float FAUCET_PRESS_DURATION = 9.0f;
    public static final float FAUCET_RELEASE_DURATION = 12.0f;
    public static final float CRANK_PRESS_DURATION = 10.0f;
    public static final float CRANK_RELEASE_DURATION = 14.0f;
    public static final float HOURGLASS_FLIP_DURATION = 10.0f;
    public static final float HOURGLASS_RELEASE_DURATION = 14.0f;

    private MechanismAnimationCurves() {
    }

    public static float clamp01(float t) {
        if (t <= 0.0f) {
            return 0.0f;
        }
        return Math.min(t, 1.0f);
    }

    /**
     * Smooth damped deceleration curve: {@code 1 - (1 - t)^3}.
     */
    public static float easeOutCubic(float t) {
        float x = clamp01(t);
        float inv = 1.0f - x;
        return 1.0f - inv * inv * inv;
    }

    /**
     * Organic sinusoidal ease-in-out curve for sand flow and gentle breathing.
     */
    public static float easeInOutSine(float t) {
        float x = clamp01(t);
        return (float) (-(Math.cos(Math.PI * x) - 1.0) * 0.5);
    }

    /**
     * Springy overshoot curve ({@code easeOutBack}) for tactile mechanical detents.
     */
    public static float easeOutBack(float t, float overshoot) {
        float x = clamp01(t);
        float c3 = overshoot + 1.0f;
        float xm1 = x - 1.0f;
        return 1.0f + c3 * xm1 * xm1 * xm1 + overshoot * xm1 * xm1;
    }

    /**
     * Anticipation + overshoot curve ({@code easeInOutBack}) for weighted flips.
     */
    public static float easeInOutBack(float t, float overshoot) {
        float x = clamp01(t);
        float c2 = overshoot * 1.525f;
        if (x < 0.5f) {
            float twoX = 2.0f * x;
            return (twoX * twoX * ((c2 + 1.0f) * twoX - c2)) * 0.5f;
        }
        float twoXm2 = 2.0f * x - 2.0f;
        return (twoXm2 * twoXm2 * ((c2 + 1.0f) * twoXm2 + c2) + 2.0f) * 0.5f;
    }

    /**
     * Evaluates the faucet cross-valve rotation angle in degrees ({@code 0°} at rest to {@code -135°} open).
     */
    public static float evaluateFaucetValveAngle(boolean pressed, float activeTicks, float releaseTicks) {
        if (pressed) {
            float t = clamp01(activeTicks / FAUCET_PRESS_DURATION);
            float baseAngle = -135.0f * easeOutBack(t, 2.2f);
            if (activeTicks > FAUCET_PRESS_DURATION) {
                float sustain = activeTicks - FAUCET_PRESS_DURATION;
                baseAngle += (float) (Math.sin(sustain * 1.35) * 1.6);
            }
            return baseAngle;
        }
        float t = clamp01(releaseTicks / FAUCET_RELEASE_DURATION);
        return -135.0f * (1.0f - easeOutBack(t, 1.4f));
    }

    /**
     * Evaluates the faucet valve vertical thread-lift in pixels ({@code 0px} closed to {@code 0.45px} open).
     */
    public static float evaluateFaucetValveLiftPx(boolean pressed, float activeTicks, float releaseTicks) {
        if (pressed) {
            return 0.45f * easeOutCubic(activeTicks / FAUCET_PRESS_DURATION);
        }
        return 0.45f * (1.0f - easeOutCubic(releaseTicks / FAUCET_RELEASE_DURATION));
    }

    /**
     * Evaluates the crank handle Z-axis rotation angle in degrees ({@code 0°} at rest to {@code 90°} engaged).
     */
    public static float evaluateCrankAngle(boolean pressed, float activeTicks, float releaseTicks) {
        if (pressed) {
            float t = clamp01(activeTicks / CRANK_PRESS_DURATION);
            float baseAngle = 90.0f * easeOutBack(t, 2.0f);
            if (activeTicks > CRANK_PRESS_DURATION) {
                float sustain = activeTicks - CRANK_PRESS_DURATION;
                baseAngle += (float) (Math.sin(sustain * 0.95) * 1.25);
            }
            return baseAngle;
        }
        float t = clamp01(releaseTicks / CRANK_RELEASE_DURATION);
        return 90.0f * (1.0f - easeOutBack(t, 2.4f));
    }

    /**
     * Evaluates the crank shaft axial press-in depth in pixels ({@code 0px} to {@code 0.35px}).
     */
    public static float evaluateCrankPlungePx(boolean pressed, float activeTicks, float releaseTicks) {
        if (pressed) {
            return 0.35f * easeOutCubic(activeTicks / CRANK_PRESS_DURATION);
        }
        return 0.35f * (1.0f - easeOutCubic(releaseTicks / CRANK_RELEASE_DURATION));
    }

    /**
     * Evaluates the hourglass 180-degree flip angle during the initial flip phase ({@code activeTicks < 10}).
     */
    public static float evaluateHourglassFlipAngle(boolean pressed, float activeTicks) {
        if (!pressed || activeTicks >= HOURGLASS_FLIP_DURATION) {
            return 0.0f;
        }
        float t = clamp01(activeTicks / HOURGLASS_FLIP_DURATION);
        return 180.0f * easeInOutBack(t, 1.35f);
    }

    /**
     * Evaluates the hourglass vertical offset in pixels: hops upward during flip, settles slightly depressed
     * during active timing, and rebounds smoothly to {@code 0px} on release.
     */
    public static float evaluateHourglassVerticalOffsetPx(boolean pressed, float activeTicks, float releaseTicks) {
        if (pressed) {
            if (activeTicks < HOURGLASS_FLIP_DURATION) {
                float t = clamp01(activeTicks / HOURGLASS_FLIP_DURATION);
                float hop = (float) (Math.sin(t * Math.PI) * 1.5);
                float settle = -0.6f * easeOutCubic(t);
                return hop + settle;
            }
            return -0.6f;
        }
        float t = clamp01(releaseTicks / HOURGLASS_RELEASE_DURATION);
        return -0.6f * (1.0f - easeOutBack(t, 1.5f));
    }

    /**
     * Evaluates the subtle damped brass tilt wobble in degrees when the hourglass finishes its timer.
     */
    public static float evaluateHourglassReleaseTilt(boolean pressed, float releaseTicks) {
        if (pressed || releaseTicks >= HOURGLASS_RELEASE_DURATION) {
            return 0.0f;
        }
        float t = clamp01(releaseTicks / HOURGLASS_RELEASE_DURATION);
        float decay = 1.0f - t;
        return (float) (Math.sin(t * Math.PI * 2.5) * decay * decay * 4.5);
    }

    /**
     * Evaluates normalized sand drainage progress {@code [0..1]} from upper bulb to lower bulb
     * after the hourglass completes its flip.
     */
    public static float evaluateHourglassSandDrain(boolean pressed, float activeTicks, int totalPressTicks) {
        if (!pressed) {
            return 1.0f;
        }
        if (activeTicks < HOURGLASS_FLIP_DURATION) {
            return 0.0f;
        }
        float drainWindow = Math.max(1.0f, totalPressTicks - HOURGLASS_FLIP_DURATION);
        float t = clamp01((activeTicks - HOURGLASS_FLIP_DURATION) / drainWindow);
        return easeInOutSine(t);
    }
}
