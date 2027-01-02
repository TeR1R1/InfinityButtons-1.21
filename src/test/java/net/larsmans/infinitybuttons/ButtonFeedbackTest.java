package net.larsmans.infinitybuttons;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.sounds.InfinityButtonsSounds;
import net.larsmans.infinitybuttons.block.custom.Doorbell;
import net.larsmans.infinitybuttons.block.custom.DoorbellButton;
import net.larsmans.infinitybuttons.block.custom.LampButton;
import net.larsmans.infinitybuttons.block.custom.LanternButton;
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
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SafeEmergencyButton;
import net.larsmans.infinitybuttons.block.custom.letterbutton.LetterButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.BigBrickSecretButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.BookshelfSecretButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.ChiseledNetherBrickSecretButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.ChiseledStoneBrickSecretButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.DeepslateTileSecretButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.FullBlockBrickSecretButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.MudBrickSecretButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.PlankSecretButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.TileSecretButton;
import net.larsmans.infinitybuttons.block.custom.torch.RedstoneTorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.RedstoneWallTorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.TorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.WallTorchButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfile;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfiles;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackProvider;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.larsmans.infinitybuttons.client.ClientParticleHelper;
import net.larsmans.infinitybuttons.client.RecordingClientLevel;
import net.larsmans.infinitybuttons.compat.aether.AetherCelestialButton;
import net.larsmans.infinitybuttons.compat.anotherfurniture.ServiceBellButton;
import net.larsmans.infinitybuttons.compat.bop.BopFantasyButton;
import net.larsmans.infinitybuttons.compat.core.AbstractAnimatedCompatButton;
import net.larsmans.infinitybuttons.compat.core.AbstractMechanismCompatButton;
import net.larsmans.infinitybuttons.compat.create.CreateBlocks;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerBlocks;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerButton;
import net.larsmans.infinitybuttons.compat.exposure.ExposureBlocks;
import net.larsmans.infinitybuttons.compat.exposure.ExposureOpticalButton;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightBlocks;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightKitchenButton;
import net.larsmans.infinitybuttons.compat.galosphere.GalosphereSecretButton;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedBlocks;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedOvenSecretButton;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedPropButton;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedTrophyButton;
import net.larsmans.infinitybuttons.compat.lootr.LootrBlocks;
import net.larsmans.infinitybuttons.compat.mcwlights.McwLightsSecretButton;
import net.larsmans.infinitybuttons.compat.mynethersdelight.HoglinTrophyButton;
import net.larsmans.infinitybuttons.compat.mynethersdelight.MyNethersDelightBlocks;
import net.larsmans.infinitybuttons.compat.mynethersdelight.NetherPropButton;
import net.larsmans.infinitybuttons.compat.mynethersdelight.NetherStoveSecretButton;
import net.larsmans.infinitybuttons.compat.mynethersdelight.NetherTrophyButton;
import net.larsmans.infinitybuttons.compat.supplementaries.CrankButton;
import net.larsmans.infinitybuttons.compat.supplementaries.FaucetButton;
import net.larsmans.infinitybuttons.compat.supplementaries.HourglassButton;
import net.larsmans.infinitybuttons.compat.tomsstorage.TomsStorageBlocks;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesRunicButton;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
//? if >=1.21.4 {
/*import net.minecraft.server.level.ParticleStatus;
*///?} else {
import net.minecraft.client.ParticleStatus;
//?}
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.Set;
import java.util.stream.Stream;

