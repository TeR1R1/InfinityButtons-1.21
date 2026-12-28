package net.larsmans.infinitybuttons.client.animation;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.larsmans.infinitybuttons.block.custom.button.DecorativePropButton;
import net.larsmans.infinitybuttons.util.AnimationMath;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Handcrafted client-side articulated renderer for floor- and tabletop-mounted {@link DecorativePropButton} blocks
 * (pots, jam jars, crockery, potted bullet peppers, and blaziers).
 * Anchors transformations at the bottom center {@code (0.5, 0.0, 0.5)} to deliver volume-preserving
 * squash-and-stretch on press and lively damped spring rebound/wobble on release without any {@code BlockEntity}.
 */
public final class DecorativePropArticulatedRenderer implements ArticulatedButtonRenderer {

    public static final float MAX_VERTICAL_SQUASH = 0.11f;
    public static final float MAX_RADIAL_BULGE = 0.065f;
    public static final float MAX_RELEASE_HOP = 0.45f / 16.0f;
    public static final float MAX_WOBBLE_DEGREES = 5.5f;
    /** Worst-case prop base half-extent in block units (covers wide bowls/plates up to 16px). */
    public static final float PROP_MAX_HALF_EXTENT_BLOCKS = 0.5f;

    /**
     * Pure mathematical kinematic pose for a bottom-anchored decorative prop.
     */
    public record PropPose(
            float verticalOffset,
            float scaleY,
            float scaleXZ,
            float tiltXDegrees,
            float tiltZDegrees
    ) {
        public static final PropPose REST = new PropPose(0.0f, 1.0f, 1.0f, 0.0f, 0.0f);
    }

    @Override
    public boolean supports(BlockState state) {
        return state.getBlock() instanceof DecorativePropButton;
    }

    /**
     * Evaluates the decorative prop's bottom-anchored squash-and-stretch and spring wobble pose.
     * Pressing compresses vertically and bulges radially along a zero-endpoint pulse envelope
     * with {@code verticalOffset == 0}; releasing rebounds with a crisp damped tabletop hop and
     * subtle settle wobble. Both press and release strictly converge to {@link PropPose#REST}
     * at {@code rawProgress == 0} and {@code rawProgress == 1}.
     */
    public static PropPose computePropPose(
            ClientButtonAnimationManager.AnimationEntry entry,
            float interpolatedValue,
            float easedProgress,
            float rawProgress
    ) {
        if (entry.kind() != ClientButtonAnimationManager.AnimationKind.PROP_BOUNCE) {
            return PropPose.REST;
        }
        float clampedRaw = EasingCurves.clamp01(rawProgress);
        if (clampedRaw == 0.0f || clampedRaw == 1.0f) {
            return PropPose.REST;
        }
        float envelope = 1.0f - clampedRaw;
        float pulseWave = (float) Math.sin(Math.PI * clampedRaw);
        float oscillation = (easedProgress - clampedRaw) * pulseWave;
        boolean releasing = entry.startValue() > entry.targetValue();

        // Zero-endpoint pulse squash during press, gentle rebound stretch during release
        float squashFactor = releasing
                ? -pulseWave * envelope * 0.45f
                : pulseWave * (0.75f + 0.35f * Math.max(0.0f, easedProgress));
        float scaleY = 1.0f - MAX_VERTICAL_SQUASH * squashFactor + oscillation * 0.06f;
        float scaleXZ = 1.0f + MAX_RADIAL_BULGE * squashFactor - oscillation * 0.035f;

        // Tiny upward hop and damped tabletop wobble only during release rebound (startValue > targetValue);
        // during press the prop stays flat and firmly planted at y = 0 with pure vertical squash-and-stretch.
        float tiltXDegrees = releasing ? oscillation * MAX_WOBBLE_DEGREES : 0.0f;
        float tiltZDegrees = releasing ? -oscillation * MAX_WOBBLE_DEGREES * 0.6f : 0.0f;

        float verticalOffset = 0.0f;
        if (releasing) {
            float hopBell = pulseWave * envelope;
            float releaseHop = hopBell * MAX_RELEASE_HOP + Math.max(0.0f, oscillation) * 0.25f / 16.0f;
            float tiltLift = AnimationMath.computeTiltLiftCompensation(
                    PROP_MAX_HALF_EXTENT_BLOCKS,
                    PROP_MAX_HALF_EXTENT_BLOCKS,
                    tiltXDegrees,
                    tiltZDegrees,
                    scaleXZ
            );
            verticalOffset = Math.max(tiltLift, Math.max(0.0f, releaseHop));
        }

        return new PropPose(verticalOffset, scaleY, scaleXZ, tiltXDegrees, tiltZDegrees);
    }

    @Override
    public void render(ArticulatedRenderContext context) {
        PoseStack poseStack = context.poseStack();
        BlockState state = context.state();
        ClientButtonAnimationManager.AnimationEntry entry = context.entry();
        long gameTime = context.level().getGameTime();
        float rawProgress = entry.rawProgress(gameTime, context.partialTick());
        PropPose pose = computePropPose(entry, context.interpolatedValue(), context.easedProgress(), rawProgress);

        Direction facing = state.hasProperty(HorizontalDirectionalBlock.FACING)
                ? state.getValue(HorizontalDirectionalBlock.FACING)
                : Direction.NORTH;
        float yRot = facing.toYRot();

        poseStack.pushPose();
        // Anchor strictly at bottom center (0.5, 0.0, 0.5) so the prop never sinks into the table
        poseStack.translate(0.5d, pose.verticalOffset(), 0.5d);
        poseStack.mulPose(Axis.YP.rotationDegrees(-yRot));
        poseStack.mulPose(Axis.XP.rotationDegrees(pose.tiltXDegrees()));
        poseStack.mulPose(Axis.ZP.rotationDegrees(pose.tiltZDegrees()));
        poseStack.scale(pose.scaleXZ(), pose.scaleY(), pose.scaleXZ());
        poseStack.mulPose(Axis.YP.rotationDegrees(yRot));
        poseStack.translate(-0.5d, 0.0d, -0.5d);

        ClientButtonAnimationRenderer.renderAnimatedBlockState(context);
        poseStack.popPose();
    }
}
