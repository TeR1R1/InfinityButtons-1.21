package net.larsmans.infinitybuttons.compat.bumblezone;

import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.TestBlockFactory;
import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.BigBrickSecretButton;
import net.larsmans.infinitybuttons.client.RecordingClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static net.larsmans.infinitybuttons.TestBlockFactory.constructTestBlockEntityType;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class BumblezoneCompatTest {

    @Test
    void testSoundHelperIdentifiersAndVanillaFallbacks() {
        assertEquals(
                "the_bumblezone:block.the_bumblezone.honey_crystal_block.chime",
                BumblezoneSoundHelper.SOUND_HONEY_CRYSTAL_CHIME.toString()
        );
        assertEquals(
                "the_bumblezone:block.the_bumblezone.royal_jelly_block.slide",
                BumblezoneSoundHelper.SOUND_ROYAL_JELLY_SLIDE.toString()
        );
        assertEquals(SoundEvents.AMETHYST_BLOCK_CHIME, BumblezoneSoundHelper.resolveHoneyCrystalChime());
        assertEquals(SoundEvents.HONEY_BLOCK_SLIDE, BumblezoneSoundHelper.resolveRoyalJellySlide());

        RandomSource random = RandomSource.create(42L);
        for (int i = 0; i < 20; i++) {
            float pitch = BumblezoneSoundHelper.randomPitch(random, 1.0f, 0.2f);
            assertTrue(pitch >= 0.5f && pitch <= 2.0f, "Pitch must stay within audible bounds: " + pitch);
        }
    }

    @Test
    void testAnimatedButtonVariantBehaviorAndLighting() {
        BumblezoneAnimatedButton crystal = (BumblezoneAnimatedButton) TestBlockFactory.constructCompatTestBlock(
                BumblezoneBlocks.GLISTERING_HONEY_CRYSTAL_BUTTON
        );
        BumblezoneAnimatedButton jelly = (BumblezoneAnimatedButton) TestBlockFactory.constructCompatTestBlock(
                BumblezoneBlocks.ROYAL_JELLY_BUTTON
        );
        BumblezoneAnimatedButton wax = (BumblezoneAnimatedButton) TestBlockFactory.constructCompatTestBlock(
                BumblezoneBlocks.LUMINESCENT_WAX_BUTTON
        );

        assertFalse(crystal.isToggleable());
        assertTrue(crystal.isTranslucent());
        assertEquals(25, crystal.getPressTicks());
        assertEquals("glistering_honey_crystal_button", crystal.getTooltipKey());

        assertFalse(jelly.isToggleable());
        assertTrue(jelly.isTranslucent());
        assertEquals(50, jelly.getPressTicks());
        assertEquals("royal_jelly_button", jelly.getTooltipKey());

        assertTrue(wax.isToggleable());
        assertFalse(wax.isTranslucent());
        assertEquals(7, wax.getVariant().lightLevel(false));
        assertEquals(14, wax.getVariant().lightLevel(true));
        assertEquals("luminescent_wax_button", wax.getTooltipKey());
    }

    @Test
    void testAncientWaxSecretButtonsUseBigBrickStyle() {
        for (var entry : java.util.List.of(
                BumblezoneBlocks.ANCIENT_WAX_BRICKS_SECRET_BUTTON,
                BumblezoneBlocks.ANCIENT_WAX_COMPOUND_EYES_SECRET_BUTTON,
                BumblezoneBlocks.ANCIENT_WAX_DIAMOND_SECRET_BUTTON
        )) {
            Block block = TestBlockFactory.constructCompatTestBlock(entry);
            assertTrue(block instanceof BigBrickSecretButton,
                    "Expected BigBrickSecretButton for " + entry.getId());
            assertTrue(block instanceof AbstractSecretButton);
        }
    }

    @Test
    void testAnimationPosesAreFiniteAndRespectBounds() {
        for (BumblezoneAnimatedButton.Variant variant : BumblezoneAnimatedButton.Variant.values()) {
            for (boolean pressed : new boolean[]{false, true}) {
                BumblezoneAnimation.BumblezonePose pose = BumblezoneAnimation.solvePose(
                        variant,
                        pressed ? 0.85f : 0.15f,
                        5.0f,
                        24.0f,
                        pressed,
                        0.4f
                );
                assertTrue(Float.isFinite(pose.buttonHeightPx()) && pose.buttonHeightPx() >= 0.75f);
                assertTrue(Float.isFinite(pose.scaleXZ()) && pose.scaleXZ() > 0.0f);
                assertTrue(Float.isFinite(pose.scaleY()) && pose.scaleY() > 0.0f);
                assertTrue(Float.isFinite(pose.tiltXDeg()));
                assertTrue(Float.isFinite(pose.tiltZDeg()));
                assertTrue(pose.glowAlpha() >= 0.0f && pose.glowAlpha() <= 1.0f);
                assertTrue(BumblezoneAnimation.computeBaseLiftBlocks(pose) >= 0.0f);
            }
        }
    }

    @Test
    void testBlockEntityPressAndReleaseSpeeds() {
        BumblezoneAnimatedButton crystal = (BumblezoneAnimatedButton) TestBlockFactory.constructCompatTestBlock(
                BumblezoneBlocks.GLISTERING_HONEY_CRYSTAL_BUTTON
        );
        BumblezoneAnimatedButton jelly = (BumblezoneAnimatedButton) TestBlockFactory.constructCompatTestBlock(
                BumblezoneBlocks.ROYAL_JELLY_BUTTON
        );
        BumblezoneAnimatedButton wax = (BumblezoneAnimatedButton) TestBlockFactory.constructCompatTestBlock(
                BumblezoneBlocks.LUMINESCENT_WAX_BUTTON
        );

        BlockState crystalState = crystal.defaultBlockState();
        BlockState jellyState = jelly.defaultBlockState();
        BlockState waxState = wax.defaultBlockState().setValue(AbstractButton.PRESSED, true);

        BlockEntityType<BumblezoneAnimatedBlockEntity> type = constructTestBlockEntityType(crystal, jelly, wax);
        BumblezoneAnimatedBlockEntity crystalBe = new BumblezoneAnimatedBlockEntity(
                type, BlockPos.ZERO, crystalState
        );
        BumblezoneAnimatedBlockEntity jellyBe = new BumblezoneAnimatedBlockEntity(
                type, BlockPos.ZERO, jellyState
        );
        BumblezoneAnimatedBlockEntity waxBe = new BumblezoneAnimatedBlockEntity(
                type, BlockPos.ZERO, waxState
        );

        assertNotNull(crystalBe);
        assertFalse(crystalBe.isPressedState());
        assertEquals(0.0f, crystalBe.getInterpolatedProgress(1.0f));
        assertTrue(waxBe.isPressedState());
        assertEquals(1.0f, waxBe.getInterpolatedProgress(1.0f));

        assertTrue(jellyBe.getReleaseSpeed(jellyState) < crystalBe.getReleaseSpeed(crystalState),
                "Royal Jelly button should rebound slower than Glistering Honey Crystal button");
        assertTrue(jellyBe.getReleaseSpeed(jellyState) < waxBe.getReleaseSpeed(waxState),
                "Royal Jelly button should rebound slower than Luminescent Wax button");
        assertTrue(jellyBe.getPressSpeed(jellyState) < waxBe.getPressSpeed(waxState),
                "Royal Jelly button should compress more viscously than Luminescent Wax button");

        Level clientLevel = RecordingClientLevel.create();
        BlockState crystalPressed = crystalState.setValue(AbstractButton.PRESSED, true);
        BumblezoneAnimatedBlockEntity.clientTick(clientLevel, BlockPos.ZERO, crystalPressed, crystalBe);
        assertTrue(crystalBe.isPressedState());
        assertTrue(crystalBe.getInterpolatedProgress(1.0f) > 0.0f);
    }

    @Test
    void testHoneyCrystalSpinAndLuminescentWaxWaveContinuityAtHighAmbientTicks() {
        BumblezoneAnimatedButton crystal = (BumblezoneAnimatedButton) TestBlockFactory.constructCompatTestBlock(
                BumblezoneBlocks.GLISTERING_HONEY_CRYSTAL_BUTTON
        );
        BumblezoneAnimatedButton wax = (BumblezoneAnimatedButton) TestBlockFactory.constructCompatTestBlock(
                BumblezoneBlocks.LUMINESCENT_WAX_BUTTON
        );
        BlockEntityType<BumblezoneAnimatedBlockEntity> type = constructTestBlockEntityType(crystal, wax);
        BlockPos pos = BlockPos.ZERO;
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 0L, 17L);

        // Honey Crystal: advance to ambientTicks = 71990 (near wrap), then press, hold, release across 72000 wrap
        BlockState crystalUnpressed = crystal.defaultBlockState().setValue(AbstractButton.PRESSED, false);
        BlockState crystalPressed = crystalUnpressed.setValue(AbstractButton.PRESSED, true);
        BumblezoneAnimatedBlockEntity crystalBe = new BumblezoneAnimatedBlockEntity(type, pos, crystalUnpressed);
        for (int i = 0; i < 71990; i++) {
            BumblezoneAnimatedBlockEntity.clientTick(level, pos, crystalUnpressed, crystalBe);
        }

        Float prevSpin = null;
        for (int tick = 0; tick < 60; tick++) {
            boolean pressed = tick >= 5 && tick < 25;
            BlockState state = pressed ? crystalPressed : crystalUnpressed;
            BumblezoneAnimatedBlockEntity.clientTick(level, pos, state, crystalBe);
            for (float pt : new float[]{0.25f, 0.5f, 0.75f, 1.0f}) {
                BumblezoneAnimation.BumblezonePose pose = BumblezoneAnimation.solvePose(
                        BumblezoneAnimatedButton.Variant.GLISTERING_HONEY_CRYSTAL,
                        crystalBe.getInterpolatedProgress(pt),
                        crystalBe.getInterpolatedPhaseTicks(pt),
                        crystalBe.getInterpolatedAmbientTicks(pt),
                        pressed,
                        crystalBe.getAfterglowFactor(pt),
                        crystalBe.getInterpolatedSpinPhaseDeg(pt),
                        crystalBe.getInterpolatedWavePhaseCycles(pt)
                );
                if (prevSpin != null) {
                    float signedDelta = shortestSignedAngleDeltaDeg(prevSpin, pose.accentSpinDeg());
                    assertTrue(signedDelta >= -1.0e-3f && signedDelta <= 1.2f,
                            "Honey crystal spin must advance smoothly without spin explosion or reversal: " + signedDelta);
                }
                prevSpin = pose.accentSpinDeg();
            }
        }

        // Luminescent Wax: advance to ambientTicks = 10000, toggle ON and OFF, verify continuous glowAlpha
        BlockState waxUnpressed = wax.defaultBlockState().setValue(AbstractButton.PRESSED, false);
        BlockState waxPressed = waxUnpressed.setValue(AbstractButton.PRESSED, true);
        BumblezoneAnimatedBlockEntity waxBe = new BumblezoneAnimatedBlockEntity(type, pos, waxUnpressed);
        for (int i = 0; i < 10000; i++) {
            BumblezoneAnimatedBlockEntity.clientTick(level, pos, waxUnpressed, waxBe);
        }

        Float prevGlow = null;
        for (int tick = 0; tick < 50; tick++) {
            boolean pressed = tick >= 5 && tick < 25;
            BlockState state = pressed ? waxPressed : waxUnpressed;
            BumblezoneAnimatedBlockEntity.clientTick(level, pos, state, waxBe);
            for (float pt : new float[]{0.25f, 0.5f, 0.75f, 1.0f}) {
                BumblezoneAnimation.BumblezonePose pose = BumblezoneAnimation.solvePose(
                        BumblezoneAnimatedButton.Variant.LUMINESCENT_WAX,
                        waxBe.getInterpolatedProgress(pt),
                        waxBe.getInterpolatedPhaseTicks(pt),
                        waxBe.getInterpolatedAmbientTicks(pt),
                        pressed,
                        waxBe.getAfterglowFactor(pt),
                        waxBe.getInterpolatedSpinPhaseDeg(pt),
                        waxBe.getInterpolatedWavePhaseCycles(pt)
                );
                if (prevGlow != null) {
                    float deltaGlow = Math.abs(pose.glowAlpha() - prevGlow);
                    assertTrue(deltaGlow <= 0.10f,
                            "Luminescent wax glowAlpha must remain continuous across toggle edges: " + deltaGlow);
                }
                prevGlow = pose.glowAlpha();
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
