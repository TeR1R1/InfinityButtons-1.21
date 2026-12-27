package net.larsmans.infinitybuttons.client.animation;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Pure client-side animation state registry indexed by dimension and {@link BlockPos}.
 * Allocates transient entries only during active state transitions so idle blocks incur zero memory or frame cost.
 */
public final class ClientButtonAnimationManager {

    public static final int DEFAULT_MAX_ENTRIES_PER_DIMENSION = 256;
    public static final long DEFAULT_MAX_TIMEOUT_TICKS = 200L;

    public static final ClientButtonAnimationManager INSTANCE = new ClientButtonAnimationManager();

    /**
     * Listener notified whenever a block position transitions between static chunk rendering
     * and active dynamic animation so the client can mark the affected chunk section dirty.
     */
    @FunctionalInterface
    public interface AnimationLifecycleListener {
        void onAnimationStateChanged(String dimensionId, BlockPos pos, boolean active);
    }

    public enum AnimationKind {
        PRESS,
        COVER_HINGE,
        LANTERN_SWING,
        TORCH_TILT,
        SECRET_SLIDE,
        TROPHY_SPRING,
        PROP_BOUNCE
    }

    public record AnimationEntry(
            String dimensionId,
            BlockPos pos,
            AnimationKind kind,
            String fromStateTag,
            String toStateTag,
            float startValue,
            float targetValue,
            long startTick,
            int durationTicks,
            long lastUpdatedTick,
            EasingCurves.EasingType easingType
    ) {
        public AnimationEntry {
            dimensionId = Objects.requireNonNull(dimensionId, "dimensionId");
            pos = Objects.requireNonNull(pos, "pos").immutable();
            kind = Objects.requireNonNull(kind, "kind");
            fromStateTag = fromStateTag != null ? fromStateTag : "";
            toStateTag = toStateTag != null ? toStateTag : "";
            durationTicks = Math.max(1, durationTicks);
            easingType = easingType != null ? easingType : EasingCurves.EasingType.EASE_OUT_CUBIC;
        }

        public float rawProgress(long currentTick, float partialTick) {
            float clampedPartial = EasingCurves.clamp01(partialTick);
            float elapsed = (float) (currentTick - this.startTick) + clampedPartial;
            return EasingCurves.clamp01(elapsed / (float) this.durationTicks);
        }

        public float easedProgress(long currentTick, float partialTick) {
            return this.easingType.evaluate(rawProgress(currentTick, partialTick));
        }

        public float interpolatedValue(long currentTick, float partialTick) {
            float eased = easedProgress(currentTick, partialTick);
            return this.startValue + (this.targetValue - this.startValue) * eased;
        }

        public boolean isCompleted(long currentTick) {
            return currentTick - this.startTick >= this.durationTicks;
        }

        public boolean isTimedOut(long currentTick, long maxTimeoutTicks) {
            return currentTick < this.startTick || (currentTick - this.lastUpdatedTick) >= maxTimeoutTicks;
        }
    }

    private final ClientDimensionEntryRegistry<AnimationEntry> registry;
    private final Map<AnimationLifecycleListener, ClientDimensionEntryRegistry.EntryLifecycleListener> listenerAdapters =
            new ConcurrentHashMap<>();

    public ClientButtonAnimationManager() {
        this(DEFAULT_MAX_ENTRIES_PER_DIMENSION, DEFAULT_MAX_TIMEOUT_TICKS);
    }

    public ClientButtonAnimationManager(int maxEntriesPerDimension, long maxTimeoutTicks) {
        this.registry = new ClientDimensionEntryRegistry<>(
                maxEntriesPerDimension,
                maxTimeoutTicks,
                (entry, currentTick, timeoutTicks) ->
                        entry.isCompleted(currentTick) || entry.isTimedOut(currentTick, timeoutTicks)
        );
    }

    public void addLifecycleListener(AnimationLifecycleListener listener) {
        Objects.requireNonNull(listener, "listener");
        ClientDimensionEntryRegistry.EntryLifecycleListener adapter = listener::onAnimationStateChanged;
        if (this.listenerAdapters.putIfAbsent(listener, adapter) == null) {
            this.registry.addLifecycleListener(adapter);
        }
    }

    public void removeLifecycleListener(AnimationLifecycleListener listener) {
        if (listener == null) {
            return;
        }
        ClientDimensionEntryRegistry.EntryLifecycleListener adapter = this.listenerAdapters.remove(listener);
        if (adapter != null) {
            this.registry.removeLifecycleListener(adapter);
        }
    }

    public boolean hasAnyActiveAnimations() {
        return this.registry.hasAnyActiveEntries();
    }

    public static String dimensionKey(@Nullable ResourceKey<Level> dimension) {
        return ClientDimensionEntryRegistry.dimensionKey(dimension);
    }

    public AnimationEntry startOrUpdate(
            ResourceKey<Level> dimension,
            BlockPos pos,
            AnimationKind kind,
            String fromStateTag,
            String toStateTag,
            float defaultStartValue,
            float targetValue,
            long currentTick,
            int durationTicks,
            EasingCurves.EasingType easingType
    ) {
        return startOrUpdate(
                dimensionKey(dimension),
                pos,
                kind,
                fromStateTag,
                toStateTag,
                defaultStartValue,
                targetValue,
                currentTick,
                durationTicks,
                easingType
        );
    }

