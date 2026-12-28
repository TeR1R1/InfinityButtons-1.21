package net.larsmans.infinitybuttons.client.animation;

import com.mojang.blaze3d.vertex.PoseStack;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.client.BlockRenderLayerHelper;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Lightweight articulated client renderer for {@link AbstractSecretButton} and all 9 subclasses.
 * Applies a restrained micro-recessed inward slide along the facing axis during press and
 * smooth rebound upon 50-tick release, without distorting full-block dimensions.
 */
public final class SecretButtonArticulatedRenderer implements ArticulatedButtonRenderer {

    public static final float MAX_SLIDE_DISPLACEMENT = 1.5f / 16.0f;

    /**
     * Combines packed light at the secret button position with the exposed front face neighbor
     * ({@code pos.relative(FACING)}) using per-channel maximum of block and sky light so wall-embedded
     * secret buttons match surrounding wall brightness without darkening or flickering during slides.
     */
    public static int resolveExposedFaceLight(
            BlockAndTintGetter level,
            BlockPos pos,
            BlockState state,
            int selfPackedLight
    ) {
        if (!state.hasProperty(HorizontalDirectionalBlock.FACING)) {
            return selfPackedLight;
        }
        Direction exposedFace = state.getValue(HorizontalDirectionalBlock.FACING);
        int exposedNeighborLight = LevelRenderer.getLightColor(level, pos.relative(exposedFace));
        return combineExposedFaceLight(selfPackedLight, exposedNeighborLight);
    }

    public static int combineExposedFaceLight(int selfPackedLight, int exposedNeighborPackedLight) {
        return ClientButtonAnimationRenderer.mergePackedLightMax(selfPackedLight, exposedNeighborPackedLight);
    }

    @Override
    public boolean supports(BlockState state) {
        return state.getBlock() instanceof AbstractSecretButton;
    }

    @Override
    @Nullable
    public BlockRenderLayerHelper.RenderLayer resolveRenderLayer(BlockState state) {
        return BlockRenderLayerHelper.classify(state.getBlock());
    }

    /**
     * Computes the inward slide displacement in block units for {@code SECRET_SLIDE} transitions.
     * Settles cleanly to {@code 0} at animation completion so the sliding pose blends seamlessly
     * into the static pressed or unpressed block model.
     */
    public static float computeSlideDisplacement(
            ClientButtonAnimationManager.AnimationEntry entry,
            float easedProgress
    ) {
        if (entry.kind() != ClientButtonAnimationManager.AnimationKind.SECRET_SLIDE) {
            return 0.0f;
        }
        float remaining = 1.0f - easedProgress;
        float directionSign = entry.targetValue() >= entry.startValue() ? -1.0f : 1.0f;
        return directionSign * MAX_SLIDE_DISPLACEMENT * remaining;
    }

    @Override
    public void render(ArticulatedRenderContext context) {
        PoseStack poseStack = context.poseStack();
        BlockState state = context.state();
        float displacement = computeSlideDisplacement(context.entry(), context.easedProgress());
        Direction inwardDir = state.hasProperty(HorizontalDirectionalBlock.FACING)
                ? state.getValue(HorizontalDirectionalBlock.FACING).getOpposite()
                : Direction.NORTH;

        poseStack.pushPose();
        poseStack.translate(
                inwardDir.getStepX() * displacement,
                0.0d,
                inwardDir.getStepZ() * displacement
        );

        ClientButtonAnimationRenderer.renderAnimatedBlockState(context);
        poseStack.popPose();
    }
}
