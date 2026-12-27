package net.larsmans.infinitybuttons.client.animation;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.larsmans.infinitybuttons.block.custom.torch.RedstoneTorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.RedstoneWallTorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.TorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.WallTorchButton;
import net.larsmans.infinitybuttons.client.BlockRenderLayerHelper;
import net.larsmans.infinitybuttons.util.AnimationMath;
import net.minecraft.client.Minecraft;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Lightweight articulated client renderer for {@link TorchButton}, {@link WallTorchButton},
 * {@link RedstoneTorchButton}, and {@link RedstoneWallTorchButton}.
 * Drives smooth tilting and spring-damped rebound around the torch base or wall mount pivot,
 * preserving {@link BlockRenderLayerHelper.RenderLayer#CUTOUT} compatibility.
 */
public final class TorchButtonArticulatedRenderer implements ArticulatedButtonRenderer {

    public static final float STANDING_MAX_TILT_DEGREES = 20.0f;
    public static final float WALL_MAX_TILT_DEGREES = 16.0f;

    @Override
    public boolean supports(BlockState state) {
        Block block = state.getBlock();
        return block instanceof TorchButton || block instanceof RedstoneTorchButton;
    }

    @Override
    public BlockRenderLayerHelper.RenderLayer resolveRenderLayer(BlockState state) {
        return BlockRenderLayerHelper.RenderLayer.CUTOUT;
    }

    /**
     * Computes the smooth tilt angle in degrees for {@code TORCH_TILT} transitions.
     * Peaks during the toggle impulse and settles cleanly to {@code 0} at animation completion
     * so the animated pose blends seamlessly into the static chunk model.
     */
    public static float computeTiltDegrees(
            ClientButtonAnimationManager.AnimationEntry entry,
            float easedProgress,
            float rawProgress,
            boolean isWallTorch
    ) {
        if (entry.kind() != ClientButtonAnimationManager.AnimationKind.TORCH_TILT) {
            return 0.0f;
        }
        float clampedRaw = EasingCurves.clamp01(rawProgress);
        float maxTilt = isWallTorch ? WALL_MAX_TILT_DEGREES : STANDING_MAX_TILT_DEGREES;
        float directionSign = entry.targetValue() >= entry.startValue() ? 1.0f : -1.0f;
        float remaining = 1.0f - easedProgress;
        float envelope = 1.0f - clampedRaw;
        return -directionSign * maxTilt * remaining * (0.4f + 0.6f * envelope);
    }

    @Override
    public void render(ArticulatedRenderContext context) {
        PoseStack poseStack = context.poseStack();
        BlockState state = context.state();
        Block block = state.getBlock();
        boolean isWallTorch = block instanceof WallTorchButton || block instanceof RedstoneWallTorchButton;
        ClientButtonAnimationManager.AnimationEntry entry = context.entry();
        float rawProgress = entry.rawProgress(context.level().getGameTime(), context.partialTick());
        float tiltDegrees = computeTiltDegrees(entry, context.easedProgress(), rawProgress, isWallTorch);

        poseStack.pushPose();
        applyTorchTiltTransform(poseStack, state, isWallTorch, tiltDegrees);

        Minecraft.getInstance().getBlockRenderer().renderSingleBlock(
                state,
                poseStack,
                context.bufferSource(),
                context.packedLight(),
                context.packedOverlay()
        );
        poseStack.popPose();
    }

    private static void applyTorchTiltTransform(
            PoseStack poseStack,
            BlockState state,
            boolean isWallTorch,
            float tiltDegrees
    ) {
        if (isWallTorch && state.hasProperty(HorizontalDirectionalBlock.FACING)) {
            Direction facing = state.getValue(HorizontalDirectionalBlock.FACING);
            Direction opposite = facing.getOpposite();
            double pivotX = 0.5d + 0.25d * opposite.getStepX();
            double pivotY = 0.25d;
            double pivotZ = 0.5d + 0.25d * opposite.getStepZ();
            poseStack.translate(pivotX, pivotY, pivotZ);
            poseStack.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
            poseStack.mulPose(Axis.XP.rotationDegrees(tiltDegrees));
            poseStack.mulPose(Axis.YP.rotationDegrees(facing.toYRot()));
            poseStack.translate(-pivotX, -pivotY, -pivotZ);
            return;
        }

        // Standing torch: anchor at floor base (0.5, liftY, 0.5) with lift compensation so base never clips y < 0.
        if (state.hasProperty(HorizontalDirectionalBlock.FACING)) {
            Direction facing = state.getValue(HorizontalDirectionalBlock.FACING);
            float liftY = AnimationMath.computeTiltLiftCompensation(
                    1.0f / 16.0f, 1.0f / 16.0f, tiltDegrees, 0.0f, 1.0f
            );
            poseStack.translate(0.5d, liftY, 0.5d);
            poseStack.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
            poseStack.mulPose(Axis.XP.rotationDegrees(tiltDegrees));
            poseStack.mulPose(Axis.YP.rotationDegrees(facing.toYRot()));
            poseStack.translate(-0.5d, 0.0d, -0.5d);
        } else {
            float rotZ = tiltDegrees * 0.7f;
            float rotX = tiltDegrees * 0.35f;
            float liftY = AnimationMath.computeTiltLiftCompensation(
                    1.0f / 16.0f, 1.0f / 16.0f, rotX, rotZ, 1.0f
            );
            poseStack.translate(0.5d, liftY, 0.5d);
            poseStack.mulPose(Axis.ZP.rotationDegrees(rotZ));
            poseStack.mulPose(Axis.XP.rotationDegrees(rotX));
            poseStack.translate(-0.5d, 0.0d, -0.5d);
        }
    }
}