    public AnimationEntry startOrUpdate(
            String dimensionId,
            BlockPos pos,
            AnimationKind kind,
            String fromStateTag,
            String toStateTag,
            float defaultStartValue,
            float targetValue,
            long currentTick,
            int durationTicks,
            EasingCurves.EasingType easingType
    ) {
        return this.registry.upsert(dimensionId, pos, (immutablePos, existing) -> {
            float resolvedStartValue = defaultStartValue;
            if (existing != null
                    && existing.kind() == kind
                    && !existing.isTimedOut(currentTick, this.registry.getMaxTimeoutTicks())) {
                resolvedStartValue = existing.interpolatedValue(currentTick, 0.0f);
            }
            return new AnimationEntry(
                    dimensionId,
                    immutablePos,
                    kind,
                    fromStateTag,
                    toStateTag,
                    resolvedStartValue,
                    targetValue,
                    currentTick,
                    durationTicks,
                    currentTick,
                    easingType
            );
        });
    }

    @Nullable
    public AnimationEntry get(ResourceKey<Level> dimension, BlockPos pos) {
        return this.registry.get(dimension, pos);
    }

    @Nullable
    public AnimationEntry get(String dimensionId, BlockPos pos) {
        return this.registry.get(dimensionId, pos);
    }

    public boolean isAnimating(@Nullable ResourceKey<Level> dimension, @Nullable BlockPos pos) {
        return this.registry.contains(dimension, pos);
    }

    public boolean isAnimating(@Nullable String dimensionId, @Nullable BlockPos pos) {
        return this.registry.contains(dimensionId, pos);
    }

    public boolean hasActiveAnimationAt(@Nullable ResourceKey<Level> dimension, @Nullable BlockPos pos) {
        return isAnimating(dimension, pos);
    }

    public boolean hasActiveAnimationAt(@Nullable String dimensionId, @Nullable BlockPos pos) {
        return isAnimating(dimensionId, pos);
    }

    public boolean hasActiveAnimations(ResourceKey<Level> dimension) {
        return this.registry.hasActiveEntries(dimension);
    }

    public boolean hasActiveAnimations(String dimensionId) {
        return this.registry.hasActiveEntries(dimensionId);
    }

    public int activeCount() {
        return this.registry.activeCount();
    }

    public int activeCount(String dimensionId) {
        return this.registry.activeCount(dimensionId);
    }

    public Collection<AnimationEntry> snapshotEntries(ResourceKey<Level> dimension) {
        return this.registry.snapshotEntries(dimension);
    }

    public Collection<AnimationEntry> snapshotEntries(String dimensionId) {
        return this.registry.snapshotEntries(dimensionId);
    }

    /**
     * Synchronizes the currently active client dimension, clearing any residual animation entries from the
     * previous dimension when switching dimensions or when leaving a world ({@code currentDimension == null}).
     */
    public void onActiveDimensionObserved(@Nullable ResourceKey<Level> currentDimension) {
        this.registry.onActiveDimensionObserved(currentDimension);
    }

    public void onActiveDimensionObserved(@Nullable String currentDimensionId) {
        this.registry.onActiveDimensionObserved(currentDimensionId);
    }

    /**
     * Advances animation lifecycle for the currently active client dimension, automatically cleaning up
     * any previous dimension's entries on dimension transitions or when {@code currentDimension} becomes {@code null}.
     */
    public void tickActiveDimension(@Nullable ResourceKey<Level> currentDimension, long currentTick) {
        this.registry.tickActiveDimension(currentDimension, currentTick);
    }

    public void tickActiveDimension(@Nullable String currentDimensionId, long currentTick) {
        this.registry.tickActiveDimension(currentDimensionId, currentTick);
    }

    @Nullable
    public String getLastActiveDimensionId() {
        return this.registry.getLastActiveDimensionId();
    }

    /**
     * Advances animation lifecycle for the given dimension and automatically dequeues finished or timed-out entries.
     */
    public void tick(ResourceKey<Level> dimension, long currentTick) {
        this.registry.tick(dimension, currentTick);
    }

    public void tick(String dimensionId, long currentTick) {
        this.registry.tick(dimensionId, currentTick);
    }

    public void onBlockRemoved(ResourceKey<Level> dimension, BlockPos pos) {
        this.registry.onBlockRemoved(dimension, pos);
    }

    public void onBlockRemoved(String dimensionId, BlockPos pos) {
        this.registry.onBlockRemoved(dimensionId, pos);
    }

    public void onChunkUnload(ResourceKey<Level> dimension, int chunkX, int chunkZ) {
        this.registry.onChunkUnload(dimension, chunkX, chunkZ);
    }

    public void onChunkUnload(String dimensionId, int chunkX, int chunkZ) {
        this.registry.onChunkUnload(dimensionId, chunkX, chunkZ);
    }

    public void clearDimension(ResourceKey<Level> dimension) {
        this.registry.clearDimension(dimension);
    }

    public void clearDimension(String dimensionId) {
        this.registry.clearDimension(dimensionId);
    }

    public void clearAll() {
        this.registry.clearAll();
    }

    public int getMaxEntriesPerDimension() {
        return this.registry.getMaxEntriesPerDimension();
    }

    public long getMaxTimeoutTicks() {
        return this.registry.getMaxTimeoutTicks();
    }
}
