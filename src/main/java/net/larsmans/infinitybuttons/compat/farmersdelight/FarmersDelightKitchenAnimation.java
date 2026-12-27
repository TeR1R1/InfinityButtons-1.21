package net.larsmans.infinitybuttons.compat.farmersdelight;

import org.jetbrains.annotations.Nullable;

/**
 * Pure-math nonlinear easing curves and articulated utensil pose solver for
 * Farmer's Delight interactive kitchen buttons. Kept free of client imports so
 * it can be verified directly in headless unit tests.
 */
public final class FarmersDelightKitchenAnimation {

    private static final float DEFAULT_OVERSHOOT = 1.70158f;

    /** Cooking pot lid hinge X coordinate in block pixels (east rim). */
    public static final float COOKING_POT_LID_HINGE_X_PX = 13.5f;
    /** Cooking pot lid hinge Y coordinate in block pixels (pot rim height). */
    public static final float COOKING_POT_LID_HINGE_Y_PX = 10.0f;
    /** Cooking pot lid western edge X coordinate in block pixels. */
    public static final float COOKING_POT_LID_WEST_X_PX = 2.5f;
    /** Cooking pot lid plate top Y coordinate in block pixels. */
    public static final float COOKING_POT_LID_TOP_Y_PX = 11.0f;
    /** Cooking pot rim height in block units ({@code 10 / 16}). */
    public static final float COOKING_POT_RIM_Y_BLOCKS = COOKING_POT_LID_HINGE_Y_PX / 16.0f;

    /** Horizontal render bounds expansion (in blocks) covering the 11-pixel protruding skillet handle in all 4 facings. */
    public static final double EXPANDED_RENDER_BOUNDS_XZ_MARGIN = 0.75;
    /** Vertical upper render bound (in blocks) covering the lifted and opened cooking pot lid at peak overshoot. */
    public static final double EXPANDED_RENDER_BOUNDS_MAX_Y = 1.5;

    private static final RenderBounds UNIT_RENDER_BOUNDS = new RenderBounds(0.0, 0.0, 0.0, 1.0, 1.0, 1.0);
    private static final RenderBounds EXPANDED_RENDER_BOUNDS = new RenderBounds(
            -EXPANDED_RENDER_BOUNDS_XZ_MARGIN,
            0.0,
            -EXPANDED_RENDER_BOUNDS_XZ_MARGIN,
            1.0 + EXPANDED_RENDER_BOUNDS_XZ_MARGIN,
            EXPANDED_RENDER_BOUNDS_MAX_Y,
            1.0 + EXPANDED_RENDER_BOUNDS_XZ_MARGIN
    );

    private FarmersDelightKitchenAnimation() {
    }

    /**
     * Returns {@code true} if the given utensil renders geometry outside the standard {@code [0, 1]^3} block bounds
     * (e.g. the skillet's protruding long handle or the cooking pot's hinged lid when open).
     */
    public static boolean needsExpandedRenderBounds(@Nullable FarmersDelightKitchenButton.KitchenUtensilType type) {
        return type == FarmersDelightKitchenButton.KitchenUtensilType.SKILLET
                || type == FarmersDelightKitchenButton.KitchenUtensilType.COOKING_POT;
    }

    /**
     * Returns compact local render bounds (relative to the block's origin) for frustum culling.
     * Falls back safely to the standard unit block bounds for {@code CUTTING_BOARD} or {@code null}.
     */
    public static RenderBounds renderBoundsFor(@Nullable FarmersDelightKitchenButton.KitchenUtensilType type) {
        return needsExpandedRenderBounds(type) ? EXPANDED_RENDER_BOUNDS : UNIT_RENDER_BOUNDS;
    }

