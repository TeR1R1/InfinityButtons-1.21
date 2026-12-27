package net.larsmans.infinitybuttons.client.animation;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ClientButtonAnimationManagerTest {

    private static final String OVERWORLD = "minecraft:overworld";
    private static final String NETHER = "minecraft:the_nether";
    private static final float EPSILON = 1.0e-4f;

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
        assertFalse(manager.hasActiveAnimationAt(OVERWORLD, posA));

        // Start animation at posA -> fires active=true
        manager.startOrUpdate(
                OVERWORLD, posA, ClientButtonAnimationManager.AnimationKind.PRESS,
                "UNPRESSED", "PRESSED", 0.0f, 1.0f, 10L, 5, EasingCurves.EasingType.EASE_OUT_CUBIC
        );
        assertTrue(manager.hasAnyActiveAnimations());
        assertTrue(manager.isAnimating(OVERWORLD, posA));
        assertTrue(manager.hasActiveAnimationAt(OVERWORLD, posA));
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
                ClientButtonAnimationObserver.SIMPLE_PRESS_DURATION_TICKS,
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
                ClientButtonAnimationObserver.SIMPLE_RELEASE_DURATION_TICKS,
                0L,
                EasingCurves.EasingType.EASE_OUT_BACK
        );

        ClientButtonAnimationRenderer.PressAnimationProfile[] profiles = {
            ClientButtonAnimationRenderer.WOOD_OR_SOFT_PROFILE,
            ClientButtonAnimationRenderer.STANDARD_RIGID_PROFILE,
            ClientButtonAnimationRenderer.CONSOLE_PROFILE,
            ClientButtonAnimationRenderer.DOORBELL_PROFILE,
            ClientButtonAnimationRenderer.LETTER_PROFILE,
            ClientButtonAnimationRenderer.EMERGENCY_PROFILE,
            ClientButtonAnimationRenderer.LAMP_PROFILE
        };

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
}
