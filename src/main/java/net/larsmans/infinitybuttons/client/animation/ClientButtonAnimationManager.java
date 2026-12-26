package net.larsmans.infinitybuttons.client.animation;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Pure client-side animation state registry indexed by dimension and {@link BlockPos}.
 * Allocates transient entries only during active state transitions so idle blocks incur zero memory or frame cost.
 */
public final class ClientButtonAnimationManager {

    public static final int DEFAULT_MAX_ENTRIES_PER_DIMENSION = 256;
    public static final long DEFAULT_MAX_TIMEOUT_TICKS = 200L;

    public static final ClientButtonAnimationManager INSTANCE = new ClientButtonAnimationManager();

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

    private final int maxEntriesPerDimension;
    private final long maxTimeoutTicks;
    private final Map<String, LinkedHashMap<BlockPos, AnimationEntry>> activeByDimension = new HashMap<>();
    @Nullable
    private String lastActiveDimensionId;

    public ClientButtonAnimationManager() {
        this(DEFAULT_MAX_ENTRIES_PER_DIMENSION, DEFAULT_MAX_TIMEOUT_TICKS);
    }

    public ClientButtonAnimationManager(int maxEntriesPerDimension, long maxTimeoutTicks) {
        this.maxEntriesPerDimension = Math.max(1, maxEntriesPerDimension);
        this.maxTimeoutTicks = Math.max(1L, maxTimeoutTicks);
    }

    public static String dimensionKey(@Nullable ResourceKey<Level> dimension) {
        return dimension == null ? "minecraft:overworld" : dimension.location().toString();
    }

