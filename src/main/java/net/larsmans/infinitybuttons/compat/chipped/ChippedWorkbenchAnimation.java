package net.larsmans.infinitybuttons.compat.chipped;

/**
 * Pure-math nonlinear easing curves and articulated workbench pose solver for
 * Chipped interactive workbench buttons. Kept free of client imports so it can
 * be verified directly in headless unit tests.
 */
public final class ChippedWorkbenchAnimation {

    private static final float DEFAULT_OVERSHOOT = 1.70158f;

    private ChippedWorkbenchAnimation() {
    }

    /**
     * Clamps {@code t} into {@code [0, 1]}.
     */
    public static float clamp01(float t) {
        if (t <= 0.0f) {
            return 0.0f;
        }
        return Math.min(t, 1.0f);
    }

    /**
     * Nonlinear ease-out-back curve producing a lively tactile overshoot before settling at 1.
     */
    public static float easeOutBack(float t, float overshoot) {
        float x = clamp01(t);
        float c1 = Math.max(0.0f, overshoot);
        float c3 = c1 + 1.0f;
        float shifted = x - 1.0f;
        return 1.0f + c3 * shifted * shifted * shifted + c1 * shifted * shifted;
    }

    public static float easeOutBack(float t) {
        return easeOutBack(t, DEFAULT_OVERSHOOT);
    }

    /**
     * Smooth cubic ease-in-out curve for organic release transitions.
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
        if (elapsedTicks <= 0.0f) {
            return 0.0f;
        }
        double decay = Math.exp(-damping * elapsedTicks);
        return (float) (decay * Math.sin(frequency * elapsedTicks));
    }

    /**
     * Solves the animated pose for a Chipped workbench button at the given interpolated progress and phase time.
     *
     * @param type       workbench type
     * @param progress   smoothly interpolated progress in {@code [0, 1]} (0 = rest, 1 = pressed)
     * @param phaseTicks ticks elapsed since the most recent press or release edge (with partialTick)
     * @param pressed    current logical pressed state
     * @return immutable pose describing body and articulated sub-part transforms
     */
    public static WorkbenchPose solvePose(
            ChippedWorkbenchButton.WorkbenchType type,
            float progress,
            float phaseTicks,
            boolean pressed
    ) {
        float p = clamp01(progress);
        float t = Math.max(0.0f, phaseTicks);
        float eased = pressed ? easeOutBack(p, 1.85f) : easeInOutCubic(p);

        return switch (type) {
            case ALCHEMY_BENCH -> solveAlchemyBenchPose(p, eased, t, pressed);
            case BOTANIST_WORKBENCH -> solveBotanistWorkbenchPose(p, eased, t, pressed);
            case CARPENTERS_TABLE -> solveCarpentersTablePose(p, eased, t, pressed);
            case GLASSBLOWER -> solveGlassblowerPose(p, eased, t, pressed);
            case LOOM_TABLE -> solveLoomTablePose(p, eased, t, pressed);
            case MASON_TABLE -> solveMasonTablePose(p, eased, t, pressed);
            case TINKERING_TABLE -> solveTinkeringTablePose(p, eased, t, pressed);
        };
    }

    private static WorkbenchPose solveAlchemyBenchPose(float p, float eased, float t, boolean pressed) {
        // Brewing stand rod rises & swirls; alembic flasks bob with bubbling tremor
        float spring = dampedSpringImpulse(t, 1.35f, 0.28f);
        float bodySquash = (pressed ? -0.025f : 0.018f) * dampedSpringImpulse(t, 1.25f, 0.42f);
        float primaryLift = Math.max(0.0f, 0.09f * eased + (pressed ? 0.02f * spring : 0.0f));
        float primaryAngle = 22.0f * eased + p * (float) Math.sin(t * 1.45) * 4.5f;
        float secondaryOffset = p * (float) Math.sin(t * 2.1) * 0.035f;
        float secondaryAngle = 14.0f * eased + (pressed ? 4.0f * spring : -2.5f * spring);
        return new WorkbenchPose(
                -0.012f * eased,
                1.0f - bodySquash * 0.4f,
                1.0f + bodySquash,
                primaryLift,
                primaryAngle,
                secondaryOffset,
                secondaryAngle
        );
    }

    private static WorkbenchPose solveBotanistWorkbenchPose(float p, float eased, float t, boolean pressed) {
        // Potted sapling pops up & sways gently; trowel tilts on the tabletop
        float spring = dampedSpringImpulse(t, 1.15f, 0.25f);
        float bodySquash = (pressed ? -0.022f : 0.015f) * dampedSpringImpulse(t, 1.15f, 0.40f);
        float primaryLift = Math.max(0.0f, 0.07f * eased + (pressed ? 0.018f * spring : 0.0f));
        float primaryAngle = 12.0f * eased + p * (float) Math.sin(t * 0.95) * 5.0f;
        float secondaryOffset = 0.045f * eased;
        float secondaryAngle = -18.0f * eased + (pressed ? 3.5f * spring : -2.0f * spring);
        return new WorkbenchPose(
                -0.010f * eased,
                1.0f - bodySquash * 0.4f,
                1.0f + bodySquash,
                primaryLift,
                primaryAngle,
                secondaryOffset,
                secondaryAngle
        );
    }

