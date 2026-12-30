package net.larsmans.infinitybuttons.compat.waystones;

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
class WaystonesRunicBlockEntityTest {

    private static final float EPSILON = 1.0e-4f;

    @Test
    void testAllVariantsPressAndReleaseSpeedsAndPhaseOffset() {
        assertVariantSpeeds(WaystonesRunicButton.Variant.WAYSTONE, 0.36f, 0.20f);
        assertVariantSpeeds(WaystonesRunicButton.Variant.DEEPSLATE_WAYSTONE, 0.36f, 0.20f);
        assertVariantSpeeds(WaystonesRunicButton.Variant.BLACKSTONE_WAYSTONE, 0.36f, 0.20f);
        assertVariantSpeeds(WaystonesRunicButton.Variant.END_STONE_WAYSTONE, 0.36f, 0.20f);
        assertVariantSpeeds(WaystonesRunicButton.Variant.WARP_PLATE_LOCK, 0.24f, 0.22f);
        assertVariantSpeeds(WaystonesRunicButton.Variant.SHARESTONE, 0.40f, 0.24f);
        assertVariantSpeeds(WaystonesRunicButton.Variant.PORTSTONE, 0.40f, 0.24f);
    }

    private static void assertVariantSpeeds(
            WaystonesRunicButton.Variant variant,
            float expectedPressSpeed,
            float expectedReleaseSpeed
    ) {
        WaystonesRunicButton button = constructTestBlock(
                () -> new WaystonesRunicButton(WaystonesRunicButton.createProperties(variant), variant)
        );
        BlockEntityType<WaystonesRunicBlockEntity> type = constructTestBlockEntityType(button);
        BlockPos pos = new BlockPos(3, 64, -5);
        float expectedSeedOffset = Math.abs((pos.getX() * 19 + pos.getY() * 11 + pos.getZ() * 23) % 64);
        BlockState unpressed = button.defaultBlockState().setValue(AbstractButton.PRESSED, false);
        BlockState pressed = unpressed.setValue(AbstractButton.PRESSED, true);
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 100L, 42L);

        WaystonesRunicBlockEntity be = new WaystonesRunicBlockEntity(type, pos, unpressed);
        assertEquals(expectedSeedOffset, be.getInterpolatedAmbientTicks(1.0f), EPSILON);
        assertFalse(be.isPressedState());

        WaystonesRunicBlockEntity.clientTick(level, pos, pressed, be);
        assertTrue(be.isPressedState());
        assertEquals(expectedPressSpeed, be.getInterpolatedProgress(1.0f), EPSILON);
        assertEquals(expectedPressSpeed * 0.5f, be.getInterpolatedProgress(0.5f), EPSILON);

        for (int i = 0; i < 10; i++) {
            WaystonesRunicBlockEntity.clientTick(level, pos, pressed, be);
        }
        assertEquals(1.0f, be.getInterpolatedProgress(1.0f), EPSILON);

        WaystonesRunicBlockEntity.clientTick(level, pos, unpressed, be);
        assertFalse(be.isPressedState());
        assertEquals(1.0f - expectedReleaseSpeed, be.getInterpolatedProgress(1.0f), EPSILON);

