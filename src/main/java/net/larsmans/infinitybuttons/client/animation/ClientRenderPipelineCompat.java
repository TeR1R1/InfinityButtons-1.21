package net.larsmans.infinitybuttons.client.animation;

import net.larsmans.infinitybuttons.platform.IBServices;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Predicate;

/**
 * Client-only render pipeline compatibility detector and {@link StaticBlockHidingBackend} registry.
 *
 * <p>Detects chunk-compiler-replacing mods ({@code sodium}, {@code embeddium}, {@code rubidium})
 * purely via {@link IBServices#PLATFORM} without compile-time hard dependencies, selects a safe
 * degraded backend when vanilla {@code SectionCompiler} is bypassed, and exposes an SPI hook for
 * future native Sodium/Embeddium integration modules.
 */
public final class ClientRenderPipelineCompat {

    public static final String SODIUM_MOD_ID = "sodium";
    public static final String EMBEDDIUM_MOD_ID = "embeddium";
    public static final String RUBIDIUM_MOD_ID = "rubidium";
    public static final String IRIS_MOD_ID = "iris";
    public static final String OCULUS_MOD_ID = "oculus";

    public static final List<String> CUSTOM_SECTION_COMPILER_MOD_IDS = List.of(
            SODIUM_MOD_ID,
            EMBEDDIUM_MOD_ID,
            RUBIDIUM_MOD_ID
    );

    public static final String VANILLA_BACKEND_ID = "vanilla-section-compiler";
    public static final String DEGRADED_BACKEND_ID = "degraded-no-static-hiding";

    private static final Logger LOGGER = LoggerFactory.getLogger(ClientRenderPipelineCompat.class);

    @FunctionalInterface
    interface SectionDirtyDispatcher {
        boolean dispatch(String dimensionId, BlockPos pos);
    }

    private static volatile @Nullable StaticBlockHidingBackend registeredCustomBackend;
    private static volatile @Nullable StaticBlockHidingBackend defaultBackend;

    private ClientRenderPipelineCompat() {
    }

    public static boolean hasCustomSectionCompilerMod() {
        return hasCustomSectionCompilerMod(IBServices.PLATFORM::isModLoaded);
    }

    public static boolean hasCustomSectionCompilerMod(Predicate<String> modLoadedPredicate) {
        return detectCustomSectionCompilerModId(modLoadedPredicate) != null;
    }

    @Nullable
    public static String detectCustomSectionCompilerModId() {
        return detectCustomSectionCompilerModId(IBServices.PLATFORM::isModLoaded);
    }

    @Nullable
    public static String detectCustomSectionCompilerModId(Predicate<String> modLoadedPredicate) {
        Objects.requireNonNull(modLoadedPredicate, "modLoadedPredicate");
        for (String modId : CUSTOM_SECTION_COMPILER_MOD_IDS) {
            if (modLoadedPredicate.test(modId)) {
                return modId;
            }
        }
        return null;
    }

    public static boolean isShaderModLoaded() {
        return isShaderModLoaded(IBServices.PLATFORM::isModLoaded);
    }

    public static boolean isShaderModLoaded(Predicate<String> modLoadedPredicate) {
        Objects.requireNonNull(modLoadedPredicate, "modLoadedPredicate");
        return modLoadedPredicate.test(IRIS_MOD_ID) || modLoadedPredicate.test(OCULUS_MOD_ID);
    }

    /**
     * Registers a custom {@link StaticBlockHidingBackend} implementation (for example from a future
     * Sodium or Embeddium compatibility plugin), taking precedence over the auto-detected default.
     */
    public static void registerStaticBlockHidingBackend(StaticBlockHidingBackend backend) {
        registeredCustomBackend = Objects.requireNonNull(backend, "backend");
    }

    public static void clearRegisteredCustomBackend() {
        registeredCustomBackend = null;
    }

    public static StaticBlockHidingBackend getActiveBackend() {
        StaticBlockHidingBackend custom = registeredCustomBackend;
        if (custom != null) {
            return custom;
        }
        StaticBlockHidingBackend resolved = defaultBackend;
        if (resolved == null) {
            resolved = createDefaultBackend(IBServices.PLATFORM::isModLoaded);
            defaultBackend = resolved;
        }
        return resolved;
    }

    public static boolean isStaticBlockHidingSupported() {
        return getActiveBackend().supportsStaticBlockHiding();
    }

    public static void onVanillaSectionCompilerHookObserved() {
        getActiveBackend().onVanillaSectionCompilerHookObserved();
    }

    public static void onPendingHideExpiredWithoutConfirmation() {
        getActiveBackend().onPendingHideExpiredWithoutConfirmation();
    }