    private static WorkbenchPose solveCarpentersTablePose(float p, float eased, float t, boolean pressed) {
        // Hand saw reciprocates briskly back and forth; timber clamp dips onto the plank
        float spring = dampedSpringImpulse(t, 1.40f, 0.30f);
        float bodySquash = (pressed ? -0.028f : 0.020f) * dampedSpringImpulse(t, 1.30f, 0.42f);
        float sawStroke = p * (float) Math.sin(t * 1.85) * 0.14f + 0.04f * eased;
        float sawPitch = 16.0f * eased + (pressed ? 4.5f * spring : -3.0f * spring);
        float clampLift = Math.max(0.0f, 0.055f * eased);
        float clampAngle = -10.0f * eased;
        return new WorkbenchPose(
                -0.014f * eased,
                1.0f - bodySquash * 0.45f,
                1.0f + bodySquash,
                clampLift,
                sawPitch,
                sawStroke,
                clampAngle
        );
    }

    private static WorkbenchPose solveGlassblowerPose(float p, float eased, float t, boolean pressed) {
        // Blowpipe lifts and rotates molten glass bulb; furnace damper swings open
        float spring = dampedSpringImpulse(t, 1.20f, 0.24f);
        float bodySquash = (pressed ? -0.020f : 0.015f) * dampedSpringImpulse(t, 1.20f, 0.40f);
        float pipeLift = Math.max(0.0f, 0.085f * eased + (pressed ? 0.022f * spring : 0.0f));
        float pipeAngle = 26.0f * eased + (pressed ? 5.0f * spring : -3.0f * spring)
                + p * (float) Math.sin(t * 1.1) * 3.5f;
        float bulbPulse = p * (float) Math.sin(t * 2.2) * 0.025f + 0.03f * eased;
        float damperAngle = 32.0f * eased;
        return new WorkbenchPose(
                -0.010f * eased,
                1.0f - bodySquash * 0.35f,
                1.0f + bodySquash,
                pipeLift,
                pipeAngle,
                bulbPulse,
                damperAngle
        );
    }

    private static WorkbenchPose solveLoomTablePose(float p, float eased, float t, boolean pressed) {
        // Shuttle glides side-to-side across the warp; heddle bar lifts rhythmically
        float spring = dampedSpringImpulse(t, 1.30f, 0.28f);
        float bodySquash = (pressed ? -0.022f : 0.016f) * dampedSpringImpulse(t, 1.25f, 0.42f);
        float heddleLift = Math.max(0.0f, 0.075f * eased + p * (float) Math.sin(t * 1.6) * 0.022f);
        float heddleTilt = 8.0f * eased + (pressed ? 2.5f * spring : -1.8f * spring);
        float shuttleSlide = p * (float) Math.sin(t * 1.4) * 0.16f + 0.05f * eased;
        float spoolSpin = 36.0f * eased + p * t * 6.0f;
        return new WorkbenchPose(
                -0.011f * eased,
                1.0f - bodySquash * 0.4f,
                1.0f + bodySquash,
                heddleLift,
                heddleTilt,
                shuttleSlide,
                spoolSpin
        );
    }

    private static WorkbenchPose solveMasonTablePose(float p, float eased, float t, boolean pressed) {
        // Stone chisel & mallet strike down with crisp spring recoil; stone slab shifts
        float spring = dampedSpringImpulse(t, 1.55f, 0.32f);
        float bodySquash = (pressed ? -0.030f : 0.022f) * dampedSpringImpulse(t, 1.45f, 0.45f);
        float malletLift = Math.max(0.0f, 0.08f * eased + (pressed ? 0.025f * spring : 0.0f));
        float malletAngle = -28.0f * eased + (pressed ? 8.5f * spring : -4.0f * spring);
        float chiselOffset = 0.03f * eased + (pressed ? 0.015f * spring : 0.0f);
        float slabTilt = 6.0f * eased + p * (float) Math.sin(t * 2.4) * 1.2f;
        return new WorkbenchPose(
                -0.016f * eased,
                1.0f - bodySquash * 0.45f,
                1.0f + bodySquash,
                malletLift,
                malletAngle,
                chiselOffset,
                slabTilt
        );
    }

    private static WorkbenchPose solveTinkeringTablePose(float p, float eased, float t, boolean pressed) {
        // Redstone lamp lens pops up & spins; brass wrench/lever pivots crisply
        float spring = dampedSpringImpulse(t, 1.35f, 0.26f);
        float bodySquash = (pressed ? -0.024f : 0.018f) * dampedSpringImpulse(t, 1.30f, 0.42f);
        float gearLift = Math.max(0.0f, 0.085f * eased + (pressed ? 0.02f * spring : 0.0f));
        float gearAngle = 45.0f * eased + p * t * 9.0f;
        float wrenchSlide = 0.04f * eased;
        float wrenchAngle = 24.0f * eased + (pressed ? 6.0f * spring : -3.5f * spring);
        return new WorkbenchPose(
                -0.012f * eased,
                1.0f - bodySquash * 0.4f,
                1.0f + bodySquash,
                gearLift,
                gearAngle,
                wrenchSlide,
                wrenchAngle
        );
    }

    /**
     * Immutable animation pose for a Chipped interactive workbench button.
     */
    public record WorkbenchPose(
            float bodyOffsetY,
            float bodyScaleXZ,
            float bodyScaleY,
            float primaryLiftBlocks,
            float primaryAngleDeg,
            float secondaryOffsetBlocks,
            float secondaryAngleDeg
    ) {
        public static final WorkbenchPose REST = new WorkbenchPose(
                0.0f, 1.0f, 1.0f, 0.0f, 0.0f, 0.0f, 0.0f
        );
    }
}
