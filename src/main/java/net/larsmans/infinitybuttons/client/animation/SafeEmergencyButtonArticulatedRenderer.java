package net.larsmans.infinitybuttons.client.animation;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SafeEmergencyButton;
import net.larsmans.infinitybuttons.client.BlockRenderLayerHelper;
import net.larsmans.infinitybuttons.util.AnimationMath;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;

/**
 * Lightweight articulated client renderer for {@link SafeEmergencyButton}.
 * Drives smooth hinged rotation for the translucent protective cover ({@code CLOSED}/{@code OPEN})
 * and smooth depression interpolation for the inner emergency button ({@code PRESSED}),
 * preserving {@link BlockRenderLayerHelper.RenderLayer#TRANSLUCENT} compatibility.
 */
public final class SafeEmergencyButtonArticulatedRenderer implements ArticulatedButtonRenderer {

    public static final float MAX_COVER_OPEN_DEGREES = 110.0f;
    public static final float MAX_BUTTON_PRESS_OFFSET = 1.5f / 16.0f;

    @Override
    public boolean supports(BlockState state) {
        return state.getBlock() instanceof SafeEmergencyButton;
    }

    @Override
    public BlockRenderLayerHelper.RenderLayer resolveRenderLayer(BlockState state) {
        return BlockRenderLayerHelper.RenderLayer.TRANSLUCENT;
    }

    /**
     * Computes the hinged cover rotation in degrees for {@code COVER_HINGE} transitions.
     * {@code interpolatedValue == 0} corresponds to {@code CLOSED} (0 deg) and {@code 1} to {@code OPEN} (110 deg).
     */
    public static float computeCoverHingeDegrees(
            ClientButtonAnimationManager.AnimationEntry entry,
            float interpolatedValue
    ) {
        if (entry.kind() != ClientButtonAnimationManager.AnimationKind.COVER_HINGE) {
            return 0.0f;
        }
        return -MAX_COVER_OPEN_DEGREES * interpolatedValue;
    }

    /**
     * Computes the inner button depression offset in block units for {@code PRESS} transitions.
     */
    public static float computeButtonPressOffset(
            ClientButtonAnimationManager.AnimationEntry entry,
            float interpolatedValue
    ) {
        if (entry.kind() != ClientButtonAnimationManager.AnimationKind.PRESS) {
            return 0.0f;
        }
        return MAX_BUTTON_PRESS_OFFSET * interpolatedValue;
    }

    /**
     * Computes the damped cover settle angle in degrees during {@code COVER_HINGE} transitions,
     * settling cleanly to {@code 0} at animation completion.
     */
    public static float computeCoverSettleAngleDegrees(
            ClientButtonAnimationManager.AnimationEntry entry,
            float easedProgress
    ) {
        if (entry.kind() != ClientButtonAnimationManager.AnimationKind.COVER_HINGE) {
            return 0.0f;
        }
        float remaining = 1.0f - easedProgress;
        float directionSign = entry.targetValue() >= entry.startValue() ? 1.0f : -1.0f;
        return directionSign * MAX_COVER_OPEN_DEGREES * 0.08f * remaining;
    }

    /**
     * Computes the outward mounting-normal lift compensation required so the cover-hinged
     * emergency button base plate never clips into its supporting block face.
     */
    public static float computeCoverHingeNormalLift(float settleAngleDegrees) {
        return AnimationMath.computeTiltLiftCompensation(
                0.0f, 10.0f / 16.0f, settleAngleDegrees, 0.0f, 1.0f
        );
    }

    @Override
    public void render(ArticulatedRenderContext context) {
        PoseStack poseStack = context.poseStack();
        BlockState state = context.state();
        ClientButtonAnimationManager.AnimationEntry entry = context.entry();
        float rawProgress = entry.rawProgress(context.level().getGameTime(), context.partialTick());

        poseStack.pushPose();
        if (entry.kind() == ClientButtonAnimationManager.AnimationKind.COVER_HINGE) {
            float settleAngleDegrees = computeCoverSettleAngleDegrees(entry, context.easedProgress());
            applyCoverHingeTransform(poseStack, state, settleAngleDegrees);
        } else {
            ClientButtonAnimationRenderer.SurfaceAnchoredPressTransform pressTransform =
                    ClientButtonAnimationRenderer.computeSurfaceAnchoredPressTransform(
                            state,
                            entry,
                            context.easedProgress(),
                            rawProgress
                    );
            ClientButtonAnimationRenderer.applySurfaceAnchoredPressTransform(poseStack, pressTransform);
        }

        ClientButtonAnimationRenderer.renderAnimatedBlockState(context);
        poseStack.popPose();
    }

    private static void applyCoverHingeTransform(PoseStack poseStack, BlockState state, float settleAngleDegrees) {
        AttachFace face = state.getValue(FaceAttachedHorizontalDirectionalBlock.FACE);
        Direction facing = state.getValue(FaceAttachedHorizontalDirectionalBlock.FACING);
        // Lift along the outward mounting normal so rotating the cover-hinged block never clips its base plate.
        float normalLift = computeCoverHingeNormalLift(settleAngleDegrees);

        // Pivot along the back edge of the protective cover relative to the mounting face,
        // settling cleanly to 0 degrees at animation completion.
        if (face == AttachFace.FLOOR) {
            poseStack.translate(0.5d, 1.0d / 16.0d + normalLift, 0.5d);
            poseStack.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
            poseStack.translate(0.0d, 0.0d, -0.25d);
            poseStack.mulPose(Axis.XP.rotationDegrees(settleAngleDegrees));
            poseStack.translate(0.0d, 0.0d, 0.25d);
            poseStack.mulPose(Axis.YP.rotationDegrees(facing.toYRot()));
            poseStack.translate(-0.5d, -1.0d / 16.0d, -0.5d);
        } else if (face == AttachFace.CEILING) {
            poseStack.translate(0.5d, 15.0d / 16.0d - normalLift, 0.5d);
            poseStack.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
            poseStack.mulPose(Axis.XP.rotationDegrees(-settleAngleDegrees));
            poseStack.mulPose(Axis.YP.rotationDegrees(facing.toYRot()));
            poseStack.translate(-0.5d, -15.0d / 16.0d, -0.5d);
        } else {
            Direction wallAnchor = facing.getOpposite();
            double pivotX = 0.5d + 0.4375d * wallAnchor.getStepX();
            double pivotZ = 0.5d + 0.4375d * wallAnchor.getStepZ();
            poseStack.translate(
                    pivotX + facing.getStepX() * normalLift,
                    0.5d,
                    pivotZ + facing.getStepZ() * normalLift
            );
            poseStack.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
            poseStack.mulPose(Axis.XP.rotationDegrees(settleAngleDegrees));
            poseStack.mulPose(Axis.YP.rotationDegrees(facing.toYRot()));
            poseStack.translate(-pivotX, -0.5d, -pivotZ);
        }
    }
}