    public static StaticBlockHidingBackend createDefaultBackend(Predicate<String> modLoadedPredicate) {
        return createDefaultBackend(modLoadedPredicate, ClientButtonAnimationRenderer::scheduleVanillaSetBlocksDirty);
    }

    static StaticBlockHidingBackend createDefaultBackend(
            Predicate<String> modLoadedPredicate,
            SectionDirtyDispatcher dirtyDispatcher
    ) {
        String detectedMod = detectCustomSectionCompilerModId(modLoadedPredicate);
        if (detectedMod != null) {
            LOGGER.info(
                    "Detected custom chunk section compiler mod '{}'; enabling degraded static-hiding backend "
                            + "(skipping zero-BlockEntity button chunk rebuilds while keeping emergency alarm pulses).",
                    detectedMod
            );
            return new DegradedStaticBlockHidingBackend(detectedMod);
        }
        return new VanillaSectionCompilerBackend(dirtyDispatcher);
    }

    static void setDefaultBackendForTesting(@Nullable StaticBlockHidingBackend backend) {
        defaultBackend = backend;
    }

    static void resetForTesting() {
        registeredCustomBackend = null;
        defaultBackend = null;
    }

    /**
     * Default backend using vanilla {@code SectionCompilerAnimationMixin} + {@code setBlocksDirty}.
     * Tracks whether the optional mixin hook has executed at runtime and automatically falls back
     * to degraded mode if a {@code PENDING_HIDE} entry expires without ever observing the mixin.
     */
    public static final class VanillaSectionCompilerBackend implements StaticBlockHidingBackend {

        private final SectionDirtyDispatcher dirtyDispatcher;
        private volatile boolean mixinHookObserved;
        private volatile boolean runtimeFallbackActive;
        private final AtomicBoolean fallbackLogged = new AtomicBoolean(false);

        public VanillaSectionCompilerBackend() {
            this(ClientButtonAnimationRenderer::scheduleVanillaSetBlocksDirty);
        }

        VanillaSectionCompilerBackend(SectionDirtyDispatcher dirtyDispatcher) {
            this.dirtyDispatcher = Objects.requireNonNull(dirtyDispatcher, "dirtyDispatcher");
        }

        @Override
        public String id() {
            return VANILLA_BACKEND_ID;
        }

        @Override
        public boolean supportsStaticBlockHiding() {
            return !this.runtimeFallbackActive;
        }

        public boolean isMixinHookObserved() {
            return this.mixinHookObserved;
        }

        public boolean isRuntimeFallbackActive() {
            return this.runtimeFallbackActive;
        }

        @Override
        public boolean requestBlockVisibilityUpdate(String dimensionId, BlockPos pos, boolean hidden) {
            if (!supportsStaticBlockHiding()) {
                return false;
            }
            return this.dirtyDispatcher.dispatch(dimensionId, pos);
        }

        @Override
        public boolean shouldHideInVanillaSectionCompiler(
                @Nullable BlockAndTintGetter level,
                @Nullable SectionPos sectionPos,
                @Nullable BlockPos pos,
                @Nullable BlockState state
        ) {
            return supportsStaticBlockHiding();
        }

        @Override
        public void onVanillaSectionCompilerHookObserved() {
            if (!this.mixinHookObserved) {
                this.mixinHookObserved = true;
            }
            if (this.runtimeFallbackActive) {
                this.runtimeFallbackActive = false;
            }
        }

        @Override
        public void onPendingHideExpiredWithoutConfirmation() {
            if (!this.mixinHookObserved) {
                this.runtimeFallbackActive = true;
                if (this.fallbackLogged.compareAndSet(false, true)) {
                    LOGGER.info(
                            "SectionCompilerAnimationMixin was not observed during chunk compilation; "
                                    + "automatically falling back to degraded static-hiding mode to avoid wasted chunk rebuilds."
                    );
                }
            }
        }
    }

    /**
     * Safe no-op degraded backend used when Sodium, Embeddium, or Rubidium replaces vanilla
     * {@code SectionCompiler}. Prevents zombie {@code PENDING_HIDE} entries and wasted
     * {@code setBlocksDirty} rebuilds while keeping emergency alarm pulses functional.
     */
    public static final class DegradedStaticBlockHidingBackend implements StaticBlockHidingBackend {

        private final String reason;

        public DegradedStaticBlockHidingBackend(String reason) {
            this.reason = Objects.requireNonNull(reason, "reason");
        }

        @Override
        public String id() {
            return DEGRADED_BACKEND_ID + ":" + this.reason;
        }

        public String reason() {
            return this.reason;
        }

        @Override
        public boolean supportsStaticBlockHiding() {
            return false;
        }

        @Override
        public boolean requestBlockVisibilityUpdate(String dimensionId, BlockPos pos, boolean hidden) {
            return false;
        }
    }
}
