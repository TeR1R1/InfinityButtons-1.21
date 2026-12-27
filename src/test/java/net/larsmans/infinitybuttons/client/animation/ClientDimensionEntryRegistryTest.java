package net.larsmans.infinitybuttons.client.animation;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.junit.jupiter.api.Test;

import java.util.Collection;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClientDimensionEntryRegistryTest {

    private static final String OVERWORLD = "minecraft:overworld";
    private static final String NETHER = "minecraft:the_nether";

    private record TestEntry(BlockPos pos, long startTick, int durationTicks, long lastUpdatedTick, String tag) {
        boolean isExpired(long currentTick, long maxTimeoutTicks) {
            return (currentTick - this.startTick) >= this.durationTicks
                    || currentTick < this.startTick
                    || (currentTick - this.lastUpdatedTick) >= maxTimeoutTicks;
        }
    }

    private static ClientDimensionEntryRegistry<TestEntry> createRegistry(int maxEntries, long maxTimeoutTicks) {
        return new ClientDimensionEntryRegistry<>(maxEntries, maxTimeoutTicks, TestEntry::isExpired);
    }

    @Test
    void testConstructorClampsBoundsAndValidatesArguments() {
        ClientDimensionEntryRegistry<TestEntry> clamped = createRegistry(0, -5L);
        assertEquals(1, clamped.getMaxEntriesPerDimension());
        assertEquals(1L, clamped.getMaxTimeoutTicks());

        assertThrows(NullPointerException.class, () -> new ClientDimensionEntryRegistry<TestEntry>(4, 20L, null));

        ClientDimensionEntryRegistry<TestEntry> registry = createRegistry(4, 20L);
        assertThrows(NullPointerException.class, () -> registry.upsert(null, BlockPos.ZERO, (pos, existing) ->
                new TestEntry(pos, 0L, 10, 0L, "a")));
        assertThrows(NullPointerException.class, () -> registry.upsert(OVERWORLD, null, (pos, existing) ->
                new TestEntry(pos, 0L, 10, 0L, "a")));
        assertThrows(NullPointerException.class, () -> registry.upsert(OVERWORLD, BlockPos.ZERO, null));
        assertThrows(NullPointerException.class, () -> registry.upsert(OVERWORLD, BlockPos.ZERO, (pos, existing) -> null));
    }

    @Test
    void testDimensionKeyHandlesNullAndResourceKeys() {
        assertEquals(OVERWORLD, ClientDimensionEntryRegistry.dimensionKey(null));
        assertEquals(OVERWORLD, ClientDimensionEntryRegistry.dimensionKey(Level.OVERWORLD));
        assertEquals(NETHER, ClientDimensionEntryRegistry.dimensionKey(Level.NETHER));
    }

    @Test
    void testLruCapacityEvictionAndReinsertionRefreshesOrder() {
        ClientDimensionEntryRegistry<TestEntry> registry = createRegistry(2, 200L);
        BlockPos posA = new BlockPos(0, 64, 0);
        BlockPos posB = new BlockPos(1, 64, 0);
        BlockPos posC = new BlockPos(2, 64, 0);

        registry.upsert(OVERWORLD, posA, (pos, existing) -> {
            assertNull(existing);
            return new TestEntry(pos, 10L, 50, 10L, "A1");
        });
        registry.upsert(OVERWORLD, posB, (pos, existing) -> {
            assertNull(existing);
            return new TestEntry(pos, 11L, 50, 11L, "B1");
        });

        // Re-inserting posA passes previous entry to factory and moves posA to the MRU tail
        TestEntry updatedA = registry.upsert(OVERWORLD, posA, (pos, existing) -> {
            assertNotNull(existing);
            assertEquals("A1", existing.tag());
            return new TestEntry(pos, 12L, 50, 12L, "A2");
        });
        assertEquals("A2", updatedA.tag());
        assertEquals(2, registry.activeCount(OVERWORLD));

        // Inserting posC must now evict posB (oldest), keeping refreshed posA and posC
        registry.upsert(OVERWORLD, posC, (pos, existing) -> new TestEntry(pos, 13L, 50, 13L, "C1"));
        assertEquals(2, registry.activeCount(OVERWORLD));
        assertNotNull(registry.get(OVERWORLD, posA));
        assertEquals("A2", registry.get(OVERWORLD, posA).tag());
        assertNull(registry.get(OVERWORLD, posB));
        assertNotNull(registry.get(OVERWORLD, posC));
    }

    @Test
    void testUpsertNormalizesMutableBlockPosAndSnapshotIsImmutable() {
        ClientDimensionEntryRegistry<TestEntry> registry = createRegistry(4, 200L);
        assertSame(Collections.emptyList(), registry.snapshotEntries(OVERWORLD));

        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos(10, 64, -3);
        TestEntry entry = registry.upsert(OVERWORLD, mutable, (pos, existing) -> new TestEntry(pos, 1L, 20, 1L, "M"));
        mutable.set(99, 99, 99);

        BlockPos originalPos = new BlockPos(10, 64, -3);
        assertEquals(originalPos, entry.pos());
        assertNotNull(registry.get(OVERWORLD, originalPos));
        assertNull(registry.get(OVERWORLD, new BlockPos(99, 99, 99)));

        Collection<TestEntry> snapshot = registry.snapshotEntries(OVERWORLD);
        assertEquals(1, snapshot.size());
        assertThrows(UnsupportedOperationException.class, () -> snapshot.clear());
    }

    @Test
    void testDimensionSwitchAndNullDisconnectCleanup() {
        ClientDimensionEntryRegistry<TestEntry> registry = createRegistry(8, 200L);
        BlockPos overworldPos = new BlockPos(5, 64, 5);
        BlockPos netherPos = new BlockPos(8, 70, 8);

        registry.upsert(OVERWORLD, overworldPos, (pos, existing) -> new TestEntry(pos, 100L, 50, 100L, "OW"));
        registry.tickActiveDimension(Level.OVERWORLD, 101L);
        assertEquals(OVERWORLD, registry.getLastActiveDimensionId());
        assertTrue(registry.hasActiveEntries(Level.OVERWORLD));
        assertEquals(1, registry.activeCount());

        // Switching to Nether clears Overworld entries
        registry.upsert(NETHER, netherPos, (pos, existing) -> new TestEntry(pos, 102L, 50, 102L, "NE"));
        registry.tickActiveDimension(Level.NETHER, 102L);
        assertEquals(NETHER, registry.getLastActiveDimensionId());
        assertFalse(registry.hasActiveEntries(Level.OVERWORLD));
        assertTrue(registry.hasActiveEntries(Level.NETHER));
        assertEquals(1, registry.activeCount());

        // Observing null (disconnect / leaving world) clears previous dimension and resets tracked dimension
        registry.tickActiveDimension((ResourceKey<Level>) null, 103L);
        assertNull(registry.getLastActiveDimensionId());
        assertEquals(0, registry.activeCount());
        assertFalse(registry.hasActiveEntries(Level.NETHER));
    }

    @Test
    void testChunkUnloadBlockRemovalClearDimensionAndClearAll() {
        ClientDimensionEntryRegistry<TestEntry> registry = createRegistry(8, 200L);
        BlockPos chunk0Pos = new BlockPos(4, 64, 7);
        BlockPos negChunkPos = new BlockPos(-1, 64, -1);
        BlockPos chunk1Pos = new BlockPos(18, 64, 7);
        BlockPos netherPos = new BlockPos(4, 64, 7);

        registry.upsert(OVERWORLD, chunk0Pos, (pos, existing) -> new TestEntry(pos, 10L, 50, 10L, "c0"));
        registry.upsert(OVERWORLD, negChunkPos, (pos, existing) -> new TestEntry(pos, 10L, 50, 10L, "cn"));
        registry.upsert(OVERWORLD, chunk1Pos, (pos, existing) -> new TestEntry(pos, 10L, 50, 10L, "c1"));
        registry.upsert(NETHER, netherPos, (pos, existing) -> new TestEntry(pos, 10L, 50, 10L, "n"));

        // Unloading chunk (-1, -1) removes only negChunkPos
        registry.onChunkUnload(Level.OVERWORLD, -1, -1);
        assertNull(registry.get(Level.OVERWORLD, negChunkPos));
        assertNotNull(registry.get(Level.OVERWORLD, chunk0Pos));
        assertNotNull(registry.get(Level.OVERWORLD, chunk1Pos));

        // Unloading chunk (0, 0) removes only chunk0Pos in Overworld, leaving Nether untouched
        registry.onChunkUnload(OVERWORLD, 0, 0);
        assertNull(registry.get(OVERWORLD, chunk0Pos));
        assertNotNull(registry.get(OVERWORLD, chunk1Pos));
        assertNotNull(registry.get(NETHER, netherPos));

        // Block removal removes chunk1Pos and prunes empty dimension map
        registry.onBlockRemoved(Level.OVERWORLD, chunk1Pos);
        assertEquals(0, registry.activeCount(OVERWORLD));
        assertFalse(registry.hasActiveEntries(OVERWORLD));
        assertEquals(1, registry.activeCount(NETHER));

        // clearDimension removes target dimension only
        registry.upsert(OVERWORLD, chunk0Pos, (pos, existing) -> new TestEntry(pos, 10L, 50, 10L, "c0"));
        registry.clearDimension(Level.OVERWORLD);
        assertEquals(0, registry.activeCount(OVERWORLD));
        assertEquals(1, registry.activeCount(NETHER));

        // clearAll removes all dimensions and resets lastActiveDimensionId
        registry.onActiveDimensionObserved(NETHER);
        assertEquals(NETHER, registry.getLastActiveDimensionId());
        registry.clearAll();
        assertEquals(0, registry.activeCount());
        assertNull(registry.getLastActiveDimensionId());
    }

    @Test
    void testExpiryTimeoutAndWorldTimeRollbackCleanup() {
        ClientDimensionEntryRegistry<TestEntry> registry = createRegistry(8, 10L);
        BlockPos posA = new BlockPos(1, 64, 1);
        BlockPos posB = new BlockPos(2, 64, 1);

        // Entry A completes at tick 105 (duration 5); entry B times out at tick 110 (maxTimeoutTicks 10)
        registry.upsert(OVERWORLD, posA, (pos, existing) -> new TestEntry(pos, 100L, 5, 100L, "short"));
        registry.upsert(OVERWORLD, posB, (pos, existing) -> new TestEntry(pos, 100L, 100, 100L, "long"));

        registry.tick(OVERWORLD, 104L);
        assertEquals(2, registry.activeCount(OVERWORLD));

        registry.tick(OVERWORLD, 105L);
        assertNull(registry.get(OVERWORLD, posA));
        assertNotNull(registry.get(OVERWORLD, posB));

        registry.tick(OVERWORLD, 110L);
        assertEquals(0, registry.activeCount(OVERWORLD));

        // World time rollback (currentTick < startTick) cleans up entry
        registry.upsert(OVERWORLD, posA, (pos, existing) -> new TestEntry(pos, 500L, 20, 500L, "rollback"));
        registry.tick(Level.OVERWORLD, 450L);
        assertEquals(0, registry.activeCount(OVERWORLD));
    }
}
