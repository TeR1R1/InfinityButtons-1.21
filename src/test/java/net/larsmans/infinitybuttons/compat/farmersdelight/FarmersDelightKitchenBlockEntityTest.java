package net.larsmans.infinitybuttons.compat.farmersdelight;

import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.block.custom.button.AbstractHorizontalButton;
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
import static net.larsmans.infinitybuttons.TestBlockFactory.testBlockProperties;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class FarmersDelightKitchenBlockEntityTest {

    private static final float EPSILON = 1.0e-4f;

    @Test
    void testPressReleaseInterpolationAndPhaseTicksClamping() {
        FarmersDelightKitchenButton button = constructTestBlock(
                () -> new FarmersDelightKitchenButton(
                        testBlockProperties("test_fd_skillet"),
                        FarmersDelightKitchenButton.KitchenUtensilType.SKILLET
                )
        );
        BlockEntityType<FarmersDelightKitchenBlockEntity> type = constructTestBlockEntityType(button);
        BlockPos pos = new BlockPos(4, 64, 4);
        BlockState unpressed = button.defaultBlockState().setValue(AbstractHorizontalButton.PRESSED, false);
        BlockState pressed = unpressed.setValue(AbstractHorizontalButton.PRESSED, true);
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 100L, 42L);

        FarmersDelightKitchenBlockEntity be = new FarmersDelightKitchenBlockEntity(type, pos, unpressed);
        assertFalse(be.isPressedState());
        assertEquals(0.0f, be.getInterpolatedProgress(1.0f), EPSILON);
        assertEquals(40.0f, be.getInterpolatedPhaseTicks(1.0f), EPSILON);

        // Press speed = 0.28f per tick: 0.0 -> 0.28 -> 0.56 -> 0.84 -> 1.0
        FarmersDelightKitchenBlockEntity.clientTick(level, pos, pressed, be);
        assertTrue(be.isPressedState());
        assertEquals(0.28f, be.getInterpolatedProgress(1.0f), EPSILON);
        assertEquals(0.14f, be.getInterpolatedProgress(0.5f), EPSILON);
        assertEquals(0.0f, be.getInterpolatedPhaseTicks(1.0f), EPSILON);

        FarmersDelightKitchenBlockEntity.clientTick(level, pos, pressed, be);
        assertEquals(0.56f, be.getInterpolatedProgress(1.0f), EPSILON);
        assertEquals(1.0f, be.getInterpolatedPhaseTicks(1.0f), EPSILON);

        FarmersDelightKitchenBlockEntity.clientTick(level, pos, pressed, be);
        assertEquals(0.84f, be.getInterpolatedProgress(1.0f), EPSILON);

        FarmersDelightKitchenBlockEntity.clientTick(level, pos, pressed, be);
        assertEquals(1.0f, be.getInterpolatedProgress(1.0f), EPSILON);

        // Verify phaseTicks clamps at 1200.0f
        for (int i = 0; i < 1210; i++) {
            FarmersDelightKitchenBlockEntity.clientTick(level, pos, pressed, be);
        }
        assertEquals(1200.0f, be.getInterpolatedPhaseTicks(1.0f), EPSILON);

        // Release speed = 0.16f per tick: 1.0 -> 0.84 -> 0.68 -> ... -> 0.0
        FarmersDelightKitchenBlockEntity.clientTick(level, pos, unpressed, be);
        assertFalse(be.isPressedState());
        assertEquals(0.84f, be.getInterpolatedProgress(1.0f), EPSILON);
        assertEquals(0.92f, be.getInterpolatedProgress(0.5f), EPSILON);
        assertEquals(0.0f, be.getInterpolatedPhaseTicks(1.0f), EPSILON);

        for (int i = 0; i < 6; i++) {
            FarmersDelightKitchenBlockEntity.clientTick(level, pos, unpressed, be);
        }
        assertEquals(0.0f, be.getInterpolatedProgress(1.0f), EPSILON);
    }

    @Test
    void testTwelveTickAfterglowWindowAndAmbientParticlesForAllThreeUtensils() {
        for (FarmersDelightKitchenButton.KitchenUtensilType utensil
                : FarmersDelightKitchenButton.KitchenUtensilType.values()) {
            FarmersDelightKitchenButton button = constructTestBlock(
                    () -> new FarmersDelightKitchenButton(
                            testBlockProperties("test_fd_" + utensil.getSerializedName()),
                            utensil
                    )
            );
            BlockEntityType<FarmersDelightKitchenBlockEntity> type = constructTestBlockEntityType(button);
            BlockPos pos = new BlockPos(6, 66, -1);
            BlockState unpressed = button.defaultBlockState().setValue(AbstractHorizontalButton.PRESSED, false);
            BlockState pressed = unpressed.setValue(AbstractHorizontalButton.PRESSED, true);

            RecordingClientLevel clientLevel = RecordingClientLevel.create(Level.OVERWORLD, 100L, 54321L);
            FarmersDelightKitchenBlockEntity be = new FarmersDelightKitchenBlockEntity(type, pos, unpressed);

            // Idle unpressed emits zero particles
            for (int i = 0; i < 10; i++) {
                FarmersDelightKitchenBlockEntity.clientTick(clientLevel, pos, unpressed, be);
            }
            assertTrue(clientLevel.particles().isEmpty(), () -> "Idle " + utensil + " should emit no particles");

            // Pressed state emits utensil-specific particles
            for (int i = 0; i < 40; i++) {
                FarmersDelightKitchenBlockEntity.clientTick(clientLevel, pos, pressed, be);
            }
            Set<ParticleOptions> pressedParticles = clientLevel.particles().stream()
                    .map(RecordingClientLevel.RecordedParticle::particle)
                    .collect(Collectors.toSet());
            assertExpectedPressedParticles(utensil, pressedParticles);

            // Release sets afterglowTicks = 12, then decrements before spawning:
            // ticks 1..11 have afterglowTicks in 11..1 (> 0), tick 12 hits 0 and stops spawning.
            clientLevel.clearRecorded();
            for (int i = 0; i < 11; i++) {
                FarmersDelightKitchenBlockEntity.clientTick(clientLevel, pos, unpressed, be);
            }
            Set<ParticleOptions> afterglowParticles = clientLevel.particles().stream()
                    .map(RecordingClientLevel.RecordedParticle::particle)
                    .collect(Collectors.toSet());
            assertExpectedAfterglowParticles(utensil, afterglowParticles);

            // Tick 12 onward must emit zero particles
            clientLevel.clearRecorded();
            for (int i = 0; i < 15; i++) {
                FarmersDelightKitchenBlockEntity.clientTick(clientLevel, pos, unpressed, be);
            }
            assertTrue(clientLevel.particles().isEmpty(), () -> "Afterglow for " + utensil + " must end after 12 ticks");

            // Server-side level never emits client ambient particles
            RecordingClientLevel serverLevel = RecordingClientLevel.createServerSide(Level.OVERWORLD, 100L, 54321L);
            for (int i = 0; i < 20; i++) {
                FarmersDelightKitchenBlockEntity.clientTick(serverLevel, pos, pressed, be);
            }
            assertTrue(serverLevel.particles().isEmpty(), () -> "Server level should never emit particles for " + utensil);
        }
    }

    private static void assertExpectedPressedParticles(
            FarmersDelightKitchenButton.KitchenUtensilType utensil,
            Set<ParticleOptions> observed
    ) {
        switch (utensil) {
            case CUTTING_BOARD -> assertTrue(observed.contains(ParticleTypes.SMOKE));
            case SKILLET -> {
                assertTrue(observed.contains(ParticleTypes.SMOKE));
                assertTrue(observed.contains(ParticleTypes.SMALL_FLAME));
            }
            case COOKING_POT -> {
                assertTrue(observed.contains(ParticleTypes.CAMPFIRE_COSY_SMOKE));
                assertTrue(observed.contains(ParticleTypes.CLOUD));
            }
        }
    }

    private static void assertExpectedAfterglowParticles(
            FarmersDelightKitchenButton.KitchenUtensilType utensil,
            Set<ParticleOptions> observed
    ) {
        switch (utensil) {
            case CUTTING_BOARD -> assertTrue(observed.isEmpty(), "CUTTING_BOARD does not emit afterglow particles");
            case SKILLET -> assertTrue(observed.contains(ParticleTypes.SMOKE));
            case COOKING_POT -> assertTrue(observed.contains(ParticleTypes.CAMPFIRE_COSY_SMOKE));
        }
    }
}