        for (int i = 0; i < 15; i++) {
            WaystonesRunicBlockEntity.clientTick(level, pos, unpressed, be);
        }
        assertEquals(0.0f, be.getInterpolatedProgress(1.0f), EPSILON);
    }

    @Test
    void testReleaseAfterglowEighteenTickCountdown() {
        WaystonesRunicButton button = constructTestBlock(
                () -> new WaystonesRunicButton(
                        WaystonesRunicButton.createProperties(WaystonesRunicButton.Variant.WAYSTONE),
                        WaystonesRunicButton.Variant.WAYSTONE
                )
        );
        BlockEntityType<WaystonesRunicBlockEntity> type = constructTestBlockEntityType(button);
        BlockPos pos = BlockPos.ZERO;
        BlockState pressed = button.defaultBlockState().setValue(AbstractButton.PRESSED, true);
        BlockState unpressed = pressed.setValue(AbstractButton.PRESSED, false);
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 100L, 7L);

        WaystonesRunicBlockEntity be = new WaystonesRunicBlockEntity(type, pos, pressed);
        assertEquals(0.0f, be.getAfterglowFactor(1.0f), EPSILON);

        WaystonesRunicBlockEntity.clientTick(level, pos, unpressed, be);
        assertEquals(17.0f / 18.0f, be.getAfterglowFactor(1.0f), EPSILON);

        for (int remaining = 16; remaining >= 1; remaining--) {
            WaystonesRunicBlockEntity.clientTick(level, pos, unpressed, be);
            assertEquals(remaining / 18.0f, be.getAfterglowFactor(1.0f), EPSILON);
        }

        WaystonesRunicBlockEntity.clientTick(level, pos, unpressed, be);
        assertEquals(0.0f, be.getAfterglowFactor(1.0f), EPSILON);
    }

    @Test
    void testPressedAndAfterglowParticleEmissionForAllVariants() {
        for (WaystonesRunicButton.Variant variant : WaystonesRunicButton.Variant.values()) {
            WaystonesRunicButton button = constructTestBlock(
                    () -> new WaystonesRunicButton(WaystonesRunicButton.createProperties(variant), variant)
            );
            BlockEntityType<WaystonesRunicBlockEntity> type = constructTestBlockEntityType(button);
            BlockPos pos = new BlockPos(4, 65, 2);
            BlockState unpressed = button.defaultBlockState().setValue(AbstractButton.PRESSED, false);
            BlockState pressed = unpressed.setValue(AbstractButton.PRESSED, true);

            RecordingClientLevel clientLevel = RecordingClientLevel.create(Level.OVERWORLD, 100L, 12345L);
            WaystonesRunicBlockEntity be = new WaystonesRunicBlockEntity(type, pos, unpressed);

            for (int i = 0; i < 10; i++) {
                WaystonesRunicBlockEntity.clientTick(clientLevel, pos, unpressed, be);
            }
            assertTrue(clientLevel.particles().isEmpty(), () -> "Idle " + variant + " should not emit particles");

            for (int i = 0; i < 40; i++) {
                WaystonesRunicBlockEntity.clientTick(clientLevel, pos, pressed, be);
            }
            Set<ParticleOptions> pressedParticles = clientLevel.particles().stream()
                    .map(RecordingClientLevel.RecordedParticle::particle)
                    .collect(Collectors.toSet());
            assertExpectedPressedParticles(variant, pressedParticles);

            clientLevel.clearRecorded();
            for (int i = 0; i < 17; i++) {
                WaystonesRunicBlockEntity.clientTick(clientLevel, pos, unpressed, be);
            }
            Set<ParticleOptions> afterglowParticles = clientLevel.particles().stream()
                    .map(RecordingClientLevel.RecordedParticle::particle)
                    .collect(Collectors.toSet());
            assertExpectedAfterglowParticles(variant, afterglowParticles);

            clientLevel.clearRecorded();
            for (int i = 0; i < 10; i++) {
                WaystonesRunicBlockEntity.clientTick(clientLevel, pos, unpressed, be);
            }
            assertTrue(clientLevel.particles().isEmpty(), () -> "Expired afterglow should emit no particles for " + variant);

            RecordingClientLevel serverLevel = RecordingClientLevel.createServerSide(Level.OVERWORLD, 100L, 12345L);
            for (int i = 0; i < 20; i++) {
                WaystonesRunicBlockEntity.clientTick(serverLevel, pos, pressed, be);
            }
            assertTrue(serverLevel.particles().isEmpty(), () -> "Server level must never emit particles for " + variant);
        }
    }

    private static void assertExpectedPressedParticles(
            WaystonesRunicButton.Variant variant,
            Set<ParticleOptions> observed
    ) {
        switch (variant) {
            case WAYSTONE, DEEPSLATE_WAYSTONE, BLACKSTONE_WAYSTONE, END_STONE_WAYSTONE ->
                    assertTrue(observed.contains(ParticleTypes.PORTAL));
            case WARP_PLATE_LOCK -> {
                assertTrue(observed.contains(ParticleTypes.ENCHANT));
                assertTrue(observed.contains(WaystonesRunicButton.WARP_CYAN_DUST));
            }
            case SHARESTONE -> {
                assertTrue(observed.contains(ParticleTypes.ENCHANT));
                assertTrue(observed.contains(WaystonesRunicButton.SHARESTONE_AMETHYST_DUST));
            }
            case PORTSTONE -> {
                assertTrue(observed.contains(ParticleTypes.REVERSE_PORTAL));
                assertTrue(observed.contains(WaystonesRunicButton.PORTSTONE_AQUA_DUST));
            }
        }
    }

    private static void assertExpectedAfterglowParticles(
            WaystonesRunicButton.Variant variant,
            Set<ParticleOptions> observed
    ) {
        switch (variant) {
            case WAYSTONE, DEEPSLATE_WAYSTONE, BLACKSTONE_WAYSTONE, END_STONE_WAYSTONE ->
                    assertTrue(observed.contains(WaystonesRunicButton.ARCANE_VIOLET_DUST));
            case WARP_PLATE_LOCK -> assertTrue(observed.contains(WaystonesRunicButton.WARP_CYAN_DUST));
            case SHARESTONE -> assertTrue(observed.contains(WaystonesRunicButton.SHARESTONE_AMETHYST_DUST));
            case PORTSTONE -> assertTrue(observed.contains(WaystonesRunicButton.PORTSTONE_AQUA_DUST));
        }
    }

    @Test
    void testResonanceStoneSpinContinuityAcrossWrapAndAfterglow() {
        for (WaystonesRunicButton.Variant variant : new WaystonesRunicButton.Variant[]{
            WaystonesRunicButton.Variant.SHARESTONE,
            WaystonesRunicButton.Variant.PORTSTONE
        }) {
            WaystonesRunicButton button = constructTestBlock(
                    () -> new WaystonesRunicButton(WaystonesRunicButton.createProperties(variant), variant)
            );
            BlockEntityType<WaystonesRunicBlockEntity> type = constructTestBlockEntityType(button);
            BlockPos pos = BlockPos.ZERO;
            BlockState unpressed = button.defaultBlockState().setValue(AbstractButton.PRESSED, false);
            BlockState pressed = unpressed.setValue(AbstractButton.PRESSED, true);
            RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 0L, 67L);

            WaystonesRunicBlockEntity be = new WaystonesRunicBlockEntity(type, pos, unpressed);
            for (int i = 0; i < 71990; i++) {
                WaystonesRunicBlockEntity.clientTick(level, pos, unpressed, be);
            }

            // Hold pressed long enough to cross multiple 360-degree wraps, then release through afterglow
            Float prevSpin = null;
            for (int tick = 0; tick < 230; tick++) {
                boolean isPressed = (tick >= 5 && tick < 180) || (tick >= 186 && tick < 195);
                WaystonesRunicBlockEntity.clientTick(level, pos, isPressed ? pressed : unpressed, be);
                for (float pt : new float[]{0.25f, 0.5f, 0.75f, 1.0f}) {
                    WaystonesRunicAnimation.RunicButtonPose pose = WaystonesRunicAnimation.solvePose(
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
                        assertTrue(delta <= 2.5f,
                                variant + " spin must remain continuous across wrap and afterglow: " + delta);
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