    /**
     * Computes the transformed Y coordinate (in blocks) of a local cooking pot lid point {@code (localXPx, localYPx)}
     * under the renderer's east-rim hinge transform: translate to {@code (13.5, 10 + lidLift)},
     * rotate around {@code +Z} by {@code -lidAngleDeg}, and translate back.
     */
    public static float computeCookingPotLidPointYBlocks(float localXPx, float localYPx, UtensilPose pose) {
        float dxBlocks = (localXPx - COOKING_POT_LID_HINGE_X_PX) / 16.0f;
        float dyBlocks = (localYPx - COOKING_POT_LID_HINGE_Y_PX) / 16.0f;
        double angleRad = Math.toRadians(-pose.lidAngleDeg());
        double rotatedY = dxBlocks * Math.sin(angleRad) + dyBlocks * Math.cos(angleRad);
        return COOKING_POT_RIM_Y_BLOCKS + pose.lidLiftBlocks() + (float) rotatedY;
    }

    /**
     * Computes the transformed Y coordinate (in blocks) of the cooking pot lid's western bottom edge
     * {@code (2.5, 10)} in pixels.
     */
    public static float computeCookingPotLidWestEdgeYBlocks(UtensilPose pose) {
        return computeCookingPotLidPointYBlocks(COOKING_POT_LID_WEST_X_PX, COOKING_POT_LID_HINGE_Y_PX, pose);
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
     * Starts at 0, peaks quickly, and smoothly rings out to 0 for settle bounces and pendulum sway.
     */
    public static float dampedSpringImpulse(float elapsedTicks, float frequency, float damping) {
        if (elapsedTicks <= 0.0f) {
            return 0.0f;
        }
        double decay = Math.exp(-damping * elapsedTicks);
        return (float) (decay * Math.sin(frequency * elapsedTicks));
    }

    /**
     * Solves the animated pose for a kitchen utensil at the given interpolated progress and phase time.
     *
     * @param type         kitchen utensil type
     * @param progress     smoothly interpolated progress in {@code [0, 1]} (0 = rest, 1 = pressed)
     * @param phaseTicks   ticks elapsed since the most recent press or release edge (with partialTick)
     * @param pressed      current logical pressed state
     * @return immutable pose describing body and articulated sub-part transforms
     */
    public static UtensilPose solvePose(
            FarmersDelightKitchenButton.KitchenUtensilType type,
            float progress,
            float phaseTicks,
            boolean pressed
    ) {
        float p = clamp01(progress);
        float t = Math.max(0.0f, phaseTicks);
        float eased = pressed ? easeOutBack(p, 1.95f) : easeInOutCubic(p);

        return switch (type) {
            case CUTTING_BOARD -> solveCuttingBoardPose(p, eased, t, pressed);
            case SKILLET -> solveSkilletPose(p, eased, t, pressed);
            case COOKING_POT -> solveCookingPotPose(p, eased, t, pressed);
        };
    }

    private static UtensilPose solveCuttingBoardPose(float p, float eased, float t, boolean pressed) {
        // Tactile press-down micro-bounce + springy handle-edge tilt + damped pendulum settle
        float impactSpring = dampedSpringImpulse(t, 1.25f, 0.32f);
        float pressDip = pressed
                ? -0.024f * dampedSpringImpulse(t, 1.05f, 0.42f) + 0.018f * eased
                : 0.018f * eased - 0.012f * impactSpring;
        float pitchDeg = 9.5f * eased + (pressed ? 3.2f * impactSpring : -2.6f * impactSpring);
        float rollDeg = (pressed ? 2.8f : -2.2f) * dampedSpringImpulse(t, 1.45f, 0.28f);
        float squashImpulse = (pressed ? -0.06f : 0.04f) * dampedSpringImpulse(t, 1.15f, 0.45f);
        float scaleY = 1.0f + squashImpulse;
        float scaleXZ = 1.0f - squashImpulse * 0.45f;
        return new UtensilPose(
                pressDip,
                pitchDeg,
                rollDeg,
                scaleXZ,
                scaleY,
                0.0f,
                0.0f,
                0.0f,
                0.0f
        );
    }

    private static UtensilPose solveSkilletPose(float p, float eased, float t, boolean pressed) {
        // Chef's pan-toss hop + lively pitch-up arc + wrist-flick roll + simmering micro-shimmer
        float spring = dampedSpringImpulse(t, 1.10f, 0.26f);
        float sizzleShimmer = p > 0.01f
                ? p * (float) (Math.sin(t * 1.9) * 0.75 + Math.sin(t * 3.7) * 0.35)
                : 0.0f;
        float hopY = 0.095f * eased + (pressed ? 0.028f * spring : -0.018f * spring);
        float pitchDeg = 16.5f * eased + (pressed ? 5.0f * spring : -3.5f * spring) + sizzleShimmer;
        float rollDeg = (pressed ? 4.2f : -3.0f) * dampedSpringImpulse(t, 1.35f, 0.24f)
                + p * (float) Math.sin(t * 0.95) * 1.1f;
        float squashImpulse = (pressed ? 0.055f : -0.045f) * dampedSpringImpulse(t, 1.20f, 0.40f);
        float scaleY = 1.0f + squashImpulse;
        float scaleXZ = 1.0f - squashImpulse * 0.4f;
        return new UtensilPose(
                hopY,
                pitchDeg,
                rollDeg,
                scaleXZ,
                scaleY,
                0.0f,
                0.0f,
                0.0f,
                0.0f
        );
    }

    private static UtensilPose solveCookingPotPose(float p, float eased, float t, boolean pressed) {
        // Pot body has subtle boiling squash + tremor; lid pops open with easeOutBack & steam-rattle;
        // wooden spoon pops up and sways gently while open.
        float lidSpring = dampedSpringImpulse(t, 1.30f, 0.25f);
        float steamRattle = p > 0.05f
                ? p * (float) (Math.sin(t * 1.55) * 2.8 + Math.sin(t * 3.25) * 1.15)
                : 0.0f;
        float lidAngleDeg = Math.max(0.0f,
                30.0f * eased + (pressed ? 5.5f * lidSpring : -4.0f * lidSpring) + steamRattle);
        float lidLiftBlocks = Math.max(0.0f, 0.075f * eased + (pressed ? 0.015f * lidSpring : 0.0f));

        float spoonEase = pressed ? easeOutBack(p, 2.2f) : easeInOutCubic(p);
        float spoonRiseBlocks = 0.22f * spoonEase + p * (float) Math.sin(t * 0.85) * 0.016f;
        float spoonTiltDeg = -20.0f * spoonEase
                + (pressed ? 4.5f * dampedSpringImpulse(t, 1.0f, 0.20f) : 0.0f)
                + p * (float) Math.sin(t * 0.65) * 2.4f;

        float bodySquash = (pressed ? -0.032f : 0.022f) * dampedSpringImpulse(t, 1.35f, 0.42f);
        float bodyRoll = p * (float) Math.sin(t * 2.4) * 0.55f;
        return new UtensilPose(
                0.0f,
                0.0f,
                bodyRoll,
                1.0f - bodySquash * 0.45f,
                1.0f + bodySquash,
                lidAngleDeg,
                lidLiftBlocks,
                spoonRiseBlocks,
                spoonTiltDeg
        );
    }

    /**
     * Compact local render bounds relative to a block's origin {@code (0, 0, 0)} in block units.
     */
    public record RenderBounds(
            double minX,
            double minY,
            double minZ,
            double maxX,
            double maxY,
            double maxZ
    ) {
        public boolean containsPoint(double x, double y, double z) {
            return x >= this.minX && x <= this.maxX
                    && y >= this.minY && y <= this.maxY
                    && z >= this.minZ && z <= this.maxZ;
        }
    }

    /**
     * Immutable animation pose for a Farmer's Delight kitchen utensil.
     */
    public record UtensilPose(
            float bodyOffsetY,
            float bodyPitchDeg,
            float bodyRollDeg,
            float bodyScaleXZ,
            float bodyScaleY,
            float lidAngleDeg,
            float lidLiftBlocks,
            float spoonRiseBlocks,
            float spoonTiltDeg
    ) {
        public static final UtensilPose REST = new UtensilPose(
                0.0f, 0.0f, 0.0f, 1.0f, 1.0f, 0.0f, 0.0f, 0.0f, 0.0f
        );
    }
}
