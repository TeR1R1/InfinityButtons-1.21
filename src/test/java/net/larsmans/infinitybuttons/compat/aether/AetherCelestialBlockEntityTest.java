package net.larsmans.infinitybuttons.compat.aether;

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
class AetherCelestialBlockEntityTest {

    private static final float EPSILON = 1.0e-4f;

    @Test
    void testAllVariantsPressAndReleaseSpeedsAndPhaseOffset() {
        assertVariantSpeeds(AetherCelestialButton.Variant.BLUE_AERCLOUD, 0.42f, 0.24f);
        assertVariantSpeeds(AetherCelestialButton.Variant.AETHER_ALTAR, 0.34f, 0.20f);
        assertVariantSpeeds(AetherCelestialButton.Variant.CHEST_MIMIC, 0.48f, 0.32f);
    }

    private static void assertVariantSpeeds(
            AetherCelestialButton.Variant variant,
            float expectedPressSpeed,
            float expectedReleaseSpeed
    ) {
        AetherCelestialButton button = constructTestBlock(
                () -> new AetherCelestialButton(AetherCelestialButton.createProperties(variant), variant)
        );
        BlockEntityType<AetherCelestialBlockEntity> type = constructTestBlockEntityType(button);
        BlockPos pos = new BlockPos(7, 64, 3);
        float expectedSeedOffset = Math.abs((pos.getX() * 13 + pos.getY() * 7 + pos.getZ() * 17) % 60);
        BlockState unpressed = button.defaultBlockState().setValue(AbstractButton.PRESSED, false);
        BlockState pressed = unpressed.setValue(AbstractButton.PRESSED, true);
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 100L, 42L);

        AetherCelestialBlockEntity be = new AetherCelestialBlockEntity(type, pos, unpressed);
        assertEquals(expectedSeedOffset, be.getInterpolatedAmbientTicks(1.0f), EPSILON);

        AetherCelestialBlockEntity.clientTick(level, pos, pressed, be);
        assertTrue(be.isPressedState());
        assertEquals(expectedPressSpeed, be.getInterpolatedProgress(1.0f), EPSILON);

        for (int i = 0; i < 10; i++) {
            AetherCelestialBlockEntity.clientTick(level, pos, pressed, be);
        }
        assertEquals(1.0f, be.getInterpolatedProgress(1.0f), EPSILON);

