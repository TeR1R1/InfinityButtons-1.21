package net.larsmans.infinitybuttons.compat.deeperdarker;

import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
import net.larsmans.infinitybuttons.client.RecordingClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.Set;
import java.util.stream.Collectors;

import static net.larsmans.infinitybuttons.TestBlockFactory.constructTestBlock;
import static net.larsmans.infinitybuttons.TestBlockFactory.constructTestBlockEntityType;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class DeeperDarkerBlockEntityTest {

    private static final float EPSILON = 1.0e-4f;

    @Test
    void testAllVariantsPressAndReleaseSpeedsAndPhaseOffset() {
        assertVariantSpeeds(DeeperDarkerButton.Variant.SCULK_JAW, 0.46f, 0.20f);
        assertVariantSpeeds(DeeperDarkerButton.Variant.SCULK_TRANSMITTER, 0.40f, 0.24f);
        assertVariantSpeeds(DeeperDarkerButton.Variant.POROUS_SCULK_GLEAM, 0.30f, 0.16f);
        assertVariantSpeeds(DeeperDarkerButton.Variant.ANCIENT_VASE, 0.36f, 0.22f);
    }

    private static void assertVariantSpeeds(
            DeeperDarkerButton.Variant variant,
            float expectedPressSpeed,
            float expectedReleaseSpeed
    ) {
        DeeperDarkerButton button = constructTestBlock(
                () -> new DeeperDarkerButton(DeeperDarkerButton.createProperties(variant), variant)
        );
        BlockEntityType<DeeperDarkerBlockEntity> type = constructTestBlockEntityType(button);
        BlockPos pos = new BlockPos(5, 64, -7);
        float expectedSeedOffset = Math.abs((pos.getX() * 11 + pos.getY() * 7 + pos.getZ() * 19) % 60);
        BlockState unpressed = button.defaultBlockState().setValue(AbstractButton.PRESSED, false);
        BlockState pressed = unpressed.setValue(AbstractButton.PRESSED, true);
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 100L, 42L);

        DeeperDarkerBlockEntity be = new DeeperDarkerBlockEntity(type, pos, unpressed);
        assertEquals(expectedSeedOffset, be.getInterpolatedAmbientTicks(1.0f), EPSILON);

        DeeperDarkerBlockEntity.clientTick(level, pos, pressed, be);
        assertTrue(be.isPressedState());
        assertEquals(expectedPressSpeed, be.getInterpolatedProgress(1.0f), EPSILON);

        for (int i = 0; i < 10; i++) {
            DeeperDarkerBlockEntity.clientTick(level, pos, pressed, be);
        }
        assertEquals(1.0f, be.getInterpolatedProgress(1.0f), EPSILON);

        DeeperDarkerBlockEntity.clientTick(level, pos, unpressed, be);
        assertFalse(be.isPressedState());
        assertEquals(1.0f - expectedReleaseSpeed, be.getInterpolatedProgress(1.0f), EPSILON);
    }

    @Test
    void testIdleAmbientClockRespectsIdleBreathingAndActiveState() {
        for (DeeperDarkerButton.Variant variant : DeeperDarkerButton.Variant.values()) {
            DeeperDarkerButton button = constructTestBlock(
                    () -> new DeeperDarkerButton(DeeperDarkerButton.createProperties(variant), variant)
            );
            BlockEntityType<DeeperDarkerBlockEntity> type = constructTestBlockEntityType(button);
            BlockPos pos = BlockPos.ZERO;
            BlockState unpressed = button.defaultBlockState().setValue(AbstractButton.PRESSED, false);
            BlockState pressed = unpressed.setValue(AbstractButton.PRESSED, true);
            RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 100L, 42L);

            DeeperDarkerBlockEntity be = new DeeperDarkerBlockEntity(type, pos, unpressed);
            DeeperDarkerBlockEntity.clientTick(level, pos, unpressed, be);
            if (variant.hasIdleBreathing()) {
                assertEquals(1.0f, be.getInterpolatedAmbientTicks(1.0f), EPSILON,
                        variant + " with idle breathing must advance ambientTicks while idle");
            } else {
                assertEquals(0.0f, be.getInterpolatedAmbientTicks(1.0f), EPSILON,
                        variant + " without idle breathing must pause ambientTicks while idle");
            }

            float beforePress = be.getInterpolatedAmbientTicks(1.0f);
            DeeperDarkerBlockEntity.clientTick(level, pos, pressed, be);
            assertEquals(beforePress + 1.0f, be.getInterpolatedAmbientTicks(1.0f), EPSILON,
                    variant + " must always advance ambientTicks while actively pressed");
        }
    }

    @Test
    void testReleaseAfterglowSixteenTickCountdown() {
        DeeperDarkerButton button = constructTestBlock(
                () -> new DeeperDarkerButton(
                        DeeperDarkerButton.createProperties(DeeperDarkerButton.Variant.SCULK_JAW),
                        DeeperDarkerButton.Variant.SCULK_JAW
                )
        );
        BlockEntityType<DeeperDarkerBlockEntity> type = constructTestBlockEntityType(button);
        BlockPos pos = BlockPos.ZERO;
        BlockState pressed = button.defaultBlockState().setValue(AbstractButton.PRESSED, true);
        BlockState unpressed = pressed.setValue(AbstractButton.PRESSED, false);
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 100L, 9L);

        DeeperDarkerBlockEntity be = new DeeperDarkerBlockEntity(type, pos, pressed);
        DeeperDarkerBlockEntity.clientTick(level, pos, unpressed, be);
        assertEquals(15.0f / 16.0f, be.getAfterglowFactor(1.0f), EPSILON);

        for (int remaining = 14; remaining >= 1; remaining--) {
            DeeperDarkerBlockEntity.clientTick(level, pos, unpressed, be);
            assertEquals(remaining / 16.0f, be.getAfterglowFactor(1.0f), EPSILON);
        }

        DeeperDarkerBlockEntity.clientTick(level, pos, unpressed, be);
        assertEquals(0.0f, be.getAfterglowFactor(1.0f), EPSILON);
    }

    @Test
    void testPressedAndAfterglowParticleEmissionForAllVariants() {
        for (DeeperDarkerButton.Variant variant : DeeperDarkerButton.Variant.values()) {
            DeeperDarkerButton button = constructTestBlock(
                    () -> new DeeperDarkerButton(DeeperDarkerButton.createProperties(variant), variant)
            );
            BlockEntityType<DeeperDarkerBlockEntity> type = constructTestBlockEntityType(button);
            BlockPos pos = new BlockPos(2, 64, 6);
            BlockState unpressed = button.defaultBlockState().setValue(AbstractButton.PRESSED, false);
            BlockState pressed = unpressed.setValue(AbstractButton.PRESSED, true);

            RecordingClientLevel clientLevel = RecordingClientLevel.create(Level.OVERWORLD, 100L, 12345L);
            DeeperDarkerBlockEntity be = new DeeperDarkerBlockEntity(type, pos, unpressed);

            for (int i = 0; i < 10; i++) {
                DeeperDarkerBlockEntity.clientTick(clientLevel, pos, unpressed, be);
            }
            assertTrue(clientLevel.particles().isEmpty(), () -> "Idle " + variant + " should emit no particles");

            for (int i = 0; i < 40; i++) {
                DeeperDarkerBlockEntity.clientTick(clientLevel, pos, pressed, be);
            }
            Set<ParticleOptions> pressedParticles = clientLevel.particles().stream()
                    .map(RecordingClientLevel.RecordedParticle::particle)
                    .collect(Collectors.toSet());
            assertExpectedPressedParticles(variant, pressedParticles);

            clientLevel.clearRecorded();
            for (int i = 0; i < 15; i++) {
                DeeperDarkerBlockEntity.clientTick(clientLevel, pos, unpressed, be);
            }
            Set<ParticleOptions> afterglowParticles = clientLevel.particles().stream()
                    .map(RecordingClientLevel.RecordedParticle::particle)
                    .collect(Collectors.toSet());
            assertExpectedAfterglowParticles(variant, afterglowParticles);

            clientLevel.clearRecorded();
            for (int i = 0; i < 10; i++) {
                DeeperDarkerBlockEntity.clientTick(clientLevel, pos, unpressed, be);
            }
            assertTrue(clientLevel.particles().isEmpty(), () -> "Expired afterglow should emit no particles for " + variant);

            RecordingClientLevel serverLevel = RecordingClientLevel.createServerSide(Level.OVERWORLD, 100L, 12345L);
            for (int i = 0; i < 20; i++) {
                DeeperDarkerBlockEntity.clientTick(serverLevel, pos, pressed, be);
            }
            assertTrue(serverLevel.particles().isEmpty(), () -> "Server level must never emit particles for " + variant);
        }
    }

    private static void assertExpectedPressedParticles(
            DeeperDarkerButton.Variant variant,
            Set<ParticleOptions> observed
    ) {
        switch (variant) {
            case SCULK_JAW, SCULK_TRANSMITTER -> assertTrue(observed.contains(ParticleTypes.SCULK_CHARGE_POP));
            case POROUS_SCULK_GLEAM -> assertTrue(observed.contains(ParticleTypes.GLOW));
            case ANCIENT_VASE -> assertTrue(observed.contains(ParticleTypes.SCULK_SOUL));
        }
    }

    private static void assertExpectedAfterglowParticles(
            DeeperDarkerButton.Variant variant,
            Set<ParticleOptions> observed
    ) {
        switch (variant) {
            case SCULK_JAW -> assertTrue(observed.contains(DeeperDarkerButton.SCULK_CYAN_DUST));
            case SCULK_TRANSMITTER -> assertTrue(observed.contains(DeeperDarkerButton.SONIC_TEAL_DUST));
            case POROUS_SCULK_GLEAM -> assertTrue(observed.contains(DeeperDarkerButton.GLEAM_LIME_DUST));
            case ANCIENT_VASE -> assertTrue(observed.contains(DeeperDarkerButton.VASE_SOUL_DUST));
        }
    }

    @Test
    void testSculkJawReleaseContinuityAndSculkTransmitterSpinContinuity() {
        // Sculk Jaw: releasing from fully pressed must smoothly ease from 14 deg to 0 deg without a 1-frame snap
        DeeperDarkerButton jaw = constructTestBlock(
                () -> new DeeperDarkerButton(
                        DeeperDarkerButton.createProperties(DeeperDarkerButton.Variant.SCULK_JAW),
                        DeeperDarkerButton.Variant.SCULK_JAW
                )
        );
        BlockEntityType<DeeperDarkerBlockEntity> jawType = constructTestBlockEntityType(jaw);
        BlockPos pos = BlockPos.ZERO;
        BlockState jawUnpressed = jaw.defaultBlockState().setValue(AbstractButton.PRESSED, false);
        BlockState jawPressed = jawUnpressed.setValue(AbstractButton.PRESSED, true);
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 0L, 53L);

        DeeperDarkerBlockEntity jawBe = new DeeperDarkerBlockEntity(jawType, pos, jawPressed);
        Float prevJawSpin = null;
        for (int tick = 0; tick < 20; tick++) {
            boolean isPressed = tick < 4;
            DeeperDarkerBlockEntity.clientTick(level, pos, isPressed ? jawPressed : jawUnpressed, jawBe);
            for (float pt : new float[]{0.25f, 0.5f, 0.75f, 1.0f}) {
                DeeperDarkerAnimation.DeeperDarkerPose pose = DeeperDarkerAnimation.solvePose(
                        DeeperDarkerButton.Variant.SCULK_JAW,
                        jawBe.getInterpolatedProgress(pt),
                        jawBe.getInterpolatedPhaseTicks(pt),
                        jawBe.getInterpolatedAmbientTicks(pt),
                        isPressed,
                        jawBe.getAfterglowFactor(pt),
                        jawBe.getInterpolatedSpinPhaseDeg(pt),
                        jawBe.getInterpolatedWavePhaseCycles(pt)
                );
                if (prevJawSpin != null) {
                    float delta = Math.abs(pose.accentSpinDeg() - prevJawSpin);
                    assertTrue(delta <= 2.5f,
                            "Sculk jaw accentSpinDeg must close smoothly on release instead of snapping: " + delta);
                }
                prevJawSpin = pose.accentSpinDeg();
            }
        }
        assertEquals(0.0f, prevJawSpin, EPSILON);

        // Sculk Transmitter: advance across 360-degree spin wrap and ambientTicks=72000 wrap with press/release
        DeeperDarkerButton transmitter = constructTestBlock(
                () -> new DeeperDarkerButton(
                        DeeperDarkerButton.createProperties(DeeperDarkerButton.Variant.SCULK_TRANSMITTER),
                        DeeperDarkerButton.Variant.SCULK_TRANSMITTER
                )
        );
        BlockEntityType<DeeperDarkerBlockEntity> txType = constructTestBlockEntityType(transmitter);
        BlockState txUnpressed = transmitter.defaultBlockState().setValue(AbstractButton.PRESSED, false);
        BlockState txPressed = txUnpressed.setValue(AbstractButton.PRESSED, true);
        DeeperDarkerBlockEntity txBe = new DeeperDarkerBlockEntity(txType, pos, txUnpressed);
        for (int i = 0; i < 71990; i++) {
            DeeperDarkerBlockEntity.clientTick(level, pos, txUnpressed, txBe);
        }

        Float prevTxSpin = null;
        for (int tick = 0; tick < 220; tick++) {
            boolean isPressed = (tick >= 5 && tick < 170) || (tick >= 180 && tick < 195);
            DeeperDarkerBlockEntity.clientTick(level, pos, isPressed ? txPressed : txUnpressed, txBe);
            for (float pt : new float[]{0.25f, 0.5f, 0.75f, 1.0f}) {
                DeeperDarkerAnimation.DeeperDarkerPose pose = DeeperDarkerAnimation.solvePose(
                        DeeperDarkerButton.Variant.SCULK_TRANSMITTER,
                        txBe.getInterpolatedProgress(pt),
                        txBe.getInterpolatedPhaseTicks(pt),
                        txBe.getInterpolatedAmbientTicks(pt),
                        isPressed,
                        txBe.getAfterglowFactor(pt),
                        txBe.getInterpolatedSpinPhaseDeg(pt),
                        txBe.getInterpolatedWavePhaseCycles(pt)
                );
                if (prevTxSpin != null) {
                    float delta = Math.abs(shortestSignedAngleDeltaDeg(prevTxSpin, pose.accentSpinDeg()));
                    assertTrue(delta <= 2.5f,
                            "Sculk transmitter spin must not jump across 360-degree wrap: " + delta);
                }
                prevTxSpin = pose.accentSpinDeg();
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
