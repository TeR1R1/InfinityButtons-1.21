package net.larsmans.infinitybuttons.compat.anotherfurniture;

/**
 * Pure-math nonlinear easing and animation curve evaluator for Another Furniture
 * interactive furniture mechanism buttons. Kept strictly in common code with zero client-only
 * imports so curves can be deterministically unit-tested across all Stonecutter targets.
 */
public final class AnotherFurnitureAnimationCurves {

    public static final float SERVICE_BELL_PRESS_DURATION = 6.0f;
    public static final float SERVICE_BELL_RELEASE_DURATION = 10.0f;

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
}
