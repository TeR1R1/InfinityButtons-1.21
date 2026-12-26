package net.larsmans.infinitybuttons;

import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.block.custom.Doorbell;
import net.larsmans.infinitybuttons.block.custom.DoorbellButton;
import net.larsmans.infinitybuttons.block.custom.LampButton;
import net.larsmans.infinitybuttons.block.custom.LanternButton;
import net.larsmans.infinitybuttons.block.custom.button.ArrowButton;
import net.larsmans.infinitybuttons.block.custom.button.CopperButton;
import net.larsmans.infinitybuttons.block.custom.button.DiamondButton;
import net.larsmans.infinitybuttons.block.custom.button.EmeraldButton;
import net.larsmans.infinitybuttons.block.custom.button.FallingButton;
import net.larsmans.infinitybuttons.block.custom.button.PrismarineButton;
import net.larsmans.infinitybuttons.block.custom.button.StickyCopperButton;
import net.larsmans.infinitybuttons.block.custom.button.StoneButton;
import net.larsmans.infinitybuttons.block.custom.button.WaxedCopperButton;
import net.larsmans.infinitybuttons.block.custom.button.WoodenButton;
import net.larsmans.infinitybuttons.block.custom.consolebutton.ConsoleButton;
import net.larsmans.infinitybuttons.block.custom.consolebutton.LargeConsoleButton;
import net.larsmans.infinitybuttons.block.custom.consolebutton.SmallConsoleButton;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.EmergencyButton;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SafeEmergencyButton;
import net.larsmans.infinitybuttons.block.custom.letterbutton.LetterButton;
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
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackProvider;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.larsmans.infinitybuttons.compat.bop.BopFantasyButton;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightKitchenButton;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedTrophyButton;
import net.larsmans.infinitybuttons.compat.mynethersdelight.HoglinTrophyButton;
import net.larsmans.infinitybuttons.compat.supplementaries.CrankButton;
import net.larsmans.infinitybuttons.compat.supplementaries.FaucetButton;
import net.larsmans.infinitybuttons.compat.supplementaries.HourglassButton;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class ButtonFeedbackTest {

    @AfterEach
    void tearDown() {
        InfinityButtonsConfig.resetDefaults();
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
                FarmersDelightKitchenButton.class,
                HandcraftedTrophyButton.class,
                HoglinTrophyButton.class,
                CrankButton.class,
                FaucetButton.class,
                HourglassButton.class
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
        assertEquals(2, serverSounds.size(), "Server-side sound dispatch must remain unaffected by client enhancedButtonSounds toggle");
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
                int expectedServerCount = expectedBopEnhancedSoundCount(variant, pressed);
                assertEquals(
                        expectedServerCount,
                        serverSounds.size(),
                        () -> "Expected " + expectedServerCount + " sounds on server regardless of client toggle for "
                                + variant + " pressed=" + pressed
                );
                assertSame(
                        expectedPrimary,
                        serverSounds.get(0).sound(),
                        () -> "Expected primary click sound first on server for " + variant + " pressed=" + pressed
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

    private static <T extends Block> T constructTestBlock(Supplier<T> factory) {
        if (!(BuiltInRegistries.BLOCK instanceof MappedRegistry<?> mappedRegistry)) {
            return factory.get();
        }
        try {
            Field frozenField = MappedRegistry.class.getDeclaredField("frozen");
            frozenField.setAccessible(true);
            boolean wasFrozen = frozenField.getBoolean(mappedRegistry);
            if (!wasFrozen) {
                return factory.get();
            }
            Field intrusiveField = MappedRegistry.class.getDeclaredField("unregisteredIntrusiveHolders");
            intrusiveField.setAccessible(true);
            frozenField.setBoolean(mappedRegistry, false);
            try {
                T block = factory.get();
                Object holders = intrusiveField.get(mappedRegistry);
                if (holders instanceof Map<?, ?> holderMap) {
                    holderMap.remove(block);
                }
                return block;
            } finally {
                frozenField.setBoolean(mappedRegistry, true);
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to construct test block on frozen registry", e);
        }
    }

    private record RecordedSound(SoundEvent sound, float volume, float pitch) {
    }

    private static LevelAccessor createSoundRecordingLevel(
            boolean clientSide,
            RandomSource random,
            List<RecordedSound> recorded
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
}
