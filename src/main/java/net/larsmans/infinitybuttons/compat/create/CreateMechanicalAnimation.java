package net.larsmans.infinitybuttons.compat.create;

/**
 * Pure-math nonlinear easing curves and articulated kinetic pose solver for
 * {@link CreateMechanicalButton}. Strictly free of client-only classes so it can
 * be shared and unit-tested across all targets.
 */
public final class CreateMechanicalAnimation {

    public static final float BRASS_PRESS_DURATION = 11.0f;
    public static final float BRASS_RELEASE_DURATION = 14.0f;
    public static final float COPPER_PRESS_DURATION = 8.0f;
    public static final float COPPER_RELEASE_DURATION = 13.0f;
    public static final float ANDESITE_PRESS_DURATION = 6.0f;
    public static final float ANDESITE_RELEASE_DURATION = 9.0f;

    private CreateMechanicalAnimation() {
    }

    public record MechanicalPose(
            float wheelAngleDeg,
            float plungePx,
            float needleAngleDeg,
            float microTremorPx,
            float indicatorGlow
    ) {
    }

    public static float clamp01(float value) {
        if (value <= 0.0f) {
            return 0.0f;
        }
        return Math.min(1.0f, value);
    }

    /**
     * Cubic ease-out: fast mechanical launch decelerating smoothly into its stop.
     */
    public static float easeOutCubic(float t) {
        float x = clamp01(t);
        float inv = 1.0f - x;
        return 1.0f - inv * inv * inv;
    }

    /**
     * Cubic ease-in-out for symmetric transitions.
     */
    public static float easeInOutCubic(float t) {
        float x = clamp01(t);
        if (x < 0.5f) {
            return 4.0f * x * x * x;
        }
        float f = -2.0f * x + 2.0f;
        return 1.0f - (f * f * f) * 0.5f;
    }

    /**
     * Tactile spring-overshoot curve (ease-out back) that briefly overshoots past 1.0
     * before settling cleanly at 1.0.
     */
    public static float easeOutBack(float t, float overshoot) {
        float x = clamp01(t);
        float c3 = overshoot + 1.0f;
        float shifted = x - 1.0f;
        return 1.0f + c3 * shifted * shifted * shifted + overshoot * shifted * shifted;
    }

    /**
     * Exponentially decaying sinusoidal spring recoil wave.
     */
    public static float dampedSpringWave(float ticks, float frequency, float decay) {
        if (ticks <= 0.0f) {
            return 0.0f;
        }
        return (float) (Math.sin(ticks * frequency) * Math.exp(-ticks * decay));
    }

    /**
     * Solves the articulated mechanical pose for the given Create mechanism style and
     * interpolated client tick counters.
     */
    public static MechanicalPose solvePose(
            CreateMechanicalButton.MechanismStyle style,
            boolean pressed,
            float activeTicks,
            float releaseTicks,
            int totalPressTicks
    ) {
        return switch (style) {
            case BRASS_VALVE -> solveBrassValve(pressed, activeTicks, releaseTicks);
            case COPPER_PRESSURE_VALVE -> solveCopperPressureValve(pressed, activeTicks, releaseTicks, totalPressTicks);
            case ANDESITE_MECHANICAL -> solveAndesiteMechanical(pressed, activeTicks, releaseTicks);
        };
    }

    private static MechanicalPose solveBrassValve(boolean pressed, float activeTicks, float releaseTicks) {
        float wheelAngle;
        float plungePx;
        float microTremor = 0.0f;
        float glow;

        if (pressed) {
            float t = clamp01(activeTicks / BRASS_PRESS_DURATION);
            float wheelCurve = easeOutBack(t, 1.65f);
            float stemCurve = easeOutCubic(t);
            wheelAngle = 135.0f * wheelCurve;
            plungePx = 1.55f * stemCurve + dampedSpringWave(activeTicks, 1.15f, 0.36f) * 0.14f;
            if (activeTicks > BRASS_PRESS_DURATION * 0.7f) {
                microTremor = (float) Math.sin(activeTicks * 0.85f) * 0.03f;
            }
            glow = 0.65f + 0.35f * (float) (0.5 + 0.5 * Math.sin(activeTicks * 0.28f));
        } else {
            float t = clamp01(releaseTicks / BRASS_RELEASE_DURATION);
            float inv = 1.0f - easeOutCubic(t);
            float recoil = releaseTicks < BRASS_RELEASE_DURATION + 12.0f
                    ? dampedSpringWave(releaseTicks, 0.95f, 0.24f)
                    : 0.0f;
            wheelAngle = 135.0f * inv - recoil * 11.5f;
            plungePx = Math.max(-0.12f, 1.55f * inv - recoil * 0.16f);
            glow = 0.45f * inv;
        }
        return new MechanicalPose(wheelAngle, plungePx, 0.0f, microTremor, clamp01(glow));
    }