    public synchronized AnimationEntry startOrUpdate(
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

    public synchronized AnimationEntry startOrUpdate(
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
        Objects.requireNonNull(dimensionId, "dimensionId");
        BlockPos immutablePos = Objects.requireNonNull(pos, "pos").immutable();
        LinkedHashMap<BlockPos, AnimationEntry> dimensionEntries =
                this.activeByDimension.computeIfAbsent(dimensionId, ignored -> new LinkedHashMap<>());

        float resolvedStartValue = defaultStartValue;
        AnimationEntry existing = dimensionEntries.remove(immutablePos);
        if (existing != null && existing.kind() == kind && !existing.isTimedOut(currentTick, this.maxTimeoutTicks)) {
            resolvedStartValue = existing.interpolatedValue(currentTick, 0.0f);
        }

        while (dimensionEntries.size() >= this.maxEntriesPerDimension) {
            Iterator<BlockPos> oldest = dimensionEntries.keySet().iterator();
            if (!oldest.hasNext()) {
                break;
            }
            oldest.next();
            oldest.remove();
        }

        AnimationEntry entry = new AnimationEntry(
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
        dimensionEntries.put(immutablePos, entry);
        return entry;
    }

    @Nullable
    public synchronized AnimationEntry get(ResourceKey<Level> dimension, BlockPos pos) {
        return get(dimensionKey(dimension), pos);
    }

    @Nullable
    public synchronized AnimationEntry get(String dimensionId, BlockPos pos) {
        LinkedHashMap<BlockPos, AnimationEntry> entries = this.activeByDimension.get(dimensionId);
        return entries == null ? null : entries.get(pos);
    }

    public synchronized boolean hasActiveAnimations(ResourceKey<Level> dimension) {
        return hasActiveAnimations(dimensionKey(dimension));
    }

    public synchronized boolean hasActiveAnimations(String dimensionId) {
        LinkedHashMap<BlockPos, AnimationEntry> entries = this.activeByDimension.get(dimensionId);
        return entries != null && !entries.isEmpty();
    }

    public synchronized int activeCount() {
        int total = 0;
        for (LinkedHashMap<BlockPos, AnimationEntry> entries : this.activeByDimension.values()) {
            total += entries.size();
        }
        return total;
    }

    public synchronized int activeCount(String dimensionId) {
        LinkedHashMap<BlockPos, AnimationEntry> entries = this.activeByDimension.get(dimensionId);
        return entries == null ? 0 : entries.size();
    }

    public synchronized Collection<AnimationEntry> snapshotEntries(ResourceKey<Level> dimension) {
        return snapshotEntries(dimensionKey(dimension));
    }

    public synchronized Collection<AnimationEntry> snapshotEntries(String dimensionId) {
        LinkedHashMap<BlockPos, AnimationEntry> entries = this.activeByDimension.get(dimensionId);
        if (entries == null || entries.isEmpty()) {
            return Collections.emptyList();
        }
        return List.copyOf(entries.values());
    }

    /**
     * Synchronizes the currently active client dimension, clearing any residual animation entries from the
     * previous dimension when switching dimensions or when leaving a world ({@code currentDimension == null}).
     */
    public synchronized void onActiveDimensionObserved(@Nullable ResourceKey<Level> currentDimension) {
        onActiveDimensionObserved(currentDimension == null ? null : dimensionKey(currentDimension));
    }

    public synchronized void onActiveDimensionObserved(@Nullable String currentDimensionId) {
        if (Objects.equals(this.lastActiveDimensionId, currentDimensionId)) {
            return;
        }
        if (this.lastActiveDimensionId != null) {
            clearDimension(this.lastActiveDimensionId);
        }
        this.lastActiveDimensionId = currentDimensionId;
    }

    /**
     * Advances animation lifecycle for the currently active client dimension, automatically cleaning up
     * any previous dimension's entries on dimension transitions or when {@code currentDimension} becomes {@code null}.
     */
    public synchronized void tickActiveDimension(@Nullable ResourceKey<Level> currentDimension, long currentTick) {
        tickActiveDimension(currentDimension == null ? null : dimensionKey(currentDimension), currentTick);
    }

    public synchronized void tickActiveDimension(@Nullable String currentDimensionId, long currentTick) {
        onActiveDimensionObserved(currentDimensionId);
        if (currentDimensionId != null) {
            tick(currentDimensionId, currentTick);
        }
    }

    @Nullable
    public synchronized String getLastActiveDimensionId() {
        return this.lastActiveDimensionId;
    }

    /**
     * Advances animation lifecycle for the given dimension and automatically dequeues finished or timed-out entries.
     */
    public synchronized void tick(ResourceKey<Level> dimension, long currentTick) {
        tick(dimensionKey(dimension), currentTick);
    }

    public synchronized void tick(String dimensionId, long currentTick) {
        LinkedHashMap<BlockPos, AnimationEntry> entries = this.activeByDimension.get(dimensionId);
        if (entries == null || entries.isEmpty()) {
            return;
        }
        entries.values().removeIf(entry ->
                entry.isCompleted(currentTick) || entry.isTimedOut(currentTick, this.maxTimeoutTicks)
        );
        if (entries.isEmpty()) {
            this.activeByDimension.remove(dimensionId);
        }
    }

    public synchronized void onBlockRemoved(ResourceKey<Level> dimension, BlockPos pos) {
        onBlockRemoved(dimensionKey(dimension), pos);
    }

    public synchronized void onBlockRemoved(String dimensionId, BlockPos pos) {
        LinkedHashMap<BlockPos, AnimationEntry> entries = this.activeByDimension.get(dimensionId);
        if (entries == null) {
            return;
        }
        entries.remove(pos);
        if (entries.isEmpty()) {
            this.activeByDimension.remove(dimensionId);
        }
    }

    public synchronized void onChunkUnload(ResourceKey<Level> dimension, int chunkX, int chunkZ) {
        onChunkUnload(dimensionKey(dimension), chunkX, chunkZ);
    }

    public synchronized void onChunkUnload(String dimensionId, int chunkX, int chunkZ) {
        LinkedHashMap<BlockPos, AnimationEntry> entries = this.activeByDimension.get(dimensionId);
        if (entries == null || entries.isEmpty()) {
            return;
        }
        entries.keySet().removeIf(pos -> (pos.getX() >> 4) == chunkX && (pos.getZ() >> 4) == chunkZ);
        if (entries.isEmpty()) {
            this.activeByDimension.remove(dimensionId);
        }
    }

    public synchronized void clearDimension(ResourceKey<Level> dimension) {
        clearDimension(dimensionKey(dimension));
    }

    public synchronized void clearDimension(String dimensionId) {
        this.activeByDimension.remove(dimensionId);
    }

    public synchronized void clearAll() {
        this.activeByDimension.clear();
        this.lastActiveDimensionId = null;
    }

    public int getMaxEntriesPerDimension() {
        return this.maxEntriesPerDimension;
    }

    public long getMaxTimeoutTicks() {
        return this.maxTimeoutTicks;
    }
}
