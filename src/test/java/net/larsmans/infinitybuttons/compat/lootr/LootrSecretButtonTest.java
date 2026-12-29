package net.larsmans.infinitybuttons.compat.lootr;

import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.TestBlockFactory;
import net.larsmans.infinitybuttons.block.custom.button.AbstractHorizontalButton;
import net.larsmans.infinitybuttons.block.custom.button.DecorativePropButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfiles;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.larsmans.infinitybuttons.client.BlockRenderLayerHelper;
import net.larsmans.infinitybuttons.client.RecordingClientLevel;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.EmptyBlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import java.lang.reflect.Method;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class LootrSecretButtonTest {

    @AfterEach
    void tearDown() {
        InfinityButtonsConfig.resetDefaults();
    }

    @Test
    void testLootrBarrelSecretButtonVariantsTimingShapeCodecAndRenderLayer() {
        assertEquals(3, LootrBlocks.BLOCKS.getEntries().size(), "Expected 3 Lootr compat blocks");
        assertEquals(2, LootrSecretButton.Variant.values().length,
                "Expected 2 LootrSecretButton barrel variants");

        for (LootrSecretButton.Variant variant : LootrSecretButton.Variant.values()) {
            LootrSecretButton button = TestBlockFactory.constructTestBlock(() -> new LootrSecretButton(
                    TestBlockFactory.testBlockProperties("test_" + variant.blockId()),
                    variant,
                    () -> Blocks.AIR
            ));
            assertTrue(button instanceof AbstractSecretButton);
            assertFalse(button instanceof EntityBlock);
            assertEquals(variant, button.getVariant());
            assertEquals(30, button.getPressTicks());
            assertFalse(button.hasRecessedPressedModel());
            assertNotNull(button.codec());
            assertNull(BlockRenderLayerHelper.classify(button));
            assertFalse(BlockRenderLayerHelper.isCutoutBlock(button));
            assertEquals(MaterialFeedbackType.SECRET, button.getMaterialFeedbackType());
            assertSame(ButtonFeedbackProfiles.SECRET_WOOD, button.getFeedbackProfile(button.defaultBlockState()));

            for (Direction facing : Direction.Plane.HORIZONTAL) {
                BlockState idle = button.defaultBlockState()
                        .setValue(AbstractHorizontalButton.FACING, facing)
                        .setValue(AbstractHorizontalButton.PRESSED, false);
                BlockState pressed = idle.setValue(AbstractHorizontalButton.PRESSED, true);
                assertEquals(
                        Shapes.block(),
                        idle.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty())
                );
                assertEquals(
                        Shapes.block(),
                        pressed.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty())
                );
            }
        }
    }

    @Test
    void testLootrBarrelResolveDustBlockAndEnhancedSoundGating(@TempDir Path tempDir) throws Exception {
        BlockPos pos = new BlockPos(1, 64, 1);
        RecordingClientLevel clientLevel = RecordingClientLevel.create(Level.OVERWORLD, 100L, 17L);
        RecordingClientLevel serverLevel = RecordingClientLevel.createServerSide(Level.OVERWORLD, 100L, 17L);

        for (LootrSecretButton.Variant variant : LootrSecretButton.Variant.values()) {
            LootrSecretButton withJade = TestBlockFactory.constructTestBlock(() -> new LootrSecretButton(
                    TestBlockFactory.testBlockProperties("test_jade_" + variant.blockId()),
                    variant,
                    () -> Blocks.OAK_PLANKS
            ));
            assertSame(Blocks.OAK_PLANKS, withJade.resolveDustBlock());

            LootrSecretButton withNull = TestBlockFactory.constructTestBlock(() -> new LootrSecretButton(
                    TestBlockFactory.testBlockProperties("test_null_" + variant.blockId()),
                    variant,
                    () -> null
            ));
            assertSame(Blocks.BARREL, withNull.resolveDustBlock());

            LootrSecretButton withAir = TestBlockFactory.constructTestBlock(() -> new LootrSecretButton(
                    TestBlockFactory.testBlockProperties("test_air_" + variant.blockId()),
                    variant,
                    () -> Blocks.AIR
            ));
            assertSame(Blocks.BARREL, withAir.resolveDustBlock());

            assertSame(SoundEvents.WOODEN_BUTTON_CLICK_ON, withAir.getClickSound(true));
            assertSame(SoundEvents.WOODEN_BUTTON_CLICK_OFF, withAir.getClickSound(false));

            BlockState state = withAir.defaultBlockState();

            // Client with enhancedButtonSounds = true
            InfinityButtonsConfig.resetDefaults();
            clientLevel.clearRecorded();
            withAir.playAdditionalClientEnhancedSounds(clientLevel, pos, state, true);
            assertEquals(1, clientLevel.localSounds().size());
            assertSame(SoundEvents.BARREL_OPEN, clientLevel.localSounds().get(0).sound());

            clientLevel.clearRecorded();
            withAir.playAdditionalClientEnhancedSounds(clientLevel, pos, state, false);
            assertEquals(1, clientLevel.localSounds().size());
            assertSame(SoundEvents.BARREL_CLOSE, clientLevel.localSounds().get(0).sound());

            // Client with enhancedButtonSounds = false
            InfinityButtonsConfig.saveClient(
                    tempDir,
                    new InfinityButtonsConfig.ClientConfig(false, true, true, true, true, false)
            );
            InfinityButtonsConfig.loadClient(tempDir);
            clientLevel.clearRecorded();
            withAir.playAdditionalClientEnhancedSounds(clientLevel, pos, state, true);
            withAir.playAdditionalClientEnhancedSounds(clientLevel, pos, state, false);
            assertEquals(0, clientLevel.localSounds().size());

            // Server side
            InfinityButtonsConfig.resetDefaults();
            serverLevel.clearRecorded();
            withAir.playAdditionalClientEnhancedSounds(serverLevel, pos, state, true);
            withAir.playAdditionalClientEnhancedSounds(serverLevel, pos, state, false);
            assertEquals(0, serverLevel.localSounds().size());
        }
    }

    @Test
    void testLootrTrophyButtonHierarchyShapeTimingRenderLayerAndJadeBlock() {
        Block rawBlock = TestBlockFactory.constructCompatTestBlock(LootrBlocks.LOOTR_TROPHY_BUTTON);
        assertTrue(rawBlock instanceof LootrTrophyButton);
        assertTrue(rawBlock instanceof DecorativePropButton);
        assertFalse(rawBlock instanceof AbstractSecretButton);
        assertFalse(rawBlock instanceof EntityBlock);

        LootrTrophyButton trophy = (LootrTrophyButton) rawBlock;
        assertEquals(20, trophy.getPressTicks());
        assertEquals(DecorativePropButton.PropRenderLayer.CUTOUT, trophy.getPropRenderLayer());
        assertEquals(BlockRenderLayerHelper.RenderLayer.CUTOUT, BlockRenderLayerHelper.classify(trophy));
        assertTrue(BlockRenderLayerHelper.isCutoutBlock(trophy));
        assertEquals(MaterialFeedbackType.METAL, trophy.getMaterialFeedbackType());
        assertNotNull(trophy.codec());
        assertTrue(trophy.canSurvive(trophy.defaultBlockState(), RecordingClientLevel.create(), BlockPos.ZERO));

        assertNotEquals(Shapes.block(), LootrTrophyButton.TROPHY_SHAPE);
        for (Direction facing : Direction.Plane.HORIZONTAL) {
            BlockState idle = trophy.defaultBlockState()
                    .setValue(AbstractHorizontalButton.FACING, facing)
                    .setValue(AbstractHorizontalButton.PRESSED, false);
            BlockState pressed = idle.setValue(AbstractHorizontalButton.PRESSED, true);
            assertEquals(
                    LootrTrophyButton.TROPHY_SHAPE,
                    idle.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty())
            );
            assertEquals(
                    LootrTrophyButton.TROPHY_SHAPE,
                    pressed.getShape(EmptyBlockGetter.INSTANCE, BlockPos.ZERO, CollisionContext.empty())
            );
        }

        LootrTrophyButton withJade = TestBlockFactory.constructTestBlock(() -> new LootrTrophyButton(
                TestBlockFactory.testBlockProperties("test_trophy_jade"),
                () -> Blocks.GOLD_BLOCK
        ));
        assertSame(Blocks.GOLD_BLOCK, withJade.getJadeBlock());
        assertSame(Blocks.GOLD_BLOCK, withJade.getJadeBlock());

        LootrTrophyButton withNull = TestBlockFactory.constructTestBlock(() -> new LootrTrophyButton(
                TestBlockFactory.testBlockProperties("test_trophy_null"),
                null
        ));
        assertNull(withNull.getJadeBlock());

        LootrTrophyButton withAir = TestBlockFactory.constructTestBlock(() -> new LootrTrophyButton(
                TestBlockFactory.testBlockProperties("test_trophy_air"),
                () -> Blocks.AIR
        ));
        assertNull(withAir.getJadeBlock());
    }

    @Test
    void testLootrTrophyButtonSoundsAndEnhancedGating(@TempDir Path tempDir) throws Exception {
        LootrTrophyButton trophy = TestBlockFactory.constructTestBlock(() -> new LootrTrophyButton(
                TestBlockFactory.testBlockProperties("test_trophy_sounds"),
                () -> Blocks.GOLD_BLOCK
        ));
        assertSame(SoundEvents.IRON_TRAPDOOR_OPEN, trophy.getClickSound(true));
        assertSame(SoundEvents.IRON_TRAPDOOR_CLOSE, trophy.getClickSound(false));
        assertSame(SoundEvents.AMETHYST_BLOCK_CHIME, trophy.getAccentSound(true));
        assertSame(SoundEvents.AMETHYST_BLOCK_CHIME, trophy.getAccentSound(false));
        assertEquals(0.4f, trophy.getAccentSoundVolume(true), 1e-6f);
        assertEquals(0.4f, trophy.getAccentSoundVolume(false), 1e-6f);
        assertEquals(1.45f, trophy.getAccentSoundPitch(true), 1e-6f);
        assertEquals(1.15f, trophy.getAccentSoundPitch(false), 1e-6f);

        BlockPos pos = new BlockPos(3, 64, -2);
        BlockState state = trophy.defaultBlockState();
        RecordingClientLevel clientLevel = RecordingClientLevel.create(Level.OVERWORLD, 120L, 55L);
        RecordingClientLevel serverLevel = RecordingClientLevel.createServerSide(Level.OVERWORLD, 120L, 55L);
        clientLevel.setBlockState(pos, state);
        serverLevel.setBlockState(pos, state);

        Method playClickSound = DecorativePropButton.class.getDeclaredMethod(
                "playClickSound",
                Player.class,
                LevelAccessor.class,
                BlockPos.class,
                boolean.class
        );
        playClickSound.setAccessible(true);

        // Client with enhancedButtonSounds = true: primary + profile secondary + AMETHYST_BLOCK_CHIME accent
        InfinityButtonsConfig.resetDefaults();
        clientLevel.clearRecorded();
        playClickSound.invoke(trophy, null, clientLevel, pos, true);
        assertEquals(1, clientLevel.sounds().size());
        assertSame(SoundEvents.IRON_TRAPDOOR_OPEN, clientLevel.sounds().get(0).sound());
        assertEquals(2, clientLevel.localSounds().size(),
                "Expected secondary + AMETHYST_BLOCK_CHIME local enhanced sounds on press");
        assertSame(SoundEvents.AMETHYST_BLOCK_CHIME, clientLevel.localSounds().get(1).sound());

        clientLevel.clearRecorded();
        playClickSound.invoke(trophy, null, clientLevel, pos, false);
        assertEquals(1, clientLevel.sounds().size());
        assertSame(SoundEvents.IRON_TRAPDOOR_CLOSE, clientLevel.sounds().get(0).sound());
        assertEquals(2, clientLevel.localSounds().size(),
                "Expected secondary + AMETHYST_BLOCK_CHIME local enhanced sounds on release");
        assertSame(SoundEvents.AMETHYST_BLOCK_CHIME, clientLevel.localSounds().get(1).sound());

        // Client with enhancedButtonSounds = false: primary only, no local enhanced sounds
        InfinityButtonsConfig.saveClient(
                tempDir,
                new InfinityButtonsConfig.ClientConfig(false, true, true, true, true, false)
        );
        InfinityButtonsConfig.loadClient(tempDir);
        clientLevel.clearRecorded();
        playClickSound.invoke(trophy, null, clientLevel, pos, true);
        playClickSound.invoke(trophy, null, clientLevel, pos, false);
        assertEquals(2, clientLevel.sounds().size());
        assertEquals(0, clientLevel.localSounds().size(),
                "Expected 0 local enhanced sounds when enhancedButtonSounds=false");

        // Server side: primary broadcast only, no local enhanced sounds
        InfinityButtonsConfig.resetDefaults();
        serverLevel.clearRecorded();
        playClickSound.invoke(trophy, null, serverLevel, pos, true);
        playClickSound.invoke(trophy, null, serverLevel, pos, false);
        assertEquals(2, serverLevel.sounds().size());
        assertEquals(0, serverLevel.localSounds().size(),
                "Expected 0 local enhanced sounds on server side");
    }

    @Test
    void testLootrTrophyButtonInteractionParticlesAndAnchor(@TempDir Path tempDir) throws Exception {
        LootrTrophyButton trophy = TestBlockFactory.constructTestBlock(() -> new LootrTrophyButton(
                TestBlockFactory.testBlockProperties("test_trophy_particles"),
                () -> Blocks.GOLD_BLOCK
        ));
        BlockPos pos = new BlockPos(5, 70, -4);
        BlockState state = trophy.defaultBlockState();
        RecordingClientLevel clientLevel = RecordingClientLevel.create(Level.OVERWORLD, 150L, 77L);

        Vec3 anchor = trophy.resolveParticleAnchor(clientLevel, pos, state);
        assertEquals(5.5d, anchor.x, 1e-6d);
        assertEquals(70.6d, anchor.y, 1e-6d);
        assertEquals(-3.5d, anchor.z, 1e-6d);

        Method spawnAdditional = DecorativePropButton.class.getDeclaredMethod(
                "spawnAdditionalInteractionParticles",
                Level.class,
                BlockPos.class,
                BlockState.class,
                boolean.class
        );
        spawnAdditional.setAccessible(true);

        // Press spawns 5 WAX_ON + 3 REDSTONE particles
        InfinityButtonsConfig.resetDefaults();
        clientLevel.clearRecorded();
        spawnAdditional.invoke(trophy, clientLevel, pos, state, true);
        assertEquals(8, clientLevel.particles().size());
        assertEquals(5, clientLevel.countParticles(ParticleTypes.WAX_ON));
        assertEquals(3, clientLevel.countParticles(DustParticleOptions.REDSTONE));

        // Release spawns 2 WAX_ON and 0 REDSTONE particles
        clientLevel.clearRecorded();
        spawnAdditional.invoke(trophy, clientLevel, pos, state, false);
        assertEquals(2, clientLevel.particles().size());
        assertEquals(2, clientLevel.countParticles(ParticleTypes.WAX_ON));
        assertEquals(0, clientLevel.countParticles(DustParticleOptions.REDSTONE));

        // interactionParticles = false suppresses all particles
        InfinityButtonsConfig.saveClient(
                tempDir,
                new InfinityButtonsConfig.ClientConfig(false, true, true, true, false, true)
        );
        InfinityButtonsConfig.loadClient(tempDir);
        clientLevel.clearRecorded();
        spawnAdditional.invoke(trophy, clientLevel, pos, state, true);
        spawnAdditional.invoke(trophy, clientLevel, pos, state, false);
        assertEquals(0, clientLevel.particles().size());
    }
}
