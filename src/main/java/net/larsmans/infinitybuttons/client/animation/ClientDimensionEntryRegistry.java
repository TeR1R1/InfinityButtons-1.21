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
import java.util.function.BiFunction;

/**
 * Package-private thread-safe per-dimension transient registry indexed by {@link BlockPos}.
 * Centralizes synchronized storage, bounded LRU eviction, dimension transition cleanup,
 * chunk unload cleanup, block removal cleanup, and expiry pruning for client-side visual state managers.
 */
final class ClientDimensionEntryRegistry<E> {

    @FunctionalInterface
    interface EntryExpiryPredicate<E> {
        boolean isExpired(E entry, long currentTick, long maxTimeoutTicks);
    }

    private final int maxEntriesPerDimension;
    private final long maxTimeoutTicks;
    private final EntryExpiryPredicate<E> expiryPredicate;
    private final Map<String, LinkedHashMap<BlockPos, E>> activeByDimension = new HashMap<>();
    @Nullable
    private String lastActiveDimensionId;

    ClientDimensionEntryRegistry(
            int maxEntriesPerDimension,
            long maxTimeoutTicks,
            EntryExpiryPredicate<E> expiryPredicate
    ) {
        this.maxEntriesPerDimension = Math.max(1, maxEntriesPerDimension);
        this.maxTimeoutTicks = Math.max(1L, maxTimeoutTicks);
        this.expiryPredicate = Objects.requireNonNull(expiryPredicate, "expiryPredicate");
    }

    static String dimensionKey(@Nullable ResourceKey<Level> dimension) {
        return dimension == null ? "minecraft:overworld" : dimension.location().toString();
    }

    synchronized E upsert(
            String dimensionId,
            BlockPos pos,
            BiFunction<BlockPos, @Nullable E, E> entryFactory
    ) {
        Objects.requireNonNull(dimensionId, "dimensionId");
        BlockPos immutablePos = Objects.requireNonNull(pos, "pos").immutable();
        Objects.requireNonNull(entryFactory, "entryFactory");

        LinkedHashMap<BlockPos, E> entries =
                this.activeByDimension.computeIfAbsent(dimensionId, ignored -> new LinkedHashMap<>());

        E existing = entries.remove(immutablePos);
        while (entries.size() >= this.maxEntriesPerDimension) {
            Iterator<BlockPos> oldest = entries.keySet().iterator();
            if (!oldest.hasNext()) {
                break;
            }
            oldest.next();
            oldest.remove();
        }

        E entry = Objects.requireNonNull(entryFactory.apply(immutablePos, existing), "entry");
        entries.put(immutablePos, entry);
        return entry;
    }

    @Nullable
    synchronized E get(ResourceKey<Level> dimension, BlockPos pos) {
        return get(dimensionKey(dimension), pos);
    }

    @Nullable
    synchronized E get(String dimensionId, BlockPos pos) {
        LinkedHashMap<BlockPos, E> entries = this.activeByDimension.get(dimensionId);
        return entries == null ? null : entries.get(pos);
    }

    synchronized boolean hasActiveEntries(ResourceKey<Level> dimension) {
        return hasActiveEntries(dimensionKey(dimension));
    }

    synchronized boolean hasActiveEntries(String dimensionId) {
        LinkedHashMap<BlockPos, E> entries = this.activeByDimension.get(dimensionId);
        return entries != null && !entries.isEmpty();
    }

    synchronized int activeCount() {
        int total = 0;
        for (LinkedHashMap<BlockPos, E> entries : this.activeByDimension.values()) {
            total += entries.size();
        }
        return total;
    }

    synchronized int activeCount(String dimensionId) {
        LinkedHashMap<BlockPos, E> entries = this.activeByDimension.get(dimensionId);
        return entries == null ? 0 : entries.size();
    }

    synchronized Collection<E> snapshotEntries(ResourceKey<Level> dimension) {
        return snapshotEntries(dimensionKey(dimension));
    }

