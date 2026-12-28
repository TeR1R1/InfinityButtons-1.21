package net.larsmans.infinitybuttons.compat.exposure;

import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
import net.larsmans.infinitybuttons.client.RecordingClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static net.larsmans.infinitybuttons.TestBlockFactory.constructTestBlock;
import static net.larsmans.infinitybuttons.TestBlockFactory.constructTestBlockEntityType;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class ExposureOpticalBlockEntityTest {

    private static final float EPSILON = 1.0e-4f;

    @Test
    void testPressAndReleaseSpeedsAndZeroAmbientSeedOffset() {
        ExposureOpticalButton button = constructTestBlock(
                () -> new ExposureOpticalButton(
                        ExposureOpticalButton.createProperties(ExposureOpticalButton.Variant.LIGHTROOM_PRINT),
                        ExposureOpticalButton.Variant.LIGHTROOM_PRINT
                )
        );
        BlockEntityType<ExposureOpticalBlockEntity> type = constructTestBlockEntityType(button);
        BlockPos pos = new BlockPos(9, 64, -4);
        BlockState unpressed = button.defaultBlockState().setValue(AbstractButton.PRESSED, false);
        BlockState pressed = unpressed.setValue(AbstractButton.PRESSED, true);
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 100L, 42L);

        ExposureOpticalBlockEntity be = new ExposureOpticalBlockEntity(type, pos, unpressed);
        assertEquals(0.0f, be.getInterpolatedAmbientTicks(1.0f), EPSILON);
        assertFalse(be.isPressedState());

        ExposureOpticalBlockEntity.clientTick(level, pos, pressed, be);
        assertTrue(be.isPressedState());
        assertEquals(0.30f, be.getInterpolatedProgress(1.0f), EPSILON);
        assertEquals(0.15f, be.getInterpolatedProgress(0.5f), EPSILON);

        for (int i = 0; i < 6; i++) {
            ExposureOpticalBlockEntity.clientTick(level, pos, pressed, be);
        }
        assertEquals(1.0f, be.getInterpolatedProgress(1.0f), EPSILON);

        ExposureOpticalBlockEntity.clientTick(level, pos, unpressed, be);
        assertFalse(be.isPressedState());
        assertEquals(1.0f - 0.18f, be.getInterpolatedProgress(1.0f), EPSILON);

        for (int i = 0; i < 10; i++) {
            ExposureOpticalBlockEntity.clientTick(level, pos, unpressed, be);
        }
        assertEquals(0.0f, be.getInterpolatedProgress(1.0f), EPSILON);
    }

    @Test
    void testReleaseAfterglowFourteenTickCountdown() {
        ExposureOpticalButton button = constructTestBlock(
                () -> new ExposureOpticalButton(
                        ExposureOpticalButton.createProperties(ExposureOpticalButton.Variant.LIGHTROOM_PRINT),
                        ExposureOpticalButton.Variant.LIGHTROOM_PRINT
                )
        );
        BlockEntityType<ExposureOpticalBlockEntity> type = constructTestBlockEntityType(button);
        BlockPos pos = BlockPos.ZERO;
        BlockState pressed = button.defaultBlockState().setValue(AbstractButton.PRESSED, true);
        BlockState unpressed = pressed.setValue(AbstractButton.PRESSED, false);
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 100L, 17L);

        ExposureOpticalBlockEntity be = new ExposureOpticalBlockEntity(type, pos, pressed);
        assertEquals(0.0f, be.getAfterglowFactor(1.0f), EPSILON);

        ExposureOpticalBlockEntity.clientTick(level, pos, unpressed, be);
        assertEquals(13.0f / 14.0f, be.getAfterglowFactor(1.0f), EPSILON);

        for (int remaining = 12; remaining >= 1; remaining--) {
            ExposureOpticalBlockEntity.clientTick(level, pos, unpressed, be);
            assertEquals(remaining / 14.0f, be.getAfterglowFactor(1.0f), EPSILON);
        }

        ExposureOpticalBlockEntity.clientTick(level, pos, unpressed, be);
        assertEquals(0.0f, be.getAfterglowFactor(1.0f), EPSILON);
    }

    @Test
    void testDarkroomSafelightParticleEmissionAndServerSilence() {
        ExposureOpticalButton button = constructTestBlock(
                () -> new ExposureOpticalButton(
                        ExposureOpticalButton.createProperties(ExposureOpticalButton.Variant.LIGHTROOM_PRINT),
                        ExposureOpticalButton.Variant.LIGHTROOM_PRINT
                )
        );
        BlockEntityType<ExposureOpticalBlockEntity> type = constructTestBlockEntityType(button);
        BlockPos pos = new BlockPos(3, 66, 2);
        BlockState unpressed = button.defaultBlockState().setValue(AbstractButton.PRESSED, false);
        BlockState pressed = unpressed.setValue(AbstractButton.PRESSED, true);

        RecordingClientLevel clientLevel = RecordingClientLevel.create(Level.OVERWORLD, 100L, 42L);
        ExposureOpticalBlockEntity be = new ExposureOpticalBlockEntity(type, pos, unpressed);

        for (int i = 0; i < 10; i++) {
            ExposureOpticalBlockEntity.clientTick(clientLevel, pos, unpressed, be);
        }
        assertTrue(clientLevel.particles().isEmpty(), "Idle optical button must emit no particles");

        for (int i = 0; i < 30; i++) {
            ExposureOpticalBlockEntity.clientTick(clientLevel, pos, pressed, be);
        }
        assertTrue(clientLevel.countParticles(ExposureOpticalButton.DARKROOM_RED_DUST) > 0,
                "Pressed optical button must emit DARKROOM_RED_DUST");

        clientLevel.clearRecorded();
        for (int i = 0; i < 13; i++) {
            ExposureOpticalBlockEntity.clientTick(clientLevel, pos, unpressed, be);
        }
        assertTrue(clientLevel.countParticles(ExposureOpticalButton.DARKROOM_RED_DUST) > 0,
                "Afterglow optical button must emit DARKROOM_RED_DUST");

        clientLevel.clearRecorded();
        for (int i = 0; i < 10; i++) {
            ExposureOpticalBlockEntity.clientTick(clientLevel, pos, unpressed, be);
        }
        assertTrue(clientLevel.particles().isEmpty(), "Expired afterglow must emit no particles");

        RecordingClientLevel serverLevel = RecordingClientLevel.createServerSide(Level.OVERWORLD, 100L, 12345L);
        for (int i = 0; i < 20; i++) {
            ExposureOpticalBlockEntity.clientTick(serverLevel, pos, pressed, be);
        }
        assertTrue(serverLevel.particles().isEmpty(), "Server level must never emit particles");
    }
}
