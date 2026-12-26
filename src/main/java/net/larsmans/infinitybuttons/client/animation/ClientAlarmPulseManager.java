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
 * Pure client-side transient registry for emergency button red-light alarm glow pulses.
 * Bounded per dimension and automatically cleaned up on completion, timeout, chunk unload,
 * dimension unload, or disconnect so high-frequency redstone pulses never leak memory.
 */
public final class ClientAlarmPulseManager {

    public static final int DEFAULT_MAX_ENTRIES_PER_DIMENSION = 64;
    public static final int DEFAULT_PULSE_DURATION_TICKS = 24;
    public static final long DEFAULT_MAX_TIMEOUT_TICKS = 200L;

    public static final ClientAlarmPulseManager INSTANCE = new ClientAlarmPulseManager();

    public record PulseEntry(
            String dimensionId,
            BlockPos pos,
            long startTick,
            int durationTicks,
            long lastUpdatedTick
    ) {
        public PulseEntry {
            dimensionId = Objects.requireNonNull(dimensionId, "dimensionId");
            pos = Objects.requireNonNull(pos, "pos").immutable();
            durationTicks = Math.max(1, durationTicks);
        }

        public float rawProgress(long currentTick, float partialTick) {
            float clampedPartial = EasingCurves.clamp01(partialTick);
            float elapsed = (float) (currentTick - this.startTick) + clampedPartial;
            return EasingCurves.clamp01(elapsed / (float) this.durationTicks);
        }

        /**
         * Returns a smooth decaying red-light warning pulse intensity in {@code [0, 1]}.
         * Emits two crisp warning pulses that fade cleanly to {@code 0} at {@code rawProgress == 1}.
         */
        public float pulseIntensity(long currentTick, float partialTick) {
            float progress = rawProgress(currentTick, partialTick);
            if (progress >= 1.0f) {
                return 0.0f;
            }
            float decay = 1.0f - progress;
            double wave = Math.sin(progress * Math.PI * 2.0d);
            float pulse = 0.35f + 0.65f * (float) (wave * wave);
            return EasingCurves.clamp01(decay * pulse);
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
    private final Map<String, LinkedHashMap<BlockPos, PulseEntry>> activeByDimension = new HashMap<>();
    @Nullable
    private String lastActiveDimensionId;

    public ClientAlarmPulseManager() {
        this(DEFAULT_MAX_ENTRIES_PER_DIMENSION, DEFAULT_MAX_TIMEOUT_TICKS);
    }

    public ClientAlarmPulseManager(int maxEntriesPerDimension, long maxTimeoutTicks) {
        this.maxEntriesPerDimension = Math.max(1, maxEntriesPerDimension);
        this.maxTimeoutTicks = Math.max(1L, maxTimeoutTicks);
    }

    public synchronized PulseEntry triggerPulse(ResourceKey<Level> dimension, BlockPos pos, long currentTick) {
        return triggerPulse(ClientButtonAnimationManager.dimensionKey(dimension), pos, currentTick, DEFAULT_PULSE_DURATION_TICKS);
    }

    public synchronized PulseEntry triggerPulse(
            String dimensionId,
            BlockPos pos,
            long currentTick,
            int durationTicks
    ) {
        Objects.requireNonNull(dimensionId, "dimensionId");
        BlockPos immutablePos = Objects.requireNonNull(pos, "pos").immutable();
        LinkedHashMap<BlockPos, PulseEntry> entries =
                this.activeByDimension.computeIfAbsent(dimensionId, ignored -> new LinkedHashMap<>());

        entries.remove(immutablePos);
        while (entries.size() >= this.maxEntriesPerDimension) {
            Iterator<BlockPos> oldest = entries.keySet().iterator();
            if (!oldest.hasNext()) {
                break;
            }
            oldest.next();
            oldest.remove();
        }

        PulseEntry entry = new PulseEntry(dimensionId, immutablePos, currentTick, durationTicks, currentTick);
        entries.put(immutablePos, entry);
        return entry;
    }

    @Nullable
    public synchronized PulseEntry get(ResourceKey<Level> dimension, BlockPos pos) {
        return get(ClientButtonAnimationManager.dimensionKey(dimension), pos);
    }

    @Nullable
    public synchronized PulseEntry get(String dimensionId, BlockPos pos) {
        LinkedHashMap<BlockPos, PulseEntry> entries = this.activeByDimension.get(dimensionId);
        return entries == null ? null : entries.get(pos);
    }

    public synchronized boolean hasActivePulses(ResourceKey<Level> dimension) {
        return hasActivePulses(ClientButtonAnimationManager.dimensionKey(dimension));
    }

    public synchronized boolean hasActivePulses(String dimensionId) {
        LinkedHashMap<BlockPos, PulseEntry> entries = this.activeByDimension.get(dimensionId);
        return entries != null && !entries.isEmpty();
    }

    public synchronized int activeCount() {
        int total = 0;
        for (LinkedHashMap<BlockPos, PulseEntry> entries : this.activeByDimension.values()) {
            total += entries.size();
        }
        return total;
    }

    public synchronized int activeCount(String dimensionId) {
        LinkedHashMap<BlockPos, PulseEntry> entries = this.activeByDimension.get(dimensionId);
        return entries == null ? 0 : entries.size();
    }

    public synchronized Collection<PulseEntry> snapshotEntries(ResourceKey<Level> dimension) {
        return snapshotEntries(ClientButtonAnimationManager.dimensionKey(dimension));
    }

    public synchronized Collection<PulseEntry> snapshotEntries(String dimensionId) {
        LinkedHashMap<BlockPos, PulseEntry> entries = this.activeByDimension.get(dimensionId);
        if (entries == null || entries.isEmpty()) {
            return Collections.emptyList();
        }
        return List.copyOf(entries.values());
    }

    /**
     * Synchronizes the currently active client dimension, clearing any residual alarm pulse entries
     * from the previous dimension when switching dimensions or leaving a world ({@code currentDimension == null}).
     */
    public synchronized void onActiveDimensionObserved(@Nullable ResourceKey<Level> currentDimension) {
        onActiveDimensionObserved(currentDimension == null ? null : ClientButtonAnimationManager.dimensionKey(currentDimension));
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
     * Advances alarm pulse lifecycle for the currently active client dimension, automatically cleaning up
     * any previous dimension's entries on dimension transitions or when {@code currentDimension} becomes {@code null}.
     */
    public synchronized void tickActiveDimension(@Nullable ResourceKey<Level> currentDimension, long currentTick) {
        tickActiveDimension(currentDimension == null ? null : ClientButtonAnimationManager.dimensionKey(currentDimension), currentTick);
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

    public synchronized void tick(ResourceKey<Level> dimension, long currentTick) {
        tick(ClientButtonAnimationManager.dimensionKey(dimension), currentTick);
    }

    public synchronized void tick(String dimensionId, long currentTick) {
        LinkedHashMap<BlockPos, PulseEntry> entries = this.activeByDimension.get(dimensionId);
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
        onBlockRemoved(ClientButtonAnimationManager.dimensionKey(dimension), pos);
    }

    public synchronized void onBlockRemoved(String dimensionId, BlockPos pos) {
        LinkedHashMap<BlockPos, PulseEntry> entries = this.activeByDimension.get(dimensionId);
        if (entries == null) {
            return;
        }
        entries.remove(pos);
        if (entries.isEmpty()) {
            this.activeByDimension.remove(dimensionId);
        }
    }

    public synchronized void onChunkUnload(ResourceKey<Level> dimension, int chunkX, int chunkZ) {
        onChunkUnload(ClientButtonAnimationManager.dimensionKey(dimension), chunkX, chunkZ);
    }

    public synchronized void onChunkUnload(String dimensionId, int chunkX, int chunkZ) {
        LinkedHashMap<BlockPos, PulseEntry> entries = this.activeByDimension.get(dimensionId);
        if (entries == null || entries.isEmpty()) {
            return;
        }
        entries.keySet().removeIf(pos -> (pos.getX() >> 4) == chunkX && (pos.getZ() >> 4) == chunkZ);
        if (entries.isEmpty()) {
            this.activeByDimension.remove(dimensionId);
        }
    }

    public synchronized void clearDimension(ResourceKey<Level> dimension) {
        clearDimension(ClientButtonAnimationManager.dimensionKey(dimension));
    }

    public synchronized void clearDimension(String dimensionId) {
        this.activeByDimension.remove(dimensionId);
    }

    public synchronized void clearAll() {
        this.activeByDimension.clear();
        this.lastActiveDimensionId = null;
    }
}
