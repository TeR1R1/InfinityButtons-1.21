package net.larsmans.infinitybuttons.compat.bop;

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
class BopFantasyBlockEntityTest {

    private static final float EPSILON = 1.0e-4f;

    @Test
    void testVariantPressAndReleaseSpeedDifferences() {
        assertVariantSpeeds(BopFantasyButton.Variant.GLOWSHROOM, 0.34f, 0.18f);
        assertVariantSpeeds(BopFantasyButton.Variant.ROSE_QUARTZ, 0.42f, 0.26f);
        assertVariantSpeeds(BopFantasyButton.Variant.FLESH, 0.22f, 0.11f);
        assertVariantSpeeds(BopFantasyButton.Variant.BRIMSTONE_FUMAROLE, 0.48f, 0.22f);
    }

    private static void assertVariantSpeeds(
            BopFantasyButton.Variant variant,
            float expectedPressSpeed,
            float expectedReleaseSpeed
    ) {
        BopFantasyButton button = constructTestBlock(
                () -> new BopFantasyButton(BopFantasyButton.createProperties(variant), variant)
        );
        BlockEntityType<BopFantasyBlockEntity> type = constructTestBlockEntityType(button);
        BlockPos pos = new BlockPos(2, 64, 3);
        BlockState unpressed = button.defaultBlockState().setValue(AbstractButton.PRESSED, false);
        BlockState pressed = unpressed.setValue(AbstractButton.PRESSED, true);
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 100L, 42L);

        BopFantasyBlockEntity be = new BopFantasyBlockEntity(type, pos, unpressed);
        assertFalse(be.isPressedState());
        assertEquals(0.0f, be.getInterpolatedProgress(1.0f), EPSILON);
        assertEquals(40.0f, be.getInterpolatedPhaseTicks(1.0f), EPSILON);

        // Single pressed tick advances by variant press speed and resets phaseTicks to 0
        BopFantasyBlockEntity.clientTick(level, pos, pressed, be);
        assertTrue(be.isPressedState());
        assertEquals(expectedPressSpeed, be.getInterpolatedProgress(1.0f), EPSILON);
        assertEquals(expectedPressSpeed * 0.5f, be.getInterpolatedProgress(0.5f), EPSILON);
        assertEquals(0.0f, be.getInterpolatedPhaseTicks(1.0f), EPSILON);

        // Drive until fully pressed (clamped at 1.0f)
        for (int i = 0; i < 10; i++) {
            BopFantasyBlockEntity.clientTick(level, pos, pressed, be);
        }
        assertEquals(1.0f, be.getInterpolatedProgress(1.0f), EPSILON);

        // Single release tick steps back by variant release speed
        BopFantasyBlockEntity.clientTick(level, pos, unpressed, be);
        assertFalse(be.isPressedState());
        assertEquals(1.0f - expectedReleaseSpeed, be.getInterpolatedProgress(1.0f), EPSILON);
        assertEquals(1.0f - expectedReleaseSpeed * 0.5f, be.getInterpolatedProgress(0.5f), EPSILON);

