package net.larsmans.infinitybuttons.client.animation;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.larsmans.infinitybuttons.block.custom.button.TrophyButton;
import net.larsmans.infinitybuttons.util.AnimationMath;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Handcrafted client-side articulated renderer for wall-mounted {@link TrophyButton} blocks.
 * Drives elastic wall recoil, jaw/head nod pitch around the rear plaque hinge, damped organic
 * micro-shake yaw/roll, and volume-preserving squash-and-stretch without requiring any {@code BlockEntity}.
 */
public final class TrophyButtonArticulatedRenderer implements ArticulatedButtonRenderer {

    public static final float MAX_WALL_RECOIL = 1.25f / 16.0f;
    public static final float MAX_HEAD_NOD_DEGREES = 11.5f;
    public static final float MAX_SHAKE_YAW_DEGREES = 6.5f;
    public static final float MAX_SHAKE_ROLL_DEGREES = 3.5f;
    public static final float MAX_DEPTH_SQUASH = 0.08f;
    public static final float MAX_LATERAL_BULGE = 0.04f;

    /**
     * Pure mathematical kinematic pose for a wall-mounted trophy head in local facing space.
     */
    public record TrophyPose(
            float recoilOffset,
            float pitchDegrees,
            float yawDegrees,
            float rollDegrees,
            float scaleWidth,
            float scaleHeight,
            float scaleDepth
    ) {
        public static final TrophyPose REST = new TrophyPose(0.0f, 0.0f, 0.0f, 0.0f, 1.0f, 1.0f, 1.0f);
    }

    @Override
    public boolean supports(BlockState state) {
        return state.getBlock() instanceof TrophyButton;
    }

    /**
     * Evaluates the trophy head's nonlinear spring pose from the current animation entry.
     * Returns {@link TrophyPose#REST} for unrelated animation kinds and strictly converges to
     * {@link TrophyPose#REST} at both {@code rawProgress == 0} and {@code rawProgress == 1}
     * for press and release transitions so static-chunk handoff has zero snapping.
     */
    public static TrophyPose computeTrophyPose(
            ClientButtonAnimationManager.AnimationEntry entry,
            float interpolatedValue,
            float easedProgress,
            float rawProgress
    ) {
        if (entry.kind() != ClientButtonAnimationManager.AnimationKind.TROPHY_SPRING) {
            return TrophyPose.REST;
        }
        float clampedRaw = EasingCurves.clamp01(rawProgress);
        if (clampedRaw == 0.0f || clampedRaw == 1.0f) {
            return TrophyPose.REST;
        }
        boolean pressing = entry.targetValue() >= entry.startValue();
        float envelope = 1.0f - clampedRaw;
        float pulseWave = (float) Math.sin(Math.PI * clampedRaw);
        float impulse = (easedProgress - clampedRaw) * pulseWave;

        float recoilOffset;
        float pitchDegrees;
        float compression;
        if (pressing) {
            float pressPulse = pulseWave * (0.85f + 0.35f * Math.max(0.0f, easedProgress));
            recoilOffset = MAX_WALL_RECOIL * pressPulse;
            pitchDegrees = MAX_HEAD_NOD_DEGREES * pressPulse + impulse * 5.0f;
            compression = pressPulse * 0.7f + pulseWave * envelope * 0.3f;
        } else {
            float releasePulse = pulseWave * envelope * 0.55f;
            recoilOffset = MAX_WALL_RECOIL * releasePulse * 0.5f;
            pitchDegrees = -MAX_HEAD_NOD_DEGREES * 0.35f * releasePulse + impulse * 4.5f;
            compression = -releasePulse * 0.35f;
        }

        float yawDegrees = impulse * MAX_SHAKE_YAW_DEGREES;
        float rollDegrees = -impulse * MAX_SHAKE_ROLL_DEGREES;
        float scaleDepth = 1.0f - MAX_DEPTH_SQUASH * compression;
        float scaleLateral = 1.0f + MAX_LATERAL_BULGE * compression;

        return new TrophyPose(
                recoilOffset,
                pitchDegrees,
                yawDegrees,
                rollDegrees,
                scaleLateral,
                scaleLateral,
                scaleDepth
        );
    }

    /**
     * Computes the outward local {@code +Z} translation from the rear wall plane ({@code Z = -0.5})
     * combining tilt clearance and wall recoil displacement so the trophy never clips into the wall.
     */
    public static float computeWallNormalTranslation(TrophyPose pose) {
        float plaqueClearance = AnimationMath.computeTiltLiftCompensation(
                0.5f,
                0.5f,
                pose.pitchDegrees(),
                pose.yawDegrees(),
                Math.max(pose.scaleWidth(), pose.scaleHeight())
        );
        return plaqueClearance + Math.max(0.0f, pose.recoilOffset());
    }

    @Override
    public void render(ArticulatedRenderContext context) {
        PoseStack poseStack = context.poseStack();
        BlockState state = context.state();
        ClientButtonAnimationManager.AnimationEntry entry = context.entry();
        long gameTime = context.level().getGameTime();
        float rawProgress = entry.rawProgress(gameTime, context.partialTick());
        TrophyPose pose = computeTrophyPose(entry, context.interpolatedValue(), context.easedProgress(), rawProgress);

        Direction facing = state.hasProperty(HorizontalDirectionalBlock.FACING)
                ? state.getValue(HorizontalDirectionalBlock.FACING)
                : Direction.NORTH;
        float yRot = facing.toYRot();

        poseStack.pushPose();
        // Move to block center and align local +Z with the trophy's outward facing direction
        poseStack.translate(0.5d, 0.5d, 0.5d);
        poseStack.mulPose(Axis.YP.rotationDegrees(-yRot));

        // Pivot at the rear wall-mount plane (local Z = -0.5) with outward clearance + wall recoil
        // so the plaque and snout recoil tactilely without ever clipping behind the support wall.
        float wallNormalShift = computeWallNormalTranslation(pose);
        poseStack.translate(0.0d, 0.0d, -0.5d + wallNormalShift);
        poseStack.mulPose(Axis.XP.rotationDegrees(pose.pitchDegrees()));
        poseStack.mulPose(Axis.YP.rotationDegrees(pose.yawDegrees()));
        poseStack.mulPose(Axis.ZP.rotationDegrees(pose.rollDegrees()));
        poseStack.scale(pose.scaleWidth(), pose.scaleHeight(), pose.scaleDepth());
        poseStack.translate(0.0d, 0.0d, 0.5d);

        poseStack.mulPose(Axis.YP.rotationDegrees(yRot));
        poseStack.translate(-0.5d, -0.5d, -0.5d);

        ClientButtonAnimationRenderer.renderAnimatedBlockState(context);
        poseStack.popPose();
    }
}
