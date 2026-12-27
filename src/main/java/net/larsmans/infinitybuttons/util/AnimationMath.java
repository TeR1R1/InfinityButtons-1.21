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

    /**
     * Axis-aligned bounding box in local block units ({@code 1.0 = 16px}) for pure-math
     * geometric anti-clipping envelope evaluation.
     */
    public record LocalBox(
            float minX,
            float minY,
            float minZ,
            float maxX,
            float maxY,
            float maxZ
    ) {
        public static LocalBox fromPixels(
                float minXPx,
                float minYPx,
                float minZPx,
                float maxXPx,
                float maxYPx,
                float maxZPx
        ) {
            return new LocalBox(
                    minXPx / 16.0f,
                    minYPx / 16.0f,
                    minZPx / 16.0f,
                    maxXPx / 16.0f,
                    maxYPx / 16.0f,
                    maxZPx / 16.0f
            );
        }
    }

    /**
     * Computes the conservative vertical lift (in block units) required so that a bottom-anchored
     * footprint {@code [-halfExtentX, +halfExtentX] x [-halfExtentZ, +halfExtentZ]} scaled by
     * {@code scaleXZ} and rotated by {@code rotXDeg} and {@code rotZDeg} never dips below {@code y = 0}.
     * Valid regardless of whether X or Z rotation is applied outer in {@code PoseStack}.
     */
    public static float computeTiltLiftCompensation(
            float halfExtentX,
            float halfExtentZ,
            float rotXDeg,
            float rotZDeg,
            float scaleXZ
    ) {
        float hx = Float.isFinite(halfExtentX) ? Math.max(0.0f, halfExtentX) : 0.0f;
        float hz = Float.isFinite(halfExtentZ) ? Math.max(0.0f, halfExtentZ) : 0.0f;
        float sx = Float.isFinite(scaleXZ) ? Math.max(0.0f, scaleXZ) : 1.0f;
        double rx = Float.isFinite(rotXDeg) ? Math.toRadians(rotXDeg) : 0.0;
        double rz = Float.isFinite(rotZDeg) ? Math.toRadians(rotZDeg) : 0.0;
        return (float) (hx * sx * Math.abs(Math.sin(rz)) + hz * sx * Math.abs(Math.sin(rx)));
    }

    /**
     * Evaluates all 8 corners of {@code box} under the transform
     * {@code T(pivotX, 0, pivotZ) * RotX(rotXDeg) * RotZ(rotZDeg) * S(scaleXZ, scaleY, scaleXZ) * T(-pivotX, 0, -pivotZ)}
     * (matching {@code PoseStack}: {@code mulPose(XP)} then {@code mulPose(ZP)} then {@code scale})
     * and returns the minimum transformed Y coordinate in block units.
     */
    public static float computeMinTransformedYRotXZ(
            LocalBox box,
            float pivotX,
            float pivotZ,
            float rotXDeg,
            float rotZDeg,
            float scaleXZ,
            float scaleY
    ) {
        return computeMinTransformedYInternal(box, pivotX, pivotZ, rotXDeg, rotZDeg, scaleXZ, scaleY, false);
    }

    /**
     * Evaluates all 8 corners of {@code box} under the transform
     * {@code T(pivotX, 0, pivotZ) * RotZ(rotZDeg) * RotX(rotXDeg) * S(scaleXZ, scaleY, scaleXZ) * T(-pivotX, 0, -pivotZ)}
     * (matching {@code PoseStack}: {@code mulPose(ZP)} then {@code mulPose(XP)} then {@code scale})
     * and returns the minimum transformed Y coordinate in block units.
     */
    public static float computeMinTransformedYRotZX(
            LocalBox box,
            float pivotX,
            float pivotZ,
            float rotXDeg,
            float rotZDeg,
            float scaleXZ,
            float scaleY
    ) {
        return computeMinTransformedYInternal(box, pivotX, pivotZ, rotXDeg, rotZDeg, scaleXZ, scaleY, true);
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    private static float computeMinTransformedYInternal(
            LocalBox box,
            float pivotX,
            float pivotZ,
            float rotXDeg,
            float rotZDeg,
            float scaleXZ,
            float scaleY,
            boolean rotZOuter
    ) {
        double rx = Float.isFinite(rotXDeg) ? Math.toRadians(rotXDeg) : 0.0;
        double rz = Float.isFinite(rotZDeg) ? Math.toRadians(rotZDeg) : 0.0;
        double cosX = Math.cos(rx);
        double sinX = Math.sin(rx);
        double cosZ = Math.cos(rz);
        double sinZ = Math.sin(rz);
        float sx = Float.isFinite(scaleXZ) ? scaleXZ : 1.0f;
        float sy = Float.isFinite(scaleY) ? scaleY : 1.0f;

        float[] xs = {box.minX(), box.maxX()};
        float[] ys = {box.minY(), box.maxY()};
        float[] zs = {box.minZ(), box.maxZ()};

        float minY = Float.POSITIVE_INFINITY;
        for (float x : xs) {
            double lx = (x - pivotX) * sx;
            for (float y : ys) {
                double ly = y * sy;
                for (float z : zs) {
                    double lz = (z - pivotZ) * sx;
                    double ty;
                    if (rotZOuter) {
                        double yAfterX = ly * cosX - lz * sinX;
                        ty = lx * sinZ + yAfterX * cosZ;
                    } else {
                        double yAfterZ = lx * sinZ + ly * cosZ;
                        ty = yAfterZ * cosX - lz * sinX;
                    }
                    if (ty < minY) {
                        minY = (float) ty;
                    }
                }
            }
        }
        return minY;
    }
}
