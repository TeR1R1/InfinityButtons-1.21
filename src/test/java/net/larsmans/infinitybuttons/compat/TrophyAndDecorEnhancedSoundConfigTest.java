package net.larsmans.infinitybuttons.compat;

import net.larsmans.infinitybuttons.BytecodeConstantPoolScanner;
import net.larsmans.infinitybuttons.BytecodeConstantPoolScanner.ConstantPoolSnapshot;
//? if >=1.21.4 {
/*import net.larsmans.infinitybuttons.InfinityButtons;
*///?}
import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.block.custom.button.DecorativePropButton;
import net.larsmans.infinitybuttons.block.custom.button.TrophyButton;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackProvider;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedOvenSecretButton;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedPropButton;
import net.larsmans.infinitybuttons.compat.mynethersdelight.NetherPropButton;
import net.larsmans.infinitybuttons.compat.mynethersdelight.NetherStoveSecretButton;
import net.larsmans.infinitybuttons.compat.mynethersdelight.NetherTrophyButton;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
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
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class TrophyAndDecorEnhancedSoundConfigTest {

    private static final String CLIENT_PACKAGE_PREFIX = "net/minecraft/client/";

    @AfterEach
    void tearDown() {
        InfinityButtonsConfig.resetDefaults();
    }

    @Test
    void testDecorativePropButtonRespectsEnhancedButtonSoundsToggle(@TempDir Path tempDir) throws Exception {
        NetherPropButton blazier = constructTestBlock(
                () -> new NetherPropButton(testBlockProperties("test_nether_blazier"), NetherPropButton.Style.BLAZIER)
        );
        HandcraftedPropButton goldenPot = constructTestBlock(
                () -> new HandcraftedPropButton(
                        testBlockProperties("test_handcrafted_golden_pot"),
                        HandcraftedPropButton.Style.GOLDEN_MEDIUM_POT
                )
        );

        assertEnhancedSoundToggleBehavior(
                blazier,
                SoundEvents.STONE_BUTTON_CLICK_ON,
                SoundEvents.STONE_BUTTON_CLICK_OFF,
                SoundEvents.FIRECHARGE_USE,
                SoundEvents.FIRE_EXTINGUISH,
                tempDir
        );
        assertEnhancedSoundToggleBehavior(
                goldenPot,
                SoundEvents.STONE_BUTTON_CLICK_ON,
                SoundEvents.STONE_BUTTON_CLICK_OFF,
                SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundEvents.AMETHYST_BLOCK_STEP,
                tempDir
        );
    }

    @Test
    void testTrophyButtonRespectsEnhancedButtonSoundsToggle(@TempDir Path tempDir) throws Exception {
        NetherTrophyButton goldenTrophy = constructTestBlock(
                () -> new NetherTrophyButton(
                        testBlockProperties("test_golden_trophy"),
                        NetherTrophyButton.Variant.GOLDEN
                )
        );
        NetherTrophyButton zoglinTrophy = constructTestBlock(
                () -> new NetherTrophyButton(
                        testBlockProperties("test_zoglin_trophy"),
                        NetherTrophyButton.Variant.ZOGLIN
                )
        );

        assertEnhancedSoundToggleBehavior(
                goldenTrophy,
                SoundEvents.STONE_BUTTON_CLICK_ON,
                SoundEvents.STONE_BUTTON_CLICK_OFF,
                SoundEvents.AMETHYST_BLOCK_CHIME,
                SoundEvents.AMETHYST_BLOCK_STEP,
                2,
                tempDir
        );
        assertEnhancedSoundToggleBehavior(
                zoglinTrophy,
                SoundEvents.NETHER_WOOD_BUTTON_CLICK_ON,
                SoundEvents.NETHER_WOOD_BUTTON_CLICK_OFF,
                SoundEvents.ZOGLIN_AMBIENT,
                SoundEvents.SOUL_SAND_STEP,
                2,
                tempDir
        );
    }

    @Test
    void testNetherStoveSecretButtonRespectsEnhancedButtonSoundsToggle(@TempDir Path tempDir) throws Exception {
        NetherStoveSecretButton stoveButton = constructTestBlock(
                () -> new NetherStoveSecretButton(
                        testBlockProperties("test_nether_stove_secret"),
                        () -> Blocks.NETHER_BRICKS
                )
        );

        assertEnhancedSoundToggleBehavior(
                stoveButton,
                SoundEvents.STONE_BUTTON_CLICK_ON,
                SoundEvents.STONE_BUTTON_CLICK_OFF,
                SoundEvents.BLASTFURNACE_FIRE_CRACKLE,
                SoundEvents.FIRE_EXTINGUISH,
                tempDir
        );
    }

    @Test
    void testHandcraftedOvenSecretButtonRespectsEnhancedButtonSoundsToggle(@TempDir Path tempDir) throws Exception {
        HandcraftedOvenSecretButton ovenButton = constructTestBlock(
                () -> new HandcraftedOvenSecretButton(
                        testBlockProperties("test_handcrafted_oven_secret"),
                        () -> Blocks.FURNACE
                )
        );

        assertEnhancedSoundToggleBehavior(
                ovenButton,
                SoundEvents.STONE_BUTTON_CLICK_ON,
                SoundEvents.STONE_BUTTON_CLICK_OFF,
                SoundEvents.FURNACE_FIRE_CRACKLE,
                SoundEvents.IRON_TRAPDOOR_CLOSE,
                tempDir
        );
    }

    @Test
    void testAllFiveConcreteButtonsImplementMaterialFeedbackProfiles() {
        for (NetherTrophyButton.Variant variant : NetherTrophyButton.Variant.values()) {
            NetherTrophyButton block = constructTestBlock(
                    () -> new NetherTrophyButton(
                            testBlockProperties("test_feedback_trophy_" + variant.getSerializedName()),
                            variant
                    )
            );
            assertTrue(block instanceof MaterialFeedbackProvider);
            MaterialFeedbackType expected = variant == NetherTrophyButton.Variant.GOLDEN
                    ? MaterialFeedbackType.CRYSTAL
                    : MaterialFeedbackType.WOOD;
            assertEquals(expected, block.getMaterialFeedbackType());
            assertNotNull(block.getMaterialFeedbackType().profile());
        }

        for (NetherPropButton.Style style : NetherPropButton.Style.values()) {
            NetherPropButton block = constructTestBlock(
                    () -> new NetherPropButton(
                            testBlockProperties("test_feedback_nether_prop_" + style.getSerializedName()),
                            style
                    )
            );
            assertTrue(block instanceof MaterialFeedbackProvider);
            assertEquals(MaterialFeedbackType.FLAME, block.getMaterialFeedbackType());
            assertNotNull(block.getMaterialFeedbackType().profile());
        }

        for (HandcraftedPropButton.Style style : HandcraftedPropButton.Style.values()) {
            HandcraftedPropButton block = constructTestBlock(
                    () -> new HandcraftedPropButton(
                            testBlockProperties("test_feedback_handcrafted_prop_" + style.getSerializedName()),
                            style
                    )
            );
            assertTrue(block instanceof MaterialFeedbackProvider);
            MaterialFeedbackType expected = (style == HandcraftedPropButton.Style.BERRY_JAM_JAR
                    || style == HandcraftedPropButton.Style.GOLDEN_MEDIUM_POT)
                    ? MaterialFeedbackType.CRYSTAL
                    : MaterialFeedbackType.STONE;
            assertEquals(expected, block.getMaterialFeedbackType());
            assertNotNull(block.getMaterialFeedbackType().profile());
        }

        NetherStoveSecretButton stoveButton = constructTestBlock(
                () -> new NetherStoveSecretButton(
                        testBlockProperties("test_feedback_nether_stove"),
                        () -> Blocks.NETHER_BRICKS
                )
        );
        assertTrue(stoveButton instanceof MaterialFeedbackProvider);
        assertEquals(MaterialFeedbackType.SECRET, stoveButton.getMaterialFeedbackType());
        assertNotNull(stoveButton.getMaterialFeedbackType().profile());

        HandcraftedOvenSecretButton ovenButton = constructTestBlock(
                () -> new HandcraftedOvenSecretButton(
                        testBlockProperties("test_feedback_handcrafted_oven"),
                        () -> Blocks.FURNACE
                )
        );
        assertTrue(ovenButton instanceof MaterialFeedbackProvider);
        assertEquals(MaterialFeedbackType.SECRET, ovenButton.getMaterialFeedbackType());
        assertNotNull(ovenButton.getMaterialFeedbackType().profile());
    }

    @Test
    void testTrophyPropAndSecretButtonsMaintainDualSidedIsolation() throws IOException {
        List<Class<?>> guardedAndConcreteClasses = List.of(
                DecorativePropButton.class,
                TrophyButton.class,
                NetherTrophyButton.class,
                NetherPropButton.class,
                HandcraftedPropButton.class,
                NetherStoveSecretButton.class,
                HandcraftedOvenSecretButton.class
        );

        for (Class<?> clazz : guardedAndConcreteClasses) {
            ConstantPoolSnapshot pool = BytecodeConstantPoolScanner.readConstantPoolForClass(clazz.getName());
            List<String> clientRefs = pool.findReferencesContaining(CLIENT_PACKAGE_PREFIX);
            assertTrue(
                    clientRefs.isEmpty(),
                    () -> "Common/compat button class " + clazz.getName()
                            + " must not reference " + CLIENT_PACKAGE_PREFIX + ", found: " + clientRefs
            );
        }
    }

    private static void assertEnhancedSoundToggleBehavior(
            Block block,
            SoundEvent expectedPrimaryOn,
            SoundEvent expectedPrimaryOff,
            SoundEvent expectedExtraOn,
            SoundEvent expectedExtraOff,
            Path tempDir
    ) throws Exception {
        assertEnhancedSoundToggleBehavior(
                block,
                expectedPrimaryOn,
                expectedPrimaryOff,
                expectedExtraOn,
                expectedExtraOff,
                3,
                tempDir
        );
    }

    private static void assertEnhancedSoundToggleBehavior(
            Block block,
            SoundEvent expectedPrimaryOn,
            SoundEvent expectedPrimaryOff,
            SoundEvent expectedExtraOn,
            SoundEvent expectedExtraOff,
            int expectedEnhancedSoundCount,
            Path tempDir
    ) throws Exception {
        int extraIndex = expectedEnhancedSoundCount - 1;

        // 1. Client with enhancedButtonSounds = true (default): primary + enhanced layer(s).
        InfinityButtonsConfig.resetDefaults();
        List<RecordedSound> enabledClientPress = invokePlayClickSound(block, true, true);
        assertEquals(
                expectedEnhancedSoundCount,
                enabledClientPress.size(),
                () -> block.getClass().getSimpleName() + " should play "
                        + expectedEnhancedSoundCount + " sounds on client press when enabled"
        );
        assertSame(expectedPrimaryOn, enabledClientPress.get(0).sound());
        assertSame(expectedExtraOn, enabledClientPress.get(extraIndex).sound());

        List<RecordedSound> enabledClientRelease = invokePlayClickSound(block, true, false);
        assertEquals(
                expectedEnhancedSoundCount,
                enabledClientRelease.size(),
                () -> block.getClass().getSimpleName() + " should play "
                        + expectedEnhancedSoundCount + " sounds on client release when enabled"
        );
        assertSame(expectedPrimaryOff, enabledClientRelease.get(0).sound());
        assertSame(expectedExtraOff, enabledClientRelease.get(extraIndex).sound());

        // 2. Client with enhancedButtonSounds = false: only primary click sound, no secondary or accent sound.
        InfinityButtonsConfig.saveClient(
                tempDir,
                new InfinityButtonsConfig.ClientConfig(false, true, true, true, true, false)
        );
        InfinityButtonsConfig.loadClient(tempDir);

        List<RecordedSound> disabledClientPress = invokePlayClickSound(block, true, true);
        assertEquals(
                1,
                disabledClientPress.size(),
                () -> block.getClass().getSimpleName() + " should play only primary sound on client press when disabled"
        );
        assertSame(expectedPrimaryOn, disabledClientPress.get(0).sound());

        List<RecordedSound> disabledClientRelease = invokePlayClickSound(block, true, false);
        assertEquals(
                1,
                disabledClientRelease.size(),
                () -> block.getClass().getSimpleName() + " should play only primary sound on client release when disabled"
        );
        assertSame(expectedPrimaryOff, disabledClientRelease.get(0).sound());

        // 3. Server with enhancedButtonSounds = false: server dispatch remains unaffected.
        List<RecordedSound> serverPress = invokePlayClickSound(block, false, true);
        assertEquals(
                expectedEnhancedSoundCount,
                serverPress.size(),
                () -> block.getClass().getSimpleName() + " server press dispatch must remain unaffected by client toggle"
        );
        assertSame(expectedPrimaryOn, serverPress.get(0).sound());
        assertSame(expectedExtraOn, serverPress.get(extraIndex).sound());

        List<RecordedSound> serverRelease = invokePlayClickSound(block, false, false);
        assertEquals(
                expectedEnhancedSoundCount,
                serverRelease.size(),
                () -> block.getClass().getSimpleName() + " server release dispatch must remain unaffected by client toggle"
        );
        assertSame(expectedPrimaryOff, serverRelease.get(0).sound());
        assertSame(expectedExtraOff, serverRelease.get(extraIndex).sound());
    }

    private static List<RecordedSound> invokePlayClickSound(
            Block block,
            boolean clientSide,
            boolean pressed
    ) throws Exception {
        List<RecordedSound> recorded = new ArrayList<>();
        LevelAccessor level = createSoundRecordingLevel(
                clientSide,
                RandomSource.create(2026L),
                block.defaultBlockState(),
                recorded
        );
        Method method = findPlayClickSoundMethod(block.getClass());
        method.setAccessible(true);
        method.invoke(block, null, level, BlockPos.ZERO, pressed);
        return recorded;
    }

    private static Method findPlayClickSoundMethod(Class<?> type) throws NoSuchMethodException {
        Class<?> current = type;
        while (current != null) {
            try {
                return current.getDeclaredMethod(
                        "playClickSound",
                        Player.class,
                        LevelAccessor.class,
                        BlockPos.class,
                        boolean.class
                );
            } catch (NoSuchMethodException ignored) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchMethodException("playClickSound not found on " + type.getName());
    }

    private record RecordedSound(SoundEvent sound, float volume, float pitch) {
    }

    private static LevelAccessor createSoundRecordingLevel(
            boolean clientSide,
            RandomSource random,
            BlockState blockState,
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

    private static BlockBehaviour.Properties testBlockProperties(String name) {
        BlockBehaviour.Properties props = BlockBehaviour.Properties.of();
        //? if >=1.21.4 {
        /*props.setId(ResourceKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, name)));
        *///?}
        return props;
    }
}