    synchronized Collection<E> snapshotEntries(String dimensionId) {
        LinkedHashMap<BlockPos, E> entries = this.activeByDimension.get(dimensionId);
        if (entries == null || entries.isEmpty()) {
            return Collections.emptyList();
        }
        return List.copyOf(entries.values());
    }

    synchronized void onActiveDimensionObserved(@Nullable ResourceKey<Level> currentDimension) {
        onActiveDimensionObserved(currentDimension == null ? null : dimensionKey(currentDimension));
    }

    synchronized void onActiveDimensionObserved(@Nullable String currentDimensionId) {
        if (Objects.equals(this.lastActiveDimensionId, currentDimensionId)) {
            return;
        }
        if (this.lastActiveDimensionId != null) {
            clearDimension(this.lastActiveDimensionId);
        }
        this.lastActiveDimensionId = currentDimensionId;
    }

    synchronized void tickActiveDimension(@Nullable ResourceKey<Level> currentDimension, long currentTick) {
        tickActiveDimension(currentDimension == null ? null : dimensionKey(currentDimension), currentTick);
    }

    synchronized void tickActiveDimension(@Nullable String currentDimensionId, long currentTick) {
        onActiveDimensionObserved(currentDimensionId);
        if (currentDimensionId != null) {
            tick(currentDimensionId, currentTick);
        }
    }

    @Nullable
    synchronized String getLastActiveDimensionId() {
        return this.lastActiveDimensionId;
    }

    synchronized void tick(ResourceKey<Level> dimension, long currentTick) {
        tick(dimensionKey(dimension), currentTick);
    }

    synchronized void tick(String dimensionId, long currentTick) {
        LinkedHashMap<BlockPos, E> entries = this.activeByDimension.get(dimensionId);
        if (entries == null || entries.isEmpty()) {
            return;
        }
        entries.values().removeIf(entry -> this.expiryPredicate.isExpired(entry, currentTick, this.maxTimeoutTicks));
        if (entries.isEmpty()) {
            this.activeByDimension.remove(dimensionId);
        }
    }

    synchronized void onBlockRemoved(ResourceKey<Level> dimension, BlockPos pos) {
        onBlockRemoved(dimensionKey(dimension), pos);
    }

    synchronized void onBlockRemoved(String dimensionId, BlockPos pos) {
        LinkedHashMap<BlockPos, E> entries = this.activeByDimension.get(dimensionId);
        if (entries == null) {
            return;
        }
        entries.remove(pos);
        if (entries.isEmpty()) {
            this.activeByDimension.remove(dimensionId);
        }
    }

    synchronized void onChunkUnload(ResourceKey<Level> dimension, int chunkX, int chunkZ) {
        onChunkUnload(dimensionKey(dimension), chunkX, chunkZ);
    }

    synchronized void onChunkUnload(String dimensionId, int chunkX, int chunkZ) {
        LinkedHashMap<BlockPos, E> entries = this.activeByDimension.get(dimensionId);
        if (entries == null || entries.isEmpty()) {
            return;
        }
        entries.keySet().removeIf(pos -> (pos.getX() >> 4) == chunkX && (pos.getZ() >> 4) == chunkZ);
        if (entries.isEmpty()) {
            this.activeByDimension.remove(dimensionId);
        }
    }

    synchronized void clearDimension(ResourceKey<Level> dimension) {
        clearDimension(dimensionKey(dimension));
    }

    synchronized void clearDimension(String dimensionId) {
        this.activeByDimension.remove(dimensionId);
    }

    synchronized void clearAll() {
        this.activeByDimension.clear();
        this.lastActiveDimensionId = null;
    }

    int getMaxEntriesPerDimension() {
        return this.maxEntriesPerDimension;
    }

    long getMaxTimeoutTicks() {
        return this.maxTimeoutTicks;
    }
}
