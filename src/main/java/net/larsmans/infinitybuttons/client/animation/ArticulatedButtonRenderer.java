package net.larsmans.infinitybuttons.client.animation;

import com.mojang.blaze3d.vertex.PoseStack;
import net.larsmans.infinitybuttons.client.BlockRenderLayerHelper;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;

/**
 * Pluggable client-side rendering abstraction for multi-part articulated interactive blocks
 * (such as {@code SafeEmergencyButton} protective cover hinges and {@code LanternButton} hanging swings)
 * without requiring a {@code BlockEntity}.
 */
public interface ArticulatedButtonRenderer {

    record ArticulatedRenderContext(
            ClientLevel level,
            BlockPos pos,
            BlockState state,
            ClientButtonAnimationManager.AnimationEntry entry,
            float interpolatedValue,
            float easedProgress,
            float partialTick,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            int packedLight,
            int packedOverlay,
            RenderType renderType
    ) {
    }

    /**
     * Returns {@code true} if this renderer handles articulated animation for the given block state.
     */
    boolean supports(BlockState state);

    /**
     * Resolves the {@link BlockRenderLayerHelper.RenderLayer} classification for the block state so articulated
     * rendering remains consistent with {@code TRANSLUCENT} and {@code CUTOUT} block render layer assignments.
     */
    @Nullable
    default BlockRenderLayerHelper.RenderLayer resolveRenderLayer(BlockState state) {
        return BlockRenderLayerHelper.classify(state.getBlock());
    }

    /**
     * Returns {@code true} if this renderer participates in the given world {@link ClientButtonAnimationRenderer.RenderPass}.
     * Single-pass renderers default to matching their {@link #resolveRenderLayer(BlockState)} classification.
     */
    default boolean supportsRenderPass(BlockState state, ClientButtonAnimationRenderer.RenderPass pass) {
        return ClientButtonAnimationRenderer.matchesRenderPass(resolveRenderLayer(state), pass);
    }

    /**
     * Collects the block-atlas {@link RenderType}s actually written by {@link #render(ArticulatedRenderContext)}
     * in desired flush order so multi-material articulated renderers flush opaque geometry before translucent overlays.
     */
    default void collectUsedRenderTypes(
            BlockState state,
            RenderType resolvedBlockRenderType,
            Collection<RenderType> target
    ) {
        target.add(ClientButtonAnimationRenderer.resolveBlockSheetRenderType(resolvedBlockRenderType));
    }

    /**
     * Collects the block-atlas {@link RenderType}s written during the specified
     * {@link ClientButtonAnimationRenderer.RenderPass}. Single-pass renderers default to
     * {@link #collectUsedRenderTypes(BlockState, RenderType, Collection)}.
     */
    default void collectUsedRenderTypesForPass(
            BlockState state,
            RenderType resolvedBlockRenderType,
            ClientButtonAnimationRenderer.RenderPass pass,
            Collection<RenderType> target
    ) {
        collectUsedRenderTypes(state, resolvedBlockRenderType, target);
    }

    /**
     * Renders the articulated animated block parts for the specified {@link ClientButtonAnimationRenderer.RenderPass}
     * and records any {@link RenderType}s actually written into {@code writtenTypes}.
     */
    default void renderForPass(
            ArticulatedRenderContext context,
            ClientButtonAnimationRenderer.RenderPass pass,
            Collection<RenderType> writtenTypes
    ) {
        render(context);
        collectUsedRenderTypesForPass(context.state(), context.renderType(), pass, writtenTypes);
    }

    /**
     * Renders the articulated animated block parts using the provided frame context.
     */
    void render(ArticulatedRenderContext context);
}