        AetherCelestialBlockEntity.clientTick(level, pos, unpressed, be);
        assertFalse(be.isPressedState());
        assertEquals(1.0f - expectedReleaseSpeed, be.getInterpolatedProgress(1.0f), EPSILON);
    }

    @Test
    void testIdleAmbientClockRespectsIdleBreathingAndActiveState() {
        for (AetherCelestialButton.Variant variant : AetherCelestialButton.Variant.values()) {
            AetherCelestialButton button = constructTestBlock(
                    () -> new AetherCelestialButton(AetherCelestialButton.createProperties(variant), variant)
            );
            BlockEntityType<AetherCelestialBlockEntity> type = constructTestBlockEntityType(button);
            BlockPos pos = BlockPos.ZERO;
            BlockState unpressed = button.defaultBlockState().setValue(AbstractButton.PRESSED, false);
            BlockState pressed = unpressed.setValue(AbstractButton.PRESSED, true);
            RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 100L, 42L);

            AetherCelestialBlockEntity be = new AetherCelestialBlockEntity(type, pos, unpressed);
            AetherCelestialBlockEntity.clientTick(level, pos, unpressed, be);
            if (variant.hasIdleBreathing()) {
                assertEquals(1.0f, be.getInterpolatedAmbientTicks(1.0f), EPSILON);
            } else {
                assertEquals(0.0f, be.getInterpolatedAmbientTicks(1.0f), EPSILON);
            }

            float beforePress = be.getInterpolatedAmbientTicks(1.0f);
            AetherCelestialBlockEntity.clientTick(level, pos, pressed, be);
            assertEquals(beforePress + 1.0f, be.getInterpolatedAmbientTicks(1.0f), EPSILON);
        }
    }

    @Test
    void testReleaseAfterglowSixteenTickCountdown() {
        AetherCelestialButton button = constructTestBlock(
                () -> new AetherCelestialButton(
                        AetherCelestialButton.createProperties(AetherCelestialButton.Variant.AETHER_ALTAR),
                        AetherCelestialButton.Variant.AETHER_ALTAR
                )
        );
        BlockEntityType<AetherCelestialBlockEntity> type = constructTestBlockEntityType(button);
        BlockPos pos = BlockPos.ZERO;
        BlockState pressed = button.defaultBlockState().setValue(AbstractButton.PRESSED, true);
        BlockState unpressed = pressed.setValue(AbstractButton.PRESSED, false);
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 100L, 19L);

        AetherCelestialBlockEntity be = new AetherCelestialBlockEntity(type, pos, pressed);
        AetherCelestialBlockEntity.clientTick(level, pos, unpressed, be);
        assertEquals(15.0f / 16.0f, be.getAfterglowFactor(1.0f), EPSILON);

        for (int remaining = 14; remaining >= 1; remaining--) {
            AetherCelestialBlockEntity.clientTick(level, pos, unpressed, be);
            assertEquals(remaining / 16.0f, be.getAfterglowFactor(1.0f), EPSILON);
        }

        AetherCelestialBlockEntity.clientTick(level, pos, unpressed, be);
        assertEquals(0.0f, be.getAfterglowFactor(1.0f), EPSILON);
    }

    @Test
    void testPressedAndAfterglowParticleEmissionForAllVariants() {
        for (AetherCelestialButton.Variant variant : AetherCelestialButton.Variant.values()) {
            AetherCelestialButton button = constructTestBlock(
                    () -> new AetherCelestialButton(AetherCelestialButton.createProperties(variant), variant)
            );
            BlockEntityType<AetherCelestialBlockEntity> type = constructTestBlockEntityType(button);
            BlockPos pos = new BlockPos(-3, 72, 4);
            BlockState unpressed = button.defaultBlockState().setValue(AbstractButton.PRESSED, false);
            BlockState pressed = unpressed.setValue(AbstractButton.PRESSED, true);

            RecordingClientLevel clientLevel = RecordingClientLevel.create(Level.OVERWORLD, 100L, 12345L);
            AetherCelestialBlockEntity be = new AetherCelestialBlockEntity(type, pos, unpressed);

            for (int i = 0; i < 10; i++) {
                AetherCelestialBlockEntity.clientTick(clientLevel, pos, unpressed, be);
            }
            assertTrue(clientLevel.particles().isEmpty(), () -> "Idle " + variant + " should emit no particles");

            for (int i = 0; i < 40; i++) {
                AetherCelestialBlockEntity.clientTick(clientLevel, pos, pressed, be);
            }
            Set<ParticleOptions> pressedParticles = clientLevel.particles().stream()
                    .map(RecordingClientLevel.RecordedParticle::particle)
                    .collect(Collectors.toSet());
            assertExpectedPressedParticles(variant, pressedParticles);

            clientLevel.clearRecorded();
            for (int i = 0; i < 15; i++) {
                AetherCelestialBlockEntity.clientTick(clientLevel, pos, unpressed, be);
            }
            Set<ParticleOptions> afterglowParticles = clientLevel.particles().stream()
                    .map(RecordingClientLevel.RecordedParticle::particle)
                    .collect(Collectors.toSet());
            assertExpectedAfterglowParticles(variant, afterglowParticles);

            RecordingClientLevel serverLevel = RecordingClientLevel.createServerSide(Level.OVERWORLD, 100L, 12345L);
            for (int i = 0; i < 20; i++) {
                AetherCelestialBlockEntity.clientTick(serverLevel, pos, pressed, be);
            }
            assertTrue(serverLevel.particles().isEmpty(), () -> "Server level must never emit particles for " + variant);
        }
    }

    private static void assertExpectedPressedParticles(
            AetherCelestialButton.Variant variant,
            Set<ParticleOptions> observed
    ) {
        switch (variant) {
            case BLUE_AERCLOUD -> assertTrue(observed.contains(ParticleTypes.CLOUD));
            case AETHER_ALTAR -> assertTrue(observed.contains(ParticleTypes.END_ROD));
            case CHEST_MIMIC -> assertTrue(observed.contains(AetherCelestialButton.MIMIC_SPARK_DUST));
        }
    }

    private static void assertExpectedAfterglowParticles(
            AetherCelestialButton.Variant variant,
            Set<ParticleOptions> observed
    ) {
        switch (variant) {
            case BLUE_AERCLOUD -> assertTrue(observed.contains(AetherCelestialButton.AERCLOUD_MIST_DUST));
            case AETHER_ALTAR -> assertTrue(observed.contains(AetherCelestialButton.ALTAR_GOLD_DUST));
            case CHEST_MIMIC -> assertTrue(observed.isEmpty(),
                    "CHEST_MIMIC does not emit afterglow particles after release");
        }
    }

    @Test
    void testAetherAltarSpinContinuityAcrossHighAmbientTicksAndWrap() {
        AetherCelestialButton altar = constructTestBlock(
                () -> new AetherCelestialButton(
                        AetherCelestialButton.createProperties(AetherCelestialButton.Variant.AETHER_ALTAR),
                        AetherCelestialButton.Variant.AETHER_ALTAR
                )
        );
        BlockEntityType<AetherCelestialBlockEntity> type = constructTestBlockEntityType(altar);
        BlockPos pos = BlockPos.ZERO;
        BlockState unpressed = altar.defaultBlockState().setValue(AbstractButton.PRESSED, false);
        BlockState pressed = unpressed.setValue(AbstractButton.PRESSED, true);
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 0L, 23L);

        AetherCelestialBlockEntity be = new AetherCelestialBlockEntity(type, pos, unpressed);
        for (int i = 0; i < 71990; i++) {
            AetherCelestialBlockEntity.clientTick(level, pos, unpressed, be);
        }

        Float prevSpin = null;
        for (int tick = 0; tick < 60; tick++) {
            boolean isPressed = tick >= 5 && tick < 25;
            AetherCelestialBlockEntity.clientTick(level, pos, isPressed ? pressed : unpressed, be);
            for (float pt : new float[]{0.25f, 0.5f, 0.75f, 1.0f}) {
                AetherCelestialAnimation.AetherCelestialPose pose = AetherCelestialAnimation.solvePose(
                        AetherCelestialButton.Variant.AETHER_ALTAR,
                        be.getInterpolatedProgress(pt),
                        be.getInterpolatedPhaseTicks(pt),
                        be.getInterpolatedAmbientTicks(pt),
                        isPressed,
                        be.getAfterglowFactor(pt),
                        be.getInterpolatedSpinPhaseDeg(pt),
                        be.getInterpolatedWavePhaseCycles(pt)
                );
                if (prevSpin != null) {
                    float signedDelta = shortestSignedAngleDeltaDeg(prevSpin, pose.accentSpinDeg());
                    assertTrue(signedDelta >= -1.0e-3f && signedDelta <= 1.3f,
                            "Aether altar spin must not explode or reverse on press/release: " + signedDelta);
                }
                prevSpin = pose.accentSpinDeg();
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
