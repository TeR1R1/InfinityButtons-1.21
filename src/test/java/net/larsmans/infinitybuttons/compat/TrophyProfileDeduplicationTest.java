package net.larsmans.infinitybuttons.compat;

//? if >=1.21.4 {
/*import net.larsmans.infinitybuttons.InfinityButtons;
*///?}
import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.block.custom.button.TrophyButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfile;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfiles;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedTrophyButton;
import net.larsmans.infinitybuttons.compat.mynethersdelight.HoglinTrophyButton;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
//? if >=1.21.4 {
/*import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class TrophyProfileDeduplicationTest {

    @AfterEach
    void tearDown() {
        InfinityButtonsConfig.resetDefaults();
    }

    @Test
    void testTrophyButtonsPlayPrimaryAndProfileSecondaryWithoutDuplicateAmbientSound() throws Exception {
        assertTrue(InfinityButtonsConfig.client().enhancedButtonSounds(),
                "enhancedButtonSounds should default to true");

        for (TrophyCase trophyCase : allTrophyCases()) {
            for (boolean clientSide : new boolean[]{true, false}) {
                assertEnhancedPlayback(trophyCase, clientSide, true);
                assertEnhancedPlayback(trophyCase, clientSide, false);
            }
        }
    }

    @Test
    void testTrophyButtonsPlayOnlyPrimarySoundOnClientWhenEnhancedSoundsDisabled(@TempDir Path tempDir)
            throws Exception {
        InfinityButtonsConfig.saveClient(
                tempDir,
                new InfinityButtonsConfig.ClientConfig(false, true, true, true, true, false)
        );
        InfinityButtonsConfig.loadClient(tempDir);
        assertFalse(InfinityButtonsConfig.client().enhancedButtonSounds(),
                "enhancedButtonSounds should be false after loading disabled config");

        for (TrophyCase trophyCase : allTrophyCases()) {
            assertPrimaryOnlyClientPlayback(trophyCase, true);
            assertPrimaryOnlyClientPlayback(trophyCase, false);
        }
    }

    private static void assertEnhancedPlayback(TrophyCase trophyCase, boolean clientSide, boolean pressed)
            throws Exception {
        List<RecordedSound> sounds = invokePlayClickSound(trophyCase.block(), clientSide, pressed);
        String phase = pressed ? "press" : "release";
        String side = clientSide ? "client" : "server";
        assertEquals(
                2,
                sounds.size(),
                () -> trophyCase.label() + " on " + side + " " + phase
                        + " must play exactly 2 sounds (primary + profile secondary), got " + sounds.size()
        );
        SoundEvent expectedPrimary = pressed ? trophyCase.expectedPressSound() : trophyCase.expectedReleaseSound();
        SoundEvent expectedSecondary = trophyCase.profile().resolveSecondarySound();
        assertSame(
                expectedPrimary,
                sounds.get(0).sound(),
                () -> trophyCase.label() + " primary sound mismatch on " + side + " " + phase
        );
        assertSame(
                expectedSecondary,
                sounds.get(1).sound(),
                () -> trophyCase.label() + " secondary sound mismatch on " + side + " " + phase
        );
    }

    private static void assertPrimaryOnlyClientPlayback(TrophyCase trophyCase, boolean pressed) throws Exception {
        List<RecordedSound> sounds = invokePlayClickSound(trophyCase.block(), true, pressed);
        String phase = pressed ? "press" : "release";
        assertEquals(
                1,
                sounds.size(),
                () -> trophyCase.label() + " on client " + phase
                        + " with enhancedButtonSounds=false must play exactly 1 primary sound, got " + sounds.size()
        );
        SoundEvent expectedPrimary = pressed ? trophyCase.expectedPressSound() : trophyCase.expectedReleaseSound();
        assertSame(
                expectedPrimary,
                sounds.get(0).sound(),
                () -> trophyCase.label() + " primary sound mismatch on client " + phase
        );
    }

    private static List<TrophyCase> allTrophyCases() {
        List<TrophyCase> cases = new ArrayList<>();
        for (HandcraftedTrophyButton.Style style : HandcraftedTrophyButton.Style.values()) {
            HandcraftedTrophyButton block = constructTestBlock(() -> new HandcraftedTrophyButton(
                    testBlockProperties("test_handcrafted_" + style.getSerializedName() + "_trophy_button"),
                    style
            ));
            ButtonFeedbackProfile profile = style.feedbackProfile();
            cases.add(new TrophyCase(
                    "HandcraftedTrophyButton." + style.name(),
                    block,
                    profile,
                    profile.resolvePrimarySound(true),
                    profile.resolvePrimarySound(false)
            ));
        }
        HoglinTrophyButton hoglin = constructTestBlock(() -> new HoglinTrophyButton(
                testBlockProperties("test_hoglin_trophy_button")
        ));
        cases.add(new TrophyCase(
                "HoglinTrophyButton",
                hoglin,
                ButtonFeedbackProfiles.TROPHY_HOGLIN,
                SoundEvents.NETHER_WOOD_BUTTON_CLICK_ON,
                SoundEvents.NETHER_WOOD_BUTTON_CLICK_OFF
        ));
        assertEquals(7, cases.size(), "Expected all 6 Handcrafted styles plus HoglinTrophyButton");
        return cases;
    }

    private static List<RecordedSound> invokePlayClickSound(TrophyButton block, boolean clientSide, boolean pressed)
            throws Exception {
        List<RecordedSound> recorded = new ArrayList<>();
        LevelAccessor level = createSoundRecordingLevel(clientSide, block.defaultBlockState(), RandomSource.create(42L), recorded);
        Method method = TrophyButton.class.getDeclaredMethod(
                "playClickSound",
                Player.class,
                LevelAccessor.class,
                BlockPos.class,
                boolean.class
        );
        method.setAccessible(true);
        method.invoke(block, null, level, BlockPos.ZERO, pressed);
        return recorded;
    }

    private static LevelAccessor createSoundRecordingLevel(
            boolean clientSide,
            BlockState blockState,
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

    private static BlockBehaviour.Properties testBlockProperties(String name) {
        BlockBehaviour.Properties props = BlockBehaviour.Properties.of();
        //? if >=1.21.4 {
        /*props.setId(ResourceKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, name)));
        *///?}
        return props;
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

    private record TrophyCase(
            String label,
            TrophyButton block,
            ButtonFeedbackProfile profile,
            SoundEvent expectedPressSound,
            SoundEvent expectedReleaseSound
    ) {
    }

    private record RecordedSound(SoundEvent sound, float volume, float pitch) {
    }
}
