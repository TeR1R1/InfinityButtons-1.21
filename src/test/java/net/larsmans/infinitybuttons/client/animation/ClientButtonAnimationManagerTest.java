package net.larsmans.infinitybuttons.client.animation;

import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SafeEmergencyButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.client.RecordingClientLevel;
//? if neoforge {
import net.larsmans.infinitybuttons.compat.twilightforest.client.TwilightMechanismArticulatedRenderer;
//?}
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import java.lang.reflect.Constructor;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class ClientButtonAnimationManagerTest {

    private static final String OVERWORLD = "minecraft:overworld";
    private static final String NETHER = "minecraft:the_nether";
    private static final float EPSILON = 1.0e-4f;

    @AfterEach
    void tearDownFeedbackState() {
        ButtonFeedbackHelper.resetClientParticleCountScaler();
        InfinityButtonsConfig.resetDefaults();
    }

    @Test
    void testRegistrationPartialTickInterpolationAndAutoDequeue() {
        ClientButtonAnimationManager manager = new ClientButtonAnimationManager();
        BlockPos pos = new BlockPos(10, 64, -5);

        assertFalse(manager.hasActiveAnimations(OVERWORLD));
        assertEquals(0, manager.activeCount());

        ClientButtonAnimationManager.AnimationEntry entry = manager.startOrUpdate(
                OVERWORLD,
                pos,
                ClientButtonAnimationManager.AnimationKind.PRESS,
                "UNPRESSED",
                "PRESSED",
                0.0f,
                1.0f,
                100L,
                4,
                EasingCurves.EasingType.EASE_OUT_CUBIC
        );

        assertNotNull(manager.get(OVERWORLD, pos));
        assertTrue(manager.hasActiveAnimations(OVERWORLD));
        assertEquals(1, manager.activeCount());
        assertEquals(0.0f, entry.interpolatedValue(100L, 0.0f), EPSILON);

        // At tick 101 + 0.5 partialTick -> elapsed 1.5 / 4 = 0.375
        float expectedMid = EasingCurves.easeOutCubic(0.375f);
        assertEquals(expectedMid, entry.interpolatedValue(101L, 0.5f), EPSILON);

        // Tick 103 is still active (elapsed 3 < 4)
        manager.tick(OVERWORLD, 103L);
        assertEquals(1, manager.activeCount());

        // Tick 104 completes animation (elapsed 4 >= 4) and automatically dequeues it
        manager.tick(OVERWORLD, 104L);
        assertEquals(0, manager.activeCount());
        assertFalse(manager.hasActiveAnimations(OVERWORLD));
        assertNull(manager.get(OVERWORLD, pos));
    }

    @Test
    void testMidAnimationRetriggerPreservesContinuousStartValue() {
        ClientButtonAnimationManager manager = new ClientButtonAnimationManager();
        BlockPos pos = new BlockPos(1, 2, 3);

        manager.startOrUpdate(
                OVERWORLD,
                pos,
                ClientButtonAnimationManager.AnimationKind.PRESS,
                "UNPRESSED",
                "PRESSED",
                0.0f,
                1.0f,
                50L,
                4,
                EasingCurves.EasingType.LINEAR
        );

        // Halfway through press (tick 52 -> value 0.5), button releases back to 0.0
        ClientButtonAnimationManager.AnimationEntry reversed = manager.startOrUpdate(
                OVERWORLD,
                pos,
                ClientButtonAnimationManager.AnimationKind.PRESS,
                "PRESSED",
                "UNPRESSED",
                1.0f,
                0.0f,
                52L,
                4,
                EasingCurves.EasingType.LINEAR
        );

        assertEquals(0.5f, reversed.startValue(), EPSILON);
        assertEquals(0.0f, reversed.targetValue(), EPSILON);
        assertEquals(0.25f, reversed.interpolatedValue(54L, 0.0f), EPSILON);
    }

    @Test
    void testPerDimensionCapacityCapEvictsOldestEntry() {
        ClientButtonAnimationManager manager = new ClientButtonAnimationManager(2, 200L);
        BlockPos posA = new BlockPos(0, 64, 0);
        BlockPos posB = new BlockPos(1, 64, 0);
        BlockPos posC = new BlockPos(2, 64, 0);

        manager.startOrUpdate(OVERWORLD, posA, ClientButtonAnimationManager.AnimationKind.PRESS, "A", "B", 0f, 1f, 10L, 20, EasingCurves.EasingType.LINEAR);
        manager.startOrUpdate(OVERWORLD, posB, ClientButtonAnimationManager.AnimationKind.PRESS, "A", "B", 0f, 1f, 11L, 20, EasingCurves.EasingType.LINEAR);
        manager.startOrUpdate(OVERWORLD, posC, ClientButtonAnimationManager.AnimationKind.PRESS, "A", "B", 0f, 1f, 12L, 20, EasingCurves.EasingType.LINEAR);

        assertEquals(2, manager.activeCount(OVERWORLD));
        assertNull(manager.get(OVERWORLD, posA));
        assertNotNull(manager.get(OVERWORLD, posB));
        assertNotNull(manager.get(OVERWORLD, posC));
    }

    @Test
    void testTimeoutFallbackAndWorldTimeRollbackCleanup() {
        ClientButtonAnimationManager manager = new ClientButtonAnimationManager(16, 10L);
        BlockPos pos = new BlockPos(4, 70, 8);

        manager.startOrUpdate(
                OVERWORLD,
                pos,
                ClientButtonAnimationManager.AnimationKind.LANTERN_SWING,
                "IDLE",
                "PRESSED",
                0.0f,
                1.0f,
                100L,
                100,
                EasingCurves.EasingType.SPRING
        );

        // Timed out after 10 ticks even though duration is 100 ticks
        manager.tick(OVERWORLD, 110L);
        assertEquals(0, manager.activeCount());

        // Re-register and simulate world time jump backwards
        manager.startOrUpdate(
                OVERWORLD,
                pos,
                ClientButtonAnimationManager.AnimationKind.LANTERN_SWING,
                "IDLE",
                "PRESSED",
                0.0f,
                1.0f,
                500L,
                20,
                EasingCurves.EasingType.SPRING
        );
        manager.tick(OVERWORLD, 400L);
        assertEquals(0, manager.activeCount());
    }

    @Test
    void testChunkUnloadBlockRemovalDimensionClearAndDisconnectClearAll() {
        ClientButtonAnimationManager manager = new ClientButtonAnimationManager();
        BlockPos chunk0Pos = new BlockPos(5, 64, 7);
        BlockPos chunk1Pos = new BlockPos(20, 64, 7);
        BlockPos netherPos = new BlockPos(5, 64, 7);

        manager.startOrUpdate(OVERWORLD, chunk0Pos, ClientButtonAnimationManager.AnimationKind.PRESS, "OFF", "ON", 0f, 1f, 10L, 20, EasingCurves.EasingType.EASE_OUT_CUBIC);
        manager.startOrUpdate(OVERWORLD, chunk1Pos, ClientButtonAnimationManager.AnimationKind.PRESS, "OFF", "ON", 0f, 1f, 10L, 20, EasingCurves.EasingType.EASE_OUT_CUBIC);
        manager.startOrUpdate(NETHER, netherPos, ClientButtonAnimationManager.AnimationKind.COVER_HINGE, "CLOSED", "OPEN", 0f, 1f, 10L, 20, EasingCurves.EasingType.EASE_OUT_BACK);

        // Unloading chunk (0, 0) in Overworld removes only chunk0Pos
        manager.onChunkUnload(OVERWORLD, 0, 0);
        assertNull(manager.get(OVERWORLD, chunk0Pos));
        assertNotNull(manager.get(OVERWORLD, chunk1Pos));
        assertNotNull(manager.get(NETHER, netherPos));

        // Block removal removes chunk1Pos
        manager.onBlockRemoved(OVERWORLD, chunk1Pos);
        assertEquals(0, manager.activeCount(OVERWORLD));
        assertEquals(1, manager.activeCount(NETHER));

        // Disconnect clears all dimensions
        manager.clearAll();
        assertEquals(0, manager.activeCount());
        assertFalse(manager.hasActiveAnimations(NETHER));
    }

    @Test
    void testResourceKeyChunkUnloadAndNullDimensionGuards() {
        ClientButtonAnimationManager manager = new ClientButtonAnimationManager();
        BlockPos chunk0Pos = new BlockPos(5, 64, 7);
        BlockPos chunk1Pos = new BlockPos(20, 64, 7);
        BlockPos netherPos = new BlockPos(5, 64, 7);

        manager.startOrUpdate(Level.OVERWORLD, chunk0Pos, ClientButtonAnimationManager.AnimationKind.PRESS,
                "OFF", "ON", 0f, 1f, 10L, 20, EasingCurves.EasingType.EASE_OUT_CUBIC);
        manager.startOrUpdate(Level.OVERWORLD, chunk1Pos, ClientButtonAnimationManager.AnimationKind.PRESS,
                "OFF", "ON", 0f, 1f, 10L, 20, EasingCurves.EasingType.EASE_OUT_CUBIC);
        manager.startOrUpdate(Level.NETHER, netherPos, ClientButtonAnimationManager.AnimationKind.COVER_HINGE,
                "CLOSED", "OPEN", 0f, 1f, 10L, 20, EasingCurves.EasingType.EASE_OUT_BACK);
        assertTrue(manager.onSectionCompilerCheck(Level.OVERWORLD, chunk0Pos));
        assertTrue(manager.onSectionCompilerCheck(Level.OVERWORLD, chunk1Pos));
        assertTrue(manager.onSectionCompilerCheck(Level.NETHER, netherPos));

        // Null String dimension guards must safely no-op without NPE
        manager.onChunkUnload((String) null, 0, 0);
        manager.clearDimension((String) null);

        // ResourceKey<Level> chunk unload removes entry and sync state only for chunk (0, 0) in OVERWORLD
        manager.onChunkUnload(Level.OVERWORLD, 0, 0);
        assertNull(manager.get(Level.OVERWORLD, chunk0Pos));
        assertNull(manager.getChunkSyncState(Level.OVERWORLD, chunk0Pos));
        assertFalse(manager.shouldRenderDynamicModel(Level.OVERWORLD, chunk0Pos));
        assertEquals(ClientButtonAnimationManager.ChunkSyncState.HIDDEN_IN_CHUNK,
                manager.getChunkSyncState(Level.OVERWORLD, chunk1Pos));
        assertEquals(ClientButtonAnimationManager.ChunkSyncState.HIDDEN_IN_CHUNK,
                manager.getChunkSyncState(Level.NETHER, netherPos));
    }

    @Test
    void testClearDimensionAndDimensionSwitchPurgeOrphanedSyncStateAndPreserveOtherDimensions() throws Exception {
        ClientButtonAnimationManager manager = new ClientButtonAnimationManager();
        List<String> events = new ArrayList<>();
        ClientButtonAnimationManager.AnimationLifecycleListener listener =
                (dim, pos, active) -> events.add(dim + "@" + pos.toShortString() + ":" + active);
        manager.addLifecycleListener(listener);

        String prefixedOtherDim = OVERWORLD + "_extra";
        BlockPos liveHiddenPos = new BlockPos(1, 64, 1);
        BlockPos livePendingRestorePos = new BlockPos(2, 64, 2);
        BlockPos orphanPos = new BlockPos(9, 64, 9);
        BlockPos otherDimPos = new BlockPos(3, 64, 3);
        BlockPos prefixedDimPos = new BlockPos(4, 64, 4);

        // 1. Live HIDDEN_IN_CHUNK and PENDING_RESTORE in OVERWORLD
        manager.startOrUpdate(Level.OVERWORLD, liveHiddenPos, ClientButtonAnimationManager.AnimationKind.PRESS,
                "OFF", "ON", 0f, 1f, 10L, 20, EasingCurves.EasingType.LINEAR);
        assertTrue(manager.onSectionCompilerCheck(Level.OVERWORLD, liveHiddenPos));

        manager.startOrUpdate(Level.OVERWORLD, livePendingRestorePos, ClientButtonAnimationManager.AnimationKind.PRESS,
                "OFF", "ON", 0f, 1f, 10L, 4, EasingCurves.EasingType.LINEAR);
        assertTrue(manager.onSectionCompilerCheck(Level.OVERWORLD, livePendingRestorePos));
        manager.tick(Level.OVERWORLD, 14L);
        assertEquals(ClientButtonAnimationManager.ChunkSyncState.PENDING_RESTORE,
                manager.getChunkSyncState(Level.OVERWORLD, livePendingRestorePos));

        // 2. Live entries in NETHER and a dimension sharing OVERWORLD as a prefix
        manager.startOrUpdate(Level.NETHER, otherDimPos, ClientButtonAnimationManager.AnimationKind.PRESS,
                "OFF", "ON", 0f, 1f, 10L, 20, EasingCurves.EasingType.LINEAR);
        assertTrue(manager.onSectionCompilerCheck(Level.NETHER, otherDimPos));

        manager.startOrUpdate(prefixedOtherDim, prefixedDimPos, ClientButtonAnimationManager.AnimationKind.PRESS,
                "OFF", "ON", 0f, 1f, 10L, 4, EasingCurves.EasingType.LINEAR);
        assertTrue(manager.onSectionCompilerCheck(prefixedOtherDim, prefixedDimPos));
        manager.tick(prefixedOtherDim, 14L);
        assertEquals(ClientButtonAnimationManager.ChunkSyncState.PENDING_RESTORE,
                manager.getChunkSyncState(prefixedOtherDim, prefixedDimPos));

        // 3. Inject orphaned sync record + restoreNotifiedKey in OVERWORLD (detached from registry)
        injectOrphanedSyncState(manager, OVERWORLD, orphanPos,
                ClientButtonAnimationManager.ChunkSyncState.PENDING_RESTORE, 14L);
        assertEquals(ClientButtonAnimationManager.ChunkSyncState.PENDING_RESTORE,
                manager.getChunkSyncState(Level.OVERWORLD, orphanPos));

        // clearDimension(ResourceKey<Level>) must:
        // - notify active=false ONLY for liveHiddenPos (not duplicate for livePendingRestorePos)
        // - purge live and orphaned sync state + restoreNotifiedKeys in OVERWORLD
        // - preserve NETHER and OVERWORLD_extra (prefix isolation via "dimensionId|")
        events.clear();
        manager.clearDimension(Level.OVERWORLD);
        assertEquals(List.of(OVERWORLD + "@" + liveHiddenPos.toShortString() + ":false"), events,
                "clearDimension must preserve anti-duplicate notification for PENDING_RESTORE entries");
        assertNull(manager.getChunkSyncState(Level.OVERWORLD, liveHiddenPos));
        assertNull(manager.getChunkSyncState(Level.OVERWORLD, livePendingRestorePos));
        assertNull(manager.getChunkSyncState(Level.OVERWORLD, orphanPos));
        assertFalse(hasRestoreNotifiedKey(manager, OVERWORLD, livePendingRestorePos));
        assertFalse(hasRestoreNotifiedKey(manager, OVERWORLD, orphanPos));

        assertEquals(ClientButtonAnimationManager.ChunkSyncState.HIDDEN_IN_CHUNK,
                manager.getChunkSyncState(Level.NETHER, otherDimPos));
        assertEquals(ClientButtonAnimationManager.ChunkSyncState.PENDING_RESTORE,
                manager.getChunkSyncState(prefixedOtherDim, prefixedDimPos));
        assertTrue(hasRestoreNotifiedKey(manager, prefixedOtherDim, prefixedDimPos),
                "Prefix-sharing dimension restoreNotifiedKeys must not be removed");

        // 4. clearDimension(String) clears prefixedOtherDim including its restoreNotifiedKeys
        manager.clearDimension(prefixedOtherDim);
        assertNull(manager.getChunkSyncState(prefixedOtherDim, prefixedDimPos));
        assertFalse(hasRestoreNotifiedKey(manager, prefixedOtherDim, prefixedDimPos));
        assertEquals(ClientButtonAnimationManager.ChunkSyncState.HIDDEN_IN_CHUNK,
                manager.getChunkSyncState(Level.NETHER, otherDimPos));

        // 5. tickActiveDimension and onActiveDimensionObserved purge orphaned sync state on dimension switch
        BlockPos switchOrphanOverworld = new BlockPos(11, 64, 11);
        BlockPos switchOrphanNether = new BlockPos(12, 64, 12);
        manager.onActiveDimensionObserved(Level.OVERWORLD);
        injectOrphanedSyncState(manager, OVERWORLD, switchOrphanOverworld,
                ClientButtonAnimationManager.ChunkSyncState.HIDDEN_IN_CHUNK, -1L);
        manager.tickActiveDimension(Level.NETHER, 20L);
        assertNull(manager.getChunkSyncState(Level.OVERWORLD, switchOrphanOverworld),
                "tickActiveDimension switch must clear orphaned sync state from previous dimension");
        assertFalse(hasRestoreNotifiedKey(manager, OVERWORLD, switchOrphanOverworld));
        assertEquals(ClientButtonAnimationManager.ChunkSyncState.HIDDEN_IN_CHUNK,
                manager.getChunkSyncState(Level.NETHER, otherDimPos));

        injectOrphanedSyncState(manager, NETHER, switchOrphanNether,
                ClientButtonAnimationManager.ChunkSyncState.PENDING_RESTORE, 20L);
        manager.onActiveDimensionObserved((ResourceKey<Level>) null);
        assertNull(manager.getChunkSyncState(Level.NETHER, otherDimPos));
        assertNull(manager.getChunkSyncState(Level.NETHER, switchOrphanNether));
        assertFalse(hasRestoreNotifiedKey(manager, NETHER, switchOrphanNether));

        manager.removeLifecycleListener(listener);
    }

    @SuppressWarnings("unchecked")
    private static void injectOrphanedSyncState(
            ClientButtonAnimationManager manager,
            String dimensionId,
            BlockPos pos,
            ClientButtonAnimationManager.ChunkSyncState state,
            long restoreStartTick
    ) throws Exception {
        Field statesField = ClientButtonAnimationManager.class.getDeclaredField("chunkSyncStates");
        statesField.setAccessible(true);
        Map<String, Map<BlockPos, Object>> syncStates =
                (Map<String, Map<BlockPos, Object>>) statesField.get(manager);
        Class<?> recordClass = Class.forName(
                ClientButtonAnimationManager.class.getName() + "$ChunkSyncRecord"
        );
        Constructor<?> ctor = recordClass.getDeclaredConstructor(
                ClientButtonAnimationManager.ChunkSyncState.class, long.class
        );
        ctor.setAccessible(true);
        Object record = ctor.newInstance(state, restoreStartTick);
        syncStates.computeIfAbsent(dimensionId, ignored -> new ConcurrentHashMap<>()).put(pos.immutable(), record);

        Field notifiedField = ClientButtonAnimationManager.class.getDeclaredField("restoreNotifiedKeys");
        notifiedField.setAccessible(true);
        Set<String> notifiedKeys = (Set<String>) notifiedField.get(manager);
        notifiedKeys.add(dimensionId + "|" + pos.asLong());
    }

    @SuppressWarnings("unchecked")
    private static boolean hasRestoreNotifiedKey(
            ClientButtonAnimationManager manager,
            String dimensionId,
            BlockPos pos
    ) throws Exception {
        Field notifiedField = ClientButtonAnimationManager.class.getDeclaredField("restoreNotifiedKeys");
        notifiedField.setAccessible(true);
        Set<String> notifiedKeys = (Set<String>) notifiedField.get(manager);
        return notifiedKeys.contains(dimensionId + "|" + pos.asLong());
    }

    @Test
    void testArticulatedKinematicHelpersProduceExpectedTransforms() {
        ClientButtonAnimationManager.AnimationEntry coverEntry = new ClientButtonAnimationManager.AnimationEntry(
                OVERWORLD,
                BlockPos.ZERO,
                ClientButtonAnimationManager.AnimationKind.COVER_HINGE,
                "CLOSED",
                "OPEN",
                0.0f,
                1.0f,
                0L,
                8,
                0L,
                EasingCurves.EasingType.EASE_OUT_BACK
        );
        assertEquals(0.0f, SafeEmergencyButtonArticulatedRenderer.computeCoverHingeDegrees(coverEntry, 0.0f), EPSILON);
        assertEquals(-SafeEmergencyButtonArticulatedRenderer.MAX_COVER_OPEN_DEGREES,
                SafeEmergencyButtonArticulatedRenderer.computeCoverHingeDegrees(coverEntry, 1.0f), EPSILON);

        ClientButtonAnimationManager.AnimationEntry lanternEntry = new ClientButtonAnimationManager.AnimationEntry(
                OVERWORLD,
                BlockPos.ZERO,
                ClientButtonAnimationManager.AnimationKind.LANTERN_SWING,
                "IDLE",
                "PRESSED",
                0.0f,
                1.0f,
                0L,
                14,
                0L,
                EasingCurves.EasingType.SPRING
        );
        assertEquals(0.0f, LanternButtonArticulatedRenderer.computeSwingAngleDegrees(lanternEntry, 1.0f, 1.0f), EPSILON);
        assertTrue(Math.abs(LanternButtonArticulatedRenderer.computeSwingAngleDegrees(lanternEntry, 1.09f, 0.4f)) > 0.1f);
        assertEquals(-LanternButtonArticulatedRenderer.MAX_PULL_OFFSET,
                LanternButtonArticulatedRenderer.computeVerticalPullOffset(1.0f), EPSILON);

        // Trophy spring: overshoots wall recoil & head nod mid-press and settles cleanly at rest on release
        ClientButtonAnimationManager.AnimationEntry trophyPress = new ClientButtonAnimationManager.AnimationEntry(
                OVERWORLD,
                BlockPos.ZERO,
                ClientButtonAnimationManager.AnimationKind.TROPHY_SPRING,
                "IDLE",
                "PRESSED",
                0.0f,
                1.0f,
                0L,
                ClientButtonAnimationObserver.TROPHY_PRESS_DURATION_TICKS,
                0L,
                EasingCurves.EasingType.EASE_OUT_BACK
        );
        float trophyMidRaw = 0.6f;
        float trophyMidEased = EasingCurves.easeOutBack(trophyMidRaw);
        TrophyButtonArticulatedRenderer.TrophyPose trophyMidPose =
                TrophyButtonArticulatedRenderer.computeTrophyPose(trophyPress, trophyMidEased, trophyMidEased, trophyMidRaw);
        assertTrue(trophyMidPose.recoilOffset() > TrophyButtonArticulatedRenderer.MAX_WALL_RECOIL,
                "Expected ease-out-back trophy recoil to overshoot max recoil mid-press");
        assertTrue(trophyMidPose.pitchDegrees() > TrophyButtonArticulatedRenderer.MAX_HEAD_NOD_DEGREES,
                "Expected trophy head/jaw nod pitch to overshoot mid-press");
        assertTrue(Math.abs(trophyMidPose.yawDegrees()) > 0.1f,
                "Expected organic head-shake yaw during trophy spring impulse");
        assertTrue(trophyMidPose.scaleDepth() < 1.0f && trophyMidPose.scaleWidth() > 1.0f,
                "Expected volume-preserving depth squash and lateral bulge on trophy impact");

        ClientButtonAnimationManager.AnimationEntry trophyRelease = new ClientButtonAnimationManager.AnimationEntry(
                OVERWORLD,
                BlockPos.ZERO,
                ClientButtonAnimationManager.AnimationKind.TROPHY_SPRING,
                "PRESSED",
                "IDLE",
                1.0f,
                0.0f,
                0L,
                ClientButtonAnimationObserver.TROPHY_RELEASE_DURATION_TICKS,
                0L,
                EasingCurves.EasingType.SPRING
        );
        TrophyButtonArticulatedRenderer.TrophyPose trophyEndPose =
                TrophyButtonArticulatedRenderer.computeTrophyPose(trophyRelease, 0.0f, 1.0f, 1.0f);
        assertEquals(0.0f, trophyEndPose.recoilOffset(), EPSILON);
        assertEquals(0.0f, trophyEndPose.pitchDegrees(), EPSILON);
        assertEquals(0.0f, trophyEndPose.yawDegrees(), EPSILON);
        assertEquals(1.0f, trophyEndPose.scaleDepth(), EPSILON);
        assertEquals(TrophyButtonArticulatedRenderer.TrophyPose.REST,
                TrophyButtonArticulatedRenderer.computeTrophyPose(coverEntry, 0.5f, 0.5f, 0.5f));

        // Decorative prop bounce: bottom-anchored squash on press, lively hop & wobble on release, clean rest at end
        ClientButtonAnimationManager.AnimationEntry propPress = new ClientButtonAnimationManager.AnimationEntry(
                OVERWORLD,
                BlockPos.ZERO,
                ClientButtonAnimationManager.AnimationKind.PROP_BOUNCE,
                "IDLE",
                "PRESSED",
                0.0f,
                1.0f,
                0L,
                ClientButtonAnimationObserver.PROP_PRESS_DURATION_TICKS,
                0L,
                EasingCurves.EasingType.EASE_OUT_BACK
        );
        float propPressEased = EasingCurves.easeOutBack(0.6f);
        DecorativePropArticulatedRenderer.PropPose propPressPose =
                DecorativePropArticulatedRenderer.computePropPose(propPress, propPressEased, propPressEased, 0.6f);
        assertEquals(0.0f, propPressPose.verticalOffset(), EPSILON,
                "Pressing a tabletop prop must stay firmly planted at Y=0");
        assertTrue(propPressPose.scaleY() < 1.0f && propPressPose.scaleXZ() > 1.0f,
                "Expected volume-preserving vertical squash and radial bulge on prop press");

        ClientButtonAnimationManager.AnimationEntry propRelease = new ClientButtonAnimationManager.AnimationEntry(
                OVERWORLD,
                BlockPos.ZERO,
                ClientButtonAnimationManager.AnimationKind.PROP_BOUNCE,
                "PRESSED",
                "IDLE",
                1.0f,
                0.0f,
                0L,
                ClientButtonAnimationObserver.PROP_RELEASE_DURATION_TICKS,
                0L,
                EasingCurves.EasingType.SPRING
        );
        float propRelEased = EasingCurves.spring(0.35f);
        float propRelInterp = 1.0f - propRelEased;
        DecorativePropArticulatedRenderer.PropPose propRelMid =
                DecorativePropArticulatedRenderer.computePropPose(propRelease, propRelInterp, propRelEased, 0.35f);
        assertTrue(propRelMid.verticalOffset() > 0.0f, "Expected subtle upward rebound hop on prop release");
        assertTrue(Math.abs(propRelMid.tiltXDegrees()) > 0.1f, "Expected damped tabletop wobble on prop release");

        DecorativePropArticulatedRenderer.PropPose propRelEnd =
                DecorativePropArticulatedRenderer.computePropPose(propRelease, 0.0f, 1.0f, 1.0f);
        assertEquals(0.0f, propRelEnd.verticalOffset(), EPSILON);
        assertEquals(1.0f, propRelEnd.scaleY(), EPSILON);
        assertEquals(1.0f, propRelEnd.scaleXZ(), EPSILON);
        assertEquals(0.0f, propRelEnd.tiltXDegrees(), EPSILON);
        assertEquals(DecorativePropArticulatedRenderer.PropPose.REST,
                DecorativePropArticulatedRenderer.computePropPose(coverEntry, 0.5f, 0.5f, 0.5f));
    }

    @Test
    void testDimensionSwitchAutomaticallyClearsPreviousDimension() {
        ClientButtonAnimationManager manager = new ClientButtonAnimationManager();
        BlockPos overworldPos = new BlockPos(12, 64, -8);
        BlockPos netherPos = new BlockPos(3, 70, 5);

        manager.startOrUpdate(
                OVERWORLD,
                overworldPos,
                ClientButtonAnimationManager.AnimationKind.PRESS,
                "UNPRESSED",
                "PRESSED",
                0.0f,
                1.0f,
                100L,
                20,
                EasingCurves.EasingType.EASE_OUT_CUBIC
        );
        manager.tickActiveDimension(OVERWORLD, 101L);
        assertEquals(OVERWORLD, manager.getLastActiveDimensionId());
        assertEquals(1, manager.activeCount(OVERWORLD));

        // Switching to Nether must automatically clear Overworld entries
        manager.tickActiveDimension(NETHER, 102L);
        assertEquals(NETHER, manager.getLastActiveDimensionId());
        assertEquals(0, manager.activeCount(OVERWORLD));
        assertFalse(manager.hasActiveAnimations(OVERWORLD));
        assertEquals(0, manager.activeCount());

        // New Nether animations remain active while staying in Nether
        manager.startOrUpdate(
                NETHER,
                netherPos,
                ClientButtonAnimationManager.AnimationKind.COVER_HINGE,
                "CLOSED",
                "OPEN",
                0.0f,
                1.0f,
                102L,
                20,
                EasingCurves.EasingType.EASE_OUT_BACK
        );
        manager.tickActiveDimension(NETHER, 103L);
        assertEquals(1, manager.activeCount(NETHER));

        // Switching back to Overworld clears Nether entries
        manager.tickActiveDimension(OVERWORLD, 104L);
        assertEquals(OVERWORLD, manager.getLastActiveDimensionId());
        assertEquals(0, manager.activeCount(NETHER));
        assertEquals(0, manager.activeCount());
    }

    @Test
    void testNullLevelClearsPreviousDimensionAndResetsActiveDimension() {
        ClientButtonAnimationManager manager = new ClientButtonAnimationManager();
        BlockPos pos = new BlockPos(7, 64, 9);

        manager.startOrUpdate(
                OVERWORLD,
                pos,
                ClientButtonAnimationManager.AnimationKind.PRESS,
                "UNPRESSED",
                "PRESSED",
                0.0f,
                1.0f,
                200L,
                20,
                EasingCurves.EasingType.EASE_OUT_CUBIC
        );
        manager.tickActiveDimension(OVERWORLD, 201L);
        assertEquals(OVERWORLD, manager.getLastActiveDimensionId());
        assertEquals(1, manager.activeCount(OVERWORLD));

        // Leaving world (level == null) clears previous dimension and resets tracked dimension
        manager.tickActiveDimension((String) null, 202L);
        assertNull(manager.getLastActiveDimensionId());
        assertEquals(0, manager.activeCount(OVERWORLD));
        assertEquals(0, manager.activeCount());

        // Also verify ClientButtonAnimationRenderer.onClientTick(null) cleans up INSTANCE
        ClientButtonAnimationManager.INSTANCE.clearAll();
        try {
            ClientButtonAnimationManager.INSTANCE.startOrUpdate(
                    OVERWORLD,
                    pos,
                    ClientButtonAnimationManager.AnimationKind.PRESS,
                    "UNPRESSED",
                    "PRESSED",
                    0.0f,
                    1.0f,
                    300L,
                    20,
                    EasingCurves.EasingType.EASE_OUT_CUBIC
            );
            ClientButtonAnimationManager.INSTANCE.onActiveDimensionObserved(OVERWORLD);
            assertEquals(1, ClientButtonAnimationManager.INSTANCE.activeCount(OVERWORLD));

            ClientButtonAnimationRenderer.onClientTick(null);
            assertNull(ClientButtonAnimationManager.INSTANCE.getLastActiveDimensionId());
            assertEquals(0, ClientButtonAnimationManager.INSTANCE.activeCount(OVERWORLD));
            assertEquals(0, ClientButtonAnimationManager.INSTANCE.activeCount());
        } finally {
            ClientButtonAnimationManager.INSTANCE.clearAll();
        }
    }

    @Test
    void testExactCoordinateQueryAndLifecycleListenerCallbacks() {
        ClientButtonAnimationManager manager = new ClientButtonAnimationManager(2, 200L);
        List<String> events = new ArrayList<>();
        ClientButtonAnimationManager.AnimationLifecycleListener listener =
                (dim, pos, active) -> events.add(dim + "@" + pos.toShortString() + ":" + active);
        manager.addLifecycleListener(listener);

        BlockPos posA = new BlockPos(1, 64, 2);
        BlockPos posB = new BlockPos(3, 64, 4);
        BlockPos posC = new BlockPos(5, 64, 6);

        assertFalse(manager.hasAnyActiveAnimations());
        assertFalse(manager.isAnimating(OVERWORLD, posA));

        // Start animation at posA -> fires active=true
        manager.startOrUpdate(
                OVERWORLD, posA, ClientButtonAnimationManager.AnimationKind.PRESS,
                "UNPRESSED", "PRESSED", 0.0f, 1.0f, 10L, 5, EasingCurves.EasingType.EASE_OUT_CUBIC
        );
        assertTrue(manager.hasAnyActiveAnimations());
        assertTrue(manager.isAnimating(OVERWORLD, posA));
        assertFalse(manager.isAnimating(NETHER, posA));
        assertFalse(manager.isAnimating(OVERWORLD, posB));
        assertEquals(List.of(OVERWORLD + "@" + posA.toShortString() + ":true"), events);

        // Retriggering posA while active does not emit duplicate active=true
        manager.startOrUpdate(
                OVERWORLD, posA, ClientButtonAnimationManager.AnimationKind.PRESS,
                "PRESSED", "UNPRESSED", 1.0f, 0.0f, 12L, 8, EasingCurves.EasingType.EASE_OUT_BACK
        );
        assertEquals(1, events.size());

        // Start posB, then posC -> evicts posA (active=false) and starts posC (active=true)
        manager.startOrUpdate(
                OVERWORLD, posB, ClientButtonAnimationManager.AnimationKind.PRESS,
                "UNPRESSED", "PRESSED", 0.0f, 1.0f, 12L, 5, EasingCurves.EasingType.EASE_OUT_CUBIC
        );
        manager.startOrUpdate(
                OVERWORLD, posC, ClientButtonAnimationManager.AnimationKind.PRESS,
                "UNPRESSED", "PRESSED", 0.0f, 1.0f, 13L, 10, EasingCurves.EasingType.EASE_OUT_CUBIC
        );
        assertFalse(manager.isAnimating(OVERWORLD, posA));
        assertTrue(manager.isAnimating(OVERWORLD, posB));
        assertTrue(manager.isAnimating(OVERWORLD, posC));
        assertTrue(events.contains(OVERWORLD + "@" + posA.toShortString() + ":false"));
        assertTrue(events.contains(OVERWORLD + "@" + posC.toShortString() + ":true"));

        // Tick to 17 completes posB (start 12 + duration 5) -> fires active=false for posB
        events.clear();
        manager.tick(OVERWORLD, 17L);
        assertFalse(manager.isAnimating(OVERWORLD, posB));
        assertTrue(manager.isAnimating(OVERWORLD, posC));
        assertEquals(List.of(OVERWORLD + "@" + posB.toShortString() + ":false"), events);

        // clearAll notifies remaining posC -> active=false and clears anyActive flag
        events.clear();
        manager.clearAll();
        assertFalse(manager.hasAnyActiveAnimations());
        assertFalse(manager.isAnimating(OVERWORLD, posC));
        assertEquals(List.of(OVERWORLD + "@" + posC.toShortString() + ":false"), events);

        manager.removeLifecycleListener(listener);
    }

    @Test
    void testSurfaceAnchoredPressTransformNeverClipsSupportFaceAndSettlesCleanly() {
        ClientButtonAnimationManager.AnimationEntry pressEntry = new ClientButtonAnimationManager.AnimationEntry(
                OVERWORLD,
                BlockPos.ZERO,
                ClientButtonAnimationManager.AnimationKind.PRESS,
                "UNPRESSED",
                "PRESSED",
                0.0f,
                1.0f,
                0L,
                ButtonAnimationCategory.STONE_MINERAL.profile().pressDurationTicks(),
                0L,
                EasingCurves.EasingType.EASE_OUT_CUBIC
        );
        ClientButtonAnimationManager.AnimationEntry releaseEntry = new ClientButtonAnimationManager.AnimationEntry(
                OVERWORLD,
                BlockPos.ZERO,
                ClientButtonAnimationManager.AnimationKind.PRESS,
                "PRESSED",
                "UNPRESSED",
                1.0f,
                0.0f,
                0L,
                ButtonAnimationCategory.STONE_MINERAL.profile().releaseDurationTicks(),
                0L,
                EasingCurves.EasingType.EASE_OUT_BACK
        );

        List<ClientButtonAnimationRenderer.PressAnimationProfile> profiles = new ArrayList<>();
        for (ButtonAnimationCategory category : ButtonAnimationCategory.values()) {
            profiles.add(category.profile().toPressAnimationProfile());
        }
        profiles.add(ClientButtonAnimationRenderer.CONSOLE_PROFILE);
        profiles.add(ClientButtonAnimationRenderer.DOORBELL_PROFILE);
        profiles.add(ClientButtonAnimationRenderer.LETTER_PROFILE);
        profiles.add(ClientButtonAnimationRenderer.LAMP_PROFILE);

        for (ClientButtonAnimationRenderer.PressAnimationProfile profile : profiles) {
            for (int step = 0; step <= 20; step++) {
                float raw = step / 20.0f;
                float pressEased = EasingCurves.easeOutCubic(raw);
                float releaseEased = EasingCurves.easeOutBack(raw);

                for (ClientButtonAnimationManager.AnimationEntry entry : List.of(pressEntry, releaseEntry)) {
                    float eased = entry == pressEntry ? pressEased : releaseEased;

                    // FLOOR (pressDir = DOWN, base at y=0, button extends into y > 0)
                    ClientButtonAnimationRenderer.SurfaceAnchoredPressTransform floor =
                            ClientButtonAnimationRenderer.computeSurfaceAnchoredPressTransform(
                                    Direction.DOWN, profile, entry, eased, raw);
                    assertEquals(0.0f, floor.transformY(0.0f), EPSILON,
                            "FLOOR button base must stay welded to y=0");
                    assertTrue(floor.transformY(0.125f) >= 0.0f,
                            "FLOOR button top must never clip below y=0");

                    // CEILING (pressDir = UP, base at y=1, button extends into y < 1)
                    ClientButtonAnimationRenderer.SurfaceAnchoredPressTransform ceiling =
                            ClientButtonAnimationRenderer.computeSurfaceAnchoredPressTransform(
                                    Direction.UP, profile, entry, eased, raw);
                    assertEquals(1.0f, ceiling.transformY(1.0f), EPSILON,
                            "CEILING button base must stay welded to y=1");
                    assertTrue(ceiling.transformY(0.875f) <= 1.0f,
                            "CEILING button bottom must never clip above y=1");

                    // WALL facing NORTH (pressDir = SOUTH, base at z=1, button extends into z < 1)
                    ClientButtonAnimationRenderer.SurfaceAnchoredPressTransform wallNorth =
                            ClientButtonAnimationRenderer.computeSurfaceAnchoredPressTransform(
                                    Direction.SOUTH, profile, entry, eased, raw);
                    assertEquals(1.0f, wallNorth.transformZ(1.0f), EPSILON);
                    assertTrue(wallNorth.transformZ(0.875f) <= 1.0f);

                    // WALL facing SOUTH (pressDir = NORTH, base at z=0, button extends into z > 0)
                    ClientButtonAnimationRenderer.SurfaceAnchoredPressTransform wallSouth =
                            ClientButtonAnimationRenderer.computeSurfaceAnchoredPressTransform(
                                    Direction.NORTH, profile, entry, eased, raw);
                    assertEquals(0.0f, wallSouth.transformZ(0.0f), EPSILON);
                    assertTrue(wallSouth.transformZ(0.125f) >= 0.0f);

                    // WALL facing WEST (pressDir = EAST, base at x=1, button extends into x < 1)
                    ClientButtonAnimationRenderer.SurfaceAnchoredPressTransform wallWest =
                            ClientButtonAnimationRenderer.computeSurfaceAnchoredPressTransform(
                                    Direction.EAST, profile, entry, eased, raw);
                    assertEquals(1.0f, wallWest.transformX(1.0f), EPSILON);
                    assertTrue(wallWest.transformX(0.875f) <= 1.0f);

                    // WALL facing EAST (pressDir = WEST, base at x=0, button extends into x > 0)
                    ClientButtonAnimationRenderer.SurfaceAnchoredPressTransform wallEast =
                            ClientButtonAnimationRenderer.computeSurfaceAnchoredPressTransform(
                                    Direction.WEST, profile, entry, eased, raw);
                    assertEquals(0.0f, wallEast.transformX(0.0f), EPSILON);
                    assertTrue(wallEast.transformX(0.125f) >= 0.0f);
                }
            }

            // At completion (raw = 1, eased = 1), transform must converge cleanly to (1, 1, 1) for zero-snap handoff
            for (ClientButtonAnimationManager.AnimationEntry entry : List.of(pressEntry, releaseEntry)) {
                ClientButtonAnimationRenderer.SurfaceAnchoredPressTransform endTransform =
                        ClientButtonAnimationRenderer.computeSurfaceAnchoredPressTransform(
                                Direction.DOWN, profile, entry, 1.0f, 1.0f);
                assertEquals(1.0f, endTransform.scaleX(), EPSILON);
                assertEquals(1.0f, endTransform.scaleY(), EPSILON);
                assertEquals(1.0f, endTransform.scaleZ(), EPSILON);
            }
        }
    }

    @Test
    void testChunkSyncMutualExclusionLifecycleZeroGhostingZeroFlicker() {
        ClientButtonAnimationManager manager = new ClientButtonAnimationManager();
        BlockPos pos = new BlockPos(12, 65, -8);
        List<String> events = new ArrayList<>();
        ClientButtonAnimationManager.AnimationLifecycleListener listener =
                (dim, p, active) -> events.add(dim + "@" + p.toShortString() + ":" + active);
        manager.addLifecycleListener(listener);

        // 1. Start animation -> enters PENDING_HIDE; dynamic render MUST stay suppressed until chunk rebuild runs
        manager.startOrUpdate(
                OVERWORLD, pos, ClientButtonAnimationManager.AnimationKind.PRESS,
                "UNPRESSED", "PRESSED", 0.0f, 1.0f, 100L, 4, EasingCurves.EasingType.EASE_OUT_CUBIC
        );
        assertEquals(ClientButtonAnimationManager.ChunkSyncState.PENDING_HIDE, manager.getChunkSyncState(OVERWORLD, pos));
        assertFalse(manager.shouldRenderDynamicModel(OVERWORLD, pos),
                "Dynamic model must NOT render before SectionCompiler confirms static block is hidden");
        assertEquals(List.of(OVERWORLD + "@" + pos.toShortString() + ":true"), events);

        // 2. SectionCompiler bakes section -> skips static block (returns true) and transitions to HIDDEN_IN_CHUNK
        assertTrue(manager.onSectionCompilerCheck(OVERWORLD, pos));
        assertEquals(ClientButtonAnimationManager.ChunkSyncState.HIDDEN_IN_CHUNK, manager.getChunkSyncState(OVERWORLD, pos));
        assertTrue(manager.shouldRenderDynamicModel(OVERWORLD, pos),
                "Dynamic model must render once SectionCompiler has hidden the static block");
        // Subsequent section rebuilds while animating continue to skip static block
        assertTrue(manager.onSectionCompilerCheck(OVERWORLD, pos));

        // 3. Animation completes at tick 104 -> enters PENDING_RESTORE, fires active=false once, holds dynamic model
        events.clear();
        manager.tick(OVERWORLD, 104L);
        assertEquals(ClientButtonAnimationManager.ChunkSyncState.PENDING_RESTORE, manager.getChunkSyncState(OVERWORLD, pos));
        assertTrue(manager.isPendingRestore(OVERWORLD, pos));
        assertTrue(manager.shouldRenderDynamicModel(OVERWORLD, pos),
                "Dynamic model must hold final pose during PENDING_RESTORE to avoid blink-out flicker");
        assertEquals(List.of(OVERWORLD + "@" + pos.toShortString() + ":false"), events);

        // 4. SectionCompiler re-bakes section -> returns false (static block restored) and removes entry with NO duplicate event
        events.clear();
        assertFalse(manager.onSectionCompilerCheck(OVERWORLD, pos));
        assertNull(manager.getChunkSyncState(OVERWORLD, pos));
        assertFalse(manager.shouldRenderDynamicModel(OVERWORLD, pos));
        assertNull(manager.get(OVERWORLD, pos));
        assertEquals(0, manager.activeCount());
        assertTrue(events.isEmpty(), "Completing PENDING_RESTORE must not fire a duplicate active=false event");

        manager.removeLifecycleListener(listener);
    }

    @Test
    void testSodiumDegradationNeverRendersDynamicModelWhenSectionCompilerNeverFires() {
        ClientButtonAnimationManager manager = new ClientButtonAnimationManager();
        BlockPos pos = new BlockPos(3, 64, 9);

        manager.startOrUpdate(
                OVERWORLD, pos, ClientButtonAnimationManager.AnimationKind.PRESS,
                "UNPRESSED", "PRESSED", 0.0f, 1.0f, 50L, 4, EasingCurves.EasingType.EASE_OUT_CUBIC
        );
        assertEquals(ClientButtonAnimationManager.ChunkSyncState.PENDING_HIDE, manager.getChunkSyncState(OVERWORLD, pos));
        assertFalse(manager.shouldRenderDynamicModel(OVERWORLD, pos));

        // Tick through mid-animation without SectionCompiler ever firing (simulating Sodium/Embeddium chunk builder)
        manager.tick(OVERWORLD, 52L);
        assertEquals(ClientButtonAnimationManager.ChunkSyncState.PENDING_HIDE, manager.getChunkSyncState(OVERWORLD, pos));
        assertFalse(manager.shouldRenderDynamicModel(OVERWORLD, pos));

        // On completion, PENDING_HIDE entry is removed directly (never enters PENDING_RESTORE)
        manager.tick(OVERWORLD, 54L);
        assertNull(manager.getChunkSyncState(OVERWORLD, pos));
        assertNull(manager.get(OVERWORLD, pos));
        assertEquals(0, manager.activeCount());
    }

    @Test
    void testPendingRestoreTimeoutEvictsEntryAndRetriggerPromotesBackToHidden() {
        ClientButtonAnimationManager manager = new ClientButtonAnimationManager();
        BlockPos posA = new BlockPos(1, 64, 1);
        BlockPos posB = new BlockPos(2, 64, 2);
        List<String> events = new ArrayList<>();
        ClientButtonAnimationManager.AnimationLifecycleListener listener =
                (dim, p, active) -> events.add(dim + "@" + p.toShortString() + ":" + active);
        manager.addLifecycleListener(listener);

        // Part 1: PENDING_RESTORE timeout eviction when SectionCompiler never runs again
        manager.startOrUpdate(
                OVERWORLD, posA, ClientButtonAnimationManager.AnimationKind.PRESS,
                "UNPRESSED", "PRESSED", 0.0f, 1.0f, 10L, 4, EasingCurves.EasingType.LINEAR
        );
        assertTrue(manager.onSectionCompilerCheck(OVERWORLD, posA));
        events.clear();
        manager.tick(OVERWORLD, 14L);
        assertEquals(ClientButtonAnimationManager.ChunkSyncState.PENDING_RESTORE, manager.getChunkSyncState(OVERWORLD, posA));
        assertEquals(List.of(OVERWORLD + "@" + posA.toShortString() + ":false"), events);

        events.clear();
        manager.tick(OVERWORLD, 14L + ClientButtonAnimationManager.DEFAULT_RESTORE_TIMEOUT_TICKS - 1L);
        assertEquals(ClientButtonAnimationManager.ChunkSyncState.PENDING_RESTORE, manager.getChunkSyncState(OVERWORLD, posA));

        manager.tick(OVERWORLD, 14L + ClientButtonAnimationManager.DEFAULT_RESTORE_TIMEOUT_TICKS);
        assertNull(manager.getChunkSyncState(OVERWORLD, posA));
        assertNull(manager.get(OVERWORLD, posA));
        assertTrue(events.isEmpty(), "Timeout eviction of PENDING_RESTORE must not duplicate active=false");

        // Part 2: Re-triggering while in PENDING_RESTORE transitions directly back to HIDDEN_IN_CHUNK
        manager.startOrUpdate(
                OVERWORLD, posB, ClientButtonAnimationManager.AnimationKind.PRESS,
                "UNPRESSED", "PRESSED", 0.0f, 1.0f, 100L, 4, EasingCurves.EasingType.LINEAR
        );
        assertTrue(manager.onSectionCompilerCheck(OVERWORLD, posB));
        manager.tick(OVERWORLD, 104L);
        assertEquals(ClientButtonAnimationManager.ChunkSyncState.PENDING_RESTORE, manager.getChunkSyncState(OVERWORLD, posB));

        events.clear();
        manager.startOrUpdate(
                OVERWORLD, posB, ClientButtonAnimationManager.AnimationKind.PRESS,
                "PRESSED", "UNPRESSED", 1.0f, 0.0f, 105L, 4, EasingCurves.EasingType.LINEAR
        );
        assertEquals(ClientButtonAnimationManager.ChunkSyncState.HIDDEN_IN_CHUNK, manager.getChunkSyncState(OVERWORLD, posB));
        assertTrue(manager.shouldRenderDynamicModel(OVERWORLD, posB),
                "Re-triggering during PENDING_RESTORE must stay HIDDEN_IN_CHUNK without flickering");
        assertTrue(manager.onSectionCompilerCheck(OVERWORLD, posB));

        manager.removeLifecycleListener(listener);
    }

    @Test
    void testAllArticulatedRenderersConvergeStrictlyToRestAtEndpoints() {
        // 1. TrophyButtonArticulatedRenderer (press & release endpoints == REST, recoil applied mid-press)
        ClientButtonAnimationManager.AnimationEntry trophyPress = new ClientButtonAnimationManager.AnimationEntry(
                OVERWORLD, BlockPos.ZERO, ClientButtonAnimationManager.AnimationKind.TROPHY_SPRING,
                "IDLE", "PRESSED", 0.0f, 1.0f, 0L,
                ClientButtonAnimationObserver.TROPHY_PRESS_DURATION_TICKS, 0L, EasingCurves.EasingType.EASE_OUT_BACK
        );
        ClientButtonAnimationManager.AnimationEntry trophyRelease = new ClientButtonAnimationManager.AnimationEntry(
                OVERWORLD, BlockPos.ZERO, ClientButtonAnimationManager.AnimationKind.TROPHY_SPRING,
                "PRESSED", "IDLE", 1.0f, 0.0f, 0L,
                ClientButtonAnimationObserver.TROPHY_RELEASE_DURATION_TICKS, 0L, EasingCurves.EasingType.SPRING
        );
        assertTrophyPoseRest(TrophyButtonArticulatedRenderer.computeTrophyPose(trophyPress, 0.0f, 0.0f, 0.0f));
        assertTrophyPoseRest(TrophyButtonArticulatedRenderer.computeTrophyPose(trophyPress, 1.0f, 1.0f, 1.0f));
        assertTrophyPoseRest(TrophyButtonArticulatedRenderer.computeTrophyPose(trophyRelease, 1.0f, 0.0f, 0.0f));
        assertTrophyPoseRest(TrophyButtonArticulatedRenderer.computeTrophyPose(trophyRelease, 0.0f, 1.0f, 1.0f));
        assertEquals(0.0f, TrophyButtonArticulatedRenderer.computeWallNormalTranslation(TrophyButtonArticulatedRenderer.TrophyPose.REST), EPSILON);
        float trophyMidEased = EasingCurves.easeOutBack(0.5f);
        TrophyButtonArticulatedRenderer.TrophyPose trophyMid =
                TrophyButtonArticulatedRenderer.computeTrophyPose(trophyPress, trophyMidEased, trophyMidEased, 0.5f);
        assertTrue(trophyMid.recoilOffset() > 0.0f, "Expected positive wall recoil offset mid-press");
        assertTrue(TrophyButtonArticulatedRenderer.computeWallNormalTranslation(trophyMid) >= trophyMid.recoilOffset(),
                "Expected render wall-normal translation to incorporate recoilOffset");

        // 2. DecorativePropArticulatedRenderer (press & release endpoints == REST)
        ClientButtonAnimationManager.AnimationEntry propPress = new ClientButtonAnimationManager.AnimationEntry(
                OVERWORLD, BlockPos.ZERO, ClientButtonAnimationManager.AnimationKind.PROP_BOUNCE,
                "IDLE", "PRESSED", 0.0f, 1.0f, 0L,
                ClientButtonAnimationObserver.PROP_PRESS_DURATION_TICKS, 0L, EasingCurves.EasingType.EASE_OUT_BACK
        );
        ClientButtonAnimationManager.AnimationEntry propRelease = new ClientButtonAnimationManager.AnimationEntry(
                OVERWORLD, BlockPos.ZERO, ClientButtonAnimationManager.AnimationKind.PROP_BOUNCE,
                "PRESSED", "IDLE", 1.0f, 0.0f, 0L,
                ClientButtonAnimationObserver.PROP_RELEASE_DURATION_TICKS, 0L, EasingCurves.EasingType.SPRING
        );
        assertPropPoseRest(DecorativePropArticulatedRenderer.computePropPose(propPress, 0.0f, 0.0f, 0.0f));
        assertPropPoseRest(DecorativePropArticulatedRenderer.computePropPose(propPress, 1.0f, 1.0f, 1.0f));
        assertPropPoseRest(DecorativePropArticulatedRenderer.computePropPose(propRelease, 1.0f, 0.0f, 0.0f));
        assertPropPoseRest(DecorativePropArticulatedRenderer.computePropPose(propRelease, 0.0f, 1.0f, 1.0f));

        //? if neoforge {
        // 3. TwilightMechanismArticulatedRenderer (Carminite Reactor & Twilight Jar press & release endpoints == REST)
        ClientButtonAnimationManager.AnimationEntry twilightPress = new ClientButtonAnimationManager.AnimationEntry(
                OVERWORLD, BlockPos.ZERO, ClientButtonAnimationManager.AnimationKind.PRESS,
                "UNPRESSED", "PRESSED", 0.0f, 1.0f, 0L,
                ButtonAnimationCategory.ARTICULATED_MECHANISM.profile().pressDurationTicks(), 0L, EasingCurves.EasingType.EASE_OUT_CUBIC
        );
        ClientButtonAnimationManager.AnimationEntry twilightRelease = new ClientButtonAnimationManager.AnimationEntry(
                OVERWORLD, BlockPos.ZERO, ClientButtonAnimationManager.AnimationKind.PRESS,
                "PRESSED", "UNPRESSED", 1.0f, 0.0f, 0L,
                ButtonAnimationCategory.ARTICULATED_MECHANISM.profile().releaseDurationTicks(), 0L, EasingCurves.EasingType.EASE_OUT_BACK
        );
        assertReactorPoseRest(TwilightMechanismArticulatedRenderer.computeCarminiteReactorPose(twilightPress, 0.0f, 0.0f, 0.0f));
        assertReactorPoseRest(TwilightMechanismArticulatedRenderer.computeCarminiteReactorPose(twilightPress, 1.0f, 1.0f, 1.0f));
        assertReactorPoseRest(TwilightMechanismArticulatedRenderer.computeCarminiteReactorPose(twilightRelease, 1.0f, 0.0f, 0.0f));
        assertReactorPoseRest(TwilightMechanismArticulatedRenderer.computeCarminiteReactorPose(twilightRelease, 0.0f, 1.0f, 1.0f));

        assertJarPoseRest(TwilightMechanismArticulatedRenderer.computeJarPose(twilightPress, 0.0f, 0.0f, 0.0f));
        assertJarPoseRest(TwilightMechanismArticulatedRenderer.computeJarPose(twilightPress, 1.0f, 1.0f, 1.0f));
        assertJarPoseRest(TwilightMechanismArticulatedRenderer.computeJarPose(twilightRelease, 1.0f, 0.0f, 0.0f));
        assertJarPoseRest(TwilightMechanismArticulatedRenderer.computeJarPose(twilightRelease, 0.0f, 1.0f, 1.0f));
        //?}

        // 4. Existing articulated renderers: Lantern, Torch, SecretButton endpoint convergence
        ClientButtonAnimationManager.AnimationEntry lanternEntry = new ClientButtonAnimationManager.AnimationEntry(
                OVERWORLD, BlockPos.ZERO, ClientButtonAnimationManager.AnimationKind.LANTERN_SWING,
                "IDLE", "PRESSED", 0.0f, 1.0f, 0L, 14, 0L, EasingCurves.EasingType.SPRING
        );
        assertEquals(0.0f, LanternButtonArticulatedRenderer.computeSwingAngleDegrees(lanternEntry, 0.0f, 0.0f), EPSILON);
        assertEquals(0.0f, LanternButtonArticulatedRenderer.computeSwingAngleDegrees(lanternEntry, 1.0f, 1.0f), EPSILON);

        ClientButtonAnimationManager.AnimationEntry torchEntry = new ClientButtonAnimationManager.AnimationEntry(
                OVERWORLD, BlockPos.ZERO, ClientButtonAnimationManager.AnimationKind.TORCH_TILT,
                "IDLE", "ACTIVE", 0.0f, 1.0f, 0L, 6, 0L, EasingCurves.EasingType.EASE_OUT_BACK
        );
        assertEquals(0.0f, TorchButtonArticulatedRenderer.computeTiltDegrees(torchEntry, 1.0f, 1.0f, false), EPSILON);
        assertEquals(0.0f, TorchButtonArticulatedRenderer.computeTiltDegrees(torchEntry, 1.0f, 1.0f, true), EPSILON);

        ClientButtonAnimationManager.AnimationEntry secretEntry = new ClientButtonAnimationManager.AnimationEntry(
                OVERWORLD, BlockPos.ZERO, ClientButtonAnimationManager.AnimationKind.SECRET_SLIDE,
                "IDLE", "PRESSED", 0.0f, 1.0f, 0L, 5, 0L, EasingCurves.EasingType.SECRET_SMOOTH_SLIDE
        );
        assertEquals(0.0f, SecretButtonArticulatedRenderer.computeSlideDisplacement(secretEntry, 1.0f), EPSILON);
    }

    @Test
    void testSafeEmergencyButtonMultiPartPoseBlockstateAlignmentAndVariantTextures() {
        ClientButtonAnimationManager.AnimationEntry coverOpen = new ClientButtonAnimationManager.AnimationEntry(
                OVERWORLD, BlockPos.ZERO, ClientButtonAnimationManager.AnimationKind.COVER_HINGE,
                "CLOSED", "OPEN", 0.0f, 1.0f, 0L,
                ClientButtonAnimationObserver.COVER_OPEN_DURATION_TICKS, 0L, EasingCurves.EasingType.EASE_OUT_BACK
        );
        ClientButtonAnimationManager.AnimationEntry coverClose = new ClientButtonAnimationManager.AnimationEntry(
                OVERWORLD, BlockPos.ZERO, ClientButtonAnimationManager.AnimationKind.COVER_HINGE,
                "OPEN", "CLOSED", 1.0f, 0.0f, 0L,
                ClientButtonAnimationObserver.COVER_CLOSE_DURATION_TICKS, 0L, EasingCurves.EasingType.EASE_OUT_CUBIC
        );
        ClientButtonAnimationManager.AnimationEntry innerPress = new ClientButtonAnimationManager.AnimationEntry(
                OVERWORLD, BlockPos.ZERO, ClientButtonAnimationManager.AnimationKind.PRESS,
                "OPEN", "PRESSED", 0.0f, 1.0f, 0L,
                ClientButtonAnimationObserver.SAFE_PRESS_DURATION_TICKS, 0L, EasingCurves.EasingType.EMERGENCY_SLAM
        );

        for (AttachFace face : AttachFace.values()) {
            float expectedMaxOpen = SafeEmergencyButtonArticulatedRenderer.resolveMaxCoverOpenDegrees(face);
            // Cover hinge start/end & base zero-displacement
            SafeEmergencyButtonArticulatedRenderer.SafeEmergencyPose openStart =
                    SafeEmergencyButtonArticulatedRenderer.computeSafeEmergencyPose(coverOpen, 0.0f, face);
            SafeEmergencyButtonArticulatedRenderer.SafeEmergencyPose openEnd =
                    SafeEmergencyButtonArticulatedRenderer.computeSafeEmergencyPose(coverOpen, 1.0f, face);
            SafeEmergencyButtonArticulatedRenderer.SafeEmergencyPose closeEnd =
                    SafeEmergencyButtonArticulatedRenderer.computeSafeEmergencyPose(coverClose, 0.0f, face);

            assertEquals(0.0f, openStart.baseOffsetY(), EPSILON);
            assertEquals(0.0f, openStart.baseTiltDegrees(), EPSILON);
            assertEquals(0.0f, openStart.buttonPressOffset(), EPSILON);
            assertEquals(0.0f, openStart.coverHingeDegrees(), EPSILON);

            assertEquals(0.0f, openEnd.baseOffsetY(), EPSILON);
            assertEquals(0.0f, openEnd.baseTiltDegrees(), EPSILON);
            assertEquals(0.0f, openEnd.buttonPressOffset(), EPSILON);
            assertEquals(-expectedMaxOpen, openEnd.coverHingeDegrees(), EPSILON);

            assertEquals(0.0f, closeEnd.coverHingeDegrees(), EPSILON);
            assertEquals(0.0f, closeEnd.baseOffsetY(), EPSILON);

            // Inner button press keeps cover open and base fixed while depressing inner button by 2px
            SafeEmergencyButtonArticulatedRenderer.SafeEmergencyPose pressStart =
                    SafeEmergencyButtonArticulatedRenderer.computeSafeEmergencyPose(innerPress, 0.0f, face);
            SafeEmergencyButtonArticulatedRenderer.SafeEmergencyPose pressEnd =
                    SafeEmergencyButtonArticulatedRenderer.computeSafeEmergencyPose(innerPress, 1.0f, face);
            assertEquals(-expectedMaxOpen, pressStart.coverHingeDegrees(), EPSILON);
            assertEquals(-expectedMaxOpen, pressEnd.coverHingeDegrees(), EPSILON);
            assertEquals(0.0f, pressStart.buttonPressOffset(), EPSILON);
            assertEquals(SafeEmergencyButtonArticulatedRenderer.MAX_BUTTON_PRESS_OFFSET,
                    pressEnd.buttonPressOffset(), EPSILON);
            assertEquals(0.0f, pressEnd.baseOffsetY(), EPSILON);
            assertEquals(0.0f, pressEnd.baseTiltDegrees(), EPSILON);
        }

        // Wall cover restricts max angle below 90 deg and requires zero anti-clip lift
        assertEquals(SafeEmergencyButtonArticulatedRenderer.WALL_MAX_COVER_OPEN_DEGREES,
                SafeEmergencyButtonArticulatedRenderer.resolveMaxCoverOpenDegrees(AttachFace.WALL), EPSILON);
        assertEquals(0.0f, SafeEmergencyButtonArticulatedRenderer.computeCoverAntiClipLift(
                -SafeEmergencyButtonArticulatedRenderer.WALL_MAX_COVER_OPEN_DEGREES), EPSILON);

        // Blockstate rotation alignment matches red_safe_emergency_button.json
        assertEquals(new SafeEmergencyButtonArticulatedRenderer.BlockstateRotation(0, 0),
                SafeEmergencyButtonArticulatedRenderer.resolveBlockstateRotation(AttachFace.FLOOR, Direction.NORTH));
        assertEquals(new SafeEmergencyButtonArticulatedRenderer.BlockstateRotation(0, 90),
                SafeEmergencyButtonArticulatedRenderer.resolveBlockstateRotation(AttachFace.FLOOR, Direction.EAST));
        assertEquals(new SafeEmergencyButtonArticulatedRenderer.BlockstateRotation(180, 180),
                SafeEmergencyButtonArticulatedRenderer.resolveBlockstateRotation(AttachFace.CEILING, Direction.NORTH));
        assertEquals(new SafeEmergencyButtonArticulatedRenderer.BlockstateRotation(180, 270),
                SafeEmergencyButtonArticulatedRenderer.resolveBlockstateRotation(AttachFace.CEILING, Direction.EAST));
        assertEquals(new SafeEmergencyButtonArticulatedRenderer.BlockstateRotation(270, 180),
                SafeEmergencyButtonArticulatedRenderer.resolveBlockstateRotation(AttachFace.WALL, Direction.NORTH));
        assertEquals(new SafeEmergencyButtonArticulatedRenderer.BlockstateRotation(270, 0),
                SafeEmergencyButtonArticulatedRenderer.resolveBlockstateRotation(AttachFace.WALL, Direction.SOUTH));
        assertEquals(new SafeEmergencyButtonArticulatedRenderer.BlockstateRotation(270, 270),
                SafeEmergencyButtonArticulatedRenderer.resolveBlockstateRotation(AttachFace.WALL, Direction.EAST));
        assertEquals(new SafeEmergencyButtonArticulatedRenderer.BlockstateRotation(270, 90),
                SafeEmergencyButtonArticulatedRenderer.resolveBlockstateRotation(AttachFace.WALL, Direction.WEST));

        // All 17 registered SafeEmergencyButton variants resolve their exact emergency button texture path
        int safeCount = 0;
        for (RegistryEntry<? extends Block> entry : InfinityButtonsBlocks.BLOCKS.getEntries()) {
            if (entry.get() instanceof SafeEmergencyButton) {
                ResourceLocation texture = SafeEmergencyButtonArticulatedRenderer.resolveButtonTextureId(entry.getId());
                String expectedVariant = entry.getId().getPath().replace("_safe_emergency_button", "");
                assertEquals("infinitybuttons:block/emergency_buttons/" + expectedVariant, texture.toString());
                safeCount++;
            }
        }
        assertEquals(17, safeCount);
    }

    @Test
    void testSafeEmergencyButtonCoverToggleLayeredSoundAndHingeParticles(@TempDir Path tempDir) throws Exception {
        SafeEmergencyButton safeButton = (SafeEmergencyButton) InfinityButtonsBlocks.RED_SAFE_EMERGENCY_BUTTON.get();
        Method playPrimaryToggleSound = SafeEmergencyButton.class.getDeclaredMethod(
                "playPrimaryToggleSound",
                Player.class,
                LevelAccessor.class,
                BlockPos.class,
                boolean.class
        );
        playPrimaryToggleSound.setAccessible(true);
        Method playCoverGlassEnhancedSound = SafeEmergencyButton.class.getDeclaredMethod(
                "playCoverGlassEnhancedSound",
                LevelAccessor.class,
                BlockPos.class,
                boolean.class
        );
        playCoverGlassEnhancedSound.setAccessible(true);

        // Client with enhancedButtonSounds=true: primary IRON_TRAPDOOR + secondary GLASS_HIT (open pitch > close pitch)
        List<SoundEvent> openSounds = new ArrayList<>();
        List<Float> openPitches = new ArrayList<>();
        LevelAccessor openClientLevel = createSoundRecordingLevel(true, RandomSource.create(7L), openSounds, openPitches);
        playPrimaryToggleSound.invoke(safeButton, null, openClientLevel, BlockPos.ZERO, true);
        playCoverGlassEnhancedSound.invoke(safeButton, openClientLevel, BlockPos.ZERO, true);
        assertEquals(2, openSounds.size());
        assertSame(SoundEvents.IRON_TRAPDOOR_OPEN, openSounds.get(0));
        assertSame(SoundEvents.GLASS_HIT, openSounds.get(1));

        List<SoundEvent> closeSounds = new ArrayList<>();
        List<Float> closePitches = new ArrayList<>();
        LevelAccessor closeClientLevel = createSoundRecordingLevel(true, RandomSource.create(7L), closeSounds, closePitches);
        playPrimaryToggleSound.invoke(safeButton, null, closeClientLevel, BlockPos.ZERO, false);
        playCoverGlassEnhancedSound.invoke(safeButton, closeClientLevel, BlockPos.ZERO, false);
        assertEquals(2, closeSounds.size());
        assertSame(SoundEvents.IRON_TRAPDOOR_CLOSE, closeSounds.get(0));
        assertSame(SoundEvents.GLASS_HIT, closeSounds.get(1));
        assertTrue(openPitches.get(1) > closePitches.get(1),
                "Expected opening glass secondary pitch (" + openPitches.get(1)
                        + ") to be higher than closing pitch (" + closePitches.get(1) + ")");

        // Server side: only primary sound, no client-only GLASS_HIT layer
        List<SoundEvent> serverSounds = new ArrayList<>();
        LevelAccessor serverLevel = createSoundRecordingLevel(false, RandomSource.create(7L), serverSounds, new ArrayList<>());
        playPrimaryToggleSound.invoke(safeButton, null, serverLevel, BlockPos.ZERO, true);
        playCoverGlassEnhancedSound.invoke(safeButton, serverLevel, BlockPos.ZERO, true);
        assertEquals(1, serverSounds.size());
        assertSame(SoundEvents.IRON_TRAPDOOR_OPEN, serverSounds.get(0));

        // Cover hinge particles: client spawns scaled counts; server and disabled config spawn 0
        BlockState state = safeButton.defaultBlockState();
        RecordingClientLevel fakeClientLevel = RecordingClientLevel.create(Level.OVERWORLD, 100L, 17L);
        RecordingClientLevel fakeServerLevel = RecordingClientLevel.createServerSide(Level.OVERWORLD, 100L, 17L);
        assertEquals(0, SafeEmergencyButton.spawnCoverHingeParticles(fakeServerLevel, BlockPos.ZERO, state, true));
        assertEquals(SafeEmergencyButton.COVER_OPEN_PARTICLE_BASE_COUNT,
                SafeEmergencyButton.spawnCoverHingeParticles(fakeClientLevel, BlockPos.ZERO, state, true));
        assertEquals(SafeEmergencyButton.COVER_CLOSE_PARTICLE_BASE_COUNT,
                SafeEmergencyButton.spawnCoverHingeParticles(fakeClientLevel, BlockPos.ZERO, state, false));
        assertEquals(
                SafeEmergencyButton.COVER_OPEN_PARTICLE_BASE_COUNT + SafeEmergencyButton.COVER_CLOSE_PARTICLE_BASE_COUNT,
                fakeClientLevel.particles().size()
        );

        // ParticleStatus scaling (e.g. DECREASED -> half, MINIMAL -> 0)
        ButtonFeedbackHelper.setClientParticleCountScaler(count -> count / 2);
        assertEquals(2, SafeEmergencyButton.spawnCoverHingeParticles(fakeClientLevel, BlockPos.ZERO, state, true));
        ButtonFeedbackHelper.setClientParticleCountScaler(count -> 0);
        assertEquals(0, SafeEmergencyButton.spawnCoverHingeParticles(fakeClientLevel, BlockPos.ZERO, state, true));
        ButtonFeedbackHelper.resetClientParticleCountScaler();

        // Disabling enhancedButtonSounds and interactionParticles silences both layers immediately
        InfinityButtonsConfig.saveClient(
                tempDir,
                new InfinityButtonsConfig.ClientConfig(false, true, true, true, false, false)
        );
        InfinityButtonsConfig.loadClient(tempDir);
        List<SoundEvent> disabledSounds = new ArrayList<>();
        LevelAccessor disabledClientLevel = createSoundRecordingLevel(true, RandomSource.create(7L), disabledSounds, new ArrayList<>());
        playPrimaryToggleSound.invoke(safeButton, null, disabledClientLevel, BlockPos.ZERO, true);
        playCoverGlassEnhancedSound.invoke(safeButton, disabledClientLevel, BlockPos.ZERO, true);
        assertEquals(1, disabledSounds.size());
        assertSame(SoundEvents.IRON_TRAPDOOR_OPEN, disabledSounds.get(0));
        assertEquals(0, SafeEmergencyButton.spawnCoverHingeParticles(fakeClientLevel, BlockPos.ZERO, state, true));
    }

    private static void assertTrophyPoseRest(TrophyButtonArticulatedRenderer.TrophyPose pose) {
        assertEquals(0.0f, pose.recoilOffset(), EPSILON);
        assertEquals(0.0f, pose.pitchDegrees(), EPSILON);
        assertEquals(0.0f, pose.yawDegrees(), EPSILON);
        assertEquals(0.0f, pose.rollDegrees(), EPSILON);
        assertEquals(1.0f, pose.scaleWidth(), EPSILON);
        assertEquals(1.0f, pose.scaleHeight(), EPSILON);
        assertEquals(1.0f, pose.scaleDepth(), EPSILON);
    }

    private static void assertPropPoseRest(DecorativePropArticulatedRenderer.PropPose pose) {
        assertEquals(0.0f, pose.verticalOffset(), EPSILON);
        assertEquals(1.0f, pose.scaleY(), EPSILON);
        assertEquals(1.0f, pose.scaleXZ(), EPSILON);
        assertEquals(0.0f, pose.tiltXDegrees(), EPSILON);
        assertEquals(0.0f, pose.tiltZDegrees(), EPSILON);
    }

    //? if neoforge {
    private static void assertReactorPoseRest(TwilightMechanismArticulatedRenderer.CarminiteReactorKinematicPose pose) {
        assertEquals(0.0f, pose.axialOffset(), EPSILON);
        assertEquals(1.0f, pose.scaleLateral(), EPSILON);
        assertEquals(1.0f, pose.scaleDepth(), EPSILON);
        assertEquals(0.0f, pose.twistDegrees(), EPSILON);
    }

    private static void assertJarPoseRest(TwilightMechanismArticulatedRenderer.JarKinematicPose pose) {
        assertEquals(0.0f, pose.verticalOffset(), EPSILON);
        assertEquals(1.0f, pose.scaleY(), EPSILON);
        assertEquals(1.0f, pose.scaleXZ(), EPSILON);
        assertEquals(0.0f, pose.wiggleXDegrees(), EPSILON);
        assertEquals(0.0f, pose.wiggleZDegrees(), EPSILON);
    }
    //?}

    private static LevelAccessor createSoundRecordingLevel(
            boolean clientSide,
            RandomSource random,
            List<SoundEvent> recordedSounds,
            List<Float> recordedPitches
    ) {
        return (LevelAccessor) Proxy.newProxyInstance(
                LevelAccessor.class.getClassLoader(),
                new Class<?>[] {LevelAccessor.class},
                (proxy, method, args) -> {
                    String name = method.getName();
                    if ("isClientSide".equals(name)) {
                        return clientSide;
                    }
                    if ("getRandom".equals(name)) {
                        return random;
                    }
                    if ("playSound".equals(name) && args != null) {
                        for (int i = 0; i < args.length; i++) {
                            if (args[i] instanceof SoundEvent sound) {
                                recordedSounds.add(sound);
                                if (args.length >= 2 && args[args.length - 1] instanceof Float pitch) {
                                    recordedPitches.add(pitch);
                                }
                                break;
                            }
                        }
                        return null;
                    }
                    Class<?> returnType = method.getReturnType();
                    if (returnType == boolean.class) {
                        return false;
                    }
                    if (returnType == int.class) {
                        return 0;
                    }
                    if (returnType == long.class) {
                        return 0L;
                    }
                    if (returnType == float.class) {
                        return 0.0f;
                    }
                    if (returnType == double.class) {
                        return 0.0d;
                    }
                    return null;
                }
        );
    }
}
