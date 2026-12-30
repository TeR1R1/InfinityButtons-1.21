package net.larsmans.infinitybuttons.compat.bwg;

import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.TestBlockFactory;
import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
import net.larsmans.infinitybuttons.block.custom.button.FallingButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.BookshelfSecretButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.ChiseledStoneBrickSecretButton;
import net.larsmans.infinitybuttons.client.RecordingClientLevel;
import net.larsmans.infinitybuttons.client.animation.ButtonAnimationCategory;
import net.larsmans.infinitybuttons.compat.DisguiseHelper;
import net.larsmans.infinitybuttons.compat.RecipeViewerInfoHelper;
import net.larsmans.infinitybuttons.compat.bop.BopBlocks;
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

import static net.larsmans.infinitybuttons.TestBlockFactory.constructTestBlock;
import static net.larsmans.infinitybuttons.TestBlockFactory.constructTestBlockEntityType;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class BwgArcaneBlockEntityTest {

    @AfterEach
    void resetClientConfig() {
        InfinityButtonsConfig.resetDefaults();
    }

    @Test
    void testRegistryCountsBlackSandNamespaceIsolationAndSoundFallbacks() {
        assertEquals("biomeswevegone", BwgCompat.BWG_MOD_ID);
        assertEquals(9, BwgBlocks.BLOCKS.getEntries().size());
        assertEquals(9, BwgItems.ITEMS.getEntries().size());
        assertEquals(1, BwgBlockEntities.BLOCK_ENTITIES.getEntries().size());

        // Verify bwg_ prefix prevents collision with Biomes O' Plenty black sand buttons
        assertNotEquals(
                BopBlocks.BLACK_SAND_BUTTON.getId(),
                BwgBlocks.BWG_BLACK_SAND_BUTTON.getId(),
                "BWG black sand button ID must not collide with BoP black_sand_button"
        );
        assertNotEquals(
                BopBlocks.BLACK_SAND_LARGE_BUTTON.getId(),
                BwgBlocks.BWG_BLACK_SAND_LARGE_BUTTON.getId(),
                "BWG black sand large button ID must not collide with BoP black_sand_large_button"
        );

        assertEquals(
                "biomeswevegone:bizzar.blizzard_start",
                BwgSoundHelper.SOUND_BLIZZARD_START.toString()
        );
        assertEquals(
                SoundEvents.AMETHYST_BLOCK_CHIME,
                BwgSoundHelper.resolveBlizzardStartSound(),
                "Expected vanilla amethyst chime fallback when biomeswevegone is absent"
        );

        RandomSource random = RandomSource.create(42L);
        for (int i = 0; i < 20; i++) {
            float pitch = BwgSoundHelper.randomPitch(random, 1.0f, 0.2f);
            assertTrue(pitch >= 0.5f && pitch <= 2.0f, "Pitch out of range: " + pitch);
        }
    }

    @Test
    void testTooltipKeysLightLevelsAndTranslucencyContracts() {
        for (BwgArcaneButton.Variant variant : BwgArcaneButton.Variant.values()) {
            BwgArcaneButton button = constructTestBlock(
                    () -> new BwgArcaneButton(
                            TestBlockFactory.withTestId(
                                    BwgArcaneButton.createProperties(variant),
                                    variant.blockId()
                            ),
                            variant
                    )
            );
            String key = button.getTooltipKey();
            assertEquals(variant.blockId(), key);
            assertFalse(key.startsWith("infinitybuttons.tooltip."),
                    "Tooltip key must be bare suffix without prefix: " + key);
            assertEquals(variant == BwgArcaneButton.Variant.FROSTED_AMBER, button.isTranslucent(),
                    "Only frosted_amber_button should be translucent");
            assertTrue(variant.pressedLight() > variant.restingLight(),
                    "Pressed light should exceed resting light for " + variant);
            assertEquals(variant.pressTicks(), button.getPressTicks());
        }
    }

    @Test
    void testAnimationCategoriesDisguiseAndRecipeViewerIntegration() {
        for (RegistryEntry<? extends Block> entry : BwgBlocks.BLOCKS.getEntries()) {
            String path = entry.getId().getPath();
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
            if (path.endsWith("_bookshelf_secret_button")) {
                assertTrue(block instanceof BookshelfSecretButton,
                        "Expected BookshelfSecretButton for " + entry.getId());
                assertEquals(ButtonAnimationCategory.SECRET_SLIDE, ButtonAnimationCategory.classify(block));
                assertEquals(DisguiseHelper.Category.SECRET_BUTTON, DisguiseHelper.getCategory(block));
                assertTrue(RecipeViewerInfoHelper.isSecretButtonInfoBlock(block));
                assertNull(DisguiseHelper.resolveDisguiseState(block.defaultBlockState()));
            } else if (path.endsWith("_secret_button")) {
                assertTrue(block instanceof ChiseledStoneBrickSecretButton,
                        "Expected ChiseledStoneBrickSecretButton for " + entry.getId());
                assertTrue(block instanceof AbstractSecretButton);
                assertEquals(ButtonAnimationCategory.SECRET_SLIDE, ButtonAnimationCategory.classify(block));
                assertEquals(DisguiseHelper.Category.SECRET_BUTTON, DisguiseHelper.getCategory(block));
                assertTrue(RecipeViewerInfoHelper.isSecretButtonInfoBlock(block));
                assertNull(DisguiseHelper.resolveDisguiseState(block.defaultBlockState()));
            } else if (path.startsWith("bwg_black_sand_")) {
                assertTrue(block instanceof FallingButton,
                        "Expected FallingButton for " + entry.getId());
            } else {
                assertTrue(block instanceof BwgArcaneButton,
                        "Expected BwgArcaneButton for " + entry.getId());
                assertEquals(ButtonAnimationCategory.ARTICULATED_MECHANISM, ButtonAnimationCategory.classify(block));
            }
        }
    }

    @Test
    void testAnimationPosesAreFiniteAndRespectBaseLiftCompensation() {
        for (BwgArcaneButton.Variant variant : BwgArcaneButton.Variant.values()) {
            for (boolean pressed : new boolean[]{false, true}) {
                BwgArcaneAnimation.BwgArcanePose pose = BwgArcaneAnimation.solvePose(
                        variant, pressed ? 0.8f : 0.2f, 2.0f, 15.0f, pressed, 0.5f
                );
                assertTrue(Float.isFinite(pose.buttonHeightPx()) && pose.buttonHeightPx() >= 0.85f);
                assertTrue(Float.isFinite(pose.scaleXZ()) && pose.scaleXZ() > 0.0f);
                assertTrue(Float.isFinite(pose.scaleY()) && pose.scaleY() > 0.0f);
                assertTrue(Float.isFinite(pose.tiltXDeg()));
                assertTrue(Float.isFinite(pose.tiltZDeg()));
                assertTrue(pose.glowAlpha() >= 0.0f && pose.glowAlpha() <= 1.0f);
                assertTrue(Float.isFinite(pose.accentLiftPx()));
                assertTrue(Float.isFinite(pose.accentSpinDeg()));
                float lift = BwgArcaneAnimation.computeBaseLiftBlocks(pose);
                assertTrue(Float.isFinite(lift) && lift >= 0.0f);
            }
        }
    }

    @Test
    void testBlockEntityTicksProgressAfterglowAndParticles() {
        BwgArcaneButton blueImbued = constructTestBlock(
                () -> new BwgArcaneButton(
                        TestBlockFactory.withTestId(
                                BwgArcaneButton.createProperties(BwgArcaneButton.Variant.BLUE_ENCHANTED_IMBUED),
                                "blue_enchanted_imbued_button"
                        ),
                        BwgArcaneButton.Variant.BLUE_ENCHANTED_IMBUED
                )
        );
        BwgArcaneButton frostedAmber = constructTestBlock(
                () -> new BwgArcaneButton(
                        TestBlockFactory.withTestId(
                                BwgArcaneButton.createProperties(BwgArcaneButton.Variant.FROSTED_AMBER),
                                "frosted_amber_button"
                        ),
                        BwgArcaneButton.Variant.FROSTED_AMBER
                )
        );
        BlockEntityType<BwgArcaneBlockEntity> type = constructTestBlockEntityType(blueImbued, frostedAmber);

        BlockPos pos = new BlockPos(4, 65, -2);
        BlockState unpressed = blueImbued.defaultBlockState()
                .setValue(BwgArcaneButton.FACE, AttachFace.FLOOR)
                .setValue(BwgArcaneButton.FACING, Direction.NORTH)
                .setValue(AbstractButton.PRESSED, false);
        BlockState pressed = unpressed.setValue(AbstractButton.PRESSED, true);

        BwgArcaneBlockEntity blockEntity = new BwgArcaneBlockEntity(type, pos, unpressed);
        RecordingClientLevel level = RecordingClientLevel.create();

        assertEquals(0.0f, blockEntity.getInterpolatedProgress(1.0f), 1.0e-5f);
        assertFalse(blockEntity.isPressedState());

        for (int i = 0; i < 6; i++) {
            BwgArcaneBlockEntity.clientTick(level, pos, pressed, blockEntity);
        }
        assertEquals(1.0f, blockEntity.getInterpolatedProgress(1.0f), 1.0e-5f);
        assertTrue(blockEntity.isPressedState());

        // Release triggers afterglow countdown
        BwgArcaneBlockEntity.clientTick(level, pos, unpressed, blockEntity);
        assertTrue(blockEntity.getAfterglowFactor(1.0f) > 0.0f,
                "Releasing button should start afterglow countdown");

        for (int i = 0; i < 20; i++) {
            BwgArcaneBlockEntity.clientTick(level, pos, unpressed, blockEntity);
        }
        assertEquals(0.0f, blockEntity.getInterpolatedProgress(1.0f), 1.0e-5f);
        assertEquals(0.0f, blockEntity.getAfterglowFactor(1.0f), 1.0e-5f);

        // Enchanted imbued activation burst emits ENCHANT rune particles through SableCompat
        blueImbued.spawnActivationBurst(pressed, level, pos);
        assertFalse(level.particles().isEmpty(), "Expected enchanted rune activation burst particles");
        boolean sawEnchant = false;
        for (RecordingClientLevel.RecordedParticle recorded : level.particles()) {
            ParticleOptions particle = recorded.particle();
            assertNotNull(particle);
            if (particle == ParticleTypes.ENCHANT) {
                sawEnchant = true;
            }
        }
        assertTrue(sawEnchant, "Expected ENCHANT particle in blue_enchanted_imbued_button burst");

        // Frosted amber activation burst emits SNOWFLAKE particles through SableCompat
        RecordingClientLevel frostLevel = RecordingClientLevel.create();
        BlockState frostPressed = frostedAmber.defaultBlockState()
                .setValue(BwgArcaneButton.FACE, AttachFace.FLOOR)
                .setValue(BwgArcaneButton.FACING, Direction.NORTH)
                .setValue(AbstractButton.PRESSED, true);
        frostedAmber.spawnActivationBurst(frostPressed, frostLevel, pos);
        boolean sawSnowflake = false;
        for (RecordingClientLevel.RecordedParticle recorded : frostLevel.particles()) {
            if (recorded.particle() == ParticleTypes.SNOWFLAKE) {
                sawSnowflake = true;
            }
        }
        assertTrue(sawSnowflake, "Expected SNOWFLAKE particle in frosted_amber_button burst");
    }

    @Test
    void testEnchantedImbuedSpinContinuityAcrossHighAmbientTicksAndWrap() {
        for (BwgArcaneButton.Variant variant : new BwgArcaneButton.Variant[]{
            BwgArcaneButton.Variant.BLUE_ENCHANTED_IMBUED,
            BwgArcaneButton.Variant.GREEN_ENCHANTED_IMBUED
        }) {
            BwgArcaneButton button = constructTestBlock(
                    () -> new BwgArcaneButton(
                            TestBlockFactory.withTestId(
                                    BwgArcaneButton.createProperties(variant),
                                    variant.blockId() + "_continuity"
                            ),
                            variant
                    )
            );
            BlockEntityType<BwgArcaneBlockEntity> type = constructTestBlockEntityType(button);
            BlockPos pos = BlockPos.ZERO;
            BlockState unpressed = button.defaultBlockState().setValue(AbstractButton.PRESSED, false);
            BlockState pressed = unpressed.setValue(AbstractButton.PRESSED, true);
            RecordingClientLevel level = RecordingClientLevel.create();

            BwgArcaneBlockEntity be = new BwgArcaneBlockEntity(type, pos, unpressed);
            for (int i = 0; i < 71990; i++) {
                BwgArcaneBlockEntity.clientTick(level, pos, unpressed, be);
            }

            Float prevSpin = null;
            for (int tick = 0; tick < 60; tick++) {
                boolean isPressed = tick >= 5 && tick < 25;
                BwgArcaneBlockEntity.clientTick(level, pos, isPressed ? pressed : unpressed, be);
                for (float pt : new float[]{0.25f, 0.5f, 0.75f, 1.0f}) {
                    BwgArcaneAnimation.BwgArcanePose pose = BwgArcaneAnimation.solvePose(
                            variant,
                            be.getInterpolatedProgress(pt),
                            be.getInterpolatedPhaseTicks(pt),
                            be.getInterpolatedAmbientTicks(pt),
                            isPressed,
                            be.getAfterglowFactor(pt),
                            be.getInterpolatedSpinPhaseDeg(pt),
                            be.getInterpolatedWavePhaseCycles(pt)
                    );
                    if (prevSpin != null) {
                        float delta = Math.abs(shortestSignedAngleDeltaDeg(prevSpin, pose.accentSpinDeg()));
                        // Max quarter-tick change: 0.25 * (4.4 deg/tick + 0.38 * 75 deg/tick) ~= 8.225 deg
                        assertTrue(delta <= 9.0f,
                                variant + " spin must remain continuous across press/release and wrap: " + delta);
                    }
                    prevSpin = pose.accentSpinDeg();
                }
            }
        }
    }

    private static float shortestSignedAngleDeltaDeg(float fromDeg, float toDeg) {
        float diff = (toDeg - fromDeg) % 360.0f;
        if (diff > 180.0f) {
            diff -= 360.0f;
        } else if (diff < -180.0f) {
            diff += 360.0f;
        }
        return diff;
    }
}
