package net.larsmans.infinitybuttons.client.animation;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;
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

    @FunctionalInterface
    interface EntryLifecycleListener {
        void onEntryStateChanged(String dimensionId, BlockPos pos, boolean active);
    }

    private record LifecycleEvent(String dimensionId, BlockPos pos, boolean active) {
    }

    private final int maxEntriesPerDimension;
    private final long maxTimeoutTicks;
    private final EntryExpiryPredicate<E> expiryPredicate;
    private final Map<String, LinkedHashMap<BlockPos, E>> activeByDimension = new HashMap<>();
    private final List<EntryLifecycleListener> lifecycleListeners = new CopyOnWriteArrayList<>();
    private volatile boolean anyActive;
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

    void addLifecycleListener(EntryLifecycleListener listener) {
        Objects.requireNonNull(listener, "listener");
        this.lifecycleListeners.add(listener);
    }

    void removeLifecycleListener(EntryLifecycleListener listener) {
        this.lifecycleListeners.remove(listener);
    }

    boolean hasAnyActiveEntries() {
        return this.anyActive;
    }

    E upsert(
            String dimensionId,
            BlockPos pos,
            BiFunction<BlockPos, @Nullable E, E> entryFactory
    ) {
        Objects.requireNonNull(dimensionId, "dimensionId");
        BlockPos immutablePos = Objects.requireNonNull(pos, "pos").immutable();
        Objects.requireNonNull(entryFactory, "entryFactory");

        List<LifecycleEvent> events = null;
        E entry;
        synchronized (this) {
            LinkedHashMap<BlockPos, E> entries =
                    this.activeByDimension.computeIfAbsent(dimensionId, ignored -> new LinkedHashMap<>());

            E existing = entries.remove(immutablePos);
            while (entries.size() >= this.maxEntriesPerDimension) {
                Iterator<BlockPos> oldest = entries.keySet().iterator();
                if (!oldest.hasNext()) {
                    break;
                }
                BlockPos evictedPos = oldest.next();
                oldest.remove();
                if (!this.lifecycleListeners.isEmpty()) {
                    if (events == null) {
                        events = new ArrayList<>(2);
                    }
                    events.add(new LifecycleEvent(dimensionId, evictedPos, false));
                }
            }

            entry = Objects.requireNonNull(entryFactory.apply(immutablePos, existing), "entry");
            entries.put(immutablePos, entry);
            this.anyActive = true;

            if (existing == null && !this.lifecycleListeners.isEmpty()) {
                if (events == null) {
                    events = new ArrayList<>(1);
                }
                events.add(new LifecycleEvent(dimensionId, immutablePos, true));
            }
        }
        dispatchLifecycleEvents(events);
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

    boolean contains(@Nullable ResourceKey<Level> dimension, @Nullable BlockPos pos) {
        if (dimension == null || pos == null || !this.anyActive) {
            return false;
        }
        return contains(dimensionKey(dimension), pos);
    }

    synchronized boolean contains(@Nullable String dimensionId, @Nullable BlockPos pos) {
        if (dimensionId == null || pos == null || !this.anyActive) {
            return false;
        }
        LinkedHashMap<BlockPos, E> entries = this.activeByDimension.get(dimensionId);
        return entries != null && entries.containsKey(pos);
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

    void onActiveDimensionObserved(@Nullable ResourceKey<Level> currentDimension) {
        onActiveDimensionObserved(currentDimension == null ? null : dimensionKey(currentDimension));
    }

    void onActiveDimensionObserved(@Nullable String currentDimensionId) {
        String previousToClear;
        synchronized (this) {
            if (Objects.equals(this.lastActiveDimensionId, currentDimensionId)) {
                return;
            }
            previousToClear = this.lastActiveDimensionId;
            this.lastActiveDimensionId = currentDimensionId;
        }
        if (previousToClear != null) {
            clearDimension(previousToClear);
        }
    }

    void tickActiveDimension(@Nullable ResourceKey<Level> currentDimension, long currentTick) {
        tickActiveDimension(currentDimension == null ? null : dimensionKey(currentDimension), currentTick);
    }

    void tickActiveDimension(@Nullable String currentDimensionId, long currentTick) {
        onActiveDimensionObserved(currentDimensionId);
        if (currentDimensionId != null) {
            tick(currentDimensionId, currentTick);
        }
    }

    @Nullable
    synchronized String getLastActiveDimensionId() {
        return this.lastActiveDimensionId;
    }

    void tick(ResourceKey<Level> dimension, long currentTick) {
        tick(dimensionKey(dimension), currentTick);
    }

    void tick(String dimensionId, long currentTick) {
        List<LifecycleEvent> events = null;
        synchronized (this) {
            LinkedHashMap<BlockPos, E> entries = this.activeByDimension.get(dimensionId);
            if (entries == null || entries.isEmpty()) {
                return;
            }
            Iterator<Map.Entry<BlockPos, E>> iterator = entries.entrySet().iterator();
            while (iterator.hasNext()) {
                Map.Entry<BlockPos, E> mapEntry = iterator.next();
                if (this.expiryPredicate.isExpired(mapEntry.getValue(), currentTick, this.maxTimeoutTicks)) {
                    iterator.remove();
                    if (!this.lifecycleListeners.isEmpty()) {
                        if (events == null) {
                            events = new ArrayList<>();
                        }
                        events.add(new LifecycleEvent(dimensionId, mapEntry.getKey(), false));
                    }
                }
            }
            if (entries.isEmpty()) {
                this.activeByDimension.remove(dimensionId);
                updateAnyActiveFlagLocked();
            }
        }
        dispatchLifecycleEvents(events);
    }

    void onBlockRemoved(ResourceKey<Level> dimension, BlockPos pos) {
        onBlockRemoved(dimensionKey(dimension), pos);
    }

    void onBlockRemoved(String dimensionId, BlockPos pos) {
        LifecycleEvent event = null;
        synchronized (this) {
            LinkedHashMap<BlockPos, E> entries = this.activeByDimension.get(dimensionId);
            if (entries == null) {
                return;
            }
            E removed = entries.remove(pos);
            if (entries.isEmpty()) {
                this.activeByDimension.remove(dimensionId);
                updateAnyActiveFlagLocked();
            }
            if (removed != null && !this.lifecycleListeners.isEmpty()) {
                event = new LifecycleEvent(dimensionId, pos.immutable(), false);
            }
        }
        if (event != null) {
            dispatchLifecycleEvent(event);
        }
    }

    void onChunkUnload(ResourceKey<Level> dimension, int chunkX, int chunkZ) {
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
            updateAnyActiveFlagLocked();
        }
    }

    void clearDimension(ResourceKey<Level> dimension) {
        clearDimension(dimensionKey(dimension));
    }

    void clearDimension(String dimensionId) {
        List<LifecycleEvent> events = null;
        synchronized (this) {
            LinkedHashMap<BlockPos, E> removed = this.activeByDimension.remove(dimensionId);
            if (removed != null && !removed.isEmpty()) {
                updateAnyActiveFlagLocked();
                if (!this.lifecycleListeners.isEmpty()) {
                    events = new ArrayList<>(removed.size());
                    for (BlockPos pos : removed.keySet()) {
                        events.add(new LifecycleEvent(dimensionId, pos, false));
                    }
                }
            }
        }
        dispatchLifecycleEvents(events);
    }

    void clearAll() {
        List<LifecycleEvent> events = null;
        synchronized (this) {
            if (!this.activeByDimension.isEmpty() && !this.lifecycleListeners.isEmpty()) {
                events = new ArrayList<>();
                for (Map.Entry<String, LinkedHashMap<BlockPos, E>> dimEntry : this.activeByDimension.entrySet()) {
                    String dimId = dimEntry.getKey();
                    for (BlockPos pos : dimEntry.getValue().keySet()) {
                        events.add(new LifecycleEvent(dimId, pos, false));
                    }
                }
            }
            this.activeByDimension.clear();
            this.anyActive = false;
            this.lastActiveDimensionId = null;
        }
        dispatchLifecycleEvents(events);
    }

    private void updateAnyActiveFlagLocked() {
        for (LinkedHashMap<BlockPos, E> entries : this.activeByDimension.values()) {
            if (!entries.isEmpty()) {
                this.anyActive = true;
                return;
            }
        }
        this.anyActive = false;
    }

    private void dispatchLifecycleEvents(@Nullable List<LifecycleEvent> events) {
        if (events == null || events.isEmpty()) {
            return;
        }
        for (LifecycleEvent event : events) {
            dispatchLifecycleEvent(event);
        }
    }

    private void dispatchLifecycleEvent(LifecycleEvent event) {
        for (EntryLifecycleListener listener : this.lifecycleListeners) {
            listener.onEntryStateChanged(event.dimensionId(), event.pos(), event.active());
        }
    }

    int getMaxEntriesPerDimension() {
        return this.maxEntriesPerDimension;
    }

    long getMaxTimeoutTicks() {
        return this.maxTimeoutTicks;
    }
}
