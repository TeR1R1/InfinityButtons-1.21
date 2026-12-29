package net.larsmans.infinitybuttons.client.animation;

import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.client.RecordingClientLevel;
import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.block.custom.Doorbell;
import net.larsmans.infinitybuttons.block.custom.DoorbellButton;
import net.larsmans.infinitybuttons.block.custom.LampButton;
import net.larsmans.infinitybuttons.block.custom.LanternButton;
import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
import net.larsmans.infinitybuttons.block.custom.button.AbstractHorizontalButton;
import net.larsmans.infinitybuttons.block.custom.button.ArrowButton;
import net.larsmans.infinitybuttons.block.custom.button.CopperButton;
import net.larsmans.infinitybuttons.block.custom.button.DecorativePropButton;
import net.larsmans.infinitybuttons.block.custom.button.DiamondButton;
import net.larsmans.infinitybuttons.block.custom.button.EmeraldButton;
import net.larsmans.infinitybuttons.block.custom.button.FallingButton;
import net.larsmans.infinitybuttons.block.custom.button.PrismarineButton;
import net.larsmans.infinitybuttons.block.custom.button.StickyCopperButton;
import net.larsmans.infinitybuttons.block.custom.button.StoneButton;
import net.larsmans.infinitybuttons.block.custom.button.TrophyButton;
import net.larsmans.infinitybuttons.block.custom.button.WaxedCopperButton;
import net.larsmans.infinitybuttons.block.custom.button.WoodenButton;
import net.larsmans.infinitybuttons.block.custom.consolebutton.ConsoleButton;
import net.larsmans.infinitybuttons.block.custom.consolebutton.LargeConsoleButton;
import net.larsmans.infinitybuttons.block.custom.consolebutton.SmallConsoleButton;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.EmergencyButton;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SEBStateEnum;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SafeEmergencyButton;
import net.larsmans.infinitybuttons.block.custom.letterbutton.LetterButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.block.custom.torch.RedstoneTorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.RedstoneWallTorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.TorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.WallTorchButton;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedBlocks;
import net.larsmans.infinitybuttons.compat.supplementaries.CrankButton;
import net.larsmans.infinitybuttons.compat.supplementaries.FaucetButton;
import net.larsmans.infinitybuttons.compat.supplementaries.HourglassButton;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesMechanismButton;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;

