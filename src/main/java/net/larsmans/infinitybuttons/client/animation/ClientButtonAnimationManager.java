package net.larsmans.infinitybuttons.client.animation;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Pure client-side animation state registry indexed by dimension and {@link BlockPos}.
 * Allocates transient entries only during active state transitions so idle blocks incur zero memory or frame cost.
 */
public final class ClientButtonAnimationManager {

    public static final int DEFAULT_MAX_ENTRIES_PER_DIMENSION = 256;
    public static final long DEFAULT_MAX_TIMEOUT_TICKS = 200L;
    public static final long DEFAULT_RESTORE_TIMEOUT_TICKS = 10L;

    public static final ClientButtonAnimationManager INSTANCE = new ClientButtonAnimationManager();

    /**
     * Deterministic chunk-mesh synchronization state for a tracked button coordinate.
     * Guarantees absolute mutual exclusion between the static chunk mesh and the dynamic
     * {@link ClientButtonAnimationRenderer} overlay with zero start-of-animation ghosting,
     * zero end-of-animation flicker, and automatic zero-ghosting degradation under Sodium/Embeddium.
     */
    public enum ChunkSyncState {
        /** Animation registered; waiting for SectionCompiler to skip baking the static block. */
        PENDING_HIDE,
        /** SectionCompiler confirmed skipping the static block; dynamic renderer owns this coordinate. */
        HIDDEN_IN_CHUNK,
        /** Animation finished; dynamic renderer holds settled rest pose until SectionCompiler re-bakes static block. */
        PENDING_RESTORE
    }

    private record ChunkSyncRecord(ChunkSyncState state, long restoreStartTick) {
    }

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
    private final long restoreTimeoutTicks;
    private final Map<String, Map<BlockPos, ChunkSyncRecord>> chunkSyncStates = new ConcurrentHashMap<>();
    private final Set<String> restoreNotifiedKeys = ConcurrentHashMap.newKeySet();
    private final Map<AnimationLifecycleListener, ClientDimensionEntryRegistry.EntryLifecycleListener> listenerAdapters =
            new ConcurrentHashMap<>();
    private volatile @Nullable Runnable pendingHideExpiredListener;

    public ClientButtonAnimationManager() {
        this(DEFAULT_MAX_ENTRIES_PER_DIMENSION, DEFAULT_MAX_TIMEOUT_TICKS, DEFAULT_RESTORE_TIMEOUT_TICKS);
    }

    public ClientButtonAnimationManager(int maxEntriesPerDimension, long maxTimeoutTicks) {
        this(maxEntriesPerDimension, maxTimeoutTicks, DEFAULT_RESTORE_TIMEOUT_TICKS);
    }

    public ClientButtonAnimationManager(int maxEntriesPerDimension, long maxTimeoutTicks, long restoreTimeoutTicks) {
        this.restoreTimeoutTicks = Math.max(1L, restoreTimeoutTicks);
        this.registry = new ClientDimensionEntryRegistry<>(
                maxEntriesPerDimension,
                maxTimeoutTicks,
                this::shouldExpireEntry
        );
        this.registry.addLifecycleListener((dimensionId, pos, active) -> {
            if (!active) {
                removeSyncRecord(dimensionId, pos);
            }
        });
    }

    public void setPendingHideExpiredListener(@Nullable Runnable listener) {
        this.pendingHideExpiredListener = listener;
    }

    private static String syncKey(String dimensionId, BlockPos pos) {
        return dimensionId + "|" + pos.asLong();
    }

    private boolean shouldExpireEntry(AnimationEntry entry, long currentTick, long timeoutTicks) {
        boolean timedOut = entry.isTimedOut(currentTick, timeoutTicks);
        boolean completed = entry.isCompleted(currentTick);
        if (!completed && !timedOut) {
            return false;
        }
        ChunkSyncRecord record = getSyncRecord(entry.dimensionId(), entry.pos());
        if (record == null || record.state() == ChunkSyncState.PENDING_HIDE) {
            if (record != null && record.state() == ChunkSyncState.PENDING_HIDE) {
                Runnable listener = this.pendingHideExpiredListener;
                if (listener != null) {
                    listener.run();
                }
            }
            return true;
        }
        if (record.state() == ChunkSyncState.HIDDEN_IN_CHUNK) {
            setSyncRecord(entry.dimensionId(), entry.pos(), new ChunkSyncRecord(ChunkSyncState.PENDING_RESTORE, currentTick));
            this.restoreNotifiedKeys.add(syncKey(entry.dimensionId(), entry.pos()));
            notifyListenersDeactivated(entry.dimensionId(), entry.pos());
            return false;
        }
        // PENDING_RESTORE: evict cleanly on timeout (deactivation was already notified on entering PENDING_RESTORE)
        return currentTick < record.restoreStartTick()
                || (currentTick - record.restoreStartTick()) >= this.restoreTimeoutTicks;
    }

