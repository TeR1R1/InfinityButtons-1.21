package net.larsmans.infinitybuttons.client.animation;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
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

    private final ClientDimensionEntryRegistry<PulseEntry> registry;

    public ClientAlarmPulseManager() {
        this(DEFAULT_MAX_ENTRIES_PER_DIMENSION, DEFAULT_MAX_TIMEOUT_TICKS);
    }

    public ClientAlarmPulseManager(int maxEntriesPerDimension, long maxTimeoutTicks) {
        this.registry = new ClientDimensionEntryRegistry<>(
                maxEntriesPerDimension,
                maxTimeoutTicks,
                (entry, currentTick, timeoutTicks) ->
                        entry.isCompleted(currentTick) || entry.isTimedOut(currentTick, timeoutTicks)
        );
    }

    public PulseEntry triggerPulse(ResourceKey<Level> dimension, BlockPos pos, long currentTick) {
        return triggerPulse(
                ClientDimensionEntryRegistry.dimensionKey(dimension),
                pos,
                currentTick,
                DEFAULT_PULSE_DURATION_TICKS
        );
    }

    public PulseEntry triggerPulse(
            String dimensionId,
            BlockPos pos,
            long currentTick,
            int durationTicks
    ) {
        return this.registry.upsert(
                dimensionId,
                pos,
                (immutablePos, ignored) -> new PulseEntry(dimensionId, immutablePos, currentTick, durationTicks, currentTick)
        );
    }

    @Nullable
    public PulseEntry get(ResourceKey<Level> dimension, BlockPos pos) {
        return this.registry.get(dimension, pos);
    }

    @Nullable
    public PulseEntry get(String dimensionId, BlockPos pos) {
        return this.registry.get(dimensionId, pos);
    }

    public boolean hasActivePulses(ResourceKey<Level> dimension) {
        return this.registry.hasActiveEntries(dimension);
    }

    public boolean hasActivePulses(String dimensionId) {
        return this.registry.hasActiveEntries(dimensionId);
    }

    public int activeCount() {
        return this.registry.activeCount();
    }

    public int activeCount(String dimensionId) {
        return this.registry.activeCount(dimensionId);
    }

    public Collection<PulseEntry> snapshotEntries(ResourceKey<Level> dimension) {
        return this.registry.snapshotEntries(dimension);
    }

    public Collection<PulseEntry> snapshotEntries(String dimensionId) {
        return this.registry.snapshotEntries(dimensionId);
    }

    /**
     * Synchronizes the currently active client dimension, clearing any residual alarm pulse entries
     * from the previous dimension when switching dimensions or leaving a world ({@code currentDimension == null}).
     */
    public void onActiveDimensionObserved(@Nullable ResourceKey<Level> currentDimension) {
        this.registry.onActiveDimensionObserved(currentDimension);
    }

    public void onActiveDimensionObserved(@Nullable String currentDimensionId) {
        this.registry.onActiveDimensionObserved(currentDimensionId);
    }

    /**
     * Advances alarm pulse lifecycle for the currently active client dimension, automatically cleaning up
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
}
