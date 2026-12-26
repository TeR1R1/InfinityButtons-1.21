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
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightKitchenButton;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedTrophyButton;
import net.larsmans.infinitybuttons.compat.mynethersdelight.HoglinTrophyButton;
import net.larsmans.infinitybuttons.compat.supplementaries.CrankButton;
import net.larsmans.infinitybuttons.compat.supplementaries.FaucetButton;
import net.larsmans.infinitybuttons.compat.supplementaries.HourglassButton;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesMechanismButton;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import org.junit.jupiter.api.AfterEach;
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
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class ButtonFeedbackTest {

    private static final List<RecordedLocalSound> RECORDED_LOCAL_SOUNDS = new ArrayList<>();

    @AfterEach
    void tearDown() {
        InfinityButtonsConfig.resetDefaults();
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
    void testSupplementariesLayeredSoundRespectsEnhancedButtonSoundsToggle(@TempDir Path tempDir) throws Exception {
        assertTrue(ButtonFeedbackHelper.areEnhancedButtonSoundsEnabled(), "enhancedButtonSounds should default to true");

        Method playLocalLayeredSound = SupplementariesMechanismButton.class.getDeclaredMethod(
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