import static net.larsmans.infinitybuttons.TestBlockFactory.constructTestBlock;
import static net.larsmans.infinitybuttons.TestBlockFactory.testBlockProperties;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class ButtonFeedbackTest {

    private static final List<RecordedLocalSound> RECORDED_LOCAL_SOUNDS = new ArrayList<>();

    @BeforeEach
    void setUp() {
        InfinityButtonsConfig.resetDefaults();
        ButtonFeedbackHelper.resetClientParticleCountScaler();
        RECORDED_LOCAL_SOUNDS.clear();
    }

    @AfterEach
    void tearDown() {
        InfinityButtonsConfig.resetDefaults();
        ButtonFeedbackHelper.resetClientParticleCountScaler();
        RECORDED_LOCAL_SOUNDS.clear();
    }

    @Test
    void testAllEightMaterialProfilesHaveValidSoundsPitchJitterAndParticles() {
        MaterialFeedbackType[] values = MaterialFeedbackType.values();
        assertEquals(8, values.length, "Expected exactly 8 MaterialFeedbackType categories");

        for (MaterialFeedbackType type : values) {
            ButtonFeedbackProfile profile = type.profile();
            assertNotNull(profile, () -> "Missing profile for " + type);
            assertNotNull(profile.resolvePrimarySound(true), () -> "Null pressSound for " + type);
            assertNotNull(profile.resolvePrimarySound(false), () -> "Null releaseSound for " + type);
            assertNotNull(profile.resolveSecondarySound(), () -> "Null secondarySound for " + type);
            assertTrue(
                    profile.secondaryVolume() >= 0.12f && profile.secondaryVolume() <= 0.22f,
                    () -> "Expected secondaryVolume in [0.12, 0.22] for " + type + ", got " + profile.secondaryVolume()
            );
            assertTrue(
                    profile.pitchJitter() >= 0.05f && profile.pitchJitter() <= 0.08f,
                    () -> "Expected pitchJitter in [0.05, 0.08] for " + type + ", got " + profile.pitchJitter()
            );
            assertNotNull(profile.resolveParticle(true), () -> "Null pressParticle for " + type);
            assertNotNull(profile.resolveParticle(false), () -> "Null releaseParticle for " + type);
            assertTrue(profile.particleCount(true) > 0, () -> "Expected positive pressParticleCount for " + type);
            assertTrue(profile.particleCount(false) > 0, () -> "Expected positive releaseParticleCount for " + type);
        }
    }

    @Test
    void testComputeRandomizedPitchStaysWithinJitterWindowAndVaries() {
        RandomSource random = RandomSource.create(2026L);
        for (MaterialFeedbackType type : MaterialFeedbackType.values()) {
            float jitter = type.profile().pitchJitter();
            Set<Float> pressSamples = new HashSet<>();
            Set<Float> releaseSamples = new HashSet<>();
            for (int i = 0; i < 64; i++) {
                float pressPitch = ButtonFeedbackHelper.computeRandomizedPitch(ButtonFeedbackHelper.PRESS_BASE_PITCH, jitter, random);
                float releasePitch = ButtonFeedbackHelper.computeRandomizedPitch(ButtonFeedbackHelper.RELEASE_BASE_PITCH, jitter, random);
                assertTrue(
                        pressPitch >= ButtonFeedbackHelper.PRESS_BASE_PITCH - jitter - 1e-5f
                                && pressPitch <= ButtonFeedbackHelper.PRESS_BASE_PITCH + jitter + 1e-5f,
                        () -> "Press pitch out of bounds for " + type + ": " + pressPitch
                );
                assertTrue(
                        releasePitch >= ButtonFeedbackHelper.RELEASE_BASE_PITCH - jitter - 1e-5f
                                && releasePitch <= ButtonFeedbackHelper.RELEASE_BASE_PITCH + jitter + 1e-5f,
                        () -> "Release pitch out of bounds for " + type + ": " + releasePitch
                );
                pressSamples.add(pressPitch);
                releaseSamples.add(releasePitch);
            }
            assertTrue(pressSamples.size() > 10, () -> "Expected varied press pitches for " + type);
            assertTrue(releaseSamples.size() > 10, () -> "Expected varied release pitches for " + type);
        }
    }

    @Test
    void testAllInteractiveBlockClassesAndRegisteredBlocksBindToMaterialFeedbackType() {
        List<Class<? extends Block>> allConcreteInteractiveClasses = List.of(
                Doorbell.class,
                DoorbellButton.class,
                LampButton.class,
                LanternButton.class,
                ArrowButton.class,
                CopperButton.class,
                DiamondButton.class,
                EmeraldButton.class,
                FallingButton.class,
                PrismarineButton.class,
                StickyCopperButton.class,
                StoneButton.class,
                WaxedCopperButton.class,
                WoodenButton.class,
                ConsoleButton.class,
                LargeConsoleButton.class,
                SmallConsoleButton.class,
                EmergencyButton.class,
                SafeEmergencyButton.class,
                LetterButton.class,
                BigBrickSecretButton.class,
                BookshelfSecretButton.class,
                ChiseledNetherBrickSecretButton.class,
                ChiseledStoneBrickSecretButton.class,
                DeepslateTileSecretButton.class,
                FullBlockBrickSecretButton.class,
                MudBrickSecretButton.class,
                PlankSecretButton.class,
                TileSecretButton.class,
                RedstoneTorchButton.class,
                RedstoneWallTorchButton.class,
                TorchButton.class,
                WallTorchButton.class,
                BopFantasyButton.class,
                AetherCelestialButton.class,
                DeeperDarkerButton.class,
                ExposureOpticalButton.class,
                FarmersDelightKitchenButton.class,
                HandcraftedOvenSecretButton.class,
                HandcraftedPropButton.class,
                HandcraftedTrophyButton.class,
                HoglinTrophyButton.class,
                NetherPropButton.class,
                NetherStoveSecretButton.class,
                NetherTrophyButton.class,
                CrankButton.class,
                FaucetButton.class,
                HourglassButton.class,
                ServiceBellButton.class
        );
        assertTrue(allConcreteInteractiveClasses.size() >= 35, "Expected at least 35 concrete interactive block classes");
        for (Class<? extends Block> blockClass : allConcreteInteractiveClasses) {
            assertTrue(
                    MaterialFeedbackProvider.class.isAssignableFrom(blockClass),
                    () -> "Interactive block class " + blockClass.getName() + " must implement MaterialFeedbackProvider"
            );
        }

        EnumSet<MaterialFeedbackType> observedTypes = EnumSet.noneOf(MaterialFeedbackType.class);
        int checkedBlocks = 0;
        for (RegistryEntry<? extends Block> entry : InfinityButtonsBlocks.BLOCKS.getEntries()) {
            Block block = entry.get();
            assertTrue(
                    block instanceof MaterialFeedbackProvider,
                    () -> "Registered block " + entry.getId() + " (" + block.getClass().getSimpleName()
                            + ") must implement MaterialFeedbackProvider"
            );
            MaterialFeedbackType type = ((MaterialFeedbackProvider) block).getMaterialFeedbackType();
            assertNotNull(type, () -> "Null MaterialFeedbackType on " + entry.getId());
            observedTypes.add(type);
            checkedBlocks++;
        }
        assertTrue(checkedBlocks > 100, "Expected core block registry to contain > 100 interactive blocks, got " + checkedBlocks);
        assertEquals(
                EnumSet.allOf(MaterialFeedbackType.class),
                observedTypes,
                "Expected registered core blocks to exercise all 8 MaterialFeedbackType categories"
        );
    }

    @Test
    void testInteractionParticlesToggleDisablesClientParticleSpawning(@TempDir Path tempDir) throws IOException {
        assertTrue(ButtonFeedbackHelper.areInteractionParticlesEnabled(), "interactionParticles should default to true");

        InfinityButtonsConfig.saveClient(
                tempDir,
                new InfinityButtonsConfig.ClientConfig(false, true, true, true, false, true)
        );
        InfinityButtonsConfig.loadClient(tempDir);

        assertFalse(ButtonFeedbackHelper.areInteractionParticlesEnabled(), "interactionParticles should be false after loading disabled config");
        for (MaterialFeedbackType type : MaterialFeedbackType.values()) {
            assertEquals(
                    0,
                    ButtonFeedbackHelper.spawnClientParticles(null, BlockPos.ZERO, null, type, true),
                    () -> "Expected 0 press particles spawned when interactionParticles is disabled for " + type
            );
            assertEquals(
                    0,
                    ButtonFeedbackHelper.spawnClientParticles(null, BlockPos.ZERO, null, type, false),
                    () -> "Expected 0 release particles spawned when interactionParticles is disabled for " + type
            );
        }
    }

    @Test
    void testSpawnClientParticlesEmitsForAllEightMaterialFeedbackTypesWhenEnabled() {
        assertTrue(ButtonFeedbackHelper.areInteractionParticlesEnabled());
        BlockState state = InfinityButtonsBlocks.OAK_LARGE_BUTTON.get().defaultBlockState();
        BlockPos pos = new BlockPos(3, 65, -2);

        for (MaterialFeedbackType type : MaterialFeedbackType.values()) {
            for (boolean pressed : new boolean[]{true, false}) {
                RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 100L, 42L);
                int expectedCount = type.profile().particleCount(pressed);
                ParticleOptions expectedParticle = ButtonFeedbackHelper.resolveEffectiveParticle(state, type, pressed);

                int spawned = ButtonFeedbackHelper.spawnClientParticles(level, pos, state, type, pressed);

                assertEquals(
                        expectedCount,
                        spawned,
                        () -> "Expected " + expectedCount + " particles for " + type + " pressed=" + pressed
                );
                assertEquals(
                        expectedCount,
                        level.particles().size(),
                        () -> "Recorded particle count mismatch for " + type + " pressed=" + pressed
                );
                ParticleOptions secondResolve = ButtonFeedbackHelper.resolveEffectiveParticle(state, type, pressed);
                if (expectedParticle.getType() == secondResolve.getType()) {
                    assertEquals(
                            expectedCount,
                            level.countParticleTypes(expectedParticle.getType()),
                            () -> "Recorded particle type mismatch for " + type + " pressed=" + pressed
                    );
                } else {
                    ParticleOptions firstEmitted = level.particles().get(0).particle();
                    assertEquals(
                            expectedParticle.getClass(),
                            firstEmitted.getClass(),
                            () -> "Recorded particle class mismatch for " + type + " pressed=" + pressed
                    );
                    assertEquals(
                            expectedCount,
                            level.countParticleTypes(firstEmitted.getType()),
                            () -> "All emitted particles should share the same ParticleType for " + type + " pressed=" + pressed
                    );
                }
            }
        }
    }

    @Test
    void testSpawnClientParticlesAppliesCustomClientParticleCountScalerAcrossStatuses() {
        BlockState state = InfinityButtonsBlocks.STONE_LARGE_BUTTON.get().defaultBlockState();
        BlockPos pos = new BlockPos(4, 64, 5);
        int basePressCount = MaterialFeedbackType.STONE.profile().particleCount(true);
        assertTrue(basePressCount >= 2, "Expected STONE press particle count >= 2 to distinguish ALL vs DECREASED");

        // ALL
        ButtonFeedbackHelper.setClientParticleCountScaler(
                count -> ClientParticleHelper.scaleParticleCount(count, ParticleStatus.ALL)
        );
        RecordingClientLevel allLevel = RecordingClientLevel.create(Level.OVERWORLD, 100L, 12L);
        assertEquals(basePressCount, ButtonFeedbackHelper.spawnClientParticles(allLevel, pos, state, MaterialFeedbackType.STONE, true));
        assertEquals(basePressCount, allLevel.particles().size());

        // DECREASED
        ButtonFeedbackHelper.setClientParticleCountScaler(
                count -> ClientParticleHelper.scaleParticleCount(count, ParticleStatus.DECREASED)
        );
        RecordingClientLevel decreasedLevel = RecordingClientLevel.create(Level.OVERWORLD, 100L, 12L);
        int expectedDecreased = Math.max(1, basePressCount / 2);
        assertEquals(expectedDecreased, ButtonFeedbackHelper.spawnClientParticles(decreasedLevel, pos, state, MaterialFeedbackType.STONE, true));
        assertEquals(expectedDecreased, decreasedLevel.particles().size());

        // MINIMAL
        ButtonFeedbackHelper.setClientParticleCountScaler(
                count -> ClientParticleHelper.scaleParticleCount(count, ParticleStatus.MINIMAL)
        );
        RecordingClientLevel minimalLevel = RecordingClientLevel.create(Level.OVERWORLD, 100L, 12L);
        assertEquals(0, ButtonFeedbackHelper.spawnClientParticles(minimalLevel, pos, state, MaterialFeedbackType.STONE, true));
        assertTrue(minimalLevel.particles().isEmpty());
    }

    @Test
    void testDispatchInteractionParticlesAndHandleBlockEventPaths() {
        Block button = InfinityButtonsBlocks.OAK_LARGE_BUTTON.get();
        BlockState state = button.defaultBlockState();
        BlockPos pos = new BlockPos(6, 70, -4);
        int expectedPressCount = MaterialFeedbackType.WOOD.profile().particleCount(true);
        int expectedReleaseCount = MaterialFeedbackType.WOOD.profile().particleCount(false);

        // 1. Client manual use defers particle spawning to server blockEvent (triggerEvent)
        RecordingClientLevel clientLevel = RecordingClientLevel.create(Level.OVERWORLD, 100L, 7L);
        ButtonFeedbackHelper.dispatchInteractionParticles(
                clientLevel, pos, state, button, MaterialFeedbackType.WOOD, true, true
        );
        assertTrue(clientLevel.particles().isEmpty());
        assertTrue(clientLevel.blockEvents().isEmpty());

        // 2. Client non-manual use does not spawn directly or emit blockEvent
        clientLevel.clearRecorded();
        ButtonFeedbackHelper.dispatchInteractionParticles(
                clientLevel, pos, state, button, MaterialFeedbackType.WOOD, false, false
        );
        assertTrue(clientLevel.particles().isEmpty());
        assertTrue(clientLevel.blockEvents().isEmpty());

        // 3. Server non-manual use emits vanilla blockEvent (press and release) without client particles
        RecordingClientLevel serverLevel = RecordingClientLevel.createServerSide(Level.OVERWORLD, 100L, 7L);
        ButtonFeedbackHelper.dispatchInteractionParticles(
                serverLevel, pos, state, button, MaterialFeedbackType.WOOD, true, false
        );
        ButtonFeedbackHelper.dispatchInteractionParticles(
                serverLevel, pos, state, button, MaterialFeedbackType.WOOD, false, false
        );
        assertTrue(serverLevel.particles().isEmpty());
        assertEquals(2, serverLevel.blockEvents().size());
        assertEquals(ButtonFeedbackHelper.BLOCK_EVENT_PRESS, serverLevel.blockEvents().get(0).eventId());
        assertEquals(ButtonFeedbackHelper.BLOCK_EVENT_RELEASE, serverLevel.blockEvents().get(1).eventId());
        assertSame(button, serverLevel.blockEvents().get(0).block());

        // 4. Server manual use also emits vanilla blockEvent so all nearby clients render synchronized feedback
        serverLevel.clearRecorded();
        ButtonFeedbackHelper.dispatchInteractionParticles(
                serverLevel, pos, state, button, MaterialFeedbackType.WOOD, true, true
        );
        ButtonFeedbackHelper.dispatchInteractionParticles(
                serverLevel, pos, state, button, MaterialFeedbackType.WOOD, false, true
        );
        assertEquals(2, serverLevel.blockEvents().size());
        assertEquals(ButtonFeedbackHelper.BLOCK_EVENT_PRESS, serverLevel.blockEvents().get(0).eventId());
        assertEquals(ButtonFeedbackHelper.BLOCK_EVENT_RELEASE, serverLevel.blockEvents().get(1).eventId());

        // 5. handleBlockEvent on client spawns press/release particles and rejects unknown event IDs
        clientLevel.clearRecorded();
        assertTrue(ButtonFeedbackHelper.handleBlockEvent(
                state, clientLevel, pos, MaterialFeedbackType.WOOD, ButtonFeedbackHelper.BLOCK_EVENT_PRESS
        ));
        assertEquals(expectedPressCount, clientLevel.particles().size());

        clientLevel.clearRecorded();
        assertTrue(ButtonFeedbackHelper.handleBlockEvent(
                state, clientLevel, pos, MaterialFeedbackType.WOOD, ButtonFeedbackHelper.BLOCK_EVENT_RELEASE
        ));
        assertEquals(expectedReleaseCount, clientLevel.particles().size());

        clientLevel.clearRecorded();
        assertFalse(ButtonFeedbackHelper.handleBlockEvent(state, clientLevel, pos, MaterialFeedbackType.WOOD, 999));
        assertTrue(clientLevel.particles().isEmpty());

        // 6. handleBlockEvent on server returns true for valid event IDs without spawning particles
        assertTrue(ButtonFeedbackHelper.handleBlockEvent(
                state, serverLevel, pos, MaterialFeedbackType.WOOD, ButtonFeedbackHelper.BLOCK_EVENT_PRESS
        ));
        assertTrue(serverLevel.particles().isEmpty());
    }

    @Test
    void testEnhancedButtonSoundsToggleGatesClientLayeringWithoutAffectingServer(@TempDir Path tempDir) throws IOException {
        assertTrue(ButtonFeedbackHelper.areEnhancedButtonSoundsEnabled(), "enhancedButtonSounds should default to true");

        List<RecordedSound> enabledClientSounds = new ArrayList<>();
        LevelAccessor clientLevel = createSoundRecordingLevel(true, RandomSource.create(42L), enabledClientSounds);
        ButtonFeedbackHelper.playClickSound(
                null,
                clientLevel,
                BlockPos.ZERO,
                MaterialFeedbackType.STONE,
                SoundEvents.STONE_BUTTON_CLICK_ON,
                true
        );
        assertEquals(2, enabledClientSounds.size(), "Expected primary + secondary sound on client when enhancedButtonSounds is enabled");

        InfinityButtonsConfig.saveClient(
                tempDir,
                new InfinityButtonsConfig.ClientConfig(false, true, true, true, true, false)
        );
        InfinityButtonsConfig.loadClient(tempDir);
        assertFalse(ButtonFeedbackHelper.areEnhancedButtonSoundsEnabled(), "enhancedButtonSounds should be false after loading disabled config");

        List<RecordedSound> disabledClientSounds = new ArrayList<>();
        LevelAccessor disabledClientLevel = createSoundRecordingLevel(true, RandomSource.create(42L), disabledClientSounds);
        ButtonFeedbackHelper.playClickSound(
                null,
                disabledClientLevel,
                BlockPos.ZERO,
                MaterialFeedbackType.STONE,
                SoundEvents.STONE_BUTTON_CLICK_ON,
                true
        );
        assertEquals(1, disabledClientSounds.size(), "Expected only primary click sound on client when enhancedButtonSounds is disabled");
        assertSame(SoundEvents.STONE_BUTTON_CLICK_ON, disabledClientSounds.get(0).sound());
        assertEquals(ButtonFeedbackHelper.PRESS_BASE_PITCH, disabledClientSounds.get(0).pitch(), 1e-6f);

        List<RecordedSound> disabledProfileClientSounds = new ArrayList<>();
        LevelAccessor disabledProfileClientLevel = createSoundRecordingLevel(true, RandomSource.create(42L), disabledProfileClientSounds);
        ButtonFeedbackHelper.playClickSound(
                null,
                disabledProfileClientLevel,
                BlockPos.ZERO,
                ButtonFeedbackProfiles.LAMP,
                SoundEvents.COPPER_BULB_TURN_ON,
                ButtonFeedbackHelper.DEFAULT_CLICK_VOLUME,
                ButtonFeedbackHelper.PRESS_BASE_PITCH,
                true
        );
        assertEquals(1, disabledProfileClientSounds.size(),
                "Expected only primary click sound on client for ButtonFeedbackProfile overload when enhancedButtonSounds is disabled");
        assertSame(SoundEvents.COPPER_BULB_TURN_ON, disabledProfileClientSounds.get(0).sound());
        assertEquals(ButtonFeedbackHelper.PRESS_BASE_PITCH, disabledProfileClientSounds.get(0).pitch(), 1e-6f);

        List<RecordedSound> serverSounds = new ArrayList<>();
        LevelAccessor serverLevel = createSoundRecordingLevel(false, RandomSource.create(42L), serverSounds);
        ButtonFeedbackHelper.playClickSound(
                null,
                serverLevel,
                BlockPos.ZERO,
                MaterialFeedbackType.STONE,
                SoundEvents.STONE_BUTTON_CLICK_ON,
                true
        );
        assertEquals(1, serverSounds.size(),
                "Server-side sound dispatch must only broadcast the primary click sound");
        assertSame(SoundEvents.STONE_BUTTON_CLICK_ON, serverSounds.get(0).sound());
        float stoneJitter = MaterialFeedbackType.STONE.profile().pitchJitter();
        assertTrue(
                serverSounds.get(0).pitch() >= ButtonFeedbackHelper.PRESS_BASE_PITCH - stoneJitter - 1e-6f
                        && serverSounds.get(0).pitch() <= ButtonFeedbackHelper.PRESS_BASE_PITCH + stoneJitter + 1e-6f,
                "Server-side primary click sound should apply profile pitch jitter"
        );

        List<RecordedSound> serverProfileSounds = new ArrayList<>();
        LevelAccessor serverProfileLevel = createSoundRecordingLevel(false, RandomSource.create(42L), serverProfileSounds);
        ButtonFeedbackHelper.playClickSound(
                null,
                serverProfileLevel,
                BlockPos.ZERO,
                ButtonFeedbackProfiles.LAMP,
                SoundEvents.COPPER_BULB_TURN_ON,
                ButtonFeedbackHelper.DEFAULT_CLICK_VOLUME,
                ButtonFeedbackHelper.PRESS_BASE_PITCH,
                true
        );
        assertEquals(1, serverProfileSounds.size(),
                "Server-side ButtonFeedbackProfile sound dispatch must only broadcast the primary click sound");
        assertSame(SoundEvents.COPPER_BULB_TURN_ON, serverProfileSounds.get(0).sound());
        float lampJitter = ButtonFeedbackProfiles.LAMP.pitchJitter();
        assertTrue(
                serverProfileSounds.get(0).pitch() >= ButtonFeedbackHelper.PRESS_BASE_PITCH - lampJitter - 1e-6f
                        && serverProfileSounds.get(0).pitch() <= ButtonFeedbackHelper.PRESS_BASE_PITCH + lampJitter + 1e-6f,
                "Server-side ButtonFeedbackProfile primary click sound should apply profile pitch jitter"
        );
    }

    @Test
    void testSupplementariesLayeredSoundRespectsEnhancedButtonSoundsToggle(@TempDir Path tempDir) throws Exception {
        assertTrue(ButtonFeedbackHelper.areEnhancedButtonSoundsEnabled(), "enhancedButtonSounds should default to true");

        Method playLocalLayeredSound = AbstractMechanismCompatButton.class.getDeclaredMethod(
                "playLocalLayeredSound",
                Level.class,
                BlockPos.class,
                SoundEvent.class,
                float.class,
                float.class
        );
        playLocalLayeredSound.setAccessible(true);

        Level recordingLevel = createLocalSoundRecordingLevel();
        BlockPos pos = new BlockPos(4, 65, -3);

        RECORDED_LOCAL_SOUNDS.clear();
        playLocalLayeredSound.invoke(null, null, pos, SoundEvents.TRIPWIRE_CLICK_ON, 0.26f, 1.45f);
        assertTrue(RECORDED_LOCAL_SOUNDS.isEmpty(), "Expected null Level guard to return safely even when enhancedButtonSounds is enabled");

        playLocalLayeredSound.invoke(null, recordingLevel, pos, SoundEvents.TRIPWIRE_CLICK_ON, 0.26f, 1.45f);
        assertEquals(1, RECORDED_LOCAL_SOUNDS.size(), "Expected layered sound to play when enhancedButtonSounds is enabled");
        RecordedLocalSound recorded = RECORDED_LOCAL_SOUNDS.get(0);
        assertEquals(4.5, recorded.x(), 1e-6);
        assertEquals(65.5, recorded.y(), 1e-6);
        assertEquals(-2.5, recorded.z(), 1e-6);
        assertSame(SoundEvents.TRIPWIRE_CLICK_ON, recorded.sound());
        assertSame(SoundSource.BLOCKS, recorded.source());
        assertEquals(0.26f, recorded.volume(), 1e-6f);
        assertEquals(1.45f, recorded.pitch(), 1e-6f);
        assertFalse(recorded.distanceDelay());

        InfinityButtonsConfig.saveClient(
                tempDir,
                new InfinityButtonsConfig.ClientConfig(false, true, true, true, true, false)
        );
        InfinityButtonsConfig.loadClient(tempDir);
        assertFalse(ButtonFeedbackHelper.areEnhancedButtonSoundsEnabled(), "enhancedButtonSounds should be false after loading disabled config");

        RECORDED_LOCAL_SOUNDS.clear();
        playLocalLayeredSound.invoke(null, recordingLevel, pos, SoundEvents.AMETHYST_BLOCK_CHIME, 0.26f, 1.55f);
        assertTrue(RECORDED_LOCAL_SOUNDS.isEmpty(), "Expected layered sound to be muted when enhancedButtonSounds is disabled");

        playLocalLayeredSound.invoke(null, null, pos, SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, 0.25f, 1.45f);
        assertTrue(RECORDED_LOCAL_SOUNDS.isEmpty(), "Expected early return before touching Level when enhancedButtonSounds is disabled");
    }

    @Test
    void testAnotherFurnitureLayeredSoundRespectsEnhancedButtonSoundsToggle(@TempDir Path tempDir) throws Exception {
        assertTrue(ButtonFeedbackHelper.areEnhancedButtonSoundsEnabled(), "enhancedButtonSounds should default to true");

        Method playLocalLayeredSound = AbstractMechanismCompatButton.class.getDeclaredMethod(
                "playLocalLayeredSound",
                Level.class,
                BlockPos.class,
                SoundEvent.class,
                float.class,
                float.class
        );
        playLocalLayeredSound.setAccessible(true);

        Level recordingLevel = createLocalSoundRecordingLevel();
        BlockPos pos = new BlockPos(7, 68, -5);

        RECORDED_LOCAL_SOUNDS.clear();
        playLocalLayeredSound.invoke(null, recordingLevel, pos, SoundEvents.AMETHYST_BLOCK_CHIME, 0.24f, 1.55f);
        assertEquals(1, RECORDED_LOCAL_SOUNDS.size(), "Expected layered sound to play when enhancedButtonSounds is enabled");
        RecordedLocalSound recorded = RECORDED_LOCAL_SOUNDS.get(0);
        assertEquals(7.5, recorded.x(), 1e-6);
        assertEquals(68.5, recorded.y(), 1e-6);
        assertEquals(-4.5, recorded.z(), 1e-6);
        assertSame(SoundEvents.AMETHYST_BLOCK_CHIME, recorded.sound());
        assertSame(SoundSource.BLOCKS, recorded.source());
        assertEquals(0.24f, recorded.volume(), 1e-6f);
        assertEquals(1.55f, recorded.pitch(), 1e-6f);
        assertFalse(recorded.distanceDelay());

        InfinityButtonsConfig.saveClient(
                tempDir,
                new InfinityButtonsConfig.ClientConfig(false, true, true, true, true, false)
        );
        InfinityButtonsConfig.loadClient(tempDir);
        assertFalse(ButtonFeedbackHelper.areEnhancedButtonSoundsEnabled(), "enhancedButtonSounds should be false after loading disabled config");

        RECORDED_LOCAL_SOUNDS.clear();
        playLocalLayeredSound.invoke(null, recordingLevel, pos, SoundEvents.BELL_RESONATE, 0.20f, 1.35f);
        assertTrue(RECORDED_LOCAL_SOUNDS.isEmpty(), "Expected layered sound to be muted when enhancedButtonSounds is disabled");

        playLocalLayeredSound.invoke(null, null, pos, SoundEvents.WOOL_STEP, 0.20f, 1.15f);
        assertTrue(RECORDED_LOCAL_SOUNDS.isEmpty(), "Expected early return before touching Level when enhancedButtonSounds is disabled");
    }

    public static void recordLocalSound(
            double x,
            double y,
            double z,
            SoundEvent sound,
            SoundSource source,
            float volume,
            float pitch,
            boolean distanceDelay
    ) {
        RECORDED_LOCAL_SOUNDS.add(new RecordedLocalSound(x, y, z, sound, source, volume, pitch, distanceDelay));
    }

    @Test
    void testBopFantasyButtonRespectsEnhancedButtonSoundsToggle(@TempDir Path tempDir) throws Exception {
        assertTrue(ButtonFeedbackHelper.areEnhancedButtonSoundsEnabled(), "enhancedButtonSounds should default to true");

        Method playClickSound = BopFantasyButton.class.getDeclaredMethod(
                "playClickSound",
                Player.class,
                LevelAccessor.class,
                BlockPos.class,
                boolean.class
        );
        playClickSound.setAccessible(true);
        Method getClickSound = BopFantasyButton.class.getDeclaredMethod("getClickSound", boolean.class);
        getClickSound.setAccessible(true);

        List<BopFantasyButton> buttons = new ArrayList<>();
        for (BopFantasyButton.Variant variant : BopFantasyButton.Variant.values()) {
            buttons.add(constructTestBlock(() -> new BopFantasyButton(BopFantasyButton.createProperties(variant), variant)));
        }

        // 1. Client with enhancedButtonSounds=true: primary + variant overlay sounds
        for (BopFantasyButton button : buttons) {
            BopFantasyButton.Variant variant = button.getVariant();
            for (boolean pressed : new boolean[]{true, false}) {
                List<RecordedSound> sounds = new ArrayList<>();
                LevelAccessor clientLevel = createSoundRecordingLevel(true, RandomSource.create(42L), sounds);
                playClickSound.invoke(button, null, clientLevel, BlockPos.ZERO, pressed);

                int expectedCount = expectedBopEnhancedSoundCount(variant, pressed);
                assertEquals(
                        expectedCount,
                        sounds.size(),
                        () -> "Expected " + expectedCount + " sounds on client (enhanced=true) for " + variant + " pressed=" + pressed
                );
                SoundEvent expectedPrimary = (SoundEvent) getClickSound.invoke(button, pressed);
                assertSame(
                        expectedPrimary,
                        sounds.get(0).sound(),
                        () -> "Expected primary click sound first for " + variant + " pressed=" + pressed
                );
            }
        }

        // Disable enhancedButtonSounds in client config
        InfinityButtonsConfig.saveClient(
                tempDir,
                new InfinityButtonsConfig.ClientConfig(false, true, true, true, true, false)
        );
        InfinityButtonsConfig.loadClient(tempDir);
        assertFalse(ButtonFeedbackHelper.areEnhancedButtonSoundsEnabled(), "enhancedButtonSounds should be false after loading disabled config");

        // 2. Client with enhancedButtonSounds=false: only 1 primary sound per variant on press and release
        // 3. Server with client enhancedButtonSounds=false: full layered sounds unaffected
        for (BopFantasyButton button : buttons) {
            BopFantasyButton.Variant variant = button.getVariant();
            for (boolean pressed : new boolean[]{true, false}) {
                SoundEvent expectedPrimary = (SoundEvent) getClickSound.invoke(button, pressed);

                List<RecordedSound> disabledClientSounds = new ArrayList<>();
                LevelAccessor disabledClientLevel = createSoundRecordingLevel(true, RandomSource.create(42L), disabledClientSounds);
                playClickSound.invoke(button, null, disabledClientLevel, BlockPos.ZERO, pressed);
                assertEquals(
                        1,
                        disabledClientSounds.size(),
                        () -> "Expected only 1 primary sound on client (enhanced=false) for " + variant + " pressed=" + pressed
                );
                assertSame(
                        expectedPrimary,
                        disabledClientSounds.get(0).sound(),
                        () -> "Expected primary click sound on client (enhanced=false) for " + variant + " pressed=" + pressed
                );

                List<RecordedSound> serverSounds = new ArrayList<>();
                LevelAccessor serverLevel = createSoundRecordingLevel(false, RandomSource.create(42L), serverSounds);
                playClickSound.invoke(button, null, serverLevel, BlockPos.ZERO, pressed);
                assertEquals(
                        1,
                        serverSounds.size(),
                        () -> "Expected only 1 primary click sound on server for "
                                + variant + " pressed=" + pressed
                );
                assertSame(
                        expectedPrimary,
                        serverSounds.get(0).sound(),
                        () -> "Expected primary click sound on server for " + variant + " pressed=" + pressed
                );
            }
        }
    }

    private static int expectedBopEnhancedSoundCount(BopFantasyButton.Variant variant, boolean pressed) {
        return switch (variant) {
            case GLOWSHROOM -> pressed ? 3 : 2;
            case ROSE_QUARTZ -> 3;
            case FLESH -> pressed ? 3 : 2;
            case BRIMSTONE_FUMAROLE -> pressed ? 3 : 2;
        };
    }

    @Test
    void testWaystonesRunicButtonRespectsEnhancedButtonSoundsToggle(@TempDir Path tempDir) throws Exception {
        assertTrue(ButtonFeedbackHelper.areEnhancedButtonSoundsEnabled(), "enhancedButtonSounds should default to true");

        Method playClickSound = WaystonesRunicButton.class.getDeclaredMethod(
                "playClickSound",
                Player.class,
                LevelAccessor.class,
                BlockPos.class,
                boolean.class
        );
        playClickSound.setAccessible(true);
        Method getClickSound = WaystonesRunicButton.class.getDeclaredMethod("getClickSound", boolean.class);
        getClickSound.setAccessible(true);

        List<WaystonesRunicButton> buttons = new ArrayList<>();
        for (WaystonesRunicButton.Variant variant : WaystonesRunicButton.Variant.values()) {
            buttons.add(constructTestBlock(
                    () -> new WaystonesRunicButton(WaystonesRunicButton.createProperties(variant), variant)
            ));
        }

        // 1. Client with enhancedButtonSounds=true: primary + arcane resonance sounds
        for (WaystonesRunicButton button : buttons) {
            WaystonesRunicButton.Variant variant = button.getVariant();
            for (boolean pressed : new boolean[]{true, false}) {
                List<RecordedSound> sounds = new ArrayList<>();
                LevelAccessor clientLevel = createSoundRecordingLevel(true, RandomSource.create(42L), sounds);
                playClickSound.invoke(button, null, clientLevel, BlockPos.ZERO, pressed);

                int expectedCount = expectedWaystonesEnhancedSoundCount(variant, pressed);
                assertEquals(
                        expectedCount,
                        sounds.size(),
                        () -> "Expected " + expectedCount + " sounds on client (enhanced=true) for "
                                + variant + " pressed=" + pressed
                );
                SoundEvent expectedPrimary = (SoundEvent) getClickSound.invoke(button, pressed);
                assertSame(
                        expectedPrimary,
                        sounds.get(0).sound(),
                        () -> "Expected primary click sound first for " + variant + " pressed=" + pressed
                );
            }
        }

        // Disable enhancedButtonSounds in client config
        InfinityButtonsConfig.saveClient(
                tempDir,
                new InfinityButtonsConfig.ClientConfig(false, true, true, true, true, false)
        );
        InfinityButtonsConfig.loadClient(tempDir);
        assertFalse(ButtonFeedbackHelper.areEnhancedButtonSoundsEnabled(),
                "enhancedButtonSounds should be false after loading disabled config");

        // 2. Client with enhancedButtonSounds=false: only 1 primary sound per variant
        // 3. Server with client enhancedButtonSounds=false: full layered sounds unaffected
        for (WaystonesRunicButton button : buttons) {
            WaystonesRunicButton.Variant variant = button.getVariant();
            for (boolean pressed : new boolean[]{true, false}) {
                SoundEvent expectedPrimary = (SoundEvent) getClickSound.invoke(button, pressed);

                List<RecordedSound> disabledClientSounds = new ArrayList<>();
                LevelAccessor disabledClientLevel = createSoundRecordingLevel(true, RandomSource.create(42L), disabledClientSounds);
                playClickSound.invoke(button, null, disabledClientLevel, BlockPos.ZERO, pressed);
                assertEquals(
                        1,
                        disabledClientSounds.size(),
                        () -> "Expected only 1 primary sound on client (enhanced=false) for "
                                + variant + " pressed=" + pressed
                );
                assertSame(
                        expectedPrimary,
                        disabledClientSounds.get(0).sound(),
                        () -> "Expected primary click sound on client (enhanced=false) for "
                                + variant + " pressed=" + pressed
                );

                List<RecordedSound> serverSounds = new ArrayList<>();
                LevelAccessor serverLevel = createSoundRecordingLevel(false, RandomSource.create(42L), serverSounds);
                playClickSound.invoke(button, null, serverLevel, BlockPos.ZERO, pressed);
                assertEquals(
                        1,
                        serverSounds.size(),
                        () -> "Expected only 1 primary click sound on server for "
                                + variant + " pressed=" + pressed
                );
                assertSame(
                        expectedPrimary,
                        serverSounds.get(0).sound(),
                        () -> "Expected primary click sound on server for " + variant + " pressed=" + pressed
                );
            }
        }
    }

    private static int expectedWaystonesEnhancedSoundCount(WaystonesRunicButton.Variant variant, boolean pressed) {
        return switch (variant) {
            case WAYSTONE, DEEPSLATE_WAYSTONE, BLACKSTONE_WAYSTONE, END_STONE_WAYSTONE -> pressed ? 3 : 2;
            case WARP_PLATE_LOCK -> 3;
            case SHARESTONE, PORTSTONE -> pressed ? 3 : 2;
        };
    }

    @Test
    void testAetherCelestialButtonRespectsEnhancedButtonSoundsToggle(@TempDir Path tempDir) throws Exception {
        assertTrue(ButtonFeedbackHelper.areEnhancedButtonSoundsEnabled(), "enhancedButtonSounds should default to true");

        Method playClickSound = AetherCelestialButton.class.getDeclaredMethod(
                "playClickSound",
                Player.class,
                LevelAccessor.class,
                BlockPos.class,
                boolean.class
        );
        playClickSound.setAccessible(true);
        Method getClickSound = AetherCelestialButton.class.getDeclaredMethod("getClickSound", boolean.class);
        getClickSound.setAccessible(true);

        List<AetherCelestialButton> buttons = new ArrayList<>();
        for (AetherCelestialButton.Variant variant : AetherCelestialButton.Variant.values()) {
            buttons.add(constructTestBlock(
                    () -> new AetherCelestialButton(AetherCelestialButton.createProperties(variant), variant)
            ));
        }

        // 1. Client with enhancedButtonSounds=true: primary + layered celestial sounds
        for (AetherCelestialButton button : buttons) {
            AetherCelestialButton.Variant variant = button.getVariant();
            for (boolean pressed : new boolean[]{true, false}) {
                List<RecordedSound> sounds = new ArrayList<>();
                LevelAccessor clientLevel = createSoundRecordingLevel(true, RandomSource.create(42L), sounds);
                playClickSound.invoke(button, null, clientLevel, BlockPos.ZERO, pressed);

                int expectedCount = expectedAetherEnhancedSoundCount(variant, pressed);
                assertEquals(
                        expectedCount,
                        sounds.size(),
                        () -> "Expected " + expectedCount + " sounds on client (enhanced=true) for "
                                + variant + " pressed=" + pressed
                );
                SoundEvent expectedPrimary = (SoundEvent) getClickSound.invoke(button, pressed);
                assertSame(
                        expectedPrimary,
                        sounds.get(0).sound(),
                        () -> "Expected primary click sound first for " + variant + " pressed=" + pressed
                );
            }
        }

        // Disable enhancedButtonSounds in client config
        InfinityButtonsConfig.saveClient(
                tempDir,
                new InfinityButtonsConfig.ClientConfig(false, true, true, true, true, false)
        );
        InfinityButtonsConfig.loadClient(tempDir);
        assertFalse(ButtonFeedbackHelper.areEnhancedButtonSoundsEnabled(),
                "enhancedButtonSounds should be false after loading disabled config");

        // 2. Client with enhancedButtonSounds=false: only 1 Aether primary sound per variant (no vanilla fallback conflict)
        // 3. Server with client enhancedButtonSounds=false: broadcasts Aether primary sound for remote players
        for (AetherCelestialButton button : buttons) {
            AetherCelestialButton.Variant variant = button.getVariant();
            for (boolean pressed : new boolean[]{true, false}) {
                SoundEvent expectedPrimary = (SoundEvent) getClickSound.invoke(button, pressed);

                List<RecordedSound> disabledClientSounds = new ArrayList<>();
                LevelAccessor disabledClientLevel = createSoundRecordingLevel(true, RandomSource.create(42L), disabledClientSounds);
                playClickSound.invoke(button, null, disabledClientLevel, BlockPos.ZERO, pressed);
                assertEquals(
                        1,
                        disabledClientSounds.size(),
                        () -> "Expected only 1 Aether primary sound on client (enhanced=false) for "
                                + variant + " pressed=" + pressed
                );
                assertSame(
                        expectedPrimary,
                        disabledClientSounds.get(0).sound(),
                        () -> "Expected Aether primary click sound on client (enhanced=false) for "
                                + variant + " pressed=" + pressed
                );

                List<RecordedSound> serverSounds = new ArrayList<>();
                LevelAccessor serverLevel = createSoundRecordingLevel(false, RandomSource.create(42L), serverSounds);
                playClickSound.invoke(button, null, serverLevel, BlockPos.ZERO, pressed);
                assertEquals(
                        1,
                        serverSounds.size(),
                        () -> "Expected only 1 Aether primary click sound on server for "
                                + variant + " pressed=" + pressed
                );
                assertSame(
                        expectedPrimary,
                        serverSounds.get(0).sound(),
                        () -> "Expected Aether primary click sound on server for " + variant + " pressed=" + pressed
                );
            }
        }
    }

    private static int expectedAetherEnhancedSoundCount(AetherCelestialButton.Variant variant, boolean pressed) {
        return switch (variant) {
            case BLUE_AERCLOUD -> 2;
            case AETHER_ALTAR -> pressed ? 3 : 2;
            case CHEST_MIMIC -> 2;
        };
    }

    @Test
    void testDeeperDarkerButtonRespectsEnhancedButtonSoundsToggle(@TempDir Path tempDir) throws Exception {
        assertTrue(ButtonFeedbackHelper.areEnhancedButtonSoundsEnabled(), "enhancedButtonSounds should default to true");

        Method playClickSound = DeeperDarkerButton.class.getDeclaredMethod(
                "playClickSound",
                Player.class,
                LevelAccessor.class,
                BlockPos.class,
                boolean.class
        );
        playClickSound.setAccessible(true);
        Method getClickSound = DeeperDarkerButton.class.getDeclaredMethod("getClickSound", boolean.class);
        getClickSound.setAccessible(true);

        List<DeeperDarkerButton> buttons = new ArrayList<>();
        for (DeeperDarkerButton.Variant variant : DeeperDarkerButton.Variant.values()) {
            buttons.add(constructTestBlock(
                    () -> new DeeperDarkerButton(DeeperDarkerButton.createProperties(variant), variant)
            ));
        }

        // 1. Client with enhancedButtonSounds=true: primary + sculk/sonic overlay sounds
        for (DeeperDarkerButton button : buttons) {
            DeeperDarkerButton.Variant variant = button.getVariant();
            for (boolean pressed : new boolean[]{true, false}) {
                List<RecordedSound> sounds = new ArrayList<>();
                LevelAccessor clientLevel = createSoundRecordingLevel(true, RandomSource.create(42L), sounds);
                playClickSound.invoke(button, null, clientLevel, BlockPos.ZERO, pressed);

                int expectedCount = expectedDeeperDarkerEnhancedSoundCount(variant, pressed);
                assertEquals(
                        expectedCount,
                        sounds.size(),
                        () -> "Expected " + expectedCount + " sounds on client (enhanced=true) for "
                                + variant + " pressed=" + pressed
                );
                SoundEvent expectedPrimary = (SoundEvent) getClickSound.invoke(button, pressed);
                assertSame(
                        expectedPrimary,
                        sounds.get(0).sound(),
                        () -> "Expected primary click sound first for " + variant + " pressed=" + pressed
                );
            }
        }

        // Disable enhancedButtonSounds in client config
        InfinityButtonsConfig.saveClient(
                tempDir,
                new InfinityButtonsConfig.ClientConfig(false, true, true, true, true, false)
        );
        InfinityButtonsConfig.loadClient(tempDir);
        assertFalse(ButtonFeedbackHelper.areEnhancedButtonSoundsEnabled(),
                "enhancedButtonSounds should be false after loading disabled config");

        // 2. Client with enhancedButtonSounds=false: only 1 primary sound per variant
        // 3. Server with client enhancedButtonSounds=false: full layered sounds unaffected
        for (DeeperDarkerButton button : buttons) {
            DeeperDarkerButton.Variant variant = button.getVariant();
            for (boolean pressed : new boolean[]{true, false}) {
                SoundEvent expectedPrimary = (SoundEvent) getClickSound.invoke(button, pressed);

                List<RecordedSound> disabledClientSounds = new ArrayList<>();
                LevelAccessor disabledClientLevel = createSoundRecordingLevel(true, RandomSource.create(42L), disabledClientSounds);
                playClickSound.invoke(button, null, disabledClientLevel, BlockPos.ZERO, pressed);
                assertEquals(
                        1,
                        disabledClientSounds.size(),
                        () -> "Expected only 1 primary sound on client (enhanced=false) for "
                                + variant + " pressed=" + pressed
                );
                assertSame(
                        expectedPrimary,
                        disabledClientSounds.get(0).sound(),
                        () -> "Expected primary click sound on client (enhanced=false) for "
                                + variant + " pressed=" + pressed
                );

                List<RecordedSound> serverSounds = new ArrayList<>();
                LevelAccessor serverLevel = createSoundRecordingLevel(false, RandomSource.create(42L), serverSounds);
                playClickSound.invoke(button, null, serverLevel, BlockPos.ZERO, pressed);
                assertEquals(
                        1,
                        serverSounds.size(),
                        () -> "Expected only 1 primary click sound on server for "
                                + variant + " pressed=" + pressed
                );
                assertSame(
                        expectedPrimary,
                        serverSounds.get(0).sound(),
                        () -> "Expected primary click sound on server for " + variant + " pressed=" + pressed
                );
            }
        }
    }

    private static int expectedDeeperDarkerEnhancedSoundCount(DeeperDarkerButton.Variant variant, boolean pressed) {
        return switch (variant) {
            case SCULK_JAW, SCULK_TRANSMITTER, POROUS_SCULK_GLEAM, ANCIENT_VASE -> pressed ? 3 : 2;
        };
    }

    @Test
    void testExposureOpticalButtonRespectsEnhancedButtonSoundsAndParticlesToggle(@TempDir Path tempDir) throws Exception {
        assertTrue(ButtonFeedbackHelper.areEnhancedButtonSoundsEnabled(), "enhancedButtonSounds should default to true");
        assertTrue(ButtonFeedbackHelper.areInteractionParticlesEnabled(), "interactionParticles should default to true");

        Method playClickSound = ExposureOpticalButton.class.getDeclaredMethod(
                "playClickSound",
                Player.class,
                LevelAccessor.class,
                BlockPos.class,
                boolean.class
        );
        playClickSound.setAccessible(true);
        Method getClickSound = ExposureOpticalButton.class.getDeclaredMethod("getClickSound", boolean.class);
        getClickSound.setAccessible(true);

        List<ExposureOpticalButton> buttons = new ArrayList<>();
        for (ExposureOpticalButton.Variant variant : ExposureOpticalButton.Variant.values()) {
            buttons.add(constructTestBlock(
                    () -> new ExposureOpticalButton(ExposureOpticalButton.createProperties(variant), variant)
            ));
        }

        // 1. Client with enhancedButtonSounds=true: primary + Exposure mechanical overlay sounds
        for (ExposureOpticalButton button : buttons) {
            ExposureOpticalButton.Variant variant = button.getVariant();
            for (boolean pressed : new boolean[]{true, false}) {
                List<RecordedSound> sounds = new ArrayList<>();
                LevelAccessor clientLevel = createSoundRecordingLevel(true, RandomSource.create(42L), sounds);
                playClickSound.invoke(button, null, clientLevel, BlockPos.ZERO, pressed);

                int expectedCount = expectedExposureEnhancedSoundCount(variant, pressed);
                assertEquals(
                        expectedCount,
                        sounds.size(),
                        () -> "Expected " + expectedCount + " sounds on client (enhanced=true) for "
                                + variant + " pressed=" + pressed
                );
                SoundEvent expectedPrimary = (SoundEvent) getClickSound.invoke(button, pressed);
                assertSame(
                        expectedPrimary,
                        sounds.get(0).sound(),
                        () -> "Expected primary click sound first for " + variant + " pressed=" + pressed
                );
            }
        }

        // Disable enhancedButtonSounds AND interactionParticles in client config
        InfinityButtonsConfig.saveClient(
                tempDir,
                new InfinityButtonsConfig.ClientConfig(false, true, true, true, false, false)
        );
        InfinityButtonsConfig.loadClient(tempDir);
        assertFalse(ButtonFeedbackHelper.areEnhancedButtonSoundsEnabled(),
                "enhancedButtonSounds should be false after loading disabled config");
        assertFalse(ButtonFeedbackHelper.areInteractionParticlesEnabled(),
                "interactionParticles should be false after loading disabled config");

        // 2. Client with enhancedButtonSounds=false: only 1 primary sound per variant
        // 3. Server with client enhancedButtonSounds=false: full layered sounds unaffected
        for (ExposureOpticalButton button : buttons) {
            ExposureOpticalButton.Variant variant = button.getVariant();
            for (boolean pressed : new boolean[]{true, false}) {
                SoundEvent expectedPrimary = (SoundEvent) getClickSound.invoke(button, pressed);

                List<RecordedSound> disabledClientSounds = new ArrayList<>();
                LevelAccessor disabledClientLevel = createSoundRecordingLevel(true, RandomSource.create(42L), disabledClientSounds);
                playClickSound.invoke(button, null, disabledClientLevel, BlockPos.ZERO, pressed);
                assertEquals(
                        1,
                        disabledClientSounds.size(),
                        () -> "Expected only 1 primary sound on client (enhanced=false) for "
                                + variant + " pressed=" + pressed
                );
                assertSame(
                        expectedPrimary,
                        disabledClientSounds.get(0).sound(),
                        () -> "Expected primary click sound on client (enhanced=false) for "
                                + variant + " pressed=" + pressed
                );

                List<RecordedSound> serverSounds = new ArrayList<>();
                LevelAccessor serverLevel = createSoundRecordingLevel(false, RandomSource.create(42L), serverSounds);
                playClickSound.invoke(button, null, serverLevel, BlockPos.ZERO, pressed);
                assertEquals(
                        1,
                        serverSounds.size(),
                        () -> "Expected only 1 primary click sound on server for "
                                + variant + " pressed=" + pressed
                );
                assertSame(
                        expectedPrimary,
                        serverSounds.get(0).sound(),
                        () -> "Expected primary click sound on server for " + variant + " pressed=" + pressed
                );
            }

            // Client particle methods must short-circuit before touching Level when interactionParticles=false
            button.animateTick(button.defaultBlockState(), null, BlockPos.ZERO, RandomSource.create(42L));
        }
    }

    private static int expectedExposureEnhancedSoundCount(ExposureOpticalButton.Variant variant, boolean pressed) {
        return switch (variant) {
            case LIGHTROOM_PRINT -> 2;
        };
    }

    private record RecordedSound(SoundEvent sound, float volume, float pitch) {
    }

    private record RecordedLocalSound(
            double x,
            double y,
            double z,
            SoundEvent sound,
            SoundSource source,
            float volume,
            float pitch,
            boolean distanceDelay
    ) {
    }

    private static Level createLocalSoundRecordingLevel() throws Exception {
        String thisClassName = ButtonFeedbackTest.class.getName().replace('.', '/') + "$LocalSoundStubLevel";
        String superClassName = Level.class.getName().replace('.', '/');
        String callbackOwner = ButtonFeedbackTest.class.getName().replace('.', '/');
        String soundEventName = SoundEvent.class.getName().replace('.', '/');
        String soundSourceName = SoundSource.class.getName().replace('.', '/');
        String descriptor = "(DDDL" + soundEventName + ";L" + soundSourceName + ";FFZ)V";

        byte[] classBytes = buildLocalSoundStubClassBytes(thisClassName, superClassName, callbackOwner, descriptor);
        Class<?> stubClass = MethodHandles.lookup()
                .defineHiddenClass(classBytes, true)
                .lookupClass();

        Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
        Field theUnsafeField = unsafeClass.getDeclaredField("theUnsafe");
        theUnsafeField.setAccessible(true);
        Object unsafe = theUnsafeField.get(null);
        Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
        return (Level) allocateInstance.invoke(unsafe, stubClass);
    }

    private static byte[] buildLocalSoundStubClassBytes(
            String className,
            String superName,
            String callbackOwner,
            String descriptor
    ) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        DataOutputStream data = new DataOutputStream(out);

        data.writeInt(0xCAFEBABE);
        data.writeShort(0);
        data.writeShort(52);

        // Constant pool entries (1-indexed, count = 13 -> 12 entries)
        data.writeShort(13);
        // 1: Utf8 className
        writeUtf8(data, className);
        // 2: Class -> 1
        data.writeByte(7);
        data.writeShort(1);
        // 3: Utf8 superName
        writeUtf8(data, superName);
        // 4: Class -> 3
        data.writeByte(7);
        data.writeShort(3);
        // 5: Utf8 "playLocalSound"
        writeUtf8(data, "playLocalSound");
        // 6: Utf8 descriptor
        writeUtf8(data, descriptor);
        // 7: Utf8 "Code"
        writeUtf8(data, "Code");
        // 8: Utf8 callbackOwner
        writeUtf8(data, callbackOwner);
        // 9: Class -> 8
        data.writeByte(7);
        data.writeShort(8);
        // 10: Utf8 "recordLocalSound"
        writeUtf8(data, "recordLocalSound");
        // 11: NameAndType -> 10, 6
        data.writeByte(12);
        data.writeShort(10);
        data.writeShort(6);
        // 12: Methodref -> 9, 11
        data.writeByte(10);
        data.writeShort(9);
        data.writeShort(11);

        // access_flags = ACC_PUBLIC | ACC_SUPER
        data.writeShort(0x0021);
        // this_class = 2, super_class = 4
        data.writeShort(2);
        data.writeShort(4);
        // interfaces_count = 0, fields_count = 0
        data.writeShort(0);
        data.writeShort(0);

        // methods_count = 1
        data.writeShort(1);
        // Method: public void playLocalSound(double, double, double, SoundEvent, SoundSource, float, float, boolean)
        data.writeShort(0x0001);
        data.writeShort(5);
        data.writeShort(6);
        // attributes_count = 1 ("Code")
        data.writeShort(1);
        byte[] code = new byte[]{
            (byte) 0x27,             // dload_1
            (byte) 0x29,             // dload_3
            (byte) 0x18, 5,          // dload 5
            (byte) 0x19, 7,          // aload 7
            (byte) 0x19, 8,          // aload 8
            (byte) 0x17, 9,          // fload 9
            (byte) 0x17, 10,         // fload 10
            (byte) 0x15, 11,         // iload 11
            (byte) 0xB8, 0, 12,      // invokestatic #12
            (byte) 0xB1              // return
        };
        data.writeShort(7);
        data.writeInt(2 + 2 + 4 + code.length + 2 + 2);
        data.writeShort(11); // max_stack
        data.writeShort(12); // max_locals
        data.writeInt(code.length);
        data.write(code);
        data.writeShort(0); // exception_table_length
        data.writeShort(0); // code attributes_count

        // class attributes_count = 0
        data.writeShort(0);
        data.flush();
        return out.toByteArray();
    }

    private static void writeUtf8(DataOutputStream data, String value) throws IOException {
        data.writeByte(1);
        data.writeUTF(value);
    }

    private static LevelAccessor createSoundRecordingLevel(
            boolean clientSide,
            RandomSource random,
            List<RecordedSound> recorded
    ) {
        return createSoundRecordingLevel(clientSide, random, recorded, null);
    }

    private static LevelAccessor createSoundRecordingLevel(
            boolean clientSide,
            RandomSource random,
            List<RecordedSound> recorded,
            BlockState blockState
    ) {
        return (LevelAccessor) Proxy.newProxyInstance(
                LevelAccessor.class.getClassLoader(),
                new Class<?>[]{LevelAccessor.class},
                (proxy, method, args) -> {
                    String name = method.getName();
                    if ("isClientSide".equals(name)) {
                        return clientSide;
                    }
                    if ("getRandom".equals(name)) {
                        return random;
                    }
                    if ("getBlockState".equals(name)) {
                        return blockState;
                    }
                    if ("playSound".equals(name) && args != null && args.length == 6 && args[2] instanceof SoundEvent sound) {
                        recorded.add(new RecordedSound(sound, (Float) args[4], (Float) args[5]));
                        return null;
                    }
                    throw new UnsupportedOperationException("Unexpected LevelAccessor call: " + name);
                }
        );
    }

    @Test
    void testFiveFixedButtonFamiliesReturnDistinctOnAndOffClickSounds() throws Exception {
        // 1. LanternButton
        assertClickSounds(InfinityButtonsBlocks.LANTERN_BUTTON.get(), SoundEvents.STONE_BUTTON_CLICK_ON, SoundEvents.STONE_BUTTON_CLICK_OFF);
        assertClickSounds(InfinityButtonsBlocks.LANTERN_LEVER.get(), SoundEvents.STONE_BUTTON_CLICK_ON, SoundEvents.STONE_BUTTON_CLICK_OFF);
        assertClickSounds(InfinityButtonsBlocks.SOUL_LANTERN_BUTTON.get(), SoundEvents.STONE_BUTTON_CLICK_ON, SoundEvents.STONE_BUTTON_CLICK_OFF);
        assertEquals(MaterialFeedbackType.METAL, ((MaterialFeedbackProvider) InfinityButtonsBlocks.LANTERN_BUTTON.get()).getMaterialFeedbackType());

        // 2. ConsoleButton / LargeConsoleButton / SmallConsoleButton
        assertClickSounds(InfinityButtonsBlocks.CONSOLE_BUTTON.get(), SoundEvents.STONE_BUTTON_CLICK_ON, SoundEvents.STONE_BUTTON_CLICK_OFF);
        assertClickSounds(InfinityButtonsBlocks.LARGE_CONSOLE_BUTTON.get(), SoundEvents.STONE_BUTTON_CLICK_ON, SoundEvents.STONE_BUTTON_CLICK_OFF);
        assertClickSounds(InfinityButtonsBlocks.SMALL_CONSOLE_BUTTON.get(), SoundEvents.STONE_BUTTON_CLICK_ON, SoundEvents.STONE_BUTTON_CLICK_OFF);

        // 3. LetterButton
        assertClickSounds(InfinityButtonsBlocks.LETTER_BUTTON.get(), SoundEvents.STONE_BUTTON_CLICK_ON, SoundEvents.STONE_BUTTON_CLICK_OFF);
        assertClickSounds(InfinityButtonsBlocks.LETTER_LEVER.get(), SoundEvents.STONE_BUTTON_CLICK_ON, SoundEvents.STONE_BUTTON_CLICK_OFF);

        // 4. TorchButton / WallTorchButton
        assertClickSounds(InfinityButtonsBlocks.TORCH_BUTTON.get(), SoundEvents.WOODEN_BUTTON_CLICK_ON, SoundEvents.WOODEN_BUTTON_CLICK_OFF);
        assertClickSounds(InfinityButtonsBlocks.WALL_TORCH_BUTTON.get(), SoundEvents.WOODEN_BUTTON_CLICK_ON, SoundEvents.WOODEN_BUTTON_CLICK_OFF);
        assertClickSounds(InfinityButtonsBlocks.TORCH_LEVER.get(), SoundEvents.WOODEN_BUTTON_CLICK_ON, SoundEvents.WOODEN_BUTTON_CLICK_OFF);
        assertClickSounds(InfinityButtonsBlocks.SOUL_TORCH_BUTTON.get(), SoundEvents.WOODEN_BUTTON_CLICK_ON, SoundEvents.WOODEN_BUTTON_CLICK_OFF);

        // 5. RedstoneTorchButton / RedstoneWallTorchButton (previously inverted)
        assertClickSounds(InfinityButtonsBlocks.REDSTONE_TORCH_BUTTON.get(), SoundEvents.WOODEN_BUTTON_CLICK_ON, SoundEvents.WOODEN_BUTTON_CLICK_OFF);
        assertClickSounds(InfinityButtonsBlocks.REDSTONE_WALL_TORCH_BUTTON.get(), SoundEvents.WOODEN_BUTTON_CLICK_ON, SoundEvents.WOODEN_BUTTON_CLICK_OFF);
        assertClickSounds(InfinityButtonsBlocks.REDSTONE_TORCH_LEVER.get(), SoundEvents.WOODEN_BUTTON_CLICK_ON, SoundEvents.WOODEN_BUTTON_CLICK_OFF);
        assertClickSounds(InfinityButtonsBlocks.REDSTONE_WALL_TORCH_LEVER.get(), SoundEvents.WOODEN_BUTTON_CLICK_ON, SoundEvents.WOODEN_BUTTON_CLICK_OFF);
    }

    @Test
    void testSevenCoreFeatureButtonFamiliesHaveSpecializedProfilesAndPhysics() throws Exception {
        // 1. DoorbellButton: chime on press + soft rebound click on release
        Block doorbell = InfinityButtonsBlocks.DOORBELL_BUTTON.get();
        assertSame(ButtonFeedbackProfiles.DOORBELL, ((MaterialFeedbackProvider) doorbell).getFeedbackProfile(doorbell.defaultBlockState()));
        assertSame(SoundEvents.STONE_BUTTON_CLICK_OFF, ButtonFeedbackProfiles.DOORBELL.resolvePrimarySound(false));

        // 2. LampButton: bulb click + glass secondary
        Block lamp = InfinityButtonsBlocks.LAMP_BUTTON.get();
        Block lampLever = InfinityButtonsBlocks.LAMP_LEVER.get();
        assertSame(ButtonFeedbackProfiles.LAMP, ((MaterialFeedbackProvider) lamp).getFeedbackProfile(lamp.defaultBlockState()));
        assertSame(ButtonFeedbackProfiles.LAMP, ((MaterialFeedbackProvider) lampLever).getFeedbackProfile(lampLever.defaultBlockState()));
        assertClickSounds(lamp, SoundEvents.COPPER_BULB_TURN_ON, SoundEvents.COPPER_BULB_TURN_OFF);

        // 3. ConsoleButton + LetterButton: distinct profiles with electrical/mechanical texture
        assertSame(ButtonFeedbackProfiles.CONSOLE, ((MaterialFeedbackProvider) InfinityButtonsBlocks.CONSOLE_BUTTON.get()).getFeedbackProfile());
        assertSame(ButtonFeedbackProfiles.CONSOLE, ((MaterialFeedbackProvider) InfinityButtonsBlocks.LARGE_CONSOLE_BUTTON.get()).getFeedbackProfile());
        assertSame(ButtonFeedbackProfiles.CONSOLE, ((MaterialFeedbackProvider) InfinityButtonsBlocks.SMALL_CONSOLE_BUTTON.get()).getFeedbackProfile());
        assertSame(ButtonFeedbackProfiles.LETTER, ((MaterialFeedbackProvider) InfinityButtonsBlocks.LETTER_BUTTON.get()).getFeedbackProfile());
        assertSame(ButtonFeedbackProfiles.LETTER, ((MaterialFeedbackProvider) InfinityButtonsBlocks.LETTER_LEVER.get()).getFeedbackProfile());

        // 4. PrismarineButton: waterlogged vs dry state-aware profiles
        Block prismarine = InfinityButtonsBlocks.PRISMARINE_BUTTON.get();
        BlockState dryPrismarine = prismarine.defaultBlockState().setValue(PrismarineButton.WATERLOGGED, false);
        BlockState wetPrismarine = prismarine.defaultBlockState().setValue(PrismarineButton.WATERLOGGED, true);
        assertSame(ButtonFeedbackProfiles.PRISMARINE_DRY, ((MaterialFeedbackProvider) prismarine).getFeedbackProfile(dryPrismarine));
        assertSame(ButtonFeedbackProfiles.PRISMARINE_WATERLOGGED, ((MaterialFeedbackProvider) prismarine).getFeedbackProfile(wetPrismarine));

        // 5. EmeraldButton: 10..90 tick pulse-to-pitch linear mapping
        assertSame(ButtonFeedbackProfiles.EMERALD, ((MaterialFeedbackProvider) InfinityButtonsBlocks.EMERALD_BUTTON.get()).getFeedbackProfile());
        float pitchShort = EmeraldButton.computePitchForPressTicks(10);
        float pitchMid = EmeraldButton.computePitchForPressTicks(50);
        float pitchLong = EmeraldButton.computePitchForPressTicks(90);
        assertEquals(1.15f, pitchShort, 1e-4f);
        assertEquals(0.80f, pitchMid, 1e-4f);
        assertEquals(0.45f, pitchLong, 1e-4f);
        assertTrue(pitchShort > pitchMid && pitchMid > pitchLong, "Shorter emerald pulse must produce higher pitch");
        assertEquals(1.15f, EmeraldButton.computePitchForPressTicks(5), 1e-4f, "Values below 10 should clamp to max pitch");
        assertEquals(0.45f, EmeraldButton.computePitchForPressTicks(120), 1e-4f, "Values above 90 should clamp to min pitch");

        // 6. FallingButton: gravel vs sand debris profiles
        assertSame(ButtonFeedbackProfiles.FALLING_GRAVEL, ((MaterialFeedbackProvider) InfinityButtonsBlocks.GRAVEL_BUTTON.get()).getFeedbackProfile());
        assertSame(ButtonFeedbackProfiles.FALLING_SAND, ((MaterialFeedbackProvider) InfinityButtonsBlocks.SAND_BUTTON.get()).getFeedbackProfile());
        assertSame(ButtonFeedbackProfiles.FALLING_SAND, ((MaterialFeedbackProvider) InfinityButtonsBlocks.WHITE_CONCRETE_POWDER_BUTTON.get()).getFeedbackProfile());

        // 7. CopperButton / WaxedCopperButton / StickyCopperButton: 4-stage oxidation pitch + sticky honey profile
        assertEquals(WeatheringCopper.WeatherState.UNAFFECTED, ((WaxedCopperButton) InfinityButtonsBlocks.WAXED_COPPER_BUTTON.get()).getWeatherState());
        assertEquals(WeatheringCopper.WeatherState.EXPOSED, ((WaxedCopperButton) InfinityButtonsBlocks.WAXED_EXPOSED_COPPER_BUTTON.get()).getWeatherState());
        assertEquals(WeatheringCopper.WeatherState.WEATHERED, ((WaxedCopperButton) InfinityButtonsBlocks.WAXED_WEATHERED_COPPER_BUTTON.get()).getWeatherState());
        assertEquals(WeatheringCopper.WeatherState.OXIDIZED, ((WaxedCopperButton) InfinityButtonsBlocks.WAXED_OXIDIZED_COPPER_BUTTON.get()).getWeatherState());
        assertEquals(WeatheringCopper.WeatherState.OXIDIZED, ((WaxedCopperButton) InfinityButtonsBlocks.WAXED_OXIDIZED_COPPER_LARGE_BUTTON.get()).getWeatherState());

        assertEquals(WeatheringCopper.WeatherState.UNAFFECTED, ((StickyCopperButton) InfinityButtonsBlocks.STICKY_COPPER_BUTTON.get()).getWeatherState());
        assertEquals(WeatheringCopper.WeatherState.EXPOSED, ((StickyCopperButton) InfinityButtonsBlocks.STICKY_EXPOSED_COPPER_BUTTON.get()).getWeatherState());
        assertEquals(WeatheringCopper.WeatherState.WEATHERED, ((StickyCopperButton) InfinityButtonsBlocks.STICKY_WEATHERED_COPPER_BUTTON.get()).getWeatherState());
        assertEquals(WeatheringCopper.WeatherState.OXIDIZED, ((StickyCopperButton) InfinityButtonsBlocks.STICKY_OXIDIZED_COPPER_BUTTON.get()).getWeatherState());
        assertSame(ButtonFeedbackProfiles.STICKY_COPPER, ((MaterialFeedbackProvider) InfinityButtonsBlocks.STICKY_COPPER_BUTTON.get()).getFeedbackProfile());

        float pUnaffected = ButtonFeedbackHelper.copperOxidationBasePitch(WeatheringCopper.WeatherState.UNAFFECTED, true);
        float pExposed = ButtonFeedbackHelper.copperOxidationBasePitch(WeatheringCopper.WeatherState.EXPOSED, true);
        float pWeathered = ButtonFeedbackHelper.copperOxidationBasePitch(WeatheringCopper.WeatherState.WEATHERED, true);
        float pOxidized = ButtonFeedbackHelper.copperOxidationBasePitch(WeatheringCopper.WeatherState.OXIDIZED, true);
        assertTrue(pUnaffected > pExposed && pExposed > pWeathered && pWeathered > pOxidized,
                "Copper click pitch must decrease monotonically with oxidation stage");
    }

    @Test
    void testTrophyButtonsHaveRetractedPressedShapesDistinctModelsAndMobThemes() throws IOException {
        List<Block> trophies = List.of(
                constructTestBlock(HandcraftedBlocks.BEAR_TROPHY_BUTTON::createUnregisteredInstance),
                constructTestBlock(HandcraftedBlocks.BLAZE_TROPHY_BUTTON::createUnregisteredInstance),
                constructTestBlock(HandcraftedBlocks.FOX_TROPHY_BUTTON::createUnregisteredInstance),
                constructTestBlock(HandcraftedBlocks.GOAT_TROPHY_BUTTON::createUnregisteredInstance),
                constructTestBlock(HandcraftedBlocks.WOLF_TROPHY_BUTTON::createUnregisteredInstance),
                constructTestBlock(HandcraftedBlocks.WITHER_SKELETON_TROPHY_BUTTON::createUnregisteredInstance),
                constructTestBlock(MyNethersDelightBlocks.HOGLIN_TROPHY_BUTTON::createUnregisteredInstance)
        );
        Set<ButtonFeedbackProfile> distinctProfiles = new HashSet<>();
        for (Block trophy : trophies) {
            for (Direction facing : Direction.Plane.HORIZONTAL) {
                BlockState unpressed = trophy.defaultBlockState()
                        .setValue(TrophyButton.FACING, facing)
                        .setValue(TrophyButton.PRESSED, false);
                BlockState pressed = unpressed.setValue(TrophyButton.PRESSED, true);
                VoxelShape unpressedShape = unpressed.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty());
                VoxelShape pressedShape = pressed.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty());
                assertNotEquals(
                        unpressedShape.bounds(),
                        pressedShape.bounds(),
                        () -> "TrophyButton " + trophy.getClass().getSimpleName() + " must retract VoxelShape when pressed facing " + facing
                );
            }
            ButtonFeedbackProfile profile = ((MaterialFeedbackProvider) trophy).getFeedbackProfile(trophy.defaultBlockState());
            assertValidProfile(profile, trophy.getClass().getSimpleName());
            distinctProfiles.add(profile);
        }
        assertEquals(7, distinctProfiles.size(), "All 7 trophy buttons must have distinct mob-themed feedback profiles");

        // Verify PR #62 NetherTrophyButton variants retract shapes and resolve material-accurate profiles
        Block zoglinTrophy = constructTestBlock(MyNethersDelightBlocks.ZOGLIN_TROPHY_BUTTON::createUnregisteredInstance);
        Block skoglinTrophy = constructTestBlock(MyNethersDelightBlocks.SKOGLIN_TROPHY_BUTTON::createUnregisteredInstance);
        Block goldenTrophy = constructTestBlock(MyNethersDelightBlocks.GOLDEN_TROPHY_BUTTON::createUnregisteredInstance);
        for (Block netherTrophy : List.of(zoglinTrophy, skoglinTrophy, goldenTrophy)) {
            BlockState unpressed = netherTrophy.defaultBlockState()
                    .setValue(TrophyButton.FACING, Direction.NORTH)
                    .setValue(TrophyButton.PRESSED, false);
            BlockState pressed = unpressed.setValue(TrophyButton.PRESSED, true);
            assertNotEquals(
                    unpressed.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty()).bounds(),
                    pressed.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty()).bounds()
            );
            assertValidProfile(((MaterialFeedbackProvider) netherTrophy).getFeedbackProfile(unpressed), netherTrophy.getClass().getSimpleName());
        }
        assertSame(MaterialFeedbackType.CRYSTAL.profile(), ((MaterialFeedbackProvider) goldenTrophy).getFeedbackProfile(goldenTrophy.defaultBlockState()));

        Path repoRoot = findRepositoryRoot();
        Path blockstatesDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/blockstates");
        Path modelsDir = repoRoot.resolve("src/main/resources/assets/infinitybuttons/models/block/handcrafted/trophies");
        for (String mob : List.of("bear", "blaze", "fox", "goat", "wither_skeleton", "wolf")) {
            Path bsFile = blockstatesDir.resolve(mob + "_trophy_button.json");
            JsonObject variants = JsonParser.parseString(Files.readString(bsFile, StandardCharsets.UTF_8))
                    .getAsJsonObject()
                    .getAsJsonObject("variants");
            String unpressedModel = variants.getAsJsonObject("pressed=false,facing=north").get("model").getAsString();
            String pressedModel = variants.getAsJsonObject("pressed=true,facing=north").get("model").getAsString();
            assertNotEquals(unpressedModel, pressedModel, () -> mob + "_trophy_button must use a distinct pressed model");
            assertEquals("infinitybuttons:block/handcrafted/trophies/" + mob + "_trophy_pressed", pressedModel);
            assertTrue(Files.isRegularFile(modelsDir.resolve(mob + "_trophy_pressed.json")),
                    () -> "Missing pressed model JSON for " + mob + "_trophy_button");
        }
    }

    @Test
    void testTrophyButtonSoundDeduplicationAndEnhancedSoundsGating(@TempDir Path tempDir) throws Exception {
        Block bearTrophy = constructTestBlock(HandcraftedBlocks.BEAR_TROPHY_BUTTON::createUnregisteredInstance);
        Block hoglinTrophy = constructTestBlock(MyNethersDelightBlocks.HOGLIN_TROPHY_BUTTON::createUnregisteredInstance);
        Block goldenTrophy = constructTestBlock(MyNethersDelightBlocks.GOLDEN_TROPHY_BUTTON::createUnregisteredInstance);

        Method playClickSound = TrophyButton.class.getDeclaredMethod(
                "playClickSound",
                net.minecraft.world.entity.player.Player.class,
                LevelAccessor.class,
                BlockPos.class,
                boolean.class
        );
        playClickSound.setAccessible(true);

        // Enhanced sounds enabled: primary + single accent sound (no duplicate mob/secondary sound)
        List<RecordedSound> bearPressSounds = new ArrayList<>();
        playClickSound.invoke(bearTrophy, null, createSoundRecordingLevel(true, RandomSource.create(7L), bearPressSounds, bearTrophy.defaultBlockState()), BlockPos.ZERO, true);
        assertEquals(2, bearPressSounds.size(), "Bear trophy press must emit exactly primary + accent sound");
        assertSame(SoundEvents.WOODEN_BUTTON_CLICK_ON, bearPressSounds.get(0).sound());
        assertSame(SoundEvents.POLAR_BEAR_AMBIENT, bearPressSounds.get(1).sound());

        List<RecordedSound> bearReleaseSounds = new ArrayList<>();
        playClickSound.invoke(bearTrophy, null, createSoundRecordingLevel(true, RandomSource.create(7L), bearReleaseSounds, bearTrophy.defaultBlockState()), BlockPos.ZERO, false);
        assertEquals(2, bearReleaseSounds.size(), "Bear trophy release must emit exactly primary + release accent sound");
        assertSame(SoundEvents.WOODEN_BUTTON_CLICK_OFF, bearReleaseSounds.get(0).sound());
        assertSame(SoundEvents.WOOD_STEP, bearReleaseSounds.get(1).sound());

        List<RecordedSound> hoglinPressSounds = new ArrayList<>();
        playClickSound.invoke(hoglinTrophy, null, createSoundRecordingLevel(true, RandomSource.create(7L), hoglinPressSounds, hoglinTrophy.defaultBlockState()), BlockPos.ZERO, true);
        assertEquals(2, hoglinPressSounds.size(), "Hoglin trophy press must emit exactly primary + accent sound");
        assertSame(SoundEvents.NETHER_WOOD_BUTTON_CLICK_ON, hoglinPressSounds.get(0).sound());
        assertSame(SoundEvents.HOGLIN_AMBIENT, hoglinPressSounds.get(1).sound());

        List<RecordedSound> goldenPressSounds = new ArrayList<>();
        playClickSound.invoke(goldenTrophy, null, createSoundRecordingLevel(true, RandomSource.create(7L), goldenPressSounds, goldenTrophy.defaultBlockState()), BlockPos.ZERO, true);
        assertEquals(2, goldenPressSounds.size(), "Golden trophy press must emit exactly primary + single chime accent");
        assertSame(SoundEvents.STONE_BUTTON_CLICK_ON, goldenPressSounds.get(0).sound());
        assertSame(SoundEvents.AMETHYST_BLOCK_CHIME, goldenPressSounds.get(1).sound());

        // Enhanced sounds disabled on client: only primary click sound with exact base pitch
        InfinityButtonsConfig.saveClient(
                tempDir,
                new InfinityButtonsConfig.ClientConfig(false, true, true, true, true, false)
        );
        InfinityButtonsConfig.loadClient(tempDir);

        List<RecordedSound> disabledBearSounds = new ArrayList<>();
        playClickSound.invoke(bearTrophy, null, createSoundRecordingLevel(true, RandomSource.create(7L), disabledBearSounds, bearTrophy.defaultBlockState()), BlockPos.ZERO, true);
        assertEquals(1, disabledBearSounds.size(), "Bear trophy must suppress accent sound on client when enhancedButtonSounds is false");
        assertSame(SoundEvents.WOODEN_BUTTON_CLICK_ON, disabledBearSounds.get(0).sound());
        assertEquals(0.6f, disabledBearSounds.get(0).pitch(), 1e-6f);

        List<RecordedSound> disabledHoglinSounds = new ArrayList<>();
        playClickSound.invoke(hoglinTrophy, null, createSoundRecordingLevel(true, RandomSource.create(7L), disabledHoglinSounds, hoglinTrophy.defaultBlockState()), BlockPos.ZERO, true);
        assertEquals(1, disabledHoglinSounds.size(), "Hoglin trophy must suppress accent sound on client when enhancedButtonSounds is false");
        assertSame(SoundEvents.NETHER_WOOD_BUTTON_CLICK_ON, disabledHoglinSounds.get(0).sound());
        assertEquals(0.6f, disabledHoglinSounds.get(0).pitch(), 1e-6f);
    }

    @Test
    void testAllCompatModBlocksResolveValidFeedbackProfilesAndMaterialAccuracy() throws Exception {
        List<IBRegistry<Block>> compatRegistries = TestBlockFactory.allCompatBlockRegistries();
        int totalCompatBlocks = 0;
        for (IBRegistry<Block> registry : compatRegistries) {
            for (RegistryEntry<? extends Block> entry : registry.getEntries()) {
                Block block = TestBlockFactory.constructCompatTestBlock(entry);
                assertTrue(
                        block instanceof MaterialFeedbackProvider,
                        () -> "Compat block " + entry.getId() + " must implement MaterialFeedbackProvider"
                );
                MaterialFeedbackProvider provider = (MaterialFeedbackProvider) block;
                assertNotNull(provider.getMaterialFeedbackType(), () -> "Null MaterialFeedbackType on " + entry.getId());
                ButtonFeedbackProfile profile = provider.getFeedbackProfile(block.defaultBlockState());
                assertValidProfile(profile, entry.getId().toString());
                totalCompatBlocks++;
            }
        }
        assertTrue(totalCompatBlocks >= 100, "Expected at least 100 compat blocks across all compat mods, got " + totalCompatBlocks);

        // Farmer's Delight material-accurate overrides (hay != stone scrape, tatami != wood scrape)
        Block strawBale = constructTestBlock(FarmersDelightBlocks.STRAW_BALE_SECRET_BUTTON::createUnregisteredInstance);
        Block riceBale = constructTestBlock(FarmersDelightBlocks.RICE_BALE_SECRET_BUTTON::createUnregisteredInstance);
        Block tatami = constructTestBlock(FarmersDelightBlocks.TATAMI_SECRET_BUTTON::createUnregisteredInstance);
        Block carrotCrate = constructTestBlock(FarmersDelightBlocks.CARROT_CRATE_SECRET_BUTTON::createUnregisteredInstance);

        assertSame(ButtonFeedbackProfiles.SECRET_HAY, ((MaterialFeedbackProvider) strawBale).getFeedbackProfile());
        assertSame(ButtonFeedbackProfiles.SECRET_HAY, ((MaterialFeedbackProvider) riceBale).getFeedbackProfile());
        assertSame(ButtonFeedbackProfiles.SECRET_WOOL, ((MaterialFeedbackProvider) tatami).getFeedbackProfile());
        assertSame(ButtonFeedbackProfiles.SECRET_WOOD, ((MaterialFeedbackProvider) carrotCrate).getFeedbackProfile());
        assertNotEquals(InfinityButtonsSounds.STONE_SCRAPE.get(), invokeClickSound(strawBale, true));
        assertNotEquals(InfinityButtonsSounds.STONE_SCRAPE.get(), invokeClickSound(riceBale, true));
        assertNotEquals(InfinityButtonsSounds.WOOD_SCRAPE.get(), invokeClickSound(tatami, true));
        assertSame(SoundEvents.GRASS_STEP, invokeClickSound(strawBale, true));
        assertSame(SoundEvents.WOOL_STEP, invokeClickSound(tatami, true));

        // Create rose quartz tiles use crystal secret profile
        assertSame(ButtonFeedbackProfiles.SECRET_CRYSTAL, ((MaterialFeedbackProvider) constructTestBlock(CreateBlocks.ROSE_QUARTZ_TILE_SECRET_BUTTON::createUnregisteredInstance)).getFeedbackProfile());
        assertSame(ButtonFeedbackProfiles.SECRET_CRYSTAL, ((MaterialFeedbackProvider) constructTestBlock(CreateBlocks.SMALL_ROSE_QUARTZ_TILE_SECRET_BUTTON::createUnregisteredInstance)).getFeedbackProfile());

        // Tom's Storage feedback profiles and material-accurate click sounds
        Block tomsFilingCabinet = TestBlockFactory.constructCompatTestBlock(TomsStorageBlocks.TOMS_FILING_CABINET_SECRET_BUTTON);
        Block tomsConnector = TestBlockFactory.constructCompatTestBlock(TomsStorageBlocks.TOMS_INVENTORY_CONNECTOR_SECRET_BUTTON);
        Block tomsTrim = TestBlockFactory.constructCompatTestBlock(TomsStorageBlocks.TOMS_TRIM_SECRET_BUTTON);
        Block tomsStorageTerminal = TestBlockFactory.constructCompatTestBlock(TomsStorageBlocks.TOMS_STORAGE_TERMINAL_BUTTON);
        Block tomsCraftingTerminal = TestBlockFactory.constructCompatTestBlock(TomsStorageBlocks.TOMS_CRAFTING_TERMINAL_BUTTON);
        assertSame(ButtonFeedbackProfiles.SECRET_METAL, ((MaterialFeedbackProvider) tomsFilingCabinet).getFeedbackProfile());
        assertSame(ButtonFeedbackProfiles.SECRET_WOOD, ((MaterialFeedbackProvider) tomsConnector).getFeedbackProfile());
        assertSame(ButtonFeedbackProfiles.SECRET_WOOD, ((MaterialFeedbackProvider) tomsTrim).getFeedbackProfile());
        assertSame(ButtonFeedbackProfiles.SECRET_WOOD, ((MaterialFeedbackProvider) tomsStorageTerminal).getFeedbackProfile());
        assertSame(ButtonFeedbackProfiles.SECRET_WOOD, ((MaterialFeedbackProvider) tomsCraftingTerminal).getFeedbackProfile());
        assertSame(SoundEvents.IRON_TRAPDOOR_OPEN, invokeClickSound(tomsFilingCabinet, true));
        assertSame(SoundEvents.WOODEN_BUTTON_CLICK_ON, invokeClickSound(tomsConnector, true));
        assertSame(SoundEvents.WOODEN_BUTTON_CLICK_ON, invokeClickSound(tomsTrim, true));
        assertSame(SoundEvents.STONE_BUTTON_CLICK_ON, invokeClickSound(tomsStorageTerminal, true));
        assertSame(SoundEvents.STONE_BUTTON_CLICK_ON, invokeClickSound(tomsCraftingTerminal, true));

        // Lootr feedback profiles and material-accurate click sounds
        Block lootrTrophy = TestBlockFactory.constructCompatTestBlock(LootrBlocks.LOOTR_TROPHY_BUTTON);
        Block lootrBarrel = TestBlockFactory.constructCompatTestBlock(LootrBlocks.LOOTR_BARREL_SECRET_BUTTON);
        Block lootrOpenedBarrel = TestBlockFactory.constructCompatTestBlock(LootrBlocks.LOOTR_OPENED_BARREL_SECRET_BUTTON);
        assertEquals(MaterialFeedbackType.METAL, ((MaterialFeedbackProvider) lootrTrophy).getMaterialFeedbackType());
        assertSame(ButtonFeedbackProfiles.SECRET_WOOD, ((MaterialFeedbackProvider) lootrBarrel).getFeedbackProfile());
        assertSame(ButtonFeedbackProfiles.SECRET_WOOD, ((MaterialFeedbackProvider) lootrOpenedBarrel).getFeedbackProfile());
        assertSame(SoundEvents.IRON_TRAPDOOR_OPEN, invokeClickSound(lootrTrophy, true));
        assertSame(SoundEvents.WOODEN_BUTTON_CLICK_ON, invokeClickSound(lootrBarrel, true));
        assertSame(SoundEvents.WOODEN_BUTTON_CLICK_ON, invokeClickSound(lootrOpenedBarrel, true));

        // Deeper and Darker feedback types
        assertEquals(MaterialFeedbackType.STONE, ((MaterialFeedbackProvider) TestBlockFactory.constructCompatTestBlock(DeeperDarkerBlocks.SCULK_JAW_BUTTON)).getMaterialFeedbackType());
        assertEquals(MaterialFeedbackType.CRYSTAL, ((MaterialFeedbackProvider) TestBlockFactory.constructCompatTestBlock(DeeperDarkerBlocks.SCULK_TRANSMITTER_BUTTON)).getMaterialFeedbackType());
        assertEquals(MaterialFeedbackType.CRYSTAL, ((MaterialFeedbackProvider) TestBlockFactory.constructCompatTestBlock(DeeperDarkerBlocks.POROUS_SCULK_GLEAM_BUTTON)).getMaterialFeedbackType());
        assertEquals(MaterialFeedbackType.STONE, ((MaterialFeedbackProvider) TestBlockFactory.constructCompatTestBlock(DeeperDarkerBlocks.ANCIENT_VASE_BUTTON)).getMaterialFeedbackType());

        // Exposure feedback type
        assertEquals(MaterialFeedbackType.WOOD, ((MaterialFeedbackProvider) TestBlockFactory.constructCompatTestBlock(ExposureBlocks.LIGHTROOM_PRINT_BUTTON)).getMaterialFeedbackType());
    }

    @Test
    void testShouldPlayEnhancedSoundsIsClientOnlyAndConfigGated(@TempDir Path tempDir) throws Exception {
        LevelAccessor clientLevel = createSoundRecordingLevel(true, RandomSource.create(1L), new ArrayList<>());
        LevelAccessor serverLevel = createSoundRecordingLevel(false, RandomSource.create(1L), new ArrayList<>());

        assertFalse(ButtonFeedbackHelper.shouldPlayEnhancedSounds(null));
        assertTrue(ButtonFeedbackHelper.shouldPlayEnhancedSounds(clientLevel));
        assertFalse(ButtonFeedbackHelper.shouldPlayEnhancedSounds(serverLevel));

        InfinityButtonsConfig.saveClient(
                tempDir,
                new InfinityButtonsConfig.ClientConfig(false, true, true, true, true, false)
        );
        InfinityButtonsConfig.loadClient(tempDir);

        assertFalse(ButtonFeedbackHelper.shouldPlayEnhancedSounds(clientLevel));
        assertFalse(ButtonFeedbackHelper.shouldPlayEnhancedSounds(serverLevel));
    }

    @Test
    void testHandleBlockEventDispatchesSecondarySoundLocallyOnlyWhenClientAndEnabled(@TempDir Path tempDir) throws Exception {
        Level level = createLocalSoundRecordingLevel();
        Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
        Field theUnsafeField = unsafeClass.getDeclaredField("theUnsafe");
        theUnsafeField.setAccessible(true);
        Object unsafe = theUnsafeField.get(null);
        Method objectFieldOffset = unsafeClass.getMethod("objectFieldOffset", Field.class);
        Method putBoolean = unsafeClass.getMethod("putBoolean", Object.class, long.class, boolean.class);
        Method putObject = unsafeClass.getMethod("putObject", Object.class, long.class, Object.class);

        long isClientSideOffset = (long) objectFieldOffset.invoke(unsafe, Level.class.getField("isClientSide"));
        long randomOffset = (long) objectFieldOffset.invoke(unsafe, Level.class.getField("random"));
        putBoolean.invoke(unsafe, level, isClientSideOffset, true);
        putObject.invoke(unsafe, level, randomOffset, RandomSource.create(77L));

        BlockState stoneState = Blocks.STONE.defaultBlockState();
        BlockPos pos = new BlockPos(2, 70, -5);

        // Disable particles so handleBlockEvent exercises local secondary sound without touching addParticle
        InfinityButtonsConfig.saveClient(
                tempDir,
                new InfinityButtonsConfig.ClientConfig(false, true, true, true, false, true)
        );
        InfinityButtonsConfig.loadClient(tempDir);

        RECORDED_LOCAL_SOUNDS.clear();
        assertTrue(ButtonFeedbackHelper.handleBlockEvent(
                stoneState, level, pos, MaterialFeedbackType.STONE.profile(), ButtonFeedbackHelper.BLOCK_EVENT_PRESS, true));
        assertEquals(1, RECORDED_LOCAL_SOUNDS.size(),
                "Expected client blockEvent with enhancedButtonSounds=true to play 1 local secondary sound");
        assertSame(MaterialFeedbackType.STONE.profile().resolveSecondarySound(), RECORDED_LOCAL_SOUNDS.get(0).sound());

        // playSecondarySound=false suppresses default secondary sound
        RECORDED_LOCAL_SOUNDS.clear();
        assertTrue(ButtonFeedbackHelper.handleBlockEvent(
                stoneState, level, pos, MaterialFeedbackType.STONE.profile(), ButtonFeedbackHelper.BLOCK_EVENT_RELEASE, false));
        assertTrue(RECORDED_LOCAL_SOUNDS.isEmpty(),
                "Expected playSecondarySound=false to suppress default secondary sound in handleBlockEvent");

        // enhancedButtonSounds=false suppresses local secondary sound
        InfinityButtonsConfig.saveClient(
                tempDir,
                new InfinityButtonsConfig.ClientConfig(false, true, true, true, false, false)
        );
        InfinityButtonsConfig.loadClient(tempDir);
        RECORDED_LOCAL_SOUNDS.clear();
        assertTrue(ButtonFeedbackHelper.handleBlockEvent(
                stoneState, level, pos, MaterialFeedbackType.STONE.profile(), ButtonFeedbackHelper.BLOCK_EVENT_PRESS, true));
        assertTrue(RECORDED_LOCAL_SOUNDS.isEmpty(),
                "Expected enhancedButtonSounds=false to suppress local secondary sound in handleBlockEvent");

        // Server-side handleBlockEvent still recognizes the event IDs without playing local sounds
        putBoolean.invoke(unsafe, level, isClientSideOffset, false);
        InfinityButtonsConfig.resetDefaults();
        RECORDED_LOCAL_SOUNDS.clear();
        assertTrue(ButtonFeedbackHelper.handleBlockEvent(
                stoneState, level, pos, MaterialFeedbackType.STONE.profile(), ButtonFeedbackHelper.BLOCK_EVENT_PRESS, true));
        assertTrue(RECORDED_LOCAL_SOUNDS.isEmpty(),
                "Server-side handleBlockEvent must never play local sounds");

        // Unrelated event ID returns false
        assertFalse(ButtonFeedbackHelper.handleBlockEvent(
                stoneState, level, pos, MaterialFeedbackType.STONE.profile(), 42, true));
    }

    @Test
    void testNoServerSideParticleBroadcastOutsideButtonFeedbackHelper() throws IOException {
        Path mainJavaRoot = findRepositoryRoot().resolve("src/main/java");
        List<String> offendingFiles = new ArrayList<>();
        try (Stream<Path> paths = Files.walk(mainJavaRoot)) {
            for (Path path : paths.filter(p -> p.toString().endsWith(".java")).toList()) {
                String content = SableCompatTest.stripJavaComments(Files.readString(path, StandardCharsets.UTF_8));
                if (content.contains("SableCompat.sendParticles")) {
                    offendingFiles.add(mainJavaRoot.relativize(path).toString());
                }
            }
        }
        assertTrue(
                offendingFiles.isEmpty(),
                () -> "Production code under src/main/java must not call SableCompat.sendParticles, found: " + offendingFiles
        );
    }

    @Test
    void testAetherCelestialButtonAuxiliaryLayerDoesNotDuplicatePrimarySound() throws Exception {
        Method playAdditional = AetherCelestialButton.class.getDeclaredMethod(
                "playAdditionalClientEnhancedSounds",
                LevelAccessor.class,
                BlockPos.class,
                BlockState.class,
                boolean.class
        );
        playAdditional.setAccessible(true);

        for (AetherCelestialButton.Variant variant : AetherCelestialButton.Variant.values()) {
            AetherCelestialButton button = constructTestBlock(
                    () -> new AetherCelestialButton(AetherCelestialButton.createProperties(variant), variant)
            );
            for (boolean pressed : new boolean[]{true, false}) {
                List<RecordedSound> auxSounds = new ArrayList<>();
                LevelAccessor clientLevel = createSoundRecordingLevel(
                        true, RandomSource.create(99L), auxSounds, button.defaultBlockState());
                playAdditional.invoke(button, clientLevel, BlockPos.ZERO, button.defaultBlockState(), pressed);

                int expectedAuxCount = expectedAetherEnhancedSoundCount(variant, pressed) - 1;
                assertEquals(
                        expectedAuxCount,
                        auxSounds.size(),
                        () -> "Expected only " + expectedAuxCount + " auxiliary sound(s) for "
                                + variant + " pressed=" + pressed
                );
                for (RecordedSound recorded : auxSounds) {
                    assertNotEquals(SoundEvents.STONE_BUTTON_CLICK_ON, recorded.sound());
                    assertNotEquals(SoundEvents.STONE_BUTTON_CLICK_OFF, recorded.sound());
                    assertNotEquals(SoundEvents.WOODEN_BUTTON_CLICK_ON, recorded.sound());
                    assertNotEquals(SoundEvents.WOODEN_BUTTON_CLICK_OFF, recorded.sound());
                }
            }
        }
    }

    @Test
    void testCompatButtonsRandomizePrimaryAndAuxiliaryPitchesOnClient() throws Exception {
        AetherCelestialButton aetherButton = constructTestBlock(
                () -> new AetherCelestialButton(
                        AetherCelestialButton.createProperties(AetherCelestialButton.Variant.BLUE_AERCLOUD),
                        AetherCelestialButton.Variant.BLUE_AERCLOUD
                )
        );
        BopFantasyButton bopButton = constructTestBlock(
                () -> new BopFantasyButton(
                        BopFantasyButton.createProperties(BopFantasyButton.Variant.GLOWSHROOM),
                        BopFantasyButton.Variant.GLOWSHROOM
                )
        );
        WaystonesRunicButton waystonesButton = constructTestBlock(
                () -> new WaystonesRunicButton(
                        WaystonesRunicButton.createProperties(WaystonesRunicButton.Variant.WAYSTONE),
                        WaystonesRunicButton.Variant.WAYSTONE
                )
        );
        DeeperDarkerButton deeperDarkerButton = constructTestBlock(
                () -> new DeeperDarkerButton(
                        DeeperDarkerButton.createProperties(DeeperDarkerButton.Variant.SCULK_JAW),
                        DeeperDarkerButton.Variant.SCULK_JAW
                )
        );

        assertCompatButtonPitchJitter(aetherButton, 1.12f, 1.38f);
        assertCompatButtonPitchJitter(bopButton, 1.15f, 1.38f);
        assertCompatButtonPitchJitter(waystonesButton, 0.92f, 1.48f);
        assertCompatButtonPitchJitter(deeperDarkerButton, 1.05f, 1.15f);
    }

    private static void assertCompatButtonPitchJitter(
            AbstractAnimatedCompatButton button,
            float expectedPrimaryBasePitch,
            float expectedFirstAuxBasePitch
    ) throws Exception {
        Method playClickSound = button.getClass().getDeclaredMethod(
                "playClickSound",
                Player.class,
                LevelAccessor.class,
                BlockPos.class,
                boolean.class
        );
        playClickSound.setAccessible(true);

        float jitter = button.getFeedbackProfile(button.defaultBlockState()).pitchJitter();
        Set<Float> primaryPitches = new HashSet<>();
        Set<Float> auxPitches = new HashSet<>();
        RandomSource random = RandomSource.create(2026L);

        for (int i = 0; i < 32; i++) {
            List<RecordedSound> sounds = new ArrayList<>();
            LevelAccessor clientLevel = createSoundRecordingLevel(true, random, sounds, button.defaultBlockState());
            playClickSound.invoke(button, null, clientLevel, BlockPos.ZERO, true);
            assertTrue(sounds.size() >= 2, () -> "Expected primary + auxiliary sounds for " + button.getClass().getSimpleName());

            float primaryPitch = sounds.get(0).pitch();
            float auxPitch = sounds.get(1).pitch();
            assertTrue(
                    primaryPitch >= expectedPrimaryBasePitch - jitter - 1e-5f
                            && primaryPitch <= expectedPrimaryBasePitch + jitter + 1e-5f,
                    () -> "Primary pitch out of jitter bounds for " + button.getClass().getSimpleName() + ": " + primaryPitch
            );
            assertTrue(
                    auxPitch >= expectedFirstAuxBasePitch - jitter - 1e-5f
                            && auxPitch <= expectedFirstAuxBasePitch + jitter + 1e-5f,
                    () -> "Auxiliary pitch out of jitter bounds for " + button.getClass().getSimpleName() + ": " + auxPitch
            );
            primaryPitches.add(primaryPitch);
            auxPitches.add(auxPitch);
        }

        assertTrue(primaryPitches.size() > 8,
                () -> "Expected varied primary pitches for " + button.getClass().getSimpleName());
        assertTrue(auxPitches.size() > 8,
                () -> "Expected varied auxiliary pitches for " + button.getClass().getSimpleName());
    }

    @Test
    void testPlayMaintenanceSoundRandomizesPitchOnClientAndRespectsConfig(@TempDir Path tempDir) throws IOException {
        RandomSource random = RandomSource.create(2026L);
        Set<Float> clientPitches = new HashSet<>();
        for (int i = 0; i < 40; i++) {
            List<RecordedSound> recorded = new ArrayList<>();
            LevelAccessor clientLevel = createSoundRecordingLevel(true, random, recorded);
            float pitch = ButtonFeedbackHelper.playMaintenanceSound(null, clientLevel, BlockPos.ZERO, SoundEvents.HONEYCOMB_WAX_ON);
            assertEquals(1, recorded.size());
            assertSame(SoundEvents.HONEYCOMB_WAX_ON, recorded.get(0).sound());
            assertEquals(ButtonFeedbackHelper.DEFAULT_MAINTENANCE_VOLUME, recorded.get(0).volume(), 1e-6f);
            assertEquals(pitch, recorded.get(0).pitch(), 1e-6f);
            assertTrue(
                    pitch >= ButtonFeedbackHelper.DEFAULT_MAINTENANCE_BASE_PITCH - ButtonFeedbackHelper.DEFAULT_MAINTENANCE_PITCH_JITTER - 1e-5f
                            && pitch <= ButtonFeedbackHelper.DEFAULT_MAINTENANCE_BASE_PITCH + ButtonFeedbackHelper.DEFAULT_MAINTENANCE_PITCH_JITTER + 1e-5f,
                    () -> "Maintenance pitch out of bounds: " + pitch
            );
            clientPitches.add(pitch);
        }
        assertTrue(clientPitches.size() > 10, "Expected varied maintenance pitches on client");

        // Server always plays exact base pitch
        List<RecordedSound> serverRecorded = new ArrayList<>();
        LevelAccessor serverLevel = createSoundRecordingLevel(false, RandomSource.create(12L), serverRecorded);
        float serverPitch = ButtonFeedbackHelper.playMaintenanceSound(null, serverLevel, BlockPos.ZERO, SoundEvents.AXE_SCRAPE);
        assertEquals(ButtonFeedbackHelper.DEFAULT_MAINTENANCE_BASE_PITCH, serverPitch, 1e-6f);
        assertEquals(ButtonFeedbackHelper.DEFAULT_MAINTENANCE_BASE_PITCH, serverRecorded.get(0).pitch(), 1e-6f);

        // Client with enhancedButtonSounds=false plays exact base pitch
        InfinityButtonsConfig.saveClient(
                tempDir,
                new InfinityButtonsConfig.ClientConfig(false, true, true, true, true, false)
        );
        InfinityButtonsConfig.loadClient(tempDir);
        List<RecordedSound> disabledClientRecorded = new ArrayList<>();
        LevelAccessor disabledClientLevel = createSoundRecordingLevel(true, RandomSource.create(12L), disabledClientRecorded);
        float disabledPitch = ButtonFeedbackHelper.playMaintenanceSound(null, disabledClientLevel, BlockPos.ZERO, SoundEvents.AXE_WAX_OFF);
        assertEquals(ButtonFeedbackHelper.DEFAULT_MAINTENANCE_BASE_PITCH, disabledPitch, 1e-6f);
        assertEquals(ButtonFeedbackHelper.DEFAULT_MAINTENANCE_BASE_PITCH, disabledClientRecorded.get(0).pitch(), 1e-6f);
    }

    @Test
    void testEmeraldButtonTriggerEventRestoresMappedPitchAndSyncsParticles(@TempDir Path tempDir) throws Exception {
        EmeraldButton emeraldButton = (EmeraldButton) InfinityButtonsBlocks.EMERALD_BUTTON.get();
        BlockState state = emeraldButton.defaultBlockState();
        BlockPos pos = new BlockPos(2, 66, -3);

        Method triggerEvent = EmeraldButton.class.getDeclaredMethod(
                "triggerEvent",
                BlockState.class,
                Level.class,
                BlockPos.class,
                int.class,
                int.class
        );
        triggerEvent.setAccessible(true);

        // Short pulse (10 ticks -> high pitch)
        RecordingClientLevel shortLevel = RecordingClientLevel.create(Level.OVERWORLD, 100L, 42L);
        assertTrue((boolean) triggerEvent.invoke(
                emeraldButton, state, shortLevel, pos, ButtonFeedbackHelper.BLOCK_EVENT_PRESS, EmeraldButton.MIN_PRESS_TICKS));
        int expectedParticles = ButtonFeedbackProfiles.EMERALD.particleCount(true) + 4;
        assertEquals(expectedParticles, shortLevel.particles().size(),
                "Expected profile + face sparkle HAPPY_VILLAGER particles on EmeraldButton press blockEvent");
        assertEquals(expectedParticles, shortLevel.countParticleTypes(ParticleTypes.HAPPY_VILLAGER));
        assertEquals(1, shortLevel.localSounds().size(),
                "Expected AMETHYST_BLOCK_CHIME secondary sound on EmeraldButton press blockEvent");
        assertSame(SoundEvents.AMETHYST_BLOCK_CHIME, shortLevel.localSounds().get(0).sound());
        float shortSecondaryPitch = shortLevel.localSounds().get(0).pitch();

        // Long pulse (90 ticks -> low pitch)
        RecordingClientLevel longLevel = RecordingClientLevel.create(Level.OVERWORLD, 100L, 42L);
        assertTrue((boolean) triggerEvent.invoke(
                emeraldButton, state, longLevel, pos, ButtonFeedbackHelper.BLOCK_EVENT_PRESS, EmeraldButton.MAX_PRESS_TICKS));
        assertEquals(1, longLevel.localSounds().size());
        assertSame(SoundEvents.AMETHYST_BLOCK_CHIME, longLevel.localSounds().get(0).sound());
        float longSecondaryPitch = longLevel.localSounds().get(0).pitch();
        assertTrue(shortSecondaryPitch > longSecondaryPitch + 0.4f,
                "Short emerald pulse secondary chime must be pitched significantly higher than long pulse");

        // Server-side triggerEvent returns true without spawning particles or local sounds
        RecordingClientLevel serverLevel = RecordingClientLevel.createServerSide(Level.OVERWORLD, 100L, 42L);
        assertTrue((boolean) triggerEvent.invoke(
                emeraldButton, state, serverLevel, pos, ButtonFeedbackHelper.BLOCK_EVENT_PRESS, 50));
        assertTrue(serverLevel.particles().isEmpty());
        assertTrue(serverLevel.localSounds().isEmpty());

        // Respects enhancedButtonSounds=false and interactionParticles=false
        InfinityButtonsConfig.saveClient(
                tempDir,
                new InfinityButtonsConfig.ClientConfig(false, true, true, true, false, false)
        );
        InfinityButtonsConfig.loadClient(tempDir);
        RecordingClientLevel disabledLevel = RecordingClientLevel.create(Level.OVERWORLD, 100L, 42L);
        assertTrue((boolean) triggerEvent.invoke(
                emeraldButton, state, disabledLevel, pos, ButtonFeedbackHelper.BLOCK_EVENT_PRESS, 30));
        assertTrue(disabledLevel.particles().isEmpty());
        assertTrue(disabledLevel.localSounds().isEmpty());
    }

    @Test
    void testFarmersDelightKitchenButtonTriggerEventSpawnsPressParticlesAndEnhancedSounds(@TempDir Path tempDir) throws Exception {
        Method triggerEvent = FarmersDelightKitchenButton.class.getSuperclass().getDeclaredMethod(
                "triggerEvent",
                BlockState.class,
                Level.class,
                BlockPos.class,
                int.class,
                int.class
        );
        triggerEvent.setAccessible(true);

        BlockPos pos = new BlockPos(5, 65, 8);
        for (FarmersDelightKitchenButton.KitchenUtensilType utensil : FarmersDelightKitchenButton.KitchenUtensilType.values()) {
            FarmersDelightKitchenButton button = constructTestBlock(
                    () -> new FarmersDelightKitchenButton(testBlockProperties("fd_test_" + utensil.getSerializedName()), utensil)
            );
            BlockState state = button.defaultBlockState();
            RecordingClientLevel clientLevel = RecordingClientLevel.create(Level.OVERWORLD, 100L, 42L);
            assertTrue((boolean) triggerEvent.invoke(
                    button, state, clientLevel, pos, ButtonFeedbackHelper.BLOCK_EVENT_PRESS, 0));

            int baseProfileCount = button.getFeedbackProfile(state).particleCount(true);
            assertTrue(
                    clientLevel.particles().size() > baseProfileCount,
                    () -> "Expected utensil press particles in addition to profile particles for " + utensil
            );
            assertTrue(
                    clientLevel.localSounds().size() >= 2,
                    () -> "Expected secondary + accent enhanced sounds on press blockEvent for " + utensil
            );
        }

        // Verify disabled client toggles suppress both particles and enhanced sounds
        InfinityButtonsConfig.saveClient(
                tempDir,
                new InfinityButtonsConfig.ClientConfig(false, true, true, true, false, false)
        );
        InfinityButtonsConfig.loadClient(tempDir);
        FarmersDelightKitchenButton potButton = constructTestBlock(
                () -> new FarmersDelightKitchenButton(testBlockProperties("fd_test_pot_disabled"),
                        FarmersDelightKitchenButton.KitchenUtensilType.COOKING_POT)
        );
        RecordingClientLevel disabledLevel = RecordingClientLevel.create(Level.OVERWORLD, 100L, 42L);
        assertTrue((boolean) triggerEvent.invoke(
                potButton, potButton.defaultBlockState(), disabledLevel, pos, ButtonFeedbackHelper.BLOCK_EVENT_PRESS, 0));
        assertTrue(disabledLevel.particles().isEmpty());
        assertTrue(disabledLevel.localSounds().isEmpty());
    }

    @Test
    void testToggleableCompatButtonsAvoidServerBlockEventEchoContract() throws Exception {
        AetherCelestialButton mimic = constructTestBlock(
                () -> new AetherCelestialButton(
                        AetherCelestialButton.createProperties(AetherCelestialButton.Variant.CHEST_MIMIC),
                        AetherCelestialButton.Variant.CHEST_MIMIC
                )
        );
        BopFantasyButton roseQuartz = constructTestBlock(
                () -> new BopFantasyButton(
                        BopFantasyButton.createProperties(BopFantasyButton.Variant.ROSE_QUARTZ),
                        BopFantasyButton.Variant.ROSE_QUARTZ
                )
        );
        WaystonesRunicButton warpPlateLock = constructTestBlock(
                () -> new WaystonesRunicButton(
                        WaystonesRunicButton.createProperties(WaystonesRunicButton.Variant.WARP_PLATE_LOCK),
                        WaystonesRunicButton.Variant.WARP_PLATE_LOCK
                )
        );

        Method useWithoutItem = AbstractAnimatedCompatButton.class.getDeclaredMethod(
                "useWithoutItem",
                BlockState.class,
                Level.class,
                BlockPos.class,
                Player.class,
                BlockHitResult.class
        );
        useWithoutItem.setAccessible(true);

        BlockPos pos = new BlockPos(3, 66, -4);
        for (AbstractAnimatedCompatButton toggleButton : List.of(mimic, roseQuartz, warpPlateLock)) {
            assertTrue(toggleButton.isToggleable(),
                    () -> toggleButton.getClass().getSimpleName() + " variant must be toggleable");

            // Server-side manual useWithoutItem toggles PRESSED, plays primary click sound, and emits blockEvent
            RecordingClientLevel serverLevel = RecordingClientLevel.createServerSide(Level.OVERWORLD, 100L, 7L);
            BlockState initialState = toggleButton.defaultBlockState();
            assertFalse(initialState.getValue(AbstractAnimatedCompatButton.PRESSED));
            serverLevel.setBlockState(pos, initialState);

            useWithoutItem.invoke(toggleButton, initialState, serverLevel, pos, null, null);
            BlockState pressedState = serverLevel.getBlockState(pos);
            assertTrue(pressedState.getValue(AbstractAnimatedCompatButton.PRESSED),
                    () -> "Expected server useWithoutItem to toggle " + toggleButton.getClass().getSimpleName() + " ON");
            assertEquals(1, serverLevel.sounds().size(),
                    "Server toggle press must play primary click sound once");
            assertTrue(serverLevel.localSounds().isEmpty(),
                    "Server toggle press must never play client-local enhanced sounds");
            assertTrue(serverLevel.particles().isEmpty(),
                    "Server toggle press must never spawn client particles directly");
            assertEquals(1, serverLevel.blockEvents().size(),
                    "Server manual toggle press must emit 1 blockEvent for multiplayer feedback sync");
            assertEquals(ButtonFeedbackHelper.BLOCK_EVENT_PRESS, serverLevel.blockEvents().get(0).eventId());
            assertSame(toggleButton, serverLevel.blockEvents().get(0).block());

            serverLevel.clearRecorded();
            useWithoutItem.invoke(toggleButton, pressedState, serverLevel, pos, null, null);
            BlockState releasedState = serverLevel.getBlockState(pos);
            assertFalse(releasedState.getValue(AbstractAnimatedCompatButton.PRESSED),
                    () -> "Expected server useWithoutItem to toggle " + toggleButton.getClass().getSimpleName() + " OFF");
            assertEquals(1, serverLevel.sounds().size(),
                    "Server toggle release must play primary click sound once");
            assertTrue(serverLevel.localSounds().isEmpty(),
                    "Server toggle release must never play client-local enhanced sounds");
            assertTrue(serverLevel.particles().isEmpty(),
                    "Server toggle release must never spawn client particles directly");
            assertEquals(1, serverLevel.blockEvents().size(),
                    "Server manual toggle release must emit 1 blockEvent for multiplayer feedback sync");
            assertEquals(ButtonFeedbackHelper.BLOCK_EVENT_RELEASE, serverLevel.blockEvents().get(0).eventId());
            assertSame(toggleButton, serverLevel.blockEvents().get(0).block());

            // Client-side manual useWithoutItem toggles state and plays primary click sound only,
            // deferring particles and local enhanced sounds to triggerEvent via server blockEvent
            RecordingClientLevel clientLevel = RecordingClientLevel.create(Level.OVERWORLD, 100L, 7L);
            clientLevel.setBlockState(pos, initialState);

            useWithoutItem.invoke(toggleButton, initialState, clientLevel, pos, null, null);
            BlockState clientPressedState = clientLevel.getBlockState(pos);
            assertTrue(clientPressedState.getValue(AbstractAnimatedCompatButton.PRESSED),
                    () -> "Expected client useWithoutItem to toggle " + toggleButton.getClass().getSimpleName() + " ON");
            assertEquals(1, clientLevel.sounds().size(),
                    "Client toggle press must play primary click sound once");
            assertTrue(clientLevel.localSounds().isEmpty(),
                    "Client toggle press must defer enhanced local sounds to triggerEvent");
            assertTrue(clientLevel.particles().isEmpty(),
                    "Client toggle press must defer interaction particles to triggerEvent");
            assertTrue(clientLevel.blockEvents().isEmpty(),
                    "Client toggle press must not emit blockEvent");

            clientLevel.clearRecorded();
            useWithoutItem.invoke(toggleButton, clientPressedState, clientLevel, pos, null, null);
            BlockState clientReleasedState = clientLevel.getBlockState(pos);
            assertFalse(clientReleasedState.getValue(AbstractAnimatedCompatButton.PRESSED),
                    () -> "Expected client useWithoutItem to toggle " + toggleButton.getClass().getSimpleName() + " OFF");
            assertEquals(1, clientLevel.sounds().size(),
                    "Client toggle release must play primary click sound once");
            assertTrue(clientLevel.localSounds().isEmpty(),
                    "Client toggle release must defer enhanced local sounds to triggerEvent");
            assertTrue(clientLevel.particles().isEmpty(),
                    "Client toggle release must defer interaction particles to triggerEvent");
            assertTrue(clientLevel.blockEvents().isEmpty(),
                    "Client toggle release must not emit blockEvent");
        }
    }

    @Test
    void testSecretButtonCustomProfileParticlesAndGenericDustFallback() {
        BookshelfSecretButton bookshelf = (BookshelfSecretButton) InfinityButtonsBlocks.BOOKSHELF_SECRET_BUTTON.get();
        assertEquals(
                ParticleTypes.ENCHANT,
                ButtonFeedbackHelper.resolveEffectiveParticle(
                        bookshelf.defaultBlockState(), bookshelf.getFeedbackProfile(bookshelf.defaultBlockState()), true
                ),
                "BookshelfSecretButton press must preserve custom SECRET_BOOKSHELF ENCHANT particle"
        );
        ParticleOptions bookshelfRelease = ButtonFeedbackHelper.resolveEffectiveParticle(
                bookshelf.defaultBlockState(), bookshelf.getFeedbackProfile(bookshelf.defaultBlockState()), false
        );
        BlockParticleOption bookshelfDust = assertInstanceOf(BlockParticleOption.class, bookshelfRelease);
        assertEquals(Blocks.BOOKSHELF, bookshelfDust.getState().getBlock());

        List<Map.Entry<ButtonFeedbackProfile, ParticleOptions>> customSecretProfiles = List.of(
                Map.<ButtonFeedbackProfile, ParticleOptions>entry(ButtonFeedbackProfiles.SECRET_CRYSTAL, ParticleTypes.ELECTRIC_SPARK),
                Map.<ButtonFeedbackProfile, ParticleOptions>entry(
                        ButtonFeedbackProfiles.SECRET_HAY,
                        new BlockParticleOption(ParticleTypes.FALLING_DUST, Blocks.HAY_BLOCK.defaultBlockState())
                ),
                Map.<ButtonFeedbackProfile, ParticleOptions>entry(ButtonFeedbackProfiles.SECRET_WOOL, ParticleTypes.WHITE_ASH)
        );
        for (Map.Entry<ButtonFeedbackProfile, ParticleOptions> entry : customSecretProfiles) {
            ButtonFeedbackProfile customProfile = entry.getKey();
            AbstractSecretButton customSecret = constructTestBlock(() -> new AbstractSecretButton(
                    testBlockProperties("test_custom_secret"),
                    Shapes.block(), Shapes.block(), Shapes.block(), Shapes.block(), Shapes.block(),
                    Blocks.STONE
            ) {
                @Override
                protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
                    return null;
                }

                @Override
                public ButtonFeedbackProfile getFeedbackProfile(BlockState state) {
                    return customProfile;
                }

                @Override
                public SoundEvent getClickSound(boolean isOn) {
                    return SoundEvents.STONE_BUTTON_CLICK_ON;
                }
            });
            ParticleOptions resolved = ButtonFeedbackHelper.resolveEffectiveParticle(
                    customSecret.defaultBlockState(), customSecret.getFeedbackProfile(customSecret.defaultBlockState()), true
            );
            if (entry.getValue() instanceof BlockParticleOption expectedDust) {
                BlockParticleOption actualDust = assertInstanceOf(BlockParticleOption.class, resolved);
                assertSame(expectedDust.getType(), actualDust.getType(),
                        "AbstractSecretButton must preserve custom BlockParticleOption particle type");
                assertSame(expectedDust.getState().getBlock(), actualDust.getState().getBlock(),
                        "AbstractSecretButton must preserve custom BlockParticleOption block");
            } else {
                assertEquals(
                        entry.getValue(),
                        resolved,
                        "AbstractSecretButton must preserve custom non-CRIT profile particle"
                );
            }
        }

        PlankSecretButton plank = (PlankSecretButton) InfinityButtonsBlocks.OAK_PLANK_SECRET_BUTTON.get();
        BlockParticleOption plankDust = assertInstanceOf(
                BlockParticleOption.class,
                ButtonFeedbackHelper.resolveEffectiveParticle(
                        plank.defaultBlockState(), plank.getFeedbackProfile(plank.defaultBlockState()), true
                )
        );
        assertEquals(plank.resolveDustBlock(), plankDust.getState().getBlock());

        BigBrickSecretButton brick = (BigBrickSecretButton) InfinityButtonsBlocks.STONE_BRICK_SECRET_BUTTON.get();
        assertEquals(
                ParticleTypes.SMOKE,
                ButtonFeedbackHelper.resolveEffectiveParticle(
                        brick.defaultBlockState(), brick.getFeedbackProfile(brick.defaultBlockState()), true
                ),
                "STONE_BRICK_SECRET_BUTTON uses SECRET_STONE profile and should preserve its SMOKE particle"
        );
    }

    @Test
    void testDoorbellReleaseSuppressesSecondaryChime() throws Exception {
        assertFalse(ButtonFeedbackProfiles.DOORBELL.playSecondaryOnRelease(),
                "DOORBELL profile must disable secondary sound on release");
        assertTrue(MaterialFeedbackType.STONE.profile().playSecondaryOnRelease(),
                "Default profiles must keep secondary sound enabled on release");

        DoorbellButton doorbellButton = (DoorbellButton) InfinityButtonsBlocks.DOORBELL_BUTTON.get();
        Doorbell doorbell = (Doorbell) InfinityButtonsBlocks.DOORBELL.get();

        for (Block block : List.of(doorbellButton, doorbell)) {
            Method playClickSound = findDeclaredMethodInHierarchy(
                    block.getClass(), "playClickSound", Player.class, LevelAccessor.class, BlockPos.class, boolean.class
            );
            playClickSound.setAccessible(true);

            List<RecordedSound> pressSounds = new ArrayList<>();
            LevelAccessor pressLevel = createSoundRecordingLevel(true, RandomSource.create(11L), pressSounds);
            playClickSound.invoke(block, null, pressLevel, BlockPos.ZERO, true);
            assertEquals(2, pressSounds.size(),
                    () -> block.getClass().getSimpleName() + " press must play primary + chime secondary sound");
            assertSame(SoundEvents.NOTE_BLOCK_CHIME.value(), pressSounds.get(1).sound());

            List<RecordedSound> releaseSounds = new ArrayList<>();
            LevelAccessor releaseLevel = createSoundRecordingLevel(true, RandomSource.create(11L), releaseSounds);
            playClickSound.invoke(block, null, releaseLevel, BlockPos.ZERO, false);
            assertEquals(1, releaseSounds.size(),
                    () -> block.getClass().getSimpleName() + " release must not play chime secondary sound");

            RecordingClientLevel clientLevel = RecordingClientLevel.create(Level.OVERWORLD, 100L, 17L);
            assertTrue(block.defaultBlockState().triggerEvent(
                    clientLevel, BlockPos.ZERO, ButtonFeedbackHelper.BLOCK_EVENT_RELEASE, 0
            ));
            assertTrue(clientLevel.localSounds().isEmpty(),
                    () -> block.getClass().getSimpleName() + " BLOCK_EVENT_RELEASE must not play secondary chime");
            assertFalse(clientLevel.particles().isEmpty(),
                    () -> block.getClass().getSimpleName() + " BLOCK_EVENT_RELEASE must still spawn release particles");
        }
    }

    @Test
    void testTriggerEventPropagatesCustomClickBasePitchToSecondarySound() throws Exception {
        List<BlockState> statesToCheck = new ArrayList<>();
        statesToCheck.add(InfinityButtonsBlocks.WAXED_COPPER_LARGE_BUTTON.get().defaultBlockState());
        statesToCheck.add(InfinityButtonsBlocks.WAXED_EXPOSED_COPPER_LARGE_BUTTON.get().defaultBlockState());
        statesToCheck.add(InfinityButtonsBlocks.WAXED_WEATHERED_COPPER_LARGE_BUTTON.get().defaultBlockState());
        statesToCheck.add(InfinityButtonsBlocks.WAXED_OXIDIZED_COPPER_LARGE_BUTTON.get().defaultBlockState());
        statesToCheck.add(InfinityButtonsBlocks.PRISMARINE_LARGE_BUTTON.get().defaultBlockState()
                .setValue(PrismarineButton.WATERLOGGED, false));
        statesToCheck.add(InfinityButtonsBlocks.PRISMARINE_LARGE_BUTTON.get().defaultBlockState()
                .setValue(PrismarineButton.WATERLOGGED, true));
        statesToCheck.add(InfinityButtonsBlocks.LAMP_BUTTON.get().defaultBlockState());
        statesToCheck.add(InfinityButtonsBlocks.CONSOLE_BUTTON.get().defaultBlockState());
        statesToCheck.add(InfinityButtonsBlocks.LETTER_BUTTON.get().defaultBlockState());
        statesToCheck.add(InfinityButtonsBlocks.DOORBELL_BUTTON.get().defaultBlockState());

        for (BlockState state : statesToCheck) {
            Block button = state.getBlock();
            ButtonFeedbackProfile profile = ((MaterialFeedbackProvider) button).getFeedbackProfile(state);
            Method getClickBasePitch = findDeclaredMethodInHierarchy(
                    button.getClass(), "getClickBasePitch", BlockState.class, boolean.class
            );
            getClickBasePitch.setAccessible(true);
            for (boolean pressed : new boolean[]{true, false}) {
                RecordingClientLevel clientLevel = RecordingClientLevel.create(Level.OVERWORLD, 100L, 29L);
                int eventId = pressed ? ButtonFeedbackHelper.BLOCK_EVENT_PRESS : ButtonFeedbackHelper.BLOCK_EVENT_RELEASE;
                assertTrue(state.triggerEvent(clientLevel, BlockPos.ZERO, eventId, 0));

                if (!pressed && !profile.playSecondaryOnRelease()) {
                    assertTrue(clientLevel.localSounds().isEmpty());
                    continue;
                }
                assertFalse(clientLevel.localSounds().isEmpty(),
                        () -> "Expected secondary sound in triggerEvent for " + button.getClass().getSimpleName() + " pressed=" + pressed);
                float basePitch = (float) getClickBasePitch.invoke(button, state, pressed);
                float expectedCenter = basePitch + profile.secondaryPitchOffset();
                float jitter = profile.pitchJitter();
                float actualPitch = clientLevel.localSounds().get(0).pitch();
                assertTrue(
                        actualPitch >= expectedCenter - jitter - 1e-5f && actualPitch <= expectedCenter + jitter + 1e-5f,
                        () -> "Secondary pitch " + actualPitch + " outside [" + (expectedCenter - jitter)
                                + ", " + (expectedCenter + jitter) + "] for " + button.getClass().getSimpleName()
                                + " pressed=" + pressed
                );
            }
        }
    }

    @Test
    void testSparkleAndFallingDebrisParticlesRespectParticleStatusScaling(@TempDir Path tempDir) throws IOException {
        BlockState state = InfinityButtonsBlocks.DIAMOND_LARGE_BUTTON.get().defaultBlockState();
        BlockPos pos = new BlockPos(3, 66, -2);
        ParticleOptions sandDebris = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.SAND.defaultBlockState());

        ButtonFeedbackHelper.setClientParticleCountScaler(count -> ClientParticleHelper.scaleParticleCount(count, ParticleStatus.ALL));
        RecordingClientLevel allLevel = RecordingClientLevel.create(Level.OVERWORLD, 100L, 19L);
        assertEquals(6, ButtonFeedbackHelper.spawnFaceSparkleParticles(allLevel, pos, state, true, ParticleTypes.END_ROD, 6));
        assertEquals(8, ButtonFeedbackHelper.spawnFallingDebrisParticles(allLevel, pos, state, sandDebris, 8));

        ButtonFeedbackHelper.setClientParticleCountScaler(count -> ClientParticleHelper.scaleParticleCount(count, ParticleStatus.DECREASED));
        RecordingClientLevel decreasedLevel = RecordingClientLevel.create(Level.OVERWORLD, 100L, 19L);
        assertEquals(3, ButtonFeedbackHelper.spawnFaceSparkleParticles(decreasedLevel, pos, state, true, ParticleTypes.END_ROD, 6));
        assertEquals(4, ButtonFeedbackHelper.spawnFallingDebrisParticles(decreasedLevel, pos, state, sandDebris, 8));

        ButtonFeedbackHelper.setClientParticleCountScaler(count -> ClientParticleHelper.scaleParticleCount(count, ParticleStatus.MINIMAL));
        RecordingClientLevel minimalLevel = RecordingClientLevel.create(Level.OVERWORLD, 100L, 19L);
        assertEquals(0, ButtonFeedbackHelper.spawnFaceSparkleParticles(minimalLevel, pos, state, true, ParticleTypes.END_ROD, 6));
        assertEquals(0, ButtonFeedbackHelper.spawnFallingDebrisParticles(minimalLevel, pos, state, sandDebris, 8));
        assertTrue(minimalLevel.particles().isEmpty());

        ButtonFeedbackHelper.setClientParticleCountScaler(count -> ClientParticleHelper.scaleParticleCount(count, ParticleStatus.ALL));
        InfinityButtonsConfig.saveClient(tempDir, new InfinityButtonsConfig.ClientConfig(false, true, true, true, false, true));
        InfinityButtonsConfig.loadClient(tempDir);
        RecordingClientLevel disabledLevel = RecordingClientLevel.create(Level.OVERWORLD, 100L, 19L);
        assertEquals(0, ButtonFeedbackHelper.spawnFaceSparkleParticles(disabledLevel, pos, state, true, ParticleTypes.END_ROD, 6));
        assertEquals(0, ButtonFeedbackHelper.spawnFallingDebrisParticles(disabledLevel, pos, state, sandDebris, 8));
    }

    @Test
    void testFallingButtonTickAvoidsDuplicateDestroyFeedback() throws Exception {
        Method tickMethod = FallingButton.class.getDeclaredMethod(
                "tick", BlockState.class, ServerLevel.class, BlockPos.class, RandomSource.class
        );
        tickMethod.setAccessible(true);

        BlockPos pos = new BlockPos(4, 65, -2);
        for (Block block : List.of(InfinityButtonsBlocks.SAND_BUTTON.get(), InfinityButtonsBlocks.GRAVEL_BUTTON.get())) {
            FallingButton fallingButton = (FallingButton) block;

            // Pressed falling button: tick must delegate break feedback solely to destroyBlock(pos, false)
            RecordingServerLevel serverLevel = RecordingServerLevel.create(37L);
            BlockState pressedState = fallingButton.defaultBlockState().setValue(FallingButton.PRESSED, true);
            serverLevel.setBlockState(pos, pressedState);

            tickMethod.invoke(fallingButton, pressedState, serverLevel, pos, serverLevel.getRandom());

            assertEquals(1, serverLevel.destroyBlockCalls,
                    () -> fallingButton + ".tick must invoke destroyBlock exactly once");
            assertFalse(serverLevel.lastDestroyDropBlock,
                    () -> fallingButton + ".tick must pass dropBlock=false to destroyBlock");
            assertEquals(Blocks.AIR.defaultBlockState(), serverLevel.getBlockState(pos),
                    () -> fallingButton + ".tick must destroy the block");
            assertEquals(0, serverLevel.soundCalls,
                    () -> fallingButton + ".tick must not duplicate break sound via playSound/playClickSound");
            assertEquals(0, serverLevel.blockEventCalls,
                    () -> fallingButton + ".tick must not emit duplicate blockEvent feedback");
            assertEquals(0, serverLevel.particleCalls,
                    () -> fallingButton + ".tick must not emit duplicate destroy particles");

            // Unpressed falling button: tick must be a no-op
            RecordingServerLevel idleLevel = RecordingServerLevel.create(41L);
            BlockState unpressedState = fallingButton.defaultBlockState().setValue(FallingButton.PRESSED, false);
            idleLevel.setBlockState(pos, unpressedState);
            tickMethod.invoke(fallingButton, unpressedState, idleLevel, pos, idleLevel.getRandom());
            assertEquals(0, idleLevel.destroyBlockCalls,
                    () -> fallingButton + ".tick must not destroy an unpressed button");
            assertEquals(unpressedState, idleLevel.getBlockState(pos));
        }
    }

    @Test
    void testDecorativePropButtonUsesProfileOverrideAndGuardsEnhancedSounds(@TempDir Path tempDir) throws Exception {
        AtomicInteger additionalSoundCalls = new AtomicInteger();
        VoxelShape propShape = Block.box(4, 0, 4, 12, 8, 12);
        DecorativePropButton customProp = constructTestBlock(() -> new DecorativePropButton(
                testBlockProperties("test_custom_prop"),
                propShape,
                propShape,
                10,
                DecorativePropButton.PropRenderLayer.CUTOUT
        ) {
            @Override
            protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
                return null;
            }

            @Override
            protected SoundEvent getClickSound(boolean pressed) {
                return pressed ? SoundEvents.WOODEN_BUTTON_CLICK_ON : SoundEvents.WOODEN_BUTTON_CLICK_OFF;
            }

            @Override
            public ButtonFeedbackProfile getFeedbackProfile(BlockState state) {
                return ButtonFeedbackProfiles.SECRET_CRYSTAL;
            }

            @Override
            protected void playAdditionalClientEnhancedSounds(LevelAccessor world, BlockPos pos, BlockState state, boolean pressed) {
                additionalSoundCalls.incrementAndGet();
            }
        });

        Method playClickSound = DecorativePropButton.class.getDeclaredMethod(
                "playClickSound", Player.class, LevelAccessor.class, BlockPos.class, boolean.class
        );
        playClickSound.setAccessible(true);

        List<RecordedSound> enabledSounds = new ArrayList<>();
        LevelAccessor enabledClient = createSoundRecordingLevel(true, RandomSource.create(23L), enabledSounds);
        playClickSound.invoke(customProp, null, enabledClient, BlockPos.ZERO, true);
        assertEquals(2, enabledSounds.size());
        assertSame(ButtonFeedbackProfiles.SECRET_CRYSTAL.resolveSecondarySound(), enabledSounds.get(1).sound(),
                "DecorativePropButton.playClickSound must use overridden getFeedbackProfile");
        assertEquals(1, additionalSoundCalls.get(),
                "DecorativePropButton.playClickSound must invoke additional enhanced sounds when enabled");

        InfinityButtonsConfig.saveClient(tempDir, new InfinityButtonsConfig.ClientConfig(false, true, true, true, true, false));
        InfinityButtonsConfig.loadClient(tempDir);
        List<RecordedSound> disabledSounds = new ArrayList<>();
        LevelAccessor disabledClient = createSoundRecordingLevel(true, RandomSource.create(23L), disabledSounds);
        playClickSound.invoke(customProp, null, disabledClient, BlockPos.ZERO, true);
        assertEquals(1, disabledSounds.size());
        assertEquals(1, additionalSoundCalls.get(),
                "DecorativePropButton.playClickSound must guard playAdditionalClientEnhancedSounds when enhancedButtonSounds is false");
    }

    @Test
    void testTorchAndLanternButtonsUsePostToggleStateForFeedback() throws Exception {
        BlockPos pos = new BlockPos(3, 66, -5);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);

        // 1. Torch lever: verify both OFF->ON and ON->OFF use post-toggle PRESSED state's particle anchor
        TorchButton torchLever = (TorchButton) InfinityButtonsBlocks.TORCH_LEVER.get();
        BlockState torchUnpressed = torchLever.defaultBlockState()
                .setValue(TorchButton.FACING, Direction.NORTH)
                .setValue(TorchButton.PRESSED, false);
        BlockState torchPressed = torchUnpressed.setValue(TorchButton.PRESSED, true);
        RecordingClientLevel anchorLevel = RecordingClientLevel.create(Level.OVERWORLD, 100L, 27L);
        Vec3 torchUnpressedAnchor = torchLever.resolveParticleAnchor(anchorLevel, pos, torchUnpressed);
        Vec3 torchPressedAnchor = torchLever.resolveParticleAnchor(anchorLevel, pos, torchPressed);
        assertNotEquals(torchUnpressedAnchor, torchPressedAnchor,
                "TorchButton unpressed and pressed states must have distinct particle anchors");

        assertUseWithoutItemUsesPostToggleAnchor(
                "TorchLever OFF->ON", torchUnpressed, true, pos, hit, torchPressedAnchor, torchUnpressedAnchor
        );
        assertUseWithoutItemUsesPostToggleAnchor(
                "TorchLever ON->OFF", torchPressed, false, pos, hit, torchUnpressedAnchor, torchPressedAnchor
        );

        // 2. Lantern button & lantern lever: verify post-toggle PRESSED state's particle anchor is used
        LanternButton lanternButton = (LanternButton) InfinityButtonsBlocks.LANTERN_BUTTON.get();
        BlockState lanternBtnUnpressed = lanternButton.defaultBlockState().setValue(LanternButton.PRESSED, false);
        BlockState lanternBtnPressed = lanternButton.defaultBlockState().setValue(LanternButton.PRESSED, true);
        Vec3 lanternUnpressedAnchor = lanternButton.resolveParticleAnchor(anchorLevel, pos, lanternBtnUnpressed);
        Vec3 lanternPressedAnchor = lanternButton.resolveParticleAnchor(anchorLevel, pos, lanternBtnPressed);
        assertNotEquals(lanternUnpressedAnchor, lanternPressedAnchor,
                "LanternButton unpressed and pressed states have distinct particle anchors");

        assertUseWithoutItemUsesPostToggleAnchor(
                "LanternButton OFF->ON", lanternBtnUnpressed, true, pos, hit, lanternPressedAnchor, lanternUnpressedAnchor
        );

        LanternButton lanternLever = (LanternButton) InfinityButtonsBlocks.LANTERN_LEVER.get();
        BlockState lanternLeverUnpressed = lanternLever.defaultBlockState().setValue(LanternButton.PRESSED, false);
        BlockState lanternLeverPressed = lanternLever.defaultBlockState().setValue(LanternButton.PRESSED, true);
        assertUseWithoutItemUsesPostToggleAnchor(
                "LanternLever OFF->ON", lanternLeverUnpressed, true, pos, hit, lanternPressedAnchor, lanternUnpressedAnchor
        );
        assertUseWithoutItemUsesPostToggleAnchor(
                "LanternLever ON->OFF", lanternLeverPressed, false, pos, hit, lanternUnpressedAnchor, lanternPressedAnchor
        );
    }

    private static void assertUseWithoutItemUsesPostToggleAnchor(
            String label,
            BlockState initialState,
            boolean targetPressed,
            BlockPos pos,
            BlockHitResult hit,
            Vec3 expectedAnchor,
            Vec3 preToggleAnchor
    ) {
        double spread = targetPressed ? 0.18d : 0.12d;
        double epsilon = 1.0e-9;
        double sumX = 0.0d;
        double sumY = 0.0d;
        double sumZ = 0.0d;
        int totalParticles = 0;

        for (int sample = 0; sample < 24; sample++) {
            RecordingClientLevel serverLevel = RecordingClientLevel.createServerSide(
                    Level.OVERWORLD, 100L + sample, 1000L + sample
            );
            serverLevel.setBlockState(pos, initialState);
            initialState.useWithoutItem(serverLevel, null, hit);

            BlockState postToggleState = serverLevel.getBlockState(pos);
            assertNotEquals(initialState, postToggleState,
                    () -> label + " must update BlockState to post-toggle PRESSED state");
            assertEquals(1, serverLevel.blockEvents().size(),
                    () -> label + " must emit a single server-side blockEvent");
            RecordingClientLevel.RecordedBlockEvent event = serverLevel.blockEvents().get(0);
            assertEquals(
                    targetPressed ? ButtonFeedbackHelper.BLOCK_EVENT_PRESS : ButtonFeedbackHelper.BLOCK_EVENT_RELEASE,
                    event.eventId(),
                    () -> label + " must emit matching press/release blockEvent id"
            );

            RecordingClientLevel clientLevel = RecordingClientLevel.create(
                    Level.OVERWORLD, 100L + sample, 2000L + sample
            );
            clientLevel.setBlockState(pos, postToggleState);
            assertTrue(postToggleState.triggerEvent(clientLevel, pos, event.eventId(), event.eventParam()),
                    () -> label + " client triggerEvent must handle blockEvent");

            assertFalse(clientLevel.particles().isEmpty(),
                    () -> label + " must spawn interaction particles on client triggerEvent");
            for (RecordingClientLevel.RecordedParticle particle : clientLevel.particles()) {
                assertTrue(Math.abs(particle.x() - expectedAnchor.x) <= spread + epsilon,
                        () -> label + " particle X=" + particle.x() + " outside post-toggle anchor " + expectedAnchor);
                assertTrue(Math.abs(particle.y() - expectedAnchor.y) <= (spread * 0.5d) + epsilon,
                        () -> label + " particle Y=" + particle.y() + " outside post-toggle anchor " + expectedAnchor);
                assertTrue(Math.abs(particle.z() - expectedAnchor.z) <= spread + epsilon,
                        () -> label + " particle Z=" + particle.z() + " outside post-toggle anchor " + expectedAnchor);
                sumX += particle.x();
                sumY += particle.y();
                sumZ += particle.z();
                totalParticles++;
            }
        }

        Vec3 meanPos = new Vec3(sumX / totalParticles, sumY / totalParticles, sumZ / totalParticles);
        double distToExpected = meanPos.distanceTo(expectedAnchor);
        double distToPreToggle = meanPos.distanceTo(preToggleAnchor);
        assertTrue(distToExpected < distToPreToggle,
                () -> label + " particle centroid " + meanPos + " must be closer to post-toggle anchor "
                        + expectedAnchor + " (dist=" + distToExpected + ") than pre-toggle anchor "
                        + preToggleAnchor + " (dist=" + distToPreToggle + ")");
    }

    @Test
    void testMultiplayerManualUseAndTriggerEventAvoidDoublePlayback(@TempDir Path tempDir) throws Exception {
        // 1. SafeEmergencyButton cover open/close via triggerEvent
        SafeEmergencyButton safe = (SafeEmergencyButton) InfinityButtonsBlocks.WHITE_SAFE_EMERGENCY_BUTTON.get();
        BlockState safeState = safe.defaultBlockState();
        RecordingClientLevel clientLevel = RecordingClientLevel.create(Level.OVERWORLD, 100L, 31L);

        assertTrue(safeState.triggerEvent(clientLevel, BlockPos.ZERO, ButtonFeedbackHelper.BLOCK_EVENT_COVER_OPEN, 0));
        assertEquals(1, clientLevel.localSounds().size(), "Cover open blockEvent must play glass sound once");
        assertSame(SoundEvents.GLASS_HIT, clientLevel.localSounds().get(0).sound());
        assertEquals(SafeEmergencyButton.COVER_OPEN_PARTICLE_BASE_COUNT, clientLevel.particles().size());

        clientLevel.clearRecorded();
        assertTrue(safeState.triggerEvent(clientLevel, BlockPos.ZERO, ButtonFeedbackHelper.BLOCK_EVENT_COVER_CLOSE, 0));
        assertEquals(1, clientLevel.localSounds().size(), "Cover close blockEvent must play glass sound once");
        assertSame(SoundEvents.GLASS_HIT, clientLevel.localSounds().get(0).sound());
        assertEquals(SafeEmergencyButton.COVER_CLOSE_PARTICLE_BASE_COUNT, clientLevel.particles().size());

        // 2. When enhancedButtonSounds is disabled, cover open/close still spawns particles but suppresses glass sound
        InfinityButtonsConfig.saveClient(tempDir, new InfinityButtonsConfig.ClientConfig(false, true, true, true, true, false));
        InfinityButtonsConfig.loadClient(tempDir);
        clientLevel.clearRecorded();
        assertTrue(safeState.triggerEvent(clientLevel, BlockPos.ZERO, ButtonFeedbackHelper.BLOCK_EVENT_COVER_OPEN, 0));
        assertTrue(clientLevel.localSounds().isEmpty(), "Cover open glass sound must respect enhancedButtonSounds=false");
        assertEquals(SafeEmergencyButton.COVER_OPEN_PARTICLE_BASE_COUNT, clientLevel.particles().size());
    }

    @Test
    void testSpawnParticleBurstVelocityModesAndGuards(@TempDir Path tempDir) throws IOException {
        RecordingClientLevel clientLevel = RecordingClientLevel.create(Level.OVERWORLD, 100L, 37L);

        int isoCount = ButtonFeedbackHelper.spawnParticleBurst(
                clientLevel, ParticleTypes.CRIT, 1.5, 65.5, 2.5, 10, 0.1, 0.1, 0.05, 0.05,
                ButtonFeedbackHelper.BurstVelocityMode.ISOTROPIC
        );
        assertEquals(10, isoCount);
        assertEquals(10, clientLevel.particles().size());
        for (RecordingClientLevel.RecordedParticle p : clientLevel.particles()) {
            assertTrue(Math.abs(p.xSpeed()) <= 0.05001);
            assertTrue(Math.abs(p.ySpeed()) <= 0.05001);
            assertTrue(Math.abs(p.zSpeed()) <= 0.05001);
        }

        clientLevel.clearRecorded();
        int upwardCount = ButtonFeedbackHelper.spawnParticleBurst(
                clientLevel, ParticleTypes.FLAME, 1.5, 65.5, 2.5, 8, 0.1, 0.1, 0.06, 0.06,
                ButtonFeedbackHelper.BurstVelocityMode.UPWARD
        );
        assertEquals(8, upwardCount);
        for (RecordingClientLevel.RecordedParticle p : clientLevel.particles()) {
            assertTrue(p.ySpeed() >= -1e-6 && p.ySpeed() <= 0.06 + 1e-6);
        }

        clientLevel.clearRecorded();
        int narrowCount = ButtonFeedbackHelper.spawnParticleBurst(
                clientLevel, ParticleTypes.END_ROD, 1.5, 65.5, 2.5, 8, 0.1, 0.1, 0.08, 0.08,
                ButtonFeedbackHelper.BurstVelocityMode.UPWARD_NARROW
        );
        assertEquals(8, narrowCount);
        for (RecordingClientLevel.RecordedParticle p : clientLevel.particles()) {
            assertTrue(Math.abs(p.xSpeed()) <= 0.08 * 0.5 + 1e-6);
            assertTrue(Math.abs(p.zSpeed()) <= 0.08 * 0.5 + 1e-6);
            assertTrue(p.ySpeed() >= -1e-6 && p.ySpeed() <= 0.08 + 1e-6);
        }

        // Guard checks: baseCount <= 0, null inputs, ParticleStatus.MINIMAL, interactionParticles=false
        assertEquals(0, ButtonFeedbackHelper.spawnParticleBurst(
                clientLevel, ParticleTypes.CRIT, 1.5, 65.5, 2.5, 0, 0.1, 0.1, 0.05, 0.05,
                ButtonFeedbackHelper.BurstVelocityMode.ISOTROPIC
        ));
        assertEquals(0, ButtonFeedbackHelper.spawnParticleBurst(
                null, ParticleTypes.CRIT, 1.5, 65.5, 2.5, 4, 0.1, 0.1, 0.05, 0.05,
                ButtonFeedbackHelper.BurstVelocityMode.ISOTROPIC
        ));
        assertEquals(0, ButtonFeedbackHelper.spawnParticleBurst(
                clientLevel, null, 1.5, 65.5, 2.5, 4, 0.1, 0.1, 0.05, 0.05,
                ButtonFeedbackHelper.BurstVelocityMode.ISOTROPIC
        ));

        ButtonFeedbackHelper.setClientParticleCountScaler(count -> ClientParticleHelper.scaleParticleCount(count, ParticleStatus.MINIMAL));
        assertEquals(0, ButtonFeedbackHelper.spawnParticleBurst(
                clientLevel, ParticleTypes.CRIT, 1.5, 65.5, 2.5, 6, 0.1, 0.1, 0.05, 0.05,
                ButtonFeedbackHelper.BurstVelocityMode.ISOTROPIC
        ));

        ButtonFeedbackHelper.setClientParticleCountScaler(count -> ClientParticleHelper.scaleParticleCount(count, ParticleStatus.ALL));
        InfinityButtonsConfig.saveClient(tempDir, new InfinityButtonsConfig.ClientConfig(false, true, true, true, false, true));
        InfinityButtonsConfig.loadClient(tempDir);
        assertEquals(0, ButtonFeedbackHelper.spawnParticleBurst(
                clientLevel, ParticleTypes.CRIT, 1.5, 65.5, 2.5, 6, 0.1, 0.1, 0.05, 0.05,
                ButtonFeedbackHelper.BurstVelocityMode.ISOTROPIC
        ));
    }

    @Test
    void testSecretButtonResolveParticleAnchorPreservesFullBlockAndAdaptsNonFullShapes() {
        RecordingClientLevel clientLevel = RecordingClientLevel.create(Level.OVERWORLD, 100L, 41L);
        BlockPos pos = new BlockPos(5, 70, -3);

        PlankSecretButton plankSecret = constructTestBlock(
                () -> new PlankSecretButton(testBlockProperties("test_anchor_plank_secret"), Blocks.OAK_PLANKS)
        );
        BookshelfSecretButton bookshelfSecret = constructTestBlock(
                () -> new BookshelfSecretButton(testBlockProperties("test_anchor_bookshelf_secret"), Blocks.BOOKSHELF)
        );
        for (AbstractSecretButton fullSecret : List.of(plankSecret, bookshelfSecret)) {
            for (Direction facing : Direction.Plane.HORIZONTAL) {
                for (boolean pressed : new boolean[]{false, true}) {
                    BlockState state = fullSecret.defaultBlockState()
                            .setValue(AbstractSecretButton.FACING, facing)
                            .setValue(AbstractSecretButton.PRESSED, pressed);
                    Vec3 anchor = fullSecret.resolveParticleAnchor(clientLevel, pos, state);
                    assertEquals(pos.getX() + 0.5d + 0.52d * facing.getStepX(), anchor.x, 1e-6);
                    assertEquals(pos.getY() + 0.5d, anchor.y, 1e-6);
                    assertEquals(pos.getZ() + 0.5d + 0.52d * facing.getStepZ(), anchor.z, 1e-6);
                }
            }
        }

        McwLightsSecretButton ceilingLight = constructTestBlock(() -> new McwLightsSecretButton(
                testBlockProperties("test_anchor_mcw_ceiling_light"),
                McwLightsSecretButton.Variant.CEILING_LIGHT,
                () -> Blocks.REDSTONE_LAMP
        ));
        GalosphereSecretButton pinkSaltLamp = constructTestBlock(() -> new GalosphereSecretButton(
                testBlockProperties("test_anchor_galosphere_pink_salt"),
                GalosphereSecretButton.Variant.PINK_SALT_LAMP,
                () -> Blocks.AMETHYST_BLOCK
        ));
        for (AbstractSecretButton nonFullSecret : List.of(ceilingLight, pinkSaltLamp)) {
            for (Direction facing : Direction.Plane.HORIZONTAL) {
                BlockState state = nonFullSecret.defaultBlockState()
                        .setValue(AbstractSecretButton.FACING, facing)
                        .setValue(AbstractSecretButton.PRESSED, false);
                AABB bounds = state.getShape(EmptyBlockGetter.INSTANCE, pos).bounds();
                double expectedX = switch (facing) {
                    case WEST -> pos.getX() + bounds.minX - 0.02d;
                    case EAST -> pos.getX() + bounds.maxX + 0.02d;
                    default -> pos.getX() + (bounds.minX + bounds.maxX) * 0.5d;
                };
                double expectedY = pos.getY() + (bounds.minY + bounds.maxY) * 0.5d;
                double expectedZ = switch (facing) {
                    case NORTH -> pos.getZ() + bounds.minZ - 0.02d;
                    case SOUTH -> pos.getZ() + bounds.maxZ + 0.02d;
                    default -> pos.getZ() + (bounds.minZ + bounds.maxZ) * 0.5d;
                };
                Vec3 anchor = nonFullSecret.resolveParticleAnchor(clientLevel, pos, state);
                assertEquals(expectedX, anchor.x, 1e-6);
                assertEquals(expectedY, anchor.y, 1e-6);
                assertEquals(expectedZ, anchor.z, 1e-6);

                Vec3 nullLevelAnchor = nonFullSecret.resolveParticleAnchor(null, pos, state);
                assertEquals(anchor, nullLevelAnchor);
            }
        }
    }

    private static Method findDeclaredMethodInHierarchy(Class<?> type, String name, Class<?>... parameterTypes)
            throws NoSuchMethodException {
        Class<?> current = type;
        while (current != null) {
            try {
                return current.getDeclaredMethod(name, parameterTypes);
            } catch (NoSuchMethodException ignored) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchMethodException(type.getName() + "#" + name);
    }

    private static void assertValidProfile(ButtonFeedbackProfile profile, String label) {
        assertNotNull(profile, () -> "Null ButtonFeedbackProfile for " + label);
        assertNotNull(profile.resolvePrimarySound(true), () -> "Null press sound for " + label);
        assertNotNull(profile.resolvePrimarySound(false), () -> "Null release sound for " + label);
        assertNotNull(profile.resolveSecondarySound(), () -> "Null secondary sound for " + label);
        assertNotNull(profile.resolveParticle(true), () -> "Null press particle for " + label);
        assertNotNull(profile.resolveParticle(false), () -> "Null release particle for " + label);
        assertTrue(profile.particleCount(true) > 0, () -> "Expected positive press particle count for " + label);
        assertTrue(profile.particleCount(false) > 0, () -> "Expected positive release particle count for " + label);
    }

    private static SoundEvent invokeClickSound(Block block, boolean pressed) throws Exception {
        Method method = findClickSoundMethod(block.getClass());
        method.setAccessible(true);
        return (SoundEvent) method.invoke(block, pressed);
    }

    private static Path findRepositoryRoot() {
        Path current = Path.of("").toAbsolutePath();
        while (current != null) {
            if (Files.isDirectory(current.resolve("src/main/resources/assets/infinitybuttons"))) {
                return current;
            }
            current = current.getParent();
        }
        throw new IllegalStateException("Could not locate repository root");
    }

    private static void assertClickSounds(Block block, SoundEvent expectedOn, SoundEvent expectedOff) throws Exception {
        Method method = findClickSoundMethod(block.getClass());
        method.setAccessible(true);
        SoundEvent actualOn = (SoundEvent) method.invoke(block, true);
        SoundEvent actualOff = (SoundEvent) method.invoke(block, false);
        assertSame(expectedOn, actualOn, () -> "Expected ON click sound for " + block.getClass().getSimpleName());
        assertSame(expectedOff, actualOff, () -> "Expected OFF click sound for " + block.getClass().getSimpleName());
    }

    private static Method findClickSoundMethod(Class<?> type) throws NoSuchMethodException {
        Class<?> current = type;
        while (current != null) {
            try {
                return current.getDeclaredMethod("getClickSound", boolean.class);
            } catch (NoSuchMethodException ignored) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchMethodException("getClickSound(boolean) not found on " + type.getName());
    }

    private static final class RecordingServerLevel extends ServerLevel {
        private RandomSource fixedRandom;
        private Map<BlockPos, BlockState> states;
        int destroyBlockCalls;
        boolean lastDestroyDropBlock;
        int soundCalls;
        int blockEventCalls;
        int particleCalls;

        private RecordingServerLevel() {
            super(null, null, null, null, null, null, null, false, 0L, List.of(), false, null);
            throw new AssertionError("Use RecordingServerLevel.create(...)");
        }

        static RecordingServerLevel create(long randomSeed) {
            try {
                Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
                java.lang.reflect.Field theUnsafeField = unsafeClass.getDeclaredField("theUnsafe");
                theUnsafeField.setAccessible(true);
                Object unsafe = theUnsafeField.get(null);
                Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
                RecordingServerLevel level = (RecordingServerLevel) allocateInstance.invoke(unsafe, RecordingServerLevel.class);
                level.fixedRandom = RandomSource.create(randomSeed);
                level.states = new java.util.HashMap<>();

                java.lang.reflect.Field isClientSideField = Level.class.getDeclaredField("isClientSide");
                isClientSideField.setAccessible(true);
                isClientSideField.setBoolean(level, false);

                java.lang.reflect.Field randomField = Level.class.getDeclaredField("random");
                randomField.setAccessible(true);
                randomField.set(level, level.fixedRandom);
                return level;
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException("Failed to allocate RecordingServerLevel via Unsafe", e);
            }
        }

        void setBlockState(BlockPos pos, BlockState state) {
            this.states.put(pos.immutable(), state);
        }

        @Override
        public boolean isClientSide() {
            return false;
        }

        @Override
        public RandomSource getRandom() {
            return this.fixedRandom;
        }

        @Override
        public BlockState getBlockState(BlockPos pos) {
            return this.states.getOrDefault(pos, Blocks.AIR.defaultBlockState());
        }

        @Override
        public boolean setBlock(BlockPos pos, BlockState state, int flags) {
            this.states.put(pos.immutable(), state);
            return true;
        }

        @Override
        public boolean setBlock(BlockPos pos, BlockState state, int flags, int recursionLeft) {
            this.states.put(pos.immutable(), state);
            return true;
        }

        @Override
        public void updateNeighborsAt(BlockPos pos, Block block) {
        }

        @Override
        public boolean destroyBlock(BlockPos pos, boolean dropBlock, @org.jetbrains.annotations.Nullable Entity entity, int recursionLeft) {
            this.destroyBlockCalls++;
            this.lastDestroyDropBlock = dropBlock;
            this.states.put(pos.immutable(), Blocks.AIR.defaultBlockState());
            return true;
        }

        @Override
        public void playSound(
                //? if >=1.21.5 {
                /*@org.jetbrains.annotations.Nullable Entity player,
                *///?} else {
                @org.jetbrains.annotations.Nullable Player player,
                //?}
                BlockPos pos,
                SoundEvent sound,
                SoundSource source,
                float volume,
                float pitch
        ) {
            this.soundCalls++;
        }

        @Override
        public void blockEvent(BlockPos pos, Block block, int eventId, int eventParam) {
            this.blockEventCalls++;
        }

        @Override
        public void addParticle(
                ParticleOptions particle,
                double x,
                double y,
                double z,
                double xSpeed,
                double ySpeed,
                double zSpeed
        ) {
            this.particleCalls++;
        }

        @Override
        public <T extends ParticleOptions> int sendParticles(
                T type,
                double posX,
                double posY,
                double posZ,
                int particleCount,
                double xOffset,
                double yOffset,
                double zOffset,
                double speed
        ) {
            this.particleCalls += Math.max(1, particleCount);
            return 0;
        }
    }
}
