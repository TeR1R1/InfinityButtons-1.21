package net.larsmans.infinitybuttons.compat.friendsandfoes;

import net.larsmans.infinitybuttons.util.AnimationMath;

/**
 * Pure-Java pose and easing solver for oxidized Friends&amp;Foes lightning rod buttons.
 * Free of Minecraft client imports so dedicated servers and headless unit tests can
 * evaluate deterministic poses directly.
 */
public final class CopperRodAnimation {

    private static final float BASE_REST_HEIGHT_PX = 2.0f;
    private static final float BASE_PRESSED_HEIGHT_PX = 1.0f;
    private static final float ROD_REST_HEIGHT_PX = 4.0f;
    private static final float ROD_PRESSED_HEIGHT_PX = 2.4f;
    private static final float MIN_SCALE = 0.88f;
    private static final float MAX_SCALE = 1.12f;

    private CopperRodAnimation() {
    }

    /**
     * Immutable solved pose for a single rendered frame of a {@link CopperRodButton}.
     *
     * @param baseHeightPx   current base plinth height in pixels ({@code [1.0, 2.0]})
     * @param rodHeightPx    current vertical lightning rod stem height in pixels
     * @param tipSpinDeg     Y-axis spin of the conductor bulb in degrees
     * @param scaleXZ        horizontal squash/stretch factor
     * @param scaleY         vertical squash/stretch factor
     * @param chargeGlow     normalized electrical charge glow ({@code [0.0, 1.0]})
     */
    public record CopperRodPose(
            float baseHeightPx,
            float rodHeightPx,
            float tipSpinDeg,
            float scaleXZ,
            float scaleY,
            float chargeGlow
    ) {
        public static CopperRodPose restFor(CopperRodButton.Variant variant) {
            return new CopperRodPose(
                    BASE_REST_HEIGHT_PX,
                    ROD_REST_HEIGHT_PX,
                    0.0f,
                    1.0f,
                    1.0f,
                    variant.idleGlow()
            );
        }

        public static CopperRodPose staticFor(CopperRodButton.Variant variant, boolean pressed) {
            if (!pressed) {
                return restFor(variant);
            }
            return new CopperRodPose(
                    BASE_PRESSED_HEIGHT_PX,
                    ROD_PRESSED_HEIGHT_PX,
                    45.0f,
                    1.0f,
                    1.0f,
                    1.0f
            );
        }
    }

    public static CopperRodPose solvePose(
            CopperRodButton.Variant variant,
            float progress,
            float phaseTicks,
            float ambientTicks,
            boolean pressed,
            float afterglow
    ) {
        float clampedProgress = AnimationMath.clamp01(progress);
        float clampedAfterglow = AnimationMath.clamp01(afterglow);
        float eased = AnimationMath.easeOutCubic(clampedProgress);
        float smooth = AnimationMath.easeInOutSine(clampedProgress);

        float oxidationDrag = variant.oxidationDrag();
        float idlePeriod = Math.max(12.0f, 36.0f + oxidationDrag * 36.0f);
        float idleWave = (AnimationMath.breathingWave(ambientTicks, idlePeriod) - 0.5f) * 2.0f;
        float idlePulse = idleWave * variant.idleAmplitude();
        float recoilWave = AnimationMath.dampedSpringImpulse(
                phaseTicks,
                0.85f - oxidationDrag * 0.2f,
                0.22f + oxidationDrag * 0.08f
        ) * 0.35f;

        float baseHeightPx = BASE_REST_HEIGHT_PX + (BASE_PRESSED_HEIGHT_PX - BASE_REST_HEIGHT_PX) * eased;
        float rodHeightPx = ROD_REST_HEIGHT_PX + (ROD_PRESSED_HEIGHT_PX - ROD_REST_HEIGHT_PX) * eased
                + idlePulse * (1.0f - smooth * 0.65f)
                + recoilWave * clampedAfterglow;
        rodHeightPx = Math.max(1.8f, Math.min(4.8f, rodHeightPx));

        float spinRate = 1.6f - oxidationDrag * 0.9f;
        float idleSpin = (ambientTicks * spinRate * 3.0f) % 360.0f;
        float activeSpin = (eased * 135.0f + clampedAfterglow * 90.0f * (1.0f - oxidationDrag * 0.35f));
        float tipSpinDeg = (idleSpin + activeSpin) % 360.0f;

        float squash = eased * (0.045f - oxidationDrag * 0.015f);
        float scaleXZ = Math.max(MIN_SCALE, Math.min(MAX_SCALE, 1.0f + squash));
        float scaleY = Math.max(MIN_SCALE, Math.min(MAX_SCALE, 1.0f - squash * 1.1f));

        float glowBase = variant.idleGlow() + Math.abs(idlePulse) * 0.18f;
        float activeGlow = pressed ? 1.0f : Math.max(eased, clampedAfterglow * 0.85f);
        float chargeGlow = AnimationMath.clamp01(Math.max(glowBase, activeGlow));

        return new CopperRodPose(
                baseHeightPx,
                rodHeightPx,
                tipSpinDeg,
                scaleXZ,
                scaleY,
                chargeGlow
        );
    }
}
