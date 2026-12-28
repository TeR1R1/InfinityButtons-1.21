package net.larsmans.infinitybuttons.client.animation;

import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

/**
 * Client-side SPI abstracting how static chunk-mesh models are hidden and restored while a
 * zero-{@code BlockEntity} button animation is active.
 *
 * <p>The default vanilla implementation coordinates with {@code SectionCompilerAnimationMixin}
 * and {@code LevelRenderer.setBlocksDirty}. When Sodium, Embeddium, or Rubidium replaces vanilla
 * {@code SectionCompiler}, a degraded no-op backend is selected automatically so pressing buttons
 * incurs zero wasted chunk rebuilds, while allowing future compatibility modules to register a
 * native Sodium/Embeddium backend via {@link ClientRenderPipelineCompat#registerStaticBlockHidingBackend}.
 */
public interface StaticBlockHidingBackend {

    /**
     * Stable identifier for diagnostics and logging (e.g. {@code "vanilla-section-compiler"}).
     */
    String id();

    /**
     * Returns {@code true} if this backend can suppress static chunk-mesh baking for animated
     * zero-{@code BlockEntity} buttons without dual-model ghosting.
     */
    boolean supportsStaticBlockHiding();

    /**
     * Requests a chunk section visibility update (such as {@code setBlocksDirty}) when an animated
     * block transitions between static chunk rendering and active dynamic rendering.
     *
     * @return {@code true} if an update was dispatched, or {@code false} if intentionally skipped
     */
    boolean requestBlockVisibilityUpdate(String dimensionId, BlockPos pos, boolean hidden);

    /**
     * Returns {@code true} if the vanilla {@code SectionCompiler} hook should suppress static model
     * baking for {@code state} at {@code pos} within {@code sectionPos}.
     */
    default boolean shouldHideInVanillaSectionCompiler(
            @Nullable BlockAndTintGetter level,
            @Nullable SectionPos sectionPos,
            @Nullable BlockPos pos,
            @Nullable BlockState state
    ) {
        return false;
    }

    /**
     * Called when {@code SectionCompilerAnimationMixin} executes at runtime, confirming that the
     * vanilla section compiler injection is active.
     */
    default void onVanillaSectionCompilerHookObserved() {
    }

    /**
     * Called when a {@link ClientButtonAnimationManager.ChunkSyncState#PENDING_HIDE} entry expires
     * without ever being confirmed by a chunk compiler, allowing runtime fallback if another mod
     * silently bypassed the optional {@code SectionCompiler} mixin.
     */
    default void onPendingHideExpiredWithoutConfirmation() {
    }
}