        // Drive until fully released (clamped at 0.0f)
        for (int i = 0; i < 15; i++) {
            BopFantasyBlockEntity.clientTick(level, pos, unpressed, be);
        }
        assertEquals(0.0f, be.getInterpolatedProgress(1.0f), EPSILON);
    }

    @Test
    void testReleaseAfterglowSixteenTickCountdown() {
        BopFantasyButton button = constructTestBlock(
                () -> new BopFantasyButton(
                        BopFantasyButton.createProperties(BopFantasyButton.Variant.GLOWSHROOM),
                        BopFantasyButton.Variant.GLOWSHROOM
                )
        );
        BlockEntityType<BopFantasyBlockEntity> type = constructTestBlockEntityType(button);
        BlockPos pos = new BlockPos(0, 64, 0);
        BlockState pressed = button.defaultBlockState().setValue(AbstractButton.PRESSED, true);
        BlockState unpressed = pressed.setValue(AbstractButton.PRESSED, false);
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 100L, 99L);

        BopFantasyBlockEntity be = new BopFantasyBlockEntity(type, pos, pressed);
        assertEquals(0.0f, be.getAfterglowFactor(1.0f), EPSILON);

        // Release edge sets afterglowTicks = 16 then decrements once to 15 in the same tick
        BopFantasyBlockEntity.clientTick(level, pos, unpressed, be);
        assertEquals(15.0f / 16.0f, be.getAfterglowFactor(1.0f), EPSILON);

        for (int remaining = 14; remaining >= 1; remaining--) {
            BopFantasyBlockEntity.clientTick(level, pos, unpressed, be);
            assertEquals(remaining / 16.0f, be.getAfterglowFactor(1.0f), EPSILON);
            assertEquals((remaining + 0.5f) / 16.0f, be.getAfterglowFactor(0.5f), EPSILON);
        }

        // 16th tick after release brings afterglow to 0
        BopFantasyBlockEntity.clientTick(level, pos, unpressed, be);
        assertEquals(0.0f, be.getAfterglowFactor(1.0f), EPSILON);
        assertEquals(0.5f / 16.0f, be.getAfterglowFactor(0.5f), EPSILON);

        // Subsequent tick has both prev and current afterglow at 0
        BopFantasyBlockEntity.clientTick(level, pos, unpressed, be);
        assertEquals(0.0f, be.getAfterglowFactor(0.0f), EPSILON);
        assertEquals(0.0f, be.getAfterglowFactor(1.0f), EPSILON);
    }

    @Test
    void testAmbientTicksWrapAroundSynchronouslyPast72000() {
        BopFantasyButton button = constructTestBlock(
                () -> new BopFantasyButton(
                        BopFantasyButton.createProperties(BopFantasyButton.Variant.ROSE_QUARTZ),
                        BopFantasyButton.Variant.ROSE_QUARTZ
                )
        );
        BlockEntityType<BopFantasyBlockEntity> type = constructTestBlockEntityType(button);
        // pos (0, 0, 0) gives seedOffset = 0
        BlockPos pos = BlockPos.ZERO;
        BlockState unpressed = button.defaultBlockState().setValue(AbstractButton.PRESSED, false);
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 0L, 7L);

        BopFantasyBlockEntity be = new BopFantasyBlockEntity(type, pos, unpressed);
        assertEquals(0.0f, be.getInterpolatedAmbientTicks(1.0f), EPSILON);

        for (int i = 0; i < 72000; i++) {
            BopFantasyBlockEntity.clientTick(level, pos, unpressed, be);
        }
        assertEquals(72000.0f, be.getInterpolatedAmbientTicks(1.0f), EPSILON);
        assertEquals(71999.0f, be.getInterpolatedAmbientTicks(0.0f), EPSILON);

        // Tick 72001 wraps both ambientTicks (72001 -> 1) and prevAmbientTicks (72000 -> 0)
        BopFantasyBlockEntity.clientTick(level, pos, unpressed, be);
        assertEquals(0.0f, be.getInterpolatedAmbientTicks(0.0f), EPSILON);
        assertEquals(0.5f, be.getInterpolatedAmbientTicks(0.5f), EPSILON);
        assertEquals(1.0f, be.getInterpolatedAmbientTicks(1.0f), EPSILON);
    }

    @Test
    void testPressedAndAfterglowParticleEmissionForAllVariants() {
        for (BopFantasyButton.Variant variant : BopFantasyButton.Variant.values()) {
            BopFantasyButton button = constructTestBlock(
                    () -> new BopFantasyButton(BopFantasyButton.createProperties(variant), variant)
            );
            BlockEntityType<BopFantasyBlockEntity> type = constructTestBlockEntityType(button);
            BlockPos pos = new BlockPos(5, 65, -2);
            BlockState unpressed = button.defaultBlockState().setValue(AbstractButton.PRESSED, false);
            BlockState pressed = unpressed.setValue(AbstractButton.PRESSED, true);

            RecordingClientLevel clientLevel = RecordingClientLevel.create(Level.OVERWORLD, 100L, 12345L);
            BopFantasyBlockEntity be = new BopFantasyBlockEntity(type, pos, unpressed);

            // Idle unpressed state emits no particles
            for (int i = 0; i < 10; i++) {
                BopFantasyBlockEntity.clientTick(clientLevel, pos, unpressed, be);
            }
            assertTrue(clientLevel.particles().isEmpty(), () -> "Idle " + variant + " should not emit particles");

            // Pressed state emits variant-specific active particles
            for (int i = 0; i < 40; i++) {
                BopFantasyBlockEntity.clientTick(clientLevel, pos, pressed, be);
            }
            Set<ParticleOptions> pressedParticles = clientLevel.particles().stream()
                    .map(RecordingClientLevel.RecordedParticle::particle)
                    .collect(Collectors.toSet());
            assertFalse(pressedParticles.isEmpty(), () -> "Pressed " + variant + " should emit particles");
            assertExpectedPressedParticles(variant, pressedParticles);

            // Release afterglow emits variant-specific afterglow particles across 15 active afterglow ticks
            clientLevel.clearRecorded();
            for (int i = 0; i < 15; i++) {
                BopFantasyBlockEntity.clientTick(clientLevel, pos, unpressed, be);
            }
            Set<ParticleOptions> afterglowParticles = clientLevel.particles().stream()
                    .map(RecordingClientLevel.RecordedParticle::particle)
                    .collect(Collectors.toSet());
            assertFalse(afterglowParticles.isEmpty(), () -> "Afterglow " + variant + " should emit particles");
            assertExpectedAfterglowParticles(variant, afterglowParticles);

            // Once afterglow expires (tick 16+), no particles are emitted
            clientLevel.clearRecorded();
            for (int i = 0; i < 10; i++) {
                BopFantasyBlockEntity.clientTick(clientLevel, pos, unpressed, be);
            }
            assertTrue(clientLevel.particles().isEmpty(), () -> "Expired afterglow for " + variant + " should emit no particles");

            // Server-side level never emits client particles
            RecordingClientLevel serverLevel = RecordingClientLevel.createServerSide(Level.OVERWORLD, 100L, 12345L);
            for (int i = 0; i < 20; i++) {
                BopFantasyBlockEntity.clientTick(serverLevel, pos, pressed, be);
            }
            assertTrue(serverLevel.particles().isEmpty(), () -> "Server level should never emit particles for " + variant);
        }
    }

    private static void assertExpectedPressedParticles(
            BopFantasyButton.Variant variant,
            Set<ParticleOptions> observed
    ) {
        switch (variant) {
            case GLOWSHROOM -> assertTrue(observed.contains(ParticleTypes.GLOW));
            case ROSE_QUARTZ -> {
                assertTrue(observed.contains(ParticleTypes.END_ROD));
                assertTrue(observed.contains(BopFantasyButton.ROSE_QUARTZ_DUST)
                        || observed.contains(BopFantasyButton.ROSE_QUARTZ_PEARL_DUST));
            }
            case FLESH -> {
                assertTrue(observed.contains(BopFantasyButton.FLESH_BLOOD_DUST)
                        || observed.contains(BopFantasyButton.FLESH_DEEP_DUST));
                assertTrue(observed.contains(ParticleTypes.BUBBLE_POP));
            }
            case BRIMSTONE_FUMAROLE -> {
                assertTrue(observed.contains(ParticleTypes.FLAME));
                assertTrue(observed.contains(ParticleTypes.SMOKE));
                assertTrue(observed.contains(BopFantasyButton.BRIMSTONE_SULFUR_DUST));
            }
        }
    }

    private static void assertExpectedAfterglowParticles(
            BopFantasyButton.Variant variant,
            Set<ParticleOptions> observed
    ) {
        switch (variant) {
            case GLOWSHROOM -> assertTrue(observed.contains(BopFantasyButton.GLOWSHROOM_CYAN_DUST));
            case ROSE_QUARTZ -> assertTrue(observed.contains(BopFantasyButton.ROSE_QUARTZ_PEARL_DUST));
            case FLESH -> assertTrue(observed.contains(ParticleTypes.CRIMSON_SPORE));
            case BRIMSTONE_FUMAROLE -> assertTrue(observed.contains(ParticleTypes.CAMPFIRE_COSY_SMOKE));
        }
    }

    @Test
    void testRoseQuartzSpinAndFleshHeartbeatContinuityAtHighAmbientTicks() {
        // Rose Quartz: cross 360-degree spin wrap and ambientTicks=72000 wrap across toggle transitions
        BopFantasyButton roseQuartz = constructTestBlock(
                () -> new BopFantasyButton(
                        BopFantasyButton.createProperties(BopFantasyButton.Variant.ROSE_QUARTZ),
                        BopFantasyButton.Variant.ROSE_QUARTZ
                )
        );
        BlockEntityType<BopFantasyBlockEntity> rqType = constructTestBlockEntityType(roseQuartz);
        BlockPos pos = BlockPos.ZERO;
        BlockState rqUnpressed = roseQuartz.defaultBlockState().setValue(AbstractButton.PRESSED, false);
        BlockState rqPressed = rqUnpressed.setValue(AbstractButton.PRESSED, true);
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 0L, 73L);

        BopFantasyBlockEntity rqBe = new BopFantasyBlockEntity(rqType, pos, rqUnpressed);
        for (int i = 0; i < 71990; i++) {
            BopFantasyBlockEntity.clientTick(level, pos, rqUnpressed, rqBe);
        }

        Float prevSpin = null;
        for (int tick = 0; tick < 280; tick++) {
            boolean isPressed = (tick >= 5 && tick < 240) || (tick >= 250 && tick < 260);
            BopFantasyBlockEntity.clientTick(level, pos, isPressed ? rqPressed : rqUnpressed, rqBe);
            for (float pt : new float[]{0.25f, 0.5f, 0.75f, 1.0f}) {
                BopFantasyAnimation.FantasyButtonPose pose = BopFantasyAnimation.solvePose(
                        BopFantasyButton.Variant.ROSE_QUARTZ,
                        rqBe.getInterpolatedProgress(pt),
                        rqBe.getInterpolatedPhaseTicks(pt),
                        rqBe.getInterpolatedAmbientTicks(pt),
                        isPressed,
                        rqBe.getAfterglowFactor(pt),
                        rqBe.getInterpolatedSpinPhaseDeg(pt),
                        rqBe.getInterpolatedWavePhaseCycles(pt)
                );
                if (prevSpin != null) {
                    float delta = Math.abs(shortestSignedAngleDeltaDeg(prevSpin, pose.accentSpinDeg()));
                    assertTrue(delta <= 2.5f,
                            "Rose quartz spin must not jump across 360-degree wrap: " + delta);
                }
                prevSpin = pose.accentSpinDeg();
            }
        }

        // Flesh: advance to ambientTicks = 10000, press/release and assert smooth heartbeat glow continuity
        BopFantasyButton flesh = constructTestBlock(
                () -> new BopFantasyButton(
                        BopFantasyButton.createProperties(BopFantasyButton.Variant.FLESH),
                        BopFantasyButton.Variant.FLESH
                )
        );
        BlockEntityType<BopFantasyBlockEntity> fleshType = constructTestBlockEntityType(flesh);
        BlockState fleshUnpressed = flesh.defaultBlockState().setValue(AbstractButton.PRESSED, false);
        BlockState fleshPressed = fleshUnpressed.setValue(AbstractButton.PRESSED, true);
        BopFantasyBlockEntity fleshBe = new BopFantasyBlockEntity(fleshType, pos, fleshUnpressed);
        for (int i = 0; i < 10000; i++) {
            BopFantasyBlockEntity.clientTick(level, pos, fleshUnpressed, fleshBe);
        }

        Float prevGlow = null;
        for (int tick = 0; tick < 60; tick++) {
            boolean isPressed = tick >= 5 && tick < 30;
            BopFantasyBlockEntity.clientTick(level, pos, isPressed ? fleshPressed : fleshUnpressed, fleshBe);
            for (float pt : new float[]{0.25f, 0.5f, 0.75f, 1.0f}) {
                BopFantasyAnimation.FantasyButtonPose pose = BopFantasyAnimation.solvePose(
                        BopFantasyButton.Variant.FLESH,
                        fleshBe.getInterpolatedProgress(pt),
                        fleshBe.getInterpolatedPhaseTicks(pt),
                        fleshBe.getInterpolatedAmbientTicks(pt),
                        isPressed,
                        fleshBe.getAfterglowFactor(pt),
                        fleshBe.getInterpolatedSpinPhaseDeg(pt),
                        fleshBe.getInterpolatedWavePhaseCycles(pt)
                );
                if (prevGlow != null) {
                    float deltaGlow = Math.abs(pose.glowAlpha() - prevGlow);
                    assertTrue(deltaGlow <= 0.12f,
                            "Flesh heartbeat glowAlpha must remain continuous across press/release edges: " + deltaGlow);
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
