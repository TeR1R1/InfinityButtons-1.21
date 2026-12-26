package net.larsmans.infinitybuttons.client.animation;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SafeEmergencyButton;
import net.larsmans.infinitybuttons.client.BlockRenderLayerHelper;
import net.minecraft.client.Minecraft;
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

    @Override
    public void render(ArticulatedRenderContext context) {
        PoseStack poseStack = context.poseStack();
        BlockState state = context.state();
        ClientButtonAnimationManager.AnimationEntry entry = context.entry();
        float value = context.interpolatedValue();

        poseStack.pushPose();
        if (entry.kind() == ClientButtonAnimationManager.AnimationKind.COVER_HINGE) {
            float hingeDegrees = computeCoverHingeDegrees(entry, value);
            applyCoverHingeTransform(poseStack, state, hingeDegrees);
        } else {
            float pressOffset = computeButtonPressOffset(entry, value);
            applyButtonPressTransform(poseStack, state, pressOffset);
        }

        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(
                state,
                poseStack,
                context.bufferSource(),
                context.packedLight(),
                context.packedOverlay()
        );
        poseStack.popPose();
    }

    private static void applyCoverHingeTransform(PoseStack poseStack, BlockState state, float hingeDegrees) {
        AttachFace face = state.getValue(FaceAttachedHorizontalDirectionalBlock.FACE);
        Direction facing = state.getValue(FaceAttachedHorizontalDirectionalBlock.FACING);

        // Pivot along the back edge of the protective cover relative to the mounting face.
        if (face == AttachFace.FLOOR) {
            poseStack.translate(0.5d, 1.0d / 16.0d, 0.5d);
            poseStack.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
            poseStack.translate(0.0d, 0.0d, -0.25d);
            poseStack.mulPose(Axis.XP.rotationDegrees(hingeDegrees * 0.12f));
            poseStack.translate(0.0d, 0.0d, 0.25d);
            poseStack.mulPose(Axis.YP.rotationDegrees(facing.toYRot()));
            poseStack.translate(-0.5d, -1.0d / 16.0d, -0.5d);
        } else if (face == AttachFace.CEILING) {
            poseStack.translate(0.5d, 15.0d / 16.0d, 0.5d);
            poseStack.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
            poseStack.mulPose(Axis.XP.rotationDegrees(-hingeDegrees * 0.12f));
            poseStack.mulPose(Axis.YP.rotationDegrees(facing.toYRot()));
            poseStack.translate(-0.5d, -15.0d / 16.0d, -0.5d);
        } else {
            poseStack.translate(0.5d, 0.5d, 0.5d);
            poseStack.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
            poseStack.mulPose(Axis.XP.rotationDegrees(hingeDegrees * 0.12f));
            poseStack.mulPose(Axis.YP.rotationDegrees(facing.toYRot()));
            poseStack.translate(-0.5d, -0.5d, -0.5d);
        }
    }

    private static void applyButtonPressTransform(PoseStack poseStack, BlockState state, float pressOffset) {
        AttachFace face = state.getValue(FaceAttachedHorizontalDirectionalBlock.FACE);
        Direction facing = state.getValue(FaceAttachedHorizontalDirectionalBlock.FACING);
        Direction pressDir = switch (face) {
            case FLOOR -> Direction.DOWN;
            case CEILING -> Direction.UP;
            case WALL -> facing.getOpposite();
        };
        poseStack.translate(
                pressDir.getStepX() * pressOffset,
                pressDir.getStepY() * pressOffset,
                pressDir.getStepZ() * pressOffset
        );
    }
}