import static net.larsmans.infinitybuttons.TestBlockFactory.constructTestBlock;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class ClientButtonAnimationObserverTest {

    @BeforeEach
    void setUp() {
        ClientButtonAnimationManager.INSTANCE.clearAll();
        ClientAlarmPulseManager.INSTANCE.clearAll();
        InfinityButtonsConfig.resetDefaults();
    }

    @AfterEach
    void tearDown() {
        ClientButtonAnimationManager.INSTANCE.clearAll();
        ClientAlarmPulseManager.INSTANCE.clearAll();
        InfinityButtonsConfig.resetDefaults();
    }

    @Test
    void testTrackedAnimatedBlockIncludesCoreButtonsAndExcludesNonButtonsAndEntityBlocks() {
        assertTrue(ClientButtonAnimationObserver.isTrackedAnimatedBlock(InfinityButtonsBlocks.OAK_LARGE_BUTTON.get()));
        assertTrue(ClientButtonAnimationObserver.isTrackedAnimatedBlock(InfinityButtonsBlocks.BOOKSHELF_SECRET_BUTTON.get()));
        assertTrue(ClientButtonAnimationObserver.isTrackedAnimatedBlock(InfinityButtonsBlocks.WHITE_SAFE_EMERGENCY_BUTTON.get()));
        assertTrue(ClientButtonAnimationObserver.isTrackedAnimatedBlock(InfinityButtonsBlocks.LANTERN_BUTTON.get()));

        assertFalse(ClientButtonAnimationObserver.isTrackedAnimatedBlock(null));
        assertFalse(ClientButtonAnimationObserver.isTrackedAnimatedBlock(Blocks.STONE));
        assertTrue(Blocks.CHEST instanceof EntityBlock);
        assertFalse(ClientButtonAnimationObserver.isTrackedAnimatedBlock(Blocks.CHEST));
    }

    @Test
    void testEntityBlockButtonSubclassesAreExcludedFromWorldAnimationObserver() {
        assertTrue(AbstractHorizontalButton.class.isAssignableFrom(SupplementariesMechanismButton.class));
        assertTrue(EntityBlock.class.isAssignableFrom(SupplementariesMechanismButton.class));

        assertFalse(ClientButtonAnimationObserver.isTrackedAnimatedBlockType(SupplementariesMechanismButton.class));
        assertFalse(ClientButtonAnimationObserver.isTrackedAnimatedBlockType(FaucetButton.class));
        assertFalse(ClientButtonAnimationObserver.isTrackedAnimatedBlockType(CrankButton.class));
        assertFalse(ClientButtonAnimationObserver.isTrackedAnimatedBlockType(HourglassButton.class));
        assertFalse(ClientButtonAnimationObserver.isTrackedAnimatedBlockType(TestEntityButton.class));
        assertFalse(ClientButtonAnimationObserver.isTrackedAnimatedBlockType(TestEntityHorizontalButton.class));
        assertFalse(ClientButtonAnimationObserver.isTrackedAnimatedBlockType(TestEntitySafeEmergencyButton.class));
        assertFalse(ClientButtonAnimationObserver.isTrackedAnimatedBlockType(TestEntityLanternButton.class));

        assertTrue(ClientButtonAnimationObserver.isTrackedAnimatedBlockType(AbstractButton.class));
        assertTrue(ClientButtonAnimationObserver.isTrackedAnimatedBlockType(AbstractHorizontalButton.class));
        assertTrue(ClientButtonAnimationObserver.isTrackedAnimatedBlockType(SafeEmergencyButton.class));
        assertTrue(ClientButtonAnimationObserver.isTrackedAnimatedBlockType(LanternButton.class));
        assertFalse(ClientButtonAnimationObserver.isTrackedAnimatedBlockType(Block.class));
        assertFalse(ClientButtonAnimationObserver.isTrackedAnimatedBlockType(null));
    }

    @Test
    void testAllCoreInfinityButtonsBlocksAndClassesAreTrackedByObserver() {
        Class<?>[] coreButtonClasses = new Class<?>[] {
            WoodenButton.class,
            StoneButton.class,
            CopperButton.class,
            WaxedCopperButton.class,
            StickyCopperButton.class,
            PrismarineButton.class,
            EmeraldButton.class,
            DiamondButton.class,
            ArrowButton.class,
            FallingButton.class,
            Doorbell.class,
            DoorbellButton.class,
            LampButton.class,
            SmallConsoleButton.class,
            ConsoleButton.class,
            LargeConsoleButton.class,
            LetterButton.class,
            EmergencyButton.class,
            SafeEmergencyButton.class,
            TorchButton.class,
            WallTorchButton.class,
            RedstoneTorchButton.class,
            RedstoneWallTorchButton.class,
            LanternButton.class,
            AbstractSecretButton.class
        };
        for (Class<?> buttonClass : coreButtonClasses) {
            assertTrue(
                    ClientButtonAnimationObserver.isTrackedAnimatedBlockType(buttonClass),
                    () -> "Expected core button class to be tracked: " + buttonClass.getName()
            );
        }

        int totalCoreBlocks = 0;
        for (RegistryEntry<? extends Block> entry : InfinityButtonsBlocks.BLOCKS.getEntries()) {
            Block block = entry.get();
            assertTrue(
                    ClientButtonAnimationObserver.isTrackedAnimatedBlock(block),
                    () -> "Expected core registered block to be tracked for animation: " + entry.getId()
            );
            assertTrue(
                    ClientButtonAnimationObserver.isTrackedAnimatedBlockType(block.getClass()),
                    () -> "Expected core registered block class to be tracked: " + entry.getId()
            );
            totalCoreBlocks++;
        }
        assertTrue(totalCoreBlocks > 150,
                "Expected InfinityButtonsBlocks to contain >150 core blocks, found: " + totalCoreBlocks);
    }

    @Test
    void testOnBlockStateChangedHandlesNullAndIdenticalStatesWithoutSideEffects() {
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 100L, 1L);
        BlockPos pos = new BlockPos(1, 64, 1);
        BlockState unpressed = InfinityButtonsBlocks.OAK_LARGE_BUTTON.get()
                .defaultBlockState()
                .setValue(AbstractButton.PRESSED, false);
        BlockState pressed = unpressed.setValue(AbstractButton.PRESSED, true);

        ClientButtonAnimationObserver.onBlockStateChanged(null, pos, unpressed, pressed);
        ClientButtonAnimationObserver.onBlockStateChanged(level, null, unpressed, pressed);
        ClientButtonAnimationObserver.onBlockStateChanged(level, pos, null, pressed);
        ClientButtonAnimationObserver.onBlockStateChanged(level, pos, unpressed, null);
        ClientButtonAnimationObserver.onBlockStateChanged(level, pos, unpressed, unpressed);

        assertEquals(0, ClientButtonAnimationManager.INSTANCE.activeCount());
        assertEquals(0, ClientAlarmPulseManager.INSTANCE.activeCount());
    }

    @Test
    void testOnBlockStateChangedDispatchesSafeEmergencyAndEmergencyButtonsWithAlarmPulses() {
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 100L, 2L);

        // 1. SafeEmergencyButton: open cover, press (+ alarm pulse), release (no new pulse), close cover
        BlockPos safePos = new BlockPos(1, 64, 1);
        Block safeBlock = InfinityButtonsBlocks.WHITE_SAFE_EMERGENCY_BUTTON.get();
        BlockState closed = safeBlock.defaultBlockState().setValue(SafeEmergencyButton.STATE, SEBStateEnum.CLOSED);
        BlockState open = safeBlock.defaultBlockState().setValue(SafeEmergencyButton.STATE, SEBStateEnum.OPEN);
        BlockState safePressed = safeBlock.defaultBlockState().setValue(SafeEmergencyButton.STATE, SEBStateEnum.PRESSED);

        ClientButtonAnimationObserver.onBlockStateChanged(level, safePos, closed, open);
        assertEntry(
                Level.OVERWORLD,
                safePos,
                ClientButtonAnimationManager.AnimationKind.COVER_HINGE,
                ClientButtonAnimationObserver.COVER_OPEN_DURATION_TICKS,
                EasingCurves.EasingType.EASE_OUT_BACK,
                1.0f
        );
        assertNull(ClientAlarmPulseManager.INSTANCE.get(Level.OVERWORLD, safePos));

        level.setGameTime(110L);
        ClientButtonAnimationObserver.onBlockStateChanged(level, safePos, open, safePressed);
        assertEntry(
                Level.OVERWORLD,
                safePos,
                ClientButtonAnimationManager.AnimationKind.PRESS,
                ClientButtonAnimationObserver.SAFE_PRESS_DURATION_TICKS,
                EasingCurves.EasingType.EMERGENCY_SLAM,
                1.0f
        );
        ClientAlarmPulseManager.PulseEntry safePulse = ClientAlarmPulseManager.INSTANCE.get(Level.OVERWORLD, safePos);
        assertNotNull(safePulse);
        assertEquals(110L, safePulse.startTick());

        level.setGameTime(120L);
        ClientAlarmPulseManager.INSTANCE.clearAll();
        ClientButtonAnimationObserver.onBlockStateChanged(level, safePos, safePressed, open);
        assertEntry(
                Level.OVERWORLD,
                safePos,
                ClientButtonAnimationManager.AnimationKind.PRESS,
                ClientButtonAnimationObserver.SAFE_RELEASE_DURATION_TICKS,
                EasingCurves.EasingType.HEAVY_STONE_SETTLE,
                0.0f
        );
        ClientButtonAnimationManager.AnimationEntry safeReleaseEntry =
                ClientButtonAnimationManager.INSTANCE.get(Level.OVERWORLD, safePos);
        assertNotNull(safeReleaseEntry);
        float prevPressOffset = Float.POSITIVE_INFINITY;
        for (int step = 0; step <= 20; step++) {
            float raw = step / 20.0f;
            float eased = safeReleaseEntry.easingType().evaluate(raw);
            float interp = safeReleaseEntry.startValue()
                    + (safeReleaseEntry.targetValue() - safeReleaseEntry.startValue()) * eased;
            float offset = SafeEmergencyButtonArticulatedRenderer.computeButtonPressOffset(safeReleaseEntry, interp);
            assertTrue(offset < prevPressOffset,
                    "SafeEmergencyButton release offset must decrease strictly without flat plateau at raw=" + raw);
            prevPressOffset = offset;
        }
        assertNull(ClientAlarmPulseManager.INSTANCE.get(Level.OVERWORLD, safePos));

        level.setGameTime(130L);
        ClientButtonAnimationObserver.onBlockStateChanged(level, safePos, open, closed);
        assertEntry(
                Level.OVERWORLD,
                safePos,
                ClientButtonAnimationManager.AnimationKind.COVER_HINGE,
                ClientButtonAnimationObserver.COVER_CLOSE_DURATION_TICKS,
                EasingCurves.EasingType.EASE_OUT_CUBIC,
                0.0f
        );
        assertNull(ClientAlarmPulseManager.INSTANCE.get(Level.OVERWORLD, safePos));

        // 2. EmergencyButton: press triggers EMERGENCY_SAFETY PRESS + alarm pulse; release triggers damped return
        BlockPos emergencyPos = new BlockPos(2, 64, 1);
        Block emergencyBlock = InfinityButtonsBlocks.WHITE_EMERGENCY_BUTTON.get();
        assertTrue(emergencyBlock instanceof EmergencyButton);
        BlockState emIdle = emergencyBlock.defaultBlockState().setValue(AbstractButton.PRESSED, false);
        BlockState emPressed = emIdle.setValue(AbstractButton.PRESSED, true);
        ButtonAnimationProfile emergencyProfile = ButtonAnimationCategory.EMERGENCY_SAFETY.profile();

        level.setGameTime(140L);
        ClientButtonAnimationObserver.onBlockStateChanged(level, emergencyPos, emIdle, emPressed);
        assertEntry(
                Level.OVERWORLD,
                emergencyPos,
                ClientButtonAnimationManager.AnimationKind.PRESS,
                emergencyProfile.pressDurationTicks(),
                emergencyProfile.pressEasing(),
                1.0f
        );
        ClientAlarmPulseManager.PulseEntry emPulse = ClientAlarmPulseManager.INSTANCE.get(Level.OVERWORLD, emergencyPos);
        assertNotNull(emPulse);
        assertEquals(140L, emPulse.startTick());

        level.setGameTime(150L);
        ClientAlarmPulseManager.INSTANCE.clearAll();
        ClientButtonAnimationObserver.onBlockStateChanged(level, emergencyPos, emPressed, emIdle);
        assertEntry(
                Level.OVERWORLD,
                emergencyPos,
                ClientButtonAnimationManager.AnimationKind.PRESS,
                emergencyProfile.releaseDurationTicks(),
                emergencyProfile.releaseEasing(),
                0.0f
        );
        assertNull(ClientAlarmPulseManager.INSTANCE.get(Level.OVERWORLD, emergencyPos));
    }

    @Test
    void testOnBlockStateChangedDispatchesRemainingEightAnimatedBlockFamilies() {
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 200L, 3L);

        // 3. LanternButton
        BlockPos lanternPos = new BlockPos(3, 64, 1);
        Block lantern = InfinityButtonsBlocks.LANTERN_BUTTON.get();
        BlockState lanternIdle = lantern.defaultBlockState().setValue(LanternButton.PRESSED, false);
        BlockState lanternPressed = lanternIdle.setValue(LanternButton.PRESSED, true);
        ClientButtonAnimationObserver.onBlockStateChanged(level, lanternPos, lanternIdle, lanternPressed);
        assertEntry(Level.OVERWORLD, lanternPos, ClientButtonAnimationManager.AnimationKind.LANTERN_SWING,
                ClientButtonAnimationObserver.LANTERN_SWING_DURATION_TICKS, EasingCurves.EasingType.SPRING, 1.0f);
        ClientButtonAnimationObserver.onBlockStateChanged(level, lanternPos, lanternPressed, lanternIdle);
        assertEntry(Level.OVERWORLD, lanternPos, ClientButtonAnimationManager.AnimationKind.LANTERN_SWING,
                ClientButtonAnimationObserver.LANTERN_SWING_DURATION_TICKS, EasingCurves.EasingType.SPRING, 0.0f);

        // 4. TorchButton
        BlockPos torchPos = new BlockPos(4, 64, 1);
        Block torch = InfinityButtonsBlocks.TORCH_BUTTON.get();
        assertTrue(torch instanceof TorchButton);
        BlockState torchIdle = torch.defaultBlockState().setValue(AbstractHorizontalButton.PRESSED, false);
        BlockState torchPressed = torchIdle.setValue(AbstractHorizontalButton.PRESSED, true);
        ClientButtonAnimationObserver.onBlockStateChanged(level, torchPos, torchIdle, torchPressed);
        assertEntry(Level.OVERWORLD, torchPos, ClientButtonAnimationManager.AnimationKind.TORCH_TILT,
                ClientButtonAnimationObserver.TORCH_PRESS_DURATION_TICKS, EasingCurves.EasingType.EASE_OUT_BACK, 1.0f);
        ClientButtonAnimationObserver.onBlockStateChanged(level, torchPos, torchPressed, torchIdle);
        assertEntry(Level.OVERWORLD, torchPos, ClientButtonAnimationManager.AnimationKind.TORCH_TILT,
                ClientButtonAnimationObserver.TORCH_RELEASE_DURATION_TICKS, EasingCurves.EasingType.SPRING, 0.0f);

        // 5. RedstoneTorchButton
        BlockPos redstoneTorchPos = new BlockPos(5, 64, 1);
        Block redstoneTorch = InfinityButtonsBlocks.REDSTONE_TORCH_BUTTON.get();
        assertTrue(redstoneTorch instanceof RedstoneTorchButton);
        BlockState rtUnlit = redstoneTorch.defaultBlockState().setValue(RedstoneTorchButton.LIT, false);
        BlockState rtLit = rtUnlit.setValue(RedstoneTorchButton.LIT, true);
        ClientButtonAnimationObserver.onBlockStateChanged(level, redstoneTorchPos, rtUnlit, rtLit);
        assertEntry(Level.OVERWORLD, redstoneTorchPos, ClientButtonAnimationManager.AnimationKind.TORCH_TILT,
                ClientButtonAnimationObserver.TORCH_PRESS_DURATION_TICKS, EasingCurves.EasingType.EASE_OUT_BACK, 1.0f);
        ClientButtonAnimationObserver.onBlockStateChanged(level, redstoneTorchPos, rtLit, rtUnlit);
        assertEntry(Level.OVERWORLD, redstoneTorchPos, ClientButtonAnimationManager.AnimationKind.TORCH_TILT,
                ClientButtonAnimationObserver.TORCH_RELEASE_DURATION_TICKS, EasingCurves.EasingType.SPRING, 0.0f);

        // 6. AbstractSecretButton (SECRET_SLIDE)
        BlockPos secretPos = new BlockPos(6, 64, 1);
        Block secret = InfinityButtonsBlocks.BOOKSHELF_SECRET_BUTTON.get();
        assertTrue(secret instanceof AbstractSecretButton);
        ButtonAnimationProfile secretProfile = ButtonAnimationCategory.SECRET_SLIDE.profile();
        BlockState secretIdle = secret.defaultBlockState().setValue(AbstractHorizontalButton.PRESSED, false);
        BlockState secretPressed = secretIdle.setValue(AbstractHorizontalButton.PRESSED, true);
        ClientButtonAnimationObserver.onBlockStateChanged(level, secretPos, secretIdle, secretPressed);
        assertEntry(Level.OVERWORLD, secretPos, ClientButtonAnimationManager.AnimationKind.SECRET_SLIDE,
                secretProfile.pressDurationTicks(), secretProfile.pressEasing(), 1.0f);
        ClientButtonAnimationObserver.onBlockStateChanged(level, secretPos, secretPressed, secretIdle);
        assertEntry(Level.OVERWORLD, secretPos, ClientButtonAnimationManager.AnimationKind.SECRET_SLIDE,
                secretProfile.releaseDurationTicks(), secretProfile.releaseEasing(), 0.0f);

        // 7. AbstractButton (WOODEN vs STONE_MINERAL)
        BlockPos buttonPos = new BlockPos(7, 64, 1);
        Block oakLarge = InfinityButtonsBlocks.OAK_LARGE_BUTTON.get();
        assertTrue(oakLarge instanceof AbstractButton);
        ButtonAnimationProfile woodenProfile = ButtonAnimationCategory.WOODEN.profile();
        BlockState oakIdle = oakLarge.defaultBlockState().setValue(AbstractButton.PRESSED, false);
        BlockState oakPressed = oakIdle.setValue(AbstractButton.PRESSED, true);
        ClientButtonAnimationObserver.onBlockStateChanged(level, buttonPos, oakIdle, oakPressed);
        assertEntry(Level.OVERWORLD, buttonPos, ClientButtonAnimationManager.AnimationKind.PRESS,
                woodenProfile.pressDurationTicks(), woodenProfile.pressEasing(), 1.0f);
        ClientButtonAnimationObserver.onBlockStateChanged(level, buttonPos, oakPressed, oakIdle);
        assertEntry(Level.OVERWORLD, buttonPos, ClientButtonAnimationManager.AnimationKind.PRESS,
                woodenProfile.releaseDurationTicks(), woodenProfile.releaseEasing(), 0.0f);

        BlockPos stonePos = new BlockPos(11, 64, 1);
        Block stoneLarge = InfinityButtonsBlocks.STONE_LARGE_BUTTON.get();
        ButtonAnimationProfile stoneProfile = ButtonAnimationCategory.STONE_MINERAL.profile();
        BlockState stoneIdle = stoneLarge.defaultBlockState().setValue(AbstractButton.PRESSED, false);
        BlockState stonePressed = stoneIdle.setValue(AbstractButton.PRESSED, true);
        ClientButtonAnimationObserver.onBlockStateChanged(level, stonePos, stoneIdle, stonePressed);
        assertEntry(Level.OVERWORLD, stonePos, ClientButtonAnimationManager.AnimationKind.PRESS,
                stoneProfile.pressDurationTicks(), stoneProfile.pressEasing(), 1.0f);
        ClientButtonAnimationObserver.onBlockStateChanged(level, stonePos, stonePressed, stoneIdle);
        assertEntry(Level.OVERWORLD, stonePos, ClientButtonAnimationManager.AnimationKind.PRESS,
                stoneProfile.releaseDurationTicks(), stoneProfile.releaseEasing(), 0.0f);

        // 8. TrophyButton
        BlockPos trophyPos = new BlockPos(8, 64, 1);
        Block trophy = constructTestBlock(HandcraftedBlocks.BEAR_TROPHY_BUTTON::createUnregisteredInstance);
        assertTrue(trophy instanceof TrophyButton);
        BlockState trophyIdle = trophy.defaultBlockState().setValue(AbstractHorizontalButton.PRESSED, false);
        BlockState trophyPressed = trophyIdle.setValue(AbstractHorizontalButton.PRESSED, true);
        ClientButtonAnimationObserver.onBlockStateChanged(level, trophyPos, trophyIdle, trophyPressed);
        assertEntry(Level.OVERWORLD, trophyPos, ClientButtonAnimationManager.AnimationKind.TROPHY_SPRING,
                ClientButtonAnimationObserver.TROPHY_PRESS_DURATION_TICKS, EasingCurves.EasingType.EASE_OUT_BACK, 1.0f);
        ClientButtonAnimationObserver.onBlockStateChanged(level, trophyPos, trophyPressed, trophyIdle);
        assertEntry(Level.OVERWORLD, trophyPos, ClientButtonAnimationManager.AnimationKind.TROPHY_SPRING,
                ClientButtonAnimationObserver.TROPHY_RELEASE_DURATION_TICKS, EasingCurves.EasingType.SPRING, 0.0f);

        // 9. DecorativePropButton
        BlockPos propPos = new BlockPos(9, 64, 1);
        Block prop = constructTestBlock(HandcraftedBlocks.BERRY_JAM_JAR_BUTTON::createUnregisteredInstance);
        assertTrue(prop instanceof DecorativePropButton);
        BlockState propIdle = prop.defaultBlockState().setValue(AbstractHorizontalButton.PRESSED, false);
        BlockState propPressed = propIdle.setValue(AbstractHorizontalButton.PRESSED, true);
        ClientButtonAnimationObserver.onBlockStateChanged(level, propPos, propIdle, propPressed);
        assertEntry(Level.OVERWORLD, propPos, ClientButtonAnimationManager.AnimationKind.PROP_BOUNCE,
                ClientButtonAnimationObserver.PROP_PRESS_DURATION_TICKS, EasingCurves.EasingType.EASE_OUT_BACK, 1.0f);
        ClientButtonAnimationObserver.onBlockStateChanged(level, propPos, propPressed, propIdle);
        assertEntry(Level.OVERWORLD, propPos, ClientButtonAnimationManager.AnimationKind.PROP_BOUNCE,
                ClientButtonAnimationObserver.PROP_RELEASE_DURATION_TICKS, EasingCurves.EasingType.SPRING, 0.0f);

        // 10. AbstractHorizontalButton (DoorbellButton -> METAL_PRECISION)
        BlockPos horizontalPos = new BlockPos(10, 64, 1);
        Block doorbell = InfinityButtonsBlocks.DOORBELL_BUTTON.get();
        assertTrue(doorbell instanceof AbstractHorizontalButton);
        assertFalse(doorbell instanceof TorchButton);
        assertFalse(doorbell instanceof AbstractSecretButton);
        assertFalse(doorbell instanceof TrophyButton);
        assertFalse(doorbell instanceof DecorativePropButton);
        ButtonAnimationProfile metalProfile = ButtonAnimationCategory.METAL_PRECISION.profile();
        BlockState doorbellIdle = doorbell.defaultBlockState().setValue(AbstractHorizontalButton.PRESSED, false);
        BlockState doorbellPressed = doorbellIdle.setValue(AbstractHorizontalButton.PRESSED, true);
        ClientButtonAnimationObserver.onBlockStateChanged(level, horizontalPos, doorbellIdle, doorbellPressed);
        assertEntry(Level.OVERWORLD, horizontalPos, ClientButtonAnimationManager.AnimationKind.PRESS,
                metalProfile.pressDurationTicks(), metalProfile.pressEasing(), 1.0f);
        ClientButtonAnimationObserver.onBlockStateChanged(level, horizontalPos, doorbellPressed, doorbellIdle);
        assertEntry(Level.OVERWORLD, horizontalPos, ClientButtonAnimationManager.AnimationKind.PRESS,
                metalProfile.releaseDurationTicks(), metalProfile.releaseEasing(), 0.0f);
    }

    @Test
    void testButtonAnimationsDisabledClearsAllActiveAnimationsAndAlarmPulses(@TempDir Path tempDir) throws IOException {
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 300L, 4L);
        BlockPos posA = new BlockPos(1, 64, 1);
        BlockPos posB = new BlockPos(2, 64, 2);

        Block emergency = InfinityButtonsBlocks.WHITE_EMERGENCY_BUTTON.get();
        BlockState emIdle = emergency.defaultBlockState().setValue(AbstractButton.PRESSED, false);
        BlockState emPressed = emIdle.setValue(AbstractButton.PRESSED, true);
        ClientButtonAnimationObserver.onBlockStateChanged(level, posA, emIdle, emPressed);
        ClientButtonAnimationObserver.onBlockStateChanged(level, posB, emIdle, emPressed);
        assertEquals(2, ClientButtonAnimationManager.INSTANCE.activeCount());
        assertEquals(2, ClientAlarmPulseManager.INSTANCE.activeCount());

        InfinityButtonsConfig.saveClient(
                tempDir,
                new InfinityButtonsConfig.ClientConfig(false, true, true, false, true, true)
        );
        InfinityButtonsConfig.loadClient(tempDir);

        ClientButtonAnimationObserver.onBlockStateChanged(level, posA, emPressed, emIdle);
        assertEquals(0, ClientButtonAnimationManager.INSTANCE.activeCount());
        assertEquals(0, ClientAlarmPulseManager.INSTANCE.activeCount());
    }

    @Test
    void testBlockReplacementCleansOnlyReplacedPositionEntries() {
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 400L, 5L);
        BlockPos replacedPos = new BlockPos(10, 64, 10);
        BlockPos preservedPos = new BlockPos(20, 64, 20);

        Block emergency = InfinityButtonsBlocks.WHITE_EMERGENCY_BUTTON.get();
        BlockState emIdle = emergency.defaultBlockState().setValue(AbstractButton.PRESSED, false);
        BlockState emPressed = emIdle.setValue(AbstractButton.PRESSED, true);

        ClientButtonAnimationObserver.onBlockStateChanged(level, replacedPos, emIdle, emPressed);
        ClientButtonAnimationObserver.onBlockStateChanged(level, preservedPos, emIdle, emPressed);
        assertEquals(2, ClientButtonAnimationManager.INSTANCE.activeCount());
        assertEquals(2, ClientAlarmPulseManager.INSTANCE.activeCount());

        // Replace only replacedPos with AIR
        ClientButtonAnimationObserver.onBlockStateChanged(level, replacedPos, emPressed, Blocks.AIR.defaultBlockState());

        assertNull(ClientButtonAnimationManager.INSTANCE.get(Level.OVERWORLD, replacedPos));
        assertNull(ClientAlarmPulseManager.INSTANCE.get(Level.OVERWORLD, replacedPos));
        assertNotNull(ClientButtonAnimationManager.INSTANCE.get(Level.OVERWORLD, preservedPos));
        assertNotNull(ClientAlarmPulseManager.INSTANCE.get(Level.OVERWORLD, preservedPos));
        assertEquals(1, ClientButtonAnimationManager.INSTANCE.activeCount());
        assertEquals(1, ClientAlarmPulseManager.INSTANCE.activeCount());
    }

    private static void assertEntry(
            net.minecraft.resources.ResourceKey<Level> dimension,
            BlockPos pos,
            ClientButtonAnimationManager.AnimationKind expectedKind,
            int expectedDuration,
            EasingCurves.EasingType expectedEasing,
            float expectedTarget
    ) {
        ClientButtonAnimationManager.AnimationEntry entry = ClientButtonAnimationManager.INSTANCE.get(dimension, pos);
        assertNotNull(entry, () -> "Expected active animation entry at " + pos);
        assertEquals(expectedKind, entry.kind());
        assertEquals(expectedDuration, entry.durationTicks());
        assertEquals(expectedEasing, entry.easingType());
        assertEquals(expectedTarget, entry.targetValue(), 1.0e-4f);
    }

    private abstract static class TestEntityButton extends AbstractButton implements EntityBlock {
        protected TestEntityButton(Properties properties) {
            super(false, properties);
        }

        @Override
        @Nullable
        public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return null;
        }
    }

    private abstract static class TestEntityHorizontalButton extends AbstractHorizontalButton implements EntityBlock {
        protected TestEntityHorizontalButton(Properties properties) {
            super(properties, null, null, null, null, null, null, null, null);
        }

        @Override
        @Nullable
        public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return null;
        }
    }

    private abstract static class TestEntitySafeEmergencyButton extends SafeEmergencyButton implements EntityBlock {
        protected TestEntitySafeEmergencyButton(Properties properties) {
            super(properties);
        }

        @Override
        @Nullable
        public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return null;
        }
    }

    private abstract static class TestEntityLanternButton extends LanternButton implements EntityBlock {
        protected TestEntityLanternButton(Properties properties) {
            super(properties, false, Blocks.LANTERN);
        }

        @Override
        @Nullable
        public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
            return null;
        }
    }
}
