package net.larsmans.infinitybuttons.compat.tomsstorage;

import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.TestBlockFactory;
import net.larsmans.infinitybuttons.block.custom.button.AbstractHorizontalButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfiles;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.larsmans.infinitybuttons.client.BlockRenderLayerHelper;
import net.larsmans.infinitybuttons.client.RecordingClientLevel;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class TomsStorageSecretButtonTest {

    @AfterEach
    void tearDown() {
        InfinityButtonsConfig.resetDefaults();
    }

    @Test
    void testAllFiveVariantsTimingTerminalFlagCodecShapeAndRenderLayer() {
        assertEquals(5, TomsStorageBlocks.BLOCKS.getEntries().size(),
                "Expected 5 Tom's Storage compat blocks");
        assertEquals(5, TomsStorageSecretButton.Variant.values().length,
                "Expected 5 TomsStorageSecretButton variants");

        for (RegistryEntry<? extends Block> entry : TomsStorageBlocks.BLOCKS.getEntries()) {
            Block rawBlock = TestBlockFactory.constructCompatTestBlock(entry);
            assertTrue(rawBlock instanceof TomsStorageSecretButton,
                    () -> "Expected TomsStorageSecretButton for " + entry.getId());
            assertTrue(rawBlock instanceof AbstractSecretButton,
                    () -> "Expected AbstractSecretButton for " + entry.getId());
            assertFalse(rawBlock instanceof EntityBlock,
                    () -> "Tom's Storage compat block must not be an EntityBlock: " + entry.getId());

            TomsStorageSecretButton button = (TomsStorageSecretButton) rawBlock;
            TomsStorageSecretButton.Variant variant = button.getVariant();
            assertEquals(variant.blockId(), entry.getId().getPath());
            assertFalse(button.hasRecessedPressedModel(),
                    () -> "Expected non-recessed pressed model for " + variant.blockId());
            assertNotNull(button.codec(), () -> "Expected non-null codec for " + variant.blockId());
            assertNull(BlockRenderLayerHelper.classify(button),
                    () -> "Expected opaque render layer (null) for " + variant.blockId());
            assertEquals(MaterialFeedbackType.SECRET, button.getMaterialFeedbackType());
            assertSame(variant.feedbackProfile(), button.getFeedbackProfile(button.defaultBlockState()));

            boolean expectedTerminal = variant == TomsStorageSecretButton.Variant.STORAGE_TERMINAL
                    || variant == TomsStorageSecretButton.Variant.CRAFTING_TERMINAL;
            assertEquals(expectedTerminal, variant.isTerminal(),
                    () -> "Unexpected isTerminal() for " + variant.blockId());
            assertEquals(expectedTerminal ? 20 : 30, button.getPressTicks(),
                    () -> "Unexpected pressTicks for " + variant.blockId());

            for (Direction facing : Direction.Plane.HORIZONTAL) {
                BlockState idle = button.defaultBlockState()
                        .setValue(AbstractHorizontalButton.FACING, facing)
                        .setValue(AbstractHorizontalButton.PRESSED, false);
                BlockState pressed = idle.setValue(AbstractHorizontalButton.PRESSED, true);
                assertEquals(
                        Shapes.block(),
                        idle.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty()),
                        () -> "Expected full-block idle shape for " + variant.blockId() + " facing " + facing
                );
                assertEquals(
                        Shapes.block(),
                        pressed.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty()),
                        () -> "Expected full-block pressed shape for " + variant.blockId() + " facing " + facing
                );
            }
        }

        assertSame(ButtonFeedbackProfiles.SECRET_METAL, TomsStorageSecretButton.Variant.FILING_CABINET.feedbackProfile());
        assertSame(ButtonFeedbackProfiles.SECRET_WOOD, TomsStorageSecretButton.Variant.INVENTORY_CONNECTOR.feedbackProfile());
        assertSame(ButtonFeedbackProfiles.SECRET_WOOD, TomsStorageSecretButton.Variant.TRIM.feedbackProfile());
        assertSame(ButtonFeedbackProfiles.SECRET_WOOD, TomsStorageSecretButton.Variant.STORAGE_TERMINAL.feedbackProfile());
        assertSame(ButtonFeedbackProfiles.SECRET_WOOD, TomsStorageSecretButton.Variant.CRAFTING_TERMINAL.feedbackProfile());
    }

    @Test
    void testResolveDustBlockPrefersJadeTargetAndFallsBackOnNullOrAir() {
        for (TomsStorageSecretButton.Variant variant : TomsStorageSecretButton.Variant.values()) {
            TomsStorageSecretButton withJade = TestBlockFactory.constructTestBlock(() -> new TomsStorageSecretButton(
                    TestBlockFactory.testBlockProperties("test_jade_" + variant.blockId()),
                    variant,
                    () -> Blocks.GOLD_BLOCK
            ));
            assertSame(Blocks.GOLD_BLOCK, withJade.resolveDustBlock(),
                    () -> "Expected Jade target block when available for " + variant.blockId());

            TomsStorageSecretButton withNull = TestBlockFactory.constructTestBlock(() -> new TomsStorageSecretButton(
                    TestBlockFactory.testBlockProperties("test_null_" + variant.blockId()),
                    variant,
                    () -> null
            ));
            assertSame(variant.fallbackDustBlock(), withNull.resolveDustBlock(),
                    () -> "Expected fallback dust block when Jade supplier returns null for " + variant.blockId());

            TomsStorageSecretButton withAir = TestBlockFactory.constructTestBlock(() -> new TomsStorageSecretButton(
                    TestBlockFactory.testBlockProperties("test_air_" + variant.blockId()),
                    variant,
                    () -> Blocks.AIR
            ));
            assertSame(variant.fallbackDustBlock(), withAir.resolveDustBlock(),
                    () -> "Expected fallback dust block when Jade supplier returns AIR for " + variant.blockId());
        }
    }

    @Test
    void testClickSoundsAndEnhancedClientSoundGating(@TempDir Path tempDir) throws IOException {
        BlockPos pos = new BlockPos(2, 64, -3);
        RecordingClientLevel clientLevel = RecordingClientLevel.create(Level.OVERWORLD, 100L, 42L);
        RecordingClientLevel serverLevel = RecordingClientLevel.createServerSide(Level.OVERWORLD, 100L, 42L);

        assertVariantSounds(
                TomsStorageSecretButton.Variant.FILING_CABINET,
                SoundEvents.IRON_TRAPDOOR_OPEN,
                SoundEvents.IRON_TRAPDOOR_CLOSE,
                SoundEvents.BARREL_OPEN,
                SoundEvents.BARREL_CLOSE,
                pos,
                clientLevel,
                serverLevel,
                tempDir
        );
        assertVariantSounds(
                TomsStorageSecretButton.Variant.INVENTORY_CONNECTOR,
                SoundEvents.WOODEN_BUTTON_CLICK_ON,
                SoundEvents.WOODEN_BUTTON_CLICK_OFF,
                SoundEvents.CHEST_LOCKED,
                SoundEvents.CHEST_LOCKED,
                pos,
                clientLevel,
                serverLevel,
                tempDir
        );
        assertVariantSounds(
                TomsStorageSecretButton.Variant.TRIM,
                SoundEvents.WOODEN_BUTTON_CLICK_ON,
                SoundEvents.WOODEN_BUTTON_CLICK_OFF,
                null,
                null,
                pos,
                clientLevel,
                serverLevel,
                tempDir
        );
        assertVariantSounds(
                TomsStorageSecretButton.Variant.STORAGE_TERMINAL,
                SoundEvents.STONE_BUTTON_CLICK_ON,
                SoundEvents.STONE_BUTTON_CLICK_OFF,
                SoundEvents.LEVER_CLICK,
                SoundEvents.LEVER_CLICK,
                pos,
                clientLevel,
                serverLevel,
                tempDir
        );
        assertVariantSounds(
                TomsStorageSecretButton.Variant.CRAFTING_TERMINAL,
                SoundEvents.STONE_BUTTON_CLICK_ON,
                SoundEvents.STONE_BUTTON_CLICK_OFF,
                SoundEvents.LEVER_CLICK,
                SoundEvents.LEVER_CLICK,
                pos,
                clientLevel,
                serverLevel,
                tempDir
        );
    }

    @Test
    void testTerminalInteractionParticlesGatingAndCounts(@TempDir Path tempDir) throws IOException {
        BlockPos pos = new BlockPos(4, 65, 6);
        RecordingClientLevel clientLevel = RecordingClientLevel.create(Level.OVERWORLD, 200L, 99L);
        RecordingClientLevel serverLevel = RecordingClientLevel.createServerSide(Level.OVERWORLD, 200L, 99L);

        for (TomsStorageSecretButton.Variant variant : TomsStorageSecretButton.Variant.values()) {
            TomsStorageSecretButton button = TestBlockFactory.constructTestBlock(() -> new TomsStorageSecretButton(
                    TestBlockFactory.testBlockProperties("test_particles_" + variant.blockId()),
                    variant,
                    () -> Blocks.AIR
            ));
            BlockState state = button.defaultBlockState().setValue(AbstractHorizontalButton.FACING, Direction.EAST);

            // Server side never spawns particles
            serverLevel.clearRecorded();
            button.spawnAdditionalInteractionParticles(serverLevel, pos, state, true);
            button.spawnAdditionalInteractionParticles(serverLevel, pos, state, false);
            assertEquals(0, serverLevel.particles().size(),
                    () -> "Server side must not spawn particles for " + variant.blockId());

            // Client side with interactionParticles = true
            InfinityButtonsConfig.resetDefaults();
            clientLevel.clearRecorded();
            button.spawnAdditionalInteractionParticles(clientLevel, pos, state, true);
            if (variant.isTerminal()) {
                assertEquals(5, clientLevel.particles().size(),
                        () -> "Expected 5 press particles for terminal " + variant.blockId());
                assertEquals(5, clientLevel.countParticles(DustParticleOptions.REDSTONE),
                        () -> "Expected REDSTONE dust press particles for terminal " + variant.blockId());
            } else {
                assertEquals(0, clientLevel.particles().size(),
                        () -> "Expected 0 press particles for non-terminal " + variant.blockId());
            }

            clientLevel.clearRecorded();
            button.spawnAdditionalInteractionParticles(clientLevel, pos, state, false);
            if (variant.isTerminal()) {
                assertEquals(2, clientLevel.particles().size(),
                        () -> "Expected 2 release particles for terminal " + variant.blockId());
                assertEquals(2, clientLevel.countParticles(DustParticleOptions.REDSTONE),
                        () -> "Expected REDSTONE dust release particles for terminal " + variant.blockId());
            } else {
                assertEquals(0, clientLevel.particles().size(),
                        () -> "Expected 0 release particles for non-terminal " + variant.blockId());
            }

            // Client side with interactionParticles = false suppresses all particles
            InfinityButtonsConfig.saveClient(
                    tempDir,
                    new InfinityButtonsConfig.ClientConfig(false, true, true, true, false, true)
            );
            InfinityButtonsConfig.loadClient(tempDir);
            clientLevel.clearRecorded();
            button.spawnAdditionalInteractionParticles(clientLevel, pos, state, true);
            button.spawnAdditionalInteractionParticles(clientLevel, pos, state, false);
            assertEquals(0, clientLevel.particles().size(),
                    () -> "Expected 0 particles when interactionParticles=false for " + variant.blockId());
        }
    }

    private static void assertVariantSounds(
            TomsStorageSecretButton.Variant variant,
            SoundEvent expectedPressClick,
            SoundEvent expectedReleaseClick,
            SoundEvent expectedEnhancedPress,
            SoundEvent expectedEnhancedRelease,
            BlockPos pos,
            RecordingClientLevel clientLevel,
            RecordingClientLevel serverLevel,
            Path tempDir
    ) throws IOException {
        TomsStorageSecretButton button = TestBlockFactory.constructTestBlock(() -> new TomsStorageSecretButton(
                TestBlockFactory.testBlockProperties("test_sound_" + variant.blockId()),
                variant,
                () -> Blocks.AIR
        ));
        BlockState state = button.defaultBlockState();

        assertSame(expectedPressClick, button.getClickSound(true),
                () -> "Unexpected press click sound for " + variant.blockId());
        assertSame(expectedReleaseClick, button.getClickSound(false),
                () -> "Unexpected release click sound for " + variant.blockId());

        // Enhanced sounds enabled on client
        InfinityButtonsConfig.resetDefaults();
        clientLevel.clearRecorded();
        button.playAdditionalClientEnhancedSounds(clientLevel, pos, state, true);
        if (expectedEnhancedPress == null) {
            assertEquals(0, clientLevel.localSounds().size(),
                    () -> "Expected no additional press sound for " + variant.blockId());
        } else {
            assertEquals(1, clientLevel.localSounds().size(),
                    () -> "Expected 1 additional press sound for " + variant.blockId());
            assertSame(expectedEnhancedPress, clientLevel.localSounds().get(0).sound());
        }

        clientLevel.clearRecorded();
        button.playAdditionalClientEnhancedSounds(clientLevel, pos, state, false);
        if (expectedEnhancedRelease == null) {
            assertEquals(0, clientLevel.localSounds().size(),
                    () -> "Expected no additional release sound for " + variant.blockId());
        } else {
            assertEquals(1, clientLevel.localSounds().size(),
                    () -> "Expected 1 additional release sound for " + variant.blockId());
            assertSame(expectedEnhancedRelease, clientLevel.localSounds().get(0).sound());
        }

        // Enhanced sounds disabled on client
        InfinityButtonsConfig.saveClient(
                tempDir,
                new InfinityButtonsConfig.ClientConfig(false, true, true, true, true, false)
        );
        InfinityButtonsConfig.loadClient(tempDir);
        clientLevel.clearRecorded();
        button.playAdditionalClientEnhancedSounds(clientLevel, pos, state, true);
        button.playAdditionalClientEnhancedSounds(clientLevel, pos, state, false);
        assertEquals(0, clientLevel.localSounds().size(),
                () -> "Expected 0 additional sounds when enhancedButtonSounds=false for " + variant.blockId());

        // Server side must never play local enhanced sounds
        InfinityButtonsConfig.resetDefaults();
        serverLevel.clearRecorded();
        button.playAdditionalClientEnhancedSounds(serverLevel, pos, state, true);
        button.playAdditionalClientEnhancedSounds(serverLevel, pos, state, false);
        assertEquals(0, serverLevel.localSounds().size(),
                () -> "Expected 0 additional sounds on server side for " + variant.blockId());
    }
}
