package net.larsmans.infinitybuttons.compat.farmersdelight;

import net.larsmans.infinitybuttons.util.AnimationMath;
import org.jetbrains.annotations.Nullable;

/**
 * Pure-math nonlinear easing curves and articulated utensil pose solver for
 * Farmer's Delight interactive kitchen buttons. Kept free of client imports so
 * it can be verified directly in headless unit tests.
 */
public final class FarmersDelightKitchenAnimation {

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
        return AnimationMath.clamp01(t);
    }

    /**
     * Nonlinear ease-out-back curve producing a lively tactile overshoot before settling at 1.
     */
    public static float easeOutBack(float t, float overshoot) {
        return AnimationMath.easeOutBack(t, overshoot);
    }

    public static float easeOutBack(float t) {
        return AnimationMath.easeOutBack(t);
    }

    /**
     * Smooth cubic ease-in-out curve for organic release transitions.
     */
    public static float easeInOutCubic(float t) {
        return AnimationMath.easeInOutCubic(t);
    }

    /**
     * Damped harmonic spring impulse {@code exp(-damping * t) * sin(frequency * t)}.
     * Starts at 0, peaks quickly, and smoothly rings out to 0 for settle bounces and pendulum sway.
     */
    public static float dampedSpringImpulse(float elapsedTicks, float frequency, float damping) {
        return AnimationMath.dampedSpringImpulse(elapsedTicks, frequency, damping);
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
            case CUTTING_BOARD -> solveCuttingBoardPose(eased, t, pressed);
            case SKILLET -> solveSkilletPose(p, eased, t, pressed);
            case COOKING_POT -> solveCookingPotPose(p, eased, t, pressed);
        };
    }

    /** Cutting board bounding envelope in block units ({@code [1, 0, 1] -> [15, 1.5, 15]} px). */
    public static final AnimationMath.LocalBox CUTTING_BOARD_BOUNDS =
            AnimationMath.LocalBox.fromPixels(1.0f, 0.0f, 1.0f, 15.0f, 1.5f, 15.0f);
    /** Skillet pan body bounding envelope in block units ({@code [1, 0, 1] -> [15, 4, 15]} px). */
    public static final AnimationMath.LocalBox SKILLET_PAN_BOUNDS =
            AnimationMath.LocalBox.fromPixels(1.0f, 0.0f, 1.0f, 15.0f, 4.0f, 15.0f);
    /** Skillet protruding long handle bounding envelope in block units ({@code [7, 1, 15] -> [9, 3, 27]} px). */
    public static final AnimationMath.LocalBox SKILLET_HANDLE_BOUNDS =
            AnimationMath.LocalBox.fromPixels(7.0f, 1.0f, 15.0f, 9.0f, 3.0f, 27.0f);
    /** Skillet handle attachment pivot Z coordinate in block units ({@code 15 / 16}). */
    public static final float SKILLET_PIVOT_Z_BLOCKS = 15.0f / 16.0f;
    /** Cooking pot main body half-extent in block units ({@code 6 / 16}). */
    public static final float COOKING_POT_HALF_EXTENT_BLOCKS = 6.0f / 16.0f;

    private static final float LIFT_SAFETY_EPSILON = 1.0e-4f;

    private static UtensilPose solveCuttingBoardPose(float eased, float t, boolean pressed) {
        // Crisp wooden chopping-board kick: clean upward micro-hop + restrained handle-side tilt,
        // zero negative sink, zero awkward sideways roll, and exact geometric lift compensation so
        // all 8 board corners strictly stay at y >= 0 throughout press and release.
        float impactSpring = dampedSpringImpulse(t, 1.35f, 0.36f);
        float pitchDeg = 5.2f * eased + (pressed ? 1.8f * impactSpring : -1.4f * impactSpring);
        float rollDeg = 0.0f;
        float squashImpulse = (pressed ? -0.045f : 0.032f) * dampedSpringImpulse(t, 1.25f, 0.45f);
        float scaleY = 1.0f + squashImpulse;
        float scaleXZ = 1.0f - squashImpulse * 0.40f;

        float minLocalY = AnimationMath.computeMinTransformedYRotZX(
                CUTTING_BOARD_BOUNDS,
                0.5f,
                0.5f,
                rollDeg,
                pitchDeg,
                scaleXZ,
                scaleY
        );
        float requiredLift = Math.max(0.0f, -minLocalY);
        float tactileHop = Math.max(0.0f,
                0.012f * eased + (pressed ? 0.008f * Math.max(0.0f, impactSpring) : 0.0f));
        float bodyOffsetY = requiredLift + tactileHop + (requiredLift > 0.0f ? LIFT_SAFETY_EPSILON : 0.0f);

        return new UtensilPose(
                bodyOffsetY,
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
        // Snappy chef's pan-toss hop + controlled pitch-up arc + subtle wrist-flick roll + sizzling micro-shimmer.
        // Enforces exact geometric clearance for both pan base [1..15] and protruding handle [7,1,15..9,3,27].
        float spring = dampedSpringImpulse(t, 1.20f, 0.30f);
        float sizzleShimmer = p > 0.01f
                ? p * (float) (Math.sin(t * 1.9) * 0.55 + Math.sin(t * 3.7) * 0.25)
                : 0.0f;
        float pitchDeg = 12.0f * eased + (pressed ? 3.2f * spring : -2.2f * spring) + sizzleShimmer;
        float rollDeg = (pressed ? 2.4f : -1.8f) * dampedSpringImpulse(t, 1.40f, 0.28f)
                + p * (float) Math.sin(t * 0.95) * 0.65f;
        float squashImpulse = (pressed ? 0.045f : -0.035f) * dampedSpringImpulse(t, 1.25f, 0.42f);
        float scaleY = 1.0f + squashImpulse;
        float scaleXZ = 1.0f - squashImpulse * 0.38f;

        float minPanY = AnimationMath.computeMinTransformedYRotXZ(
                SKILLET_PAN_BOUNDS,
                0.5f,
                SKILLET_PIVOT_Z_BLOCKS,
                pitchDeg,
                rollDeg,
                scaleXZ,
                scaleY
        );
        float minHandleY = AnimationMath.computeMinTransformedYRotXZ(
                SKILLET_HANDLE_BOUNDS,
                0.5f,
                SKILLET_PIVOT_Z_BLOCKS,
                pitchDeg,
                rollDeg,
                scaleXZ,
                scaleY
        );
        float requiredLift = Math.max(0.0f, -Math.min(minPanY, minHandleY));
        float desiredHopY = Math.max(0.0f, 0.090f * eased + (pressed ? 0.024f * spring : -0.014f * spring));
        float bodyOffsetY = Math.max(desiredHopY, requiredLift + (requiredLift > 0.0f ? LIFT_SAFETY_EPSILON : 0.0f));

        return new UtensilPose(
                bodyOffsetY,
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
        // Pot body has subtle boiling squash + compensated micro-tremor; lid pops open with easeOutBack & steam-rattle;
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
        float scaleXZ = 1.0f - bodySquash * 0.45f;
        float scaleY = 1.0f + bodySquash;
        float bodyRoll = p * (float) Math.sin(t * 2.4) * 0.45f;
        float bodyOffsetY = AnimationMath.computeTiltLiftCompensation(
                COOKING_POT_HALF_EXTENT_BLOCKS,
                COOKING_POT_HALF_EXTENT_BLOCKS,
                0.0f,
                bodyRoll,
                scaleXZ
        );
        return new UtensilPose(
                bodyOffsetY,
                0.0f,
                bodyRoll,
                scaleXZ,
                scaleY,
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

        public static UtensilPose restFor(FarmersDelightKitchenButton.KitchenUtensilType type) {
            return staticFor(type, false);
        }

        public static UtensilPose staticFor(FarmersDelightKitchenButton.KitchenUtensilType type, boolean pressed) {
            if (!pressed) {
                return REST;
            }
            return switch (type) {
                case CUTTING_BOARD -> new UtensilPose(
                        0.015f, 0.0f, 0.0f, 1.0f, 1.0f, 0.0f, 0.0f, 0.0f, 0.0f
                );
                case SKILLET -> new UtensilPose(
                        0.06f, 0.0f, 0.0f, 1.0f, 1.0f, 0.0f, 0.0f, 0.0f, 0.0f
                );
                case COOKING_POT -> new UtensilPose(
                        0.0f, 0.0f, 0.0f, 1.0f, 1.0f, 30.0f, 0.075f, 0.22f, -20.0f
                );
            };
        }
    }
}