    private void notifyListenersDeactivated(String dimensionId, BlockPos pos) {
        for (AnimationLifecycleListener listener : this.listenerAdapters.keySet()) {
            listener.onAnimationStateChanged(dimensionId, pos, false);
        }
    }

    @Nullable
    private ChunkSyncRecord getSyncRecord(String dimensionId, BlockPos pos) {
        Map<BlockPos, ChunkSyncRecord> dimMap = this.chunkSyncStates.get(dimensionId);
        return dimMap == null ? null : dimMap.get(pos);
    }

    private void setSyncRecord(String dimensionId, BlockPos pos, ChunkSyncRecord record) {
        this.chunkSyncStates
                .computeIfAbsent(dimensionId, ignored -> new ConcurrentHashMap<>())
                .put(pos.immutable(), record);
    }

    private void removeSyncRecord(String dimensionId, BlockPos pos) {
        Map<BlockPos, ChunkSyncRecord> dimMap = this.chunkSyncStates.get(dimensionId);
        if (dimMap != null) {
            dimMap.remove(pos);
            if (dimMap.isEmpty()) {
                this.chunkSyncStates.remove(dimensionId, dimMap);
            }
        }
    }

    public void addLifecycleListener(AnimationLifecycleListener listener) {
        Objects.requireNonNull(listener, "listener");
        ClientDimensionEntryRegistry.EntryLifecycleListener adapter = (dimensionId, pos, active) -> {
            if (!active && this.restoreNotifiedKeys.contains(syncKey(dimensionId, pos))) {
                return;
            }
            listener.onAnimationStateChanged(dimensionId, pos, active);
        };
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

    /**
     * Called by {@code SectionCompilerAnimationMixin} while baking a chunk section.
     * Atomically transitions {@link ChunkSyncState#PENDING_HIDE} to {@link ChunkSyncState#HIDDEN_IN_CHUNK}
     * (returning {@code true} to skip static baking) and confirms {@link ChunkSyncState#PENDING_RESTORE}
     * (removing the entry and returning {@code false} so the static block is re-baked).
     */
    public boolean onSectionCompilerCheck(@Nullable ResourceKey<Level> dimension, @Nullable BlockPos pos) {
        if (dimension == null || pos == null) {
            return false;
        }
        return onSectionCompilerCheck(dimensionKey(dimension), pos);
    }

    public boolean onSectionCompilerCheck(@Nullable String dimensionId, @Nullable BlockPos pos) {
        if (dimensionId == null || pos == null || !this.registry.contains(dimensionId, pos)) {
            return false;
        }
        BlockPos immutablePos = pos.immutable();
        Map<BlockPos, ChunkSyncRecord> dimMap = this.chunkSyncStates.get(dimensionId);
        if (dimMap == null) {
            return false;
        }
        ChunkSyncRecord current = dimMap.get(immutablePos);
        if (current == null) {
            return false;
        }
        if (current.state() == ChunkSyncState.PENDING_HIDE) {
            dimMap.put(immutablePos, new ChunkSyncRecord(ChunkSyncState.HIDDEN_IN_CHUNK, -1L));
            return true;
        }
        if (current.state() == ChunkSyncState.HIDDEN_IN_CHUNK) {
            return true;
        }
        // PENDING_RESTORE: allow SectionCompiler to re-bake static block and remove entry without re-dirtying
        this.registry.onBlockRemoved(dimensionId, immutablePos);
        this.restoreNotifiedKeys.remove(syncKey(dimensionId, immutablePos));
        return false;
    }

    /**
     * Returns {@code true} only when the static chunk mesh is confirmed to have skipped baking
     * this coordinate ({@link ChunkSyncState#HIDDEN_IN_CHUNK} or {@link ChunkSyncState#PENDING_RESTORE}),
     * guaranteeing zero dual-model ghosting on animation start and under Sodium/Embeddium.
     */
    public boolean shouldRenderDynamicModel(@Nullable ResourceKey<Level> dimension, @Nullable BlockPos pos) {
        if (dimension == null || pos == null) {
            return false;
        }
        return shouldRenderDynamicModel(dimensionKey(dimension), pos);
    }

    public boolean shouldRenderDynamicModel(@Nullable String dimensionId, @Nullable BlockPos pos) {
        if (dimensionId == null || pos == null) {
            return false;
        }
        ChunkSyncRecord record = getSyncRecord(dimensionId, pos);
        return record != null
                && (record.state() == ChunkSyncState.HIDDEN_IN_CHUNK
                || record.state() == ChunkSyncState.PENDING_RESTORE);
    }

    @Nullable
    public ChunkSyncState getChunkSyncState(@Nullable ResourceKey<Level> dimension, @Nullable BlockPos pos) {
        if (dimension == null || pos == null) {
            return null;
        }
        return getChunkSyncState(dimensionKey(dimension), pos);
    }

    @Nullable
    public ChunkSyncState getChunkSyncState(@Nullable String dimensionId, @Nullable BlockPos pos) {
        if (dimensionId == null || pos == null) {
            return null;
        }
        ChunkSyncRecord record = getSyncRecord(dimensionId, pos);
        return record == null ? null : record.state();
    }

    public boolean isPendingRestore(@Nullable ResourceKey<Level> dimension, @Nullable BlockPos pos) {
        return getChunkSyncState(dimension, pos) == ChunkSyncState.PENDING_RESTORE;
    }

    public boolean isPendingRestore(@Nullable String dimensionId, @Nullable BlockPos pos) {
        return getChunkSyncState(dimensionId, pos) == ChunkSyncState.PENDING_RESTORE;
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
        BlockPos immutablePos = Objects.requireNonNull(pos, "pos").immutable();
        this.restoreNotifiedKeys.remove(syncKey(dimensionId, immutablePos));
        ChunkSyncRecord existingSync = getSyncRecord(dimensionId, immutablePos);
        ChunkSyncState nextSyncState = (existingSync != null
                && (existingSync.state() == ChunkSyncState.HIDDEN_IN_CHUNK
                || existingSync.state() == ChunkSyncState.PENDING_RESTORE))
                ? ChunkSyncState.HIDDEN_IN_CHUNK
                : ChunkSyncState.PENDING_HIDE;
        setSyncRecord(dimensionId, immutablePos, new ChunkSyncRecord(nextSyncState, -1L));

        return this.registry.upsert(dimensionId, immutablePos, (keyPos, existing) -> {
            float resolvedStartValue = defaultStartValue;
            if (existing != null
                    && existing.kind() == kind
                    && !existing.isTimedOut(currentTick, this.registry.getMaxTimeoutTicks())) {
                resolvedStartValue = existing.interpolatedValue(currentTick, 0.0f);
            }
            return new AnimationEntry(
                    dimensionId,
                    keyPos,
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
        onActiveDimensionObserved(currentDimension == null ? null : dimensionKey(currentDimension));
    }

    public void onActiveDimensionObserved(@Nullable String currentDimensionId) {
        String previousDimensionId = this.registry.getLastActiveDimensionId();
        this.registry.onActiveDimensionObserved(currentDimensionId);
        if (previousDimensionId != null && !Objects.equals(previousDimensionId, currentDimensionId)) {
            clearDimensionSyncState(previousDimensionId);
        }
    }

    /**
     * Advances animation lifecycle for the currently active client dimension, automatically cleaning up
     * any previous dimension's entries on dimension transitions or when {@code currentDimension} becomes {@code null}.
     */
    public void tickActiveDimension(@Nullable ResourceKey<Level> currentDimension, long currentTick) {
        tickActiveDimension(currentDimension == null ? null : dimensionKey(currentDimension), currentTick);
    }

    public void tickActiveDimension(@Nullable String currentDimensionId, long currentTick) {
        onActiveDimensionObserved(currentDimensionId);
        if (currentDimensionId != null) {
            this.registry.tick(currentDimensionId, currentTick);
        }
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

    public void onChunkUnload(@Nullable ResourceKey<Level> dimension, int chunkX, int chunkZ) {
        onChunkUnload(dimensionKey(dimension), chunkX, chunkZ);
    }

    public void onChunkUnload(@Nullable String dimensionId, int chunkX, int chunkZ) {
        if (dimensionId == null) {
            return;
        }
        this.registry.onChunkUnload(dimensionId, chunkX, chunkZ);
        Map<BlockPos, ChunkSyncRecord> dimMap = this.chunkSyncStates.get(dimensionId);
        if (dimMap != null) {
            dimMap.keySet().removeIf(pos -> {
                if ((pos.getX() >> 4) == chunkX && (pos.getZ() >> 4) == chunkZ) {
                    this.restoreNotifiedKeys.remove(syncKey(dimensionId, pos));
                    return true;
                }
                return false;
            });
            if (dimMap.isEmpty()) {
                this.chunkSyncStates.remove(dimensionId, dimMap);
            }
        }
    }

    public void clearDimension(@Nullable ResourceKey<Level> dimension) {
        clearDimension(dimensionKey(dimension));
    }

    public void clearDimension(@Nullable String dimensionId) {
        if (dimensionId == null) {
            return;
        }
        this.registry.clearDimension(dimensionId);
        clearDimensionSyncState(dimensionId);
    }

    private void clearDimensionSyncState(@Nullable String dimensionId) {
        if (dimensionId == null) {
            return;
        }
        this.chunkSyncStates.remove(dimensionId);
        String prefix = dimensionId + "|";
        this.restoreNotifiedKeys.removeIf(key -> key.startsWith(prefix));
    }

    public void clearAll() {
        this.registry.clearAll();
        this.chunkSyncStates.clear();
        this.restoreNotifiedKeys.clear();
    }
}
