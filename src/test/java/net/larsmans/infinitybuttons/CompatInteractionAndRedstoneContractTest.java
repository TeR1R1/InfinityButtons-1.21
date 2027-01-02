package net.larsmans.infinitybuttons;

import net.larsmans.infinitybuttons.block.custom.emergencybutton.SEBStateEnum;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SafeEmergencyButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.client.RecordingClientLevel;
import net.larsmans.infinitybuttons.compat.core.CompatModuleRegistrar;
import net.larsmans.infinitybuttons.compat.friendsandfoes.FriendsAndFoesCompat;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
//? if >=1.21.5 {
/*import net.minecraft.world.level.GameType;
*///?}
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Shared data-driven contract suite that traverses every compat block registry in
 * {@link TestBlockFactory#allCompatBlockRegistries()} to exercise real interaction
 * ({@code useWithoutItem}), weak/strong redstone signal output ({@code getSignal},
 * {@code getDirectSignal}), client/server {@code triggerEvent} feedback, and
 * {@link CompatModuleRegistrar} parity.
 */
@ExtendWith(MinecraftTestBootstrapExtension.class)
class CompatInteractionAndRedstoneContractTest {

    @BeforeEach
    void setUp() {
        InfinityButtonsConfig.resetDefaults();
        ButtonFeedbackHelper.resetClientParticleCountScaler();
    }

    @AfterEach
    void tearDown() {
        InfinityButtonsConfig.resetDefaults();
        ButtonFeedbackHelper.resetClientParticleCountScaler();
    }

    @Test
    void testCompatModuleRegistrarMatchesTestBlockFactoryRegistries() throws Exception {
        Field sharedModulesField = CompatModuleRegistrar.class.getDeclaredField("SHARED_MODULES");
        sharedModulesField.setAccessible(true);
        List<?> sharedModules = (List<?>) sharedModulesField.get(null);

        Set<String> registeredModIds = new HashSet<>();
        for (Object entry : sharedModules) {
            Method modIdMethod = entry.getClass().getDeclaredMethod("modId");
            modIdMethod.setAccessible(true);
            registeredModIds.add((String) modIdMethod.invoke(entry));
        }

        assertTrue(
                registeredModIds.contains(FriendsAndFoesCompat.FRIENDS_AND_FOES_MOD_ID),
                "CompatModuleRegistrar.SHARED_MODULES must include FriendsAndFoesCompat"
        );
        assertEquals(sharedModules.size(), registeredModIds.size(),
                "CompatModuleRegistrar.SHARED_MODULES must not contain duplicate mod IDs");

        List<IBRegistry<Block>> compatRegistries = TestBlockFactory.allCompatBlockRegistries();
        //? if neoforge {
        assertEquals(
                sharedModules.size() + 1,
                compatRegistries.size(),
                "NeoForge TestBlockFactory.allCompatBlockRegistries() must match SHARED_MODULES + TwilightForest"
        );
        //?} else {
        /*assertEquals(
                sharedModules.size(),
                compatRegistries.size(),
                "Fabric TestBlockFactory.allCompatBlockRegistries() must match SHARED_MODULES"
        );
        *///?}
    }

    @Test
    void testAllCompatBlocksInteractEmitRedstoneSignalAndHonorTriggerEventConfig(@TempDir Path tempDir) throws Exception {
        BlockPos pos = new BlockPos(4, 66, -5);

        int testedBlocks = 0;
        for (IBRegistry<Block> registry : TestBlockFactory.allCompatBlockRegistries()) {
            for (RegistryEntry<? extends Block> entry : registry.getEntries()) {
                String blockPath = entry.getId().getPath();
                Block block = TestBlockFactory.constructCompatTestBlock(entry);
                BlockState initialState = block.defaultBlockState();
                Direction hitFace = initialState.hasProperty(HorizontalDirectionalBlock.FACING)
                        ? initialState.getValue(HorizontalDirectionalBlock.FACING)
                        : Direction.UP;
                BlockHitResult hitResult = new BlockHitResult(Vec3.atCenterOf(pos), hitFace, pos, false);

                Method useWithoutItem = findMethodInHierarchy(
                        block.getClass(), "useWithoutItem",
                        BlockState.class, Level.class, BlockPos.class, Player.class, BlockHitResult.class);
                Method getSignal = findMethodInHierarchy(
                        block.getClass(), "getSignal",
                        BlockState.class, BlockGetter.class, BlockPos.class, Direction.class);
                Method getDirectSignal = findMethodInHierarchy(
                        block.getClass(), "getDirectSignal",
                        BlockState.class, BlockGetter.class, BlockPos.class, Direction.class);
                Method triggerEvent = findMethodInHierarchy(
                        block.getClass(), "triggerEvent",
                        BlockState.class, Level.class, BlockPos.class, int.class, int.class);

                // 1. Unpressed state must emit 0 weak and 0 strong redstone signal in all directions
                RecordingClientLevel serverLevel = RecordingClientLevel.createServerSide(Level.OVERWORLD, 100L, 19L);
                serverLevel.setBlockState(pos, initialState);
                assertEquals(0, maxSignal(getSignal, block, initialState, serverLevel, pos),
                        () -> "Unpressed compat block must emit 0 weak signal: " + blockPath);
                assertEquals(0, maxSignal(getDirectSignal, block, initialState, serverLevel, pos),
                        () -> "Unpressed compat block must emit 0 direct signal: " + blockPath);

                // 2. Real useWithoutItem on server level activates the block
                BlockState activatedState;
                if (block instanceof SafeEmergencyButton) {
                    TestPlayer sneakingPlayer = createTestPlayer(true);
                    InteractionResult openResult = (InteractionResult) useWithoutItem.invoke(
                            block, initialState, serverLevel, pos, sneakingPlayer, hitResult);
                    assertTrue(openResult.consumesAction(),
                            () -> "Sneak useWithoutItem on SafeEmergencyButton must open cover: " + blockPath);
                    BlockState openState = serverLevel.getBlockState(pos);
                    assertEquals(SEBStateEnum.OPEN, openState.getValue(SafeEmergencyButton.STATE),
                            () -> "First useWithoutItem on SafeEmergencyButton must open cover: " + blockPath);

                    TestPlayer standingPlayer = createTestPlayer(false);
                    InteractionResult pressResult = (InteractionResult) useWithoutItem.invoke(
                            block, openState, serverLevel, pos, standingPlayer, hitResult);
                    assertTrue(pressResult.consumesAction(),
                            () -> "Second useWithoutItem on SafeEmergencyButton must press button: " + blockPath);
                    activatedState = serverLevel.getBlockState(pos);
                    assertEquals(SEBStateEnum.PRESSED, activatedState.getValue(SafeEmergencyButton.STATE),
                            () -> "Second useWithoutItem on SafeEmergencyButton must enter PRESSED state: " + blockPath);
                } else {
                    InteractionResult firstResult = (InteractionResult) useWithoutItem.invoke(
                            block, initialState, serverLevel, pos, null, hitResult);
                    assertTrue(firstResult.consumesAction(),
                            () -> "Expected first useWithoutItem to consume action for " + blockPath);
                    activatedState = serverLevel.getBlockState(pos);
                    assertNotEquals(initialState, activatedState,
                            () -> "Server useWithoutItem must mutate block state for " + blockPath);
                }

                // 3. Activated state must emit full 15 weak and 15 direct redstone signal
                assertEquals(15, maxSignal(getSignal, block, activatedState, serverLevel, pos),
                        () -> "Activated compat block must emit weak redstone signal 15: " + blockPath);
                assertEquals(15, maxSignal(getDirectSignal, block, activatedState, serverLevel, pos),
                        () -> "Activated compat block must emit direct redstone signal 15: " + blockPath);

                // 4. Server-side triggerEvent must never spawn client particles or local enhanced sounds
                serverLevel.clearRecorded();
                triggerEvent.invoke(block, activatedState, serverLevel, pos, ButtonFeedbackHelper.BLOCK_EVENT_PRESS, 0);
                triggerEvent.invoke(block, initialState, serverLevel, pos, ButtonFeedbackHelper.BLOCK_EVENT_RELEASE, 0);
                assertTrue(serverLevel.particles().isEmpty(),
                        () -> "Server triggerEvent must not spawn client particles for " + blockPath);
                assertTrue(serverLevel.localSounds().isEmpty(),
                        () -> "Server triggerEvent must not play client local sounds for " + blockPath);

                // 5. Client-side triggerEvent with defaults enabled runs cleanly
                InfinityButtonsConfig.resetDefaults();
                RecordingClientLevel enabledClientLevel = RecordingClientLevel.create(Level.OVERWORLD, 100L, 19L);
                enabledClientLevel.setBlockState(pos, activatedState);
                boolean handledPress = (boolean) triggerEvent.invoke(
                        block, activatedState, enabledClientLevel, pos, ButtonFeedbackHelper.BLOCK_EVENT_PRESS, 0);
                assertTrue(handledPress,
                        () -> "Compat block must handle BLOCK_EVENT_PRESS in triggerEvent: " + blockPath);
                boolean handledRelease = (boolean) triggerEvent.invoke(
                        block, initialState, enabledClientLevel, pos, ButtonFeedbackHelper.BLOCK_EVENT_RELEASE, 0);
                assertTrue(handledRelease,
                        () -> "Compat block must handle BLOCK_EVENT_RELEASE in triggerEvent: " + blockPath);

                // 6. Client-side triggerEvent with enhancedButtonSounds=false & interactionParticles=false suppresses both
                InfinityButtonsConfig.saveClient(
                        tempDir,
                        new InfinityButtonsConfig.ClientConfig(false, true, true, true, false, false)
                );
                InfinityButtonsConfig.loadClient(tempDir);
                assertFalse(ButtonFeedbackHelper.areEnhancedButtonSoundsEnabled());
                assertFalse(ButtonFeedbackHelper.areInteractionParticlesEnabled());

                RecordingClientLevel disabledClientLevel = RecordingClientLevel.create(Level.OVERWORLD, 100L, 19L);
                disabledClientLevel.setBlockState(pos, activatedState);
                triggerEvent.invoke(
                        block, activatedState, disabledClientLevel, pos, ButtonFeedbackHelper.BLOCK_EVENT_PRESS, 0);
                triggerEvent.invoke(
                        block, initialState, disabledClientLevel, pos, ButtonFeedbackHelper.BLOCK_EVENT_RELEASE, 0);
                assertTrue(disabledClientLevel.particles().isEmpty(),
                        () -> "Client triggerEvent must suppress particles when interactionParticles=false for " + blockPath);
                assertTrue(disabledClientLevel.localSounds().isEmpty(),
                        () -> "Client triggerEvent must suppress local sounds when enhancedButtonSounds=false for " + blockPath);

                InfinityButtonsConfig.resetDefaults();
                testedBlocks++;
            }
        }

        assertTrue(testedBlocks > 200,
                "Expected > 200 compat blocks verified across all compat registries, got " + testedBlocks);
    }

    private static int maxSignal(
            Method signalMethod,
            Block block,
            BlockState state,
            BlockGetter level,
            BlockPos pos
    ) throws Exception {
        int max = 0;
        for (Direction direction : Direction.values()) {
            int signal = (int) signalMethod.invoke(block, state, level, pos, direction);
            if (signal > max) {
                max = signal;
            }
        }
        return max;
    }

    private static Method findMethodInHierarchy(Class<?> startClass, String name, Class<?>... parameterTypes)
            throws NoSuchMethodException {
        Class<?> current = startClass;
        while (current != null) {
            try {
                Method method = current.getDeclaredMethod(name, parameterTypes);
                method.setAccessible(true);
                return method;
            } catch (NoSuchMethodException ignored) {
                current = current.getSuperclass();
            }
        }
        throw new NoSuchMethodException(startClass.getName() + "#" + name);
    }

    private static TestPlayer createTestPlayer(boolean sneaking) throws Exception {
        Class<?> unsafeClass = Class.forName("sun.misc.Unsafe");
        Field theUnsafe = unsafeClass.getDeclaredField("theUnsafe");
        theUnsafe.setAccessible(true);
        Object unsafe = theUnsafe.get(null);
        Method allocateInstance = unsafeClass.getMethod("allocateInstance", Class.class);
        TestPlayer player = (TestPlayer) allocateInstance.invoke(unsafe, TestPlayer.class);
        player.sneaking = sneaking;
        player.testAbilities = new Abilities();
        return player;
    }

    private static class TestPlayer extends Player {
        boolean sneaking;
        Abilities testAbilities;

        private TestPlayer() {
            super(null, BlockPos.ZERO, 0.0f, null);
        }

        @Override
        public boolean isSpectator() {
            return false;
        }

        @Override
        public boolean isCreative() {
            return false;
        }

        //? if >=1.21.5 {
        /*@Override
        public GameType gameMode() {
            return GameType.SURVIVAL;
        }
        *///?}

        @Override
        public Abilities getAbilities() {
            return this.testAbilities;
        }

        @Override
        public boolean isShiftKeyDown() {
            return this.sneaking;
        }

        @Override
        public void displayClientMessage(Component message, boolean actionBar) {
            // No-op in headless contract tests
        }
    }
}
