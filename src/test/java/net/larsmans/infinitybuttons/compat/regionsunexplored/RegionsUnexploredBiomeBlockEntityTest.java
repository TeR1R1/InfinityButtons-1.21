package net.larsmans.infinitybuttons.compat.regionsunexplored;

import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.TestBlockFactory;
import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
import net.larsmans.infinitybuttons.block.custom.button.WoodenButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.PlankSecretButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.client.RecordingClientLevel;
import net.larsmans.infinitybuttons.client.animation.ButtonAnimationCategory;
import net.larsmans.infinitybuttons.compat.DisguiseHelper;
import net.larsmans.infinitybuttons.compat.RecipeViewerInfoHelper;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;

import static net.larsmans.infinitybuttons.TestBlockFactory.constructTestBlock;
import static net.larsmans.infinitybuttons.TestBlockFactory.constructTestBlockEntityType;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class RegionsUnexploredBiomeBlockEntityTest {

    @AfterEach
    void resetClientConfig() {
        InfinityButtonsConfig.resetDefaults();
        ButtonFeedbackHelper.resetClientParticleCountScaler();
    }

    @Test
    void testRegistryCountsAndSoundFallbacks() {
        assertEquals("regions_unexplored", RegionsUnexploredCompat.REGIONS_UNEXPLORED_MOD_ID);
        assertEquals(11, RegionsUnexploredBlocks.BLOCKS.getEntries().size());
        assertEquals(11, RegionsUnexploredItems.ITEMS.getEntries().size());
        assertEquals(1, RegionsUnexploredBlockEntities.BLOCK_ENTITIES.getEntries().size());

        assertEquals("regions_unexplored:block.baobab.button_click_on",
                RegionsUnexploredSoundHelper.SOUND_BAOBAB_BUTTON_CLICK_ON.toString());
        assertEquals("regions_unexplored:block.baobab.button_click_off",
                RegionsUnexploredSoundHelper.SOUND_BAOBAB_BUTTON_CLICK_OFF.toString());
        assertEquals("regions_unexplored:block.redwood.button_click_on",
                RegionsUnexploredSoundHelper.SOUND_REDWOOD_BUTTON_CLICK_ON.toString());
        assertEquals("regions_unexplored:block.redwood.button_click_off",
                RegionsUnexploredSoundHelper.SOUND_REDWOOD_BUTTON_CLICK_OFF.toString());

        assertEquals(SoundEvents.WOODEN_BUTTON_CLICK_ON, RegionsUnexploredSoundHelper.resolveBaobabClickSound(true));
        assertEquals(SoundEvents.WOODEN_BUTTON_CLICK_OFF, RegionsUnexploredSoundHelper.resolveBaobabClickSound(false));
        assertEquals(SoundEvents.WOODEN_BUTTON_CLICK_ON, RegionsUnexploredSoundHelper.resolveRedwoodClickSound(true));
        assertEquals(SoundEvents.WOODEN_BUTTON_CLICK_OFF, RegionsUnexploredSoundHelper.resolveRedwoodClickSound(false));

        RandomSource random = RandomSource.create(42L);
        for (int i = 0; i < 20; i++) {
            float pitch = RegionsUnexploredSoundHelper.randomPitch(random, 1.0f, 0.2f);
            assertTrue(pitch >= 0.5f && pitch <= 2.0f, "Pitch out of range: " + pitch);
        }
    }

    @Test
    void testTooltipKeysLightLevelsAndPulseContracts() {
        for (RegionsUnexploredBiomeButton.Variant variant : RegionsUnexploredBiomeButton.Variant.values()) {
            RegionsUnexploredBiomeButton button = constructTestBlock(
                    () -> new RegionsUnexploredBiomeButton(
                            TestBlockFactory.withTestId(
                                    RegionsUnexploredBiomeButton.createProperties(variant),
                                    variant.blockId()
                            ),
                            variant
                    )
            );
            String key = button.getTooltipKey();
            assertEquals(variant.blockId(), key);
            assertFalse(key.startsWith("infinitybuttons.tooltip."),
                    "Tooltip key must be bare suffix without prefix: " + key);
            assertEquals(variant == RegionsUnexploredBiomeButton.Variant.BRIMWOOD_MAGMA, button.isToggleable(),
                    "Only brimwood_magma_button should be toggleable");
            assertTrue(variant.pressedLight() > variant.restingLight(),
                    "Pressed light should exceed resting light for " + variant);
            assertEquals(variant.pressTicks(), button.getPressTicks());
        }
        assertEquals(12, RegionsUnexploredBiomeButton.Variant.ASH_VENT.pressTicks(),
                "Ash vent button should use a short 12-tick pulse");
    }

    @Test
    void testAnimationCategoriesDisguiseAndRecipeViewerIntegration() {
        for (RegistryEntry<? extends Block> entry : RegionsUnexploredBlocks.BLOCKS.getEntries()) {
            String path = entry.getId().getPath();
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
            if (path.endsWith("_secret_button")) {
                assertTrue(block instanceof PlankSecretButton,
                        "Expected PlankSecretButton for " + entry.getId());
                assertEquals(ButtonAnimationCategory.SECRET_SLIDE, ButtonAnimationCategory.classify(block),
                        "Expected SECRET_SLIDE category for " + entry.getId());
                assertEquals(DisguiseHelper.Category.SECRET_BUTTON, DisguiseHelper.getCategory(block),
                        "Expected SECRET_BUTTON disguise category for " + entry.getId());
                assertTrue(RecipeViewerInfoHelper.isSecretButtonInfoBlock(block),
                        "Expected RecipeViewerInfoHelper secret info inclusion for " + entry.getId());
                assertNull(DisguiseHelper.resolveDisguiseState(block.defaultBlockState()),
                        "Disguise state should resolve to null when regions_unexplored is absent");
            } else if (path.endsWith("_large_button")) {
                assertTrue(block instanceof WoodenButton,
                        "Expected WoodenButton for " + entry.getId());
                assertEquals(ButtonAnimationCategory.WOODEN, ButtonAnimationCategory.classify(block),
                        "Expected WOODEN category for " + entry.getId());
            } else {
                assertTrue(block instanceof RegionsUnexploredBiomeButton,
                        "Expected RegionsUnexploredBiomeButton for " + entry.getId());
                assertEquals(ButtonAnimationCategory.ARTICULATED_MECHANISM, ButtonAnimationCategory.classify(block),
                        "Expected ARTICULATED_MECHANISM category for " + entry.getId());
            }
        }
    }

    @Test
    void testAnimationPosesAreFiniteAndRespectBaseLiftCompensation() {
        for (RegionsUnexploredBiomeButton.Variant variant : RegionsUnexploredBiomeButton.Variant.values()) {
            for (boolean pressed : new boolean[]{false, true}) {
                RegionsUnexploredBiomeAnimation.RegionsUnexploredBiomePose pose =
                        RegionsUnexploredBiomeAnimation.solvePose(variant, pressed ? 0.8f : 0.2f, 2.0f, 15.0f, pressed, 0.5f);
                assertTrue(Float.isFinite(pose.buttonHeightPx()) && pose.buttonHeightPx() >= 0.85f);
                assertTrue(Float.isFinite(pose.scaleXZ()) && pose.scaleXZ() > 0.0f);
                assertTrue(Float.isFinite(pose.scaleY()) && pose.scaleY() > 0.0f);
                assertTrue(Float.isFinite(pose.tiltXDeg()));
                assertTrue(Float.isFinite(pose.tiltZDeg()));
                assertTrue(pose.glowAlpha() >= 0.0f && pose.glowAlpha() <= 1.0f);
                assertTrue(Float.isFinite(pose.accentLiftPx()));
                float lift = RegionsUnexploredBiomeAnimation.computeBaseLiftBlocks(pose);
                assertTrue(Float.isFinite(lift) && lift >= 0.0f);
            }
        }
    }

    @Test
    void testBlockEntityTicksProgressAfterglowAndParticles() {
        RegionsUnexploredBiomeButton ashVent = constructTestBlock(
                () -> new RegionsUnexploredBiomeButton(
                        TestBlockFactory.withTestId(
                                RegionsUnexploredBiomeButton.createProperties(RegionsUnexploredBiomeButton.Variant.ASH_VENT),
                                "ash_vent_button"
                        ),
                        RegionsUnexploredBiomeButton.Variant.ASH_VENT
                )
        );
        BlockEntityType<RegionsUnexploredBiomeBlockEntity> type =
                constructTestBlockEntityType(ashVent);

        BlockPos pos = new BlockPos(4, 65, -2);
        BlockState unpressed = ashVent.defaultBlockState()
                .setValue(RegionsUnexploredBiomeButton.FACE, AttachFace.FLOOR)
                .setValue(RegionsUnexploredBiomeButton.FACING, Direction.NORTH)
                .setValue(AbstractButton.PRESSED, false);
        BlockState pressed = unpressed.setValue(AbstractButton.PRESSED, true);

        RegionsUnexploredBiomeBlockEntity blockEntity = new RegionsUnexploredBiomeBlockEntity(type, pos, unpressed);
        RecordingClientLevel level = RecordingClientLevel.create();

        assertEquals(0.0f, blockEntity.getInterpolatedProgress(1.0f), 1.0e-5f);
        assertFalse(blockEntity.isPressedState());

        for (int i = 0; i < 6; i++) {
            RegionsUnexploredBiomeBlockEntity.clientTick(level, pos, pressed, blockEntity);
        }
        assertEquals(1.0f, blockEntity.getInterpolatedProgress(1.0f), 1.0e-5f);
        assertTrue(blockEntity.isPressedState());

        // Release triggers afterglow countdown and spawns particles
        RegionsUnexploredBiomeBlockEntity.clientTick(level, pos, unpressed, blockEntity);
        assertTrue(blockEntity.getAfterglowFactor(1.0f) > 0.0f,
                "Releasing button should start afterglow countdown");

        for (int i = 0; i < 20; i++) {
            RegionsUnexploredBiomeBlockEntity.clientTick(level, pos, unpressed, blockEntity);
        }
        assertEquals(0.0f, blockEntity.getInterpolatedProgress(1.0f), 1.0e-5f);
        assertEquals(0.0f, blockEntity.getAfterglowFactor(1.0f), 1.0e-5f);

        // Activation burst should emit smoke/ash particles through SableCompat
        ashVent.spawnActivationBurst(pressed, level, pos);
        assertFalse(level.particles().isEmpty(), "Expected ash vent activation burst particles");
        boolean sawSmoke = false;
        for (RecordingClientLevel.RecordedParticle recorded : level.particles()) {
            ParticleOptions particle = recorded.particle();
            assertNotNull(particle);
            if (particle == ParticleTypes.SMOKE || particle == ParticleTypes.CAMPFIRE_COSY_SMOKE) {
                sawSmoke = true;
            }
        }
        assertTrue(sawSmoke, "Expected smoke particle in ash vent activation burst");
    }

    @Test
    void testActivationBurstRespectsParticleScalingAndInteractionToggle(@TempDir Path tempDir) throws IOException {
        RegionsUnexploredBiomeButton ashVent = constructTestBlock(
                () -> new RegionsUnexploredBiomeButton(
                        TestBlockFactory.withTestId(
                                RegionsUnexploredBiomeButton.createProperties(RegionsUnexploredBiomeButton.Variant.ASH_VENT),
                                "test_guard_ash_vent_button"
                        ),
                        RegionsUnexploredBiomeButton.Variant.ASH_VENT
                )
        );
        RegionsUnexploredBiomeButton brimwoodMagma = constructTestBlock(
                () -> new RegionsUnexploredBiomeButton(
                        TestBlockFactory.withTestId(
                                RegionsUnexploredBiomeButton.createProperties(RegionsUnexploredBiomeButton.Variant.BRIMWOOD_MAGMA),
                                "test_guard_brimwood_magma_button"
                        ),
                        RegionsUnexploredBiomeButton.Variant.BRIMWOOD_MAGMA
                )
        );

        BlockPos pos = new BlockPos(1, 64, 1);
        BlockState ashState = ashVent.defaultBlockState()
                .setValue(RegionsUnexploredBiomeButton.FACE, AttachFace.FLOOR)
                .setValue(RegionsUnexploredBiomeButton.FACING, Direction.NORTH)
                .setValue(AbstractButton.PRESSED, true);
        BlockState magmaState = brimwoodMagma.defaultBlockState()
                .setValue(RegionsUnexploredBiomeButton.FACE, AttachFace.FLOOR)
                .setValue(RegionsUnexploredBiomeButton.FACING, Direction.NORTH)
                .setValue(AbstractButton.PRESSED, true);
        RecordingClientLevel level = RecordingClientLevel.create();

        // 1. Default settings emit single-particle accents as well as burst particles
        ashVent.spawnActivationBurst(ashState, level, pos);
        assertEquals(1L, level.countParticles(ParticleTypes.CAMPFIRE_COSY_SMOKE),
                "Expected CAMPFIRE_COSY_SMOKE when particles are enabled");
        level.clearRecorded();
        brimwoodMagma.spawnActivationBurst(magmaState, level, pos);
        assertEquals(1L, level.countParticles(ParticleTypes.LAVA),
                "Expected LAVA particle when particles are enabled");

        // 2. When client particle scaler returns 0 (e.g. ParticleStatus.MINIMAL), emit zero particles
        ButtonFeedbackHelper.setClientParticleCountScaler(count -> 0);
        level.clearRecorded();
        ashVent.spawnActivationBurst(ashState, level, pos);
        assertTrue(level.particles().isEmpty(),
                "ASH_VENT activation burst must emit zero particles when scaler returns 0");
        brimwoodMagma.spawnActivationBurst(magmaState, level, pos);
        assertTrue(level.particles().isEmpty(),
                "BRIMWOOD_MAGMA activation burst must emit zero particles when scaler returns 0");

        // 3. When interactionParticles config is disabled, emit zero particles even with identity scaler
        ButtonFeedbackHelper.resetClientParticleCountScaler();
        InfinityButtonsConfig.saveClient(tempDir, new InfinityButtonsConfig.ClientConfig(false, true, true, true, false, true));
        InfinityButtonsConfig.loadClient(tempDir);
        level.clearRecorded();
        ashVent.spawnActivationBurst(ashState, level, pos);
        assertTrue(level.particles().isEmpty(),
                "ASH_VENT activation burst must emit zero particles when interactionParticles=false");
        brimwoodMagma.spawnActivationBurst(magmaState, level, pos);
        assertTrue(level.particles().isEmpty(),
                "BRIMWOOD_MAGMA activation burst must emit zero particles when interactionParticles=false");
    }
}
