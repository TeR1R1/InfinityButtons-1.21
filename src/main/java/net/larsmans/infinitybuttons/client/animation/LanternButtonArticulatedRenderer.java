package net.larsmans.infinitybuttons.client.animation;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.larsmans.infinitybuttons.block.custom.LanternButton;
import net.larsmans.infinitybuttons.client.BlockRenderLayerHelper;
import net.larsmans.infinitybuttons.util.AnimationMath;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Lightweight articulated client renderer for {@link LanternButton}.
 * Drives damped pendulum swing around the top hanging anchor and vertical pull displacement
 * when the lantern is pulled or released, preserving {@link BlockRenderLayerHelper.RenderLayer#CUTOUT} compatibility.
 */
public final class LanternButtonArticulatedRenderer implements ArticulatedButtonRenderer {

    public static final float MAX_SWING_DEGREES = 10.0f;
    public static final float MAX_PULL_OFFSET = 1.0f / 16.0f;

    @Override
    public boolean supports(BlockState state) {
        return state.getBlock() instanceof LanternButton;
    }

    @Override
    public BlockRenderLayerHelper.RenderLayer resolveRenderLayer(BlockState state) {
        return BlockRenderLayerHelper.RenderLayer.CUTOUT;
    }

    /**
     * Computes the damped pendulum swing angle in degrees.
     * Peaks during the impulse and decays smoothly back to 0 degrees at animation end.
     */
    public static float computeSwingAngleDegrees(
            ClientButtonAnimationManager.AnimationEntry entry,
            float easedProgress,
            float rawProgress
    ) {
        if (entry.kind() != ClientButtonAnimationManager.AnimationKind.LANTERN_SWING) {
            return 0.0f;
        }
        float clampedRaw = EasingCurves.clamp01(rawProgress);
        float envelope = 1.0f - clampedRaw;
        float oscillation = easedProgress - clampedRaw;
        return oscillation * MAX_SWING_DEGREES * (0.5f + 0.5f * envelope);
    }

    /**
     * Computes the vertical pull offset in block units along the Y axis.
     */
    public static float computeVerticalPullOffset(float interpolatedValue) {
        return -MAX_PULL_OFFSET * interpolatedValue;
    }

    @Override
    public void render(ArticulatedRenderContext context) {
        PoseStack poseStack = context.poseStack();
        ClientButtonAnimationManager.AnimationEntry entry = context.entry();
        long gameTime = context.level().getGameTime();
        float rawProgress = entry.rawProgress(gameTime, context.partialTick());
        float swingDegrees = computeSwingAngleDegrees(entry, context.easedProgress(), rawProgress);
        float pullOffset = computeVerticalPullOffset(context.interpolatedValue());

        boolean hanging = !context.state().hasProperty(LanternBlock.HANGING)
                || context.state().getValue(LanternBlock.HANGING);
        poseStack.pushPose();
        if (hanging) {
            // Pivot around the top chain attachment point (0.5, 1.0, 0.5).
            float envelope = 1.0f - EasingCurves.clamp01(rawProgress);
            poseStack.translate(0.5d, 1.0d + pullOffset * envelope, 0.5d);
            poseStack.mulPose(Axis.ZP.rotationDegrees(swingDegrees));
            poseStack.mulPose(Axis.XP.rotationDegrees(swingDegrees * 0.45f));
            poseStack.translate(-0.5d, -1.0d, -0.5d);
        } else {
            // Standing lantern: surface-anchored settle around base (0.5, liftY, 0.5) so base never sinks below y=0.
            float envelope = 1.0f - EasingCurves.clamp01(rawProgress);
            float scaleY = 1.0f - 0.08f * context.interpolatedValue() * envelope;
            float standTiltDeg = swingDegrees * 0.35f;
            float liftY = AnimationMath.computeTiltLiftCompensation(
                    3.0f / 16.0f, 3.0f / 16.0f, 0.0f, standTiltDeg, 1.0f
            );
            poseStack.translate(0.5d, liftY, 0.5d);
            poseStack.mulPose(Axis.ZP.rotationDegrees(standTiltDeg));
            poseStack.scale(1.0f, scaleY, 1.0f);
            poseStack.translate(-0.5d, 0.0d, -0.5d);
        }

        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(
                context.state(),
                poseStack,
                context.bufferSource(),
                context.packedLight(),
                context.packedOverlay()
        );
        poseStack.popPose();
    }
}