    private static MechanicalPose solveCopperPressureValve(
            boolean pressed,
            float activeTicks,
            float releaseTicks,
            int totalPressTicks
    ) {
        float plungePx;
        float needleAngle;
        float microTremor = 0.0f;
        float glow;

        if (pressed) {
            float t = clamp01(activeTicks / COPPER_PRESS_DURATION);
            float capCurve = easeOutBack(t, 1.45f);
            float needleCurve = easeOutBack(t, 2.25f);
            plungePx = 1.45f * capCurve;

            float pressureRatio = totalPressTicks > 0
                    ? clamp01(1.0f - (activeTicks / (float) totalPressTicks) * 0.18f)
                    : 1.0f;
            float needleFlutter = (float) Math.sin(activeTicks * 1.45f) * 3.2f
                    + dampedSpringWave(activeTicks, 1.6f, 0.25f) * 6.5f;
            needleAngle = -28.0f + (62.0f * pressureRatio) * needleCurve + needleFlutter;
            microTremor = (float) Math.sin(activeTicks * 1.7f) * 0.055f;
            glow = 0.72f + 0.28f * (float) (0.5 + 0.5 * Math.sin(activeTicks * 0.45f));
        } else {
            float t = clamp01(releaseTicks / COPPER_RELEASE_DURATION);
            float inv = 1.0f - easeOutCubic(t);
            float recoil = releaseTicks < COPPER_RELEASE_DURATION + 12.0f
                    ? dampedSpringWave(releaseTicks, 1.25f, 0.26f)
                    : 0.0f;
            plungePx = Math.max(-0.18f, 1.45f * inv - recoil * 0.22f);
            needleAngle = -28.0f + 56.0f * inv - recoil * 8.0f;
            glow = 0.5f * inv;
        }
        return new MechanicalPose(0.0f, plungePx, needleAngle, microTremor, clamp01(glow));
    }

    private static MechanicalPose solveAndesiteMechanical(boolean pressed, float activeTicks, float releaseTicks) {
        float wheelAngle;
        float plungePx;
        float microTremor = 0.0f;
        float glow;

        if (pressed) {
            float t = clamp01(activeTicks / ANDESITE_PRESS_DURATION);
            float gearCurve = easeOutBack(t, 1.85f);
            float plungerCurve = easeOutBack(t, 1.35f);
            float hum = activeTicks > ANDESITE_PRESS_DURATION
                    ? (float) Math.sin(activeTicks * 1.1f) * 0.75f
                    : 0.0f;
            wheelAngle = 67.5f * gearCurve + hum;
            plungePx = 1.55f * plungerCurve;
            microTremor = (float) Math.sin(activeTicks * 1.3f) * 0.025f;
            glow = 0.85f + 0.15f * (float) (0.5 + 0.5 * Math.sin(activeTicks * 0.5f));
        } else {
            float t = clamp01(releaseTicks / ANDESITE_RELEASE_DURATION);
            float inv = 1.0f - easeOutCubic(t);
            float recoil = releaseTicks < ANDESITE_RELEASE_DURATION + 10.0f
                    ? dampedSpringWave(releaseTicks, 1.35f, 0.30f)
                    : 0.0f;
            wheelAngle = 67.5f * inv - recoil * 6.5f;
            plungePx = Math.max(-0.14f, 1.55f * inv - recoil * 0.18f);
            glow = 0.4f * inv;
        }
        return new MechanicalPose(wheelAngle, plungePx, 0.0f, microTremor, clamp01(glow));
    }
}
