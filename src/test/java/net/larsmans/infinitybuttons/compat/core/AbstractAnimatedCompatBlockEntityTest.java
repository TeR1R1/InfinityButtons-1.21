package net.larsmans.infinitybuttons.compat.core;

import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
import net.larsmans.infinitybuttons.client.RecordingClientLevel;
import net.larsmans.infinitybuttons.compat.bop.BopFantasyButton;
import net.larsmans.infinitybuttons.config.InfinityButtonsConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;

import static net.larsmans.infinitybuttons.TestBlockFactory.constructTestBlock;
import static net.larsmans.infinitybuttons.TestBlockFactory.constructTestBlockEntityType;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class AbstractAnimatedCompatBlockEntityTest {

    private static final float EPSILON = 1.0e-4f;

    @BeforeEach
    void setUp() {
        InfinityButtonsConfig.resetDefaults();
    }

    @AfterEach
    void tearDown() {
        InfinityButtonsConfig.resetDefaults();
    }

    @Test
    void testInitialStateMatchesPressedPropertyAndSeedOffset() {
        BopFantasyButton button = constructTestBlock(
                () -> new BopFantasyButton(
                        BopFantasyButton.createProperties(BopFantasyButton.Variant.GLOWSHROOM),
                        BopFantasyButton.Variant.GLOWSHROOM
                )
        );
        BlockEntityType<StubAnimatedBlockEntity> type = constructTestBlockEntityType(button);
        BlockPos pos = new BlockPos(1, 64, 2);
        BlockState unpressed = button.defaultBlockState().setValue(AbstractButton.PRESSED, false);
        BlockState pressed = unpressed.setValue(AbstractButton.PRESSED, true);

        StubAnimatedBlockEntity idleBe = new StubAnimatedBlockEntity(type, pos, unpressed, 12, 17.0f, 0.4f, 0.2f);
        assertFalse(idleBe.isPressedState());
        assertEquals(0.0f, idleBe.getInterpolatedProgress(0.0f), EPSILON);
        assertEquals(0.0f, idleBe.getInterpolatedProgress(1.0f), EPSILON);
        assertEquals(40.0f, idleBe.getInterpolatedPhaseTicks(1.0f), EPSILON);
        assertEquals(17.0f, idleBe.getInterpolatedAmbientTicks(1.0f), EPSILON);
        assertEquals(0.0f, idleBe.getAfterglowFactor(1.0f), EPSILON);
        assertFalse(idleBe.isActivelyAnimating(false));

        StubAnimatedBlockEntity pressedBe = new StubAnimatedBlockEntity(type, pos, pressed, 12, 5.0f, 0.4f, 0.2f);
        assertTrue(pressedBe.isPressedState());
        assertEquals(1.0f, pressedBe.getInterpolatedProgress(0.0f), EPSILON);
        assertEquals(1.0f, pressedBe.getInterpolatedProgress(1.0f), EPSILON);
        assertEquals(40.0f, pressedBe.getInterpolatedPhaseTicks(1.0f), EPSILON);
        assertEquals(5.0f, pressedBe.getInterpolatedAmbientTicks(1.0f), EPSILON);
        assertTrue(pressedBe.isActivelyAnimating(true));

        // State without pressedProperty defaults safely to unpressed
        BlockEntityType<StubAnimatedBlockEntity> stoneType = constructTestBlockEntityType(Blocks.STONE);
        StubAnimatedBlockEntity missingPropBe = new StubAnimatedBlockEntity(
                stoneType, pos, Blocks.STONE.defaultBlockState(), 0, 0.0f, 0.4f, 0.2f
        );
        assertFalse(missingPropBe.isPressedState());
        assertEquals(0.0f, missingPropBe.getAfterglowFactor(1.0f), EPSILON);
    }

    @Test
    void testTickAnimationProgressInterpolationAndPhaseTicksResetAndCap() {
        BopFantasyButton button = constructTestBlock(
                () -> new BopFantasyButton(
                        BopFantasyButton.createProperties(BopFantasyButton.Variant.GLOWSHROOM),
                        BopFantasyButton.Variant.GLOWSHROOM
                )
        );
        BlockEntityType<StubAnimatedBlockEntity> type = constructTestBlockEntityType(button);
        BlockPos pos = new BlockPos(0, 64, 0);
        BlockState unpressed = button.defaultBlockState().setValue(AbstractButton.PRESSED, false);
        BlockState pressed = unpressed.setValue(AbstractButton.PRESSED, true);
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 100L, 42L);

        StubAnimatedBlockEntity be = new StubAnimatedBlockEntity(type, pos, unpressed, 10, 0.0f, 0.4f, 0.25f);

        // Press edge resets phaseTicks to 0 and advances progress by pressSpeed (0.4f)
        AbstractAnimatedCompatBlockEntity.clientTick(level, pos, pressed, be);
        assertTrue(be.isPressedState());
        assertEquals(0.0f, be.getInterpolatedProgress(0.0f), EPSILON);
        assertEquals(0.2f, be.getInterpolatedProgress(0.5f), EPSILON);
        assertEquals(0.4f, be.getInterpolatedProgress(1.0f), EPSILON);
        assertEquals(0.0f, be.getInterpolatedPhaseTicks(0.0f), EPSILON);
        assertEquals(0.0f, be.getInterpolatedPhaseTicks(1.0f), EPSILON);

        // Second pressed tick advances progress to 0.8f and phaseTicks from 0 -> 1
        AbstractAnimatedCompatBlockEntity.clientTick(level, pos, pressed, be);
        assertEquals(0.6f, be.getInterpolatedProgress(0.5f), EPSILON);
        assertEquals(0.8f, be.getInterpolatedProgress(1.0f), EPSILON);
        assertEquals(0.5f, be.getInterpolatedPhaseTicks(0.5f), EPSILON);
        assertEquals(1.0f, be.getInterpolatedPhaseTicks(1.0f), EPSILON);

        // Third pressed tick clamps progress at 1.0f
        AbstractAnimatedCompatBlockEntity.clientTick(level, pos, pressed, be);
        assertEquals(1.0f, be.getInterpolatedProgress(1.0f), EPSILON);

        // Drive past MAX_PHASE_TICKS (1200.0f) and verify cap
        for (int i = 0; i < 1250; i++) {
            AbstractAnimatedCompatBlockEntity.clientTick(level, pos, pressed, be);
        }
        assertEquals(1200.0f, be.getInterpolatedPhaseTicks(0.0f), EPSILON);
        assertEquals(1200.0f, be.getInterpolatedPhaseTicks(1.0f), EPSILON);

        // Release edge resets phaseTicks to 0 and steps progress down by releaseSpeed (0.25f)
        AbstractAnimatedCompatBlockEntity.clientTick(level, pos, unpressed, be);
        assertFalse(be.isPressedState());
        assertEquals(0.0f, be.getInterpolatedPhaseTicks(1.0f), EPSILON);
        assertEquals(0.75f, be.getInterpolatedProgress(1.0f), EPSILON);
        assertEquals(0.875f, be.getInterpolatedProgress(0.5f), EPSILON);
        assertTrue(be.isActivelyAnimating(false));
    }

    @Test
    void testAmbientTicksConditionalAdvanceAndWrapAt72000() {
        BopFantasyButton button = constructTestBlock(
                () -> new BopFantasyButton(
                        BopFantasyButton.createProperties(BopFantasyButton.Variant.GLOWSHROOM),
                        BopFantasyButton.Variant.GLOWSHROOM
                )
        );
        BlockEntityType<StubAnimatedBlockEntity> type = constructTestBlockEntityType(button);
        BlockPos pos = BlockPos.ZERO;
        BlockState unpressed = button.defaultBlockState().setValue(AbstractButton.PRESSED, false);
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 0L, 7L);

        StubAnimatedBlockEntity be = new StubAnimatedBlockEntity(type, pos, unpressed, 0, 71998.0f, 0.5f, 0.5f);
        be.setAdvanceAmbient(false);
        AbstractAnimatedCompatBlockEntity.clientTick(level, pos, unpressed, be);
        assertEquals(71998.0f, be.getInterpolatedAmbientTicks(1.0f), EPSILON,
                "ambientTicks must stay frozen when shouldAdvanceAmbientTicks returns false");

        be.setAdvanceAmbient(true);
        AbstractAnimatedCompatBlockEntity.clientTick(level, pos, unpressed, be);
        assertEquals(71999.0f, be.getInterpolatedAmbientTicks(1.0f), EPSILON);
        AbstractAnimatedCompatBlockEntity.clientTick(level, pos, unpressed, be);
        assertEquals(72000.0f, be.getInterpolatedAmbientTicks(1.0f), EPSILON);
        assertEquals(71999.0f, be.getInterpolatedAmbientTicks(0.0f), EPSILON);

        // Crossing 72000 wraps both ambientTicks and prevAmbientTicks synchronously
        AbstractAnimatedCompatBlockEntity.clientTick(level, pos, unpressed, be);
        assertEquals(0.0f, be.getInterpolatedAmbientTicks(0.0f), EPSILON);
        assertEquals(0.5f, be.getInterpolatedAmbientTicks(0.5f), EPSILON);
        assertEquals(1.0f, be.getInterpolatedAmbientTicks(1.0f), EPSILON);
    }

    @Test
    void testAfterglowCountdownInterpolationAndParticleGating(@TempDir Path tempDir) throws IOException {
        BopFantasyButton button = constructTestBlock(
                () -> new BopFantasyButton(
                        BopFantasyButton.createProperties(BopFantasyButton.Variant.GLOWSHROOM),
                        BopFantasyButton.Variant.GLOWSHROOM
                )
        );
        BlockEntityType<StubAnimatedBlockEntity> type = constructTestBlockEntityType(button);
        BlockPos pos = new BlockPos(2, 64, 2);
        BlockState pressed = button.defaultBlockState().setValue(AbstractButton.PRESSED, true);
        BlockState unpressed = pressed.setValue(AbstractButton.PRESSED, false);
        RecordingClientLevel clientLevel = RecordingClientLevel.create(Level.OVERWORLD, 100L, 11L);
        RecordingClientLevel serverLevel = RecordingClientLevel.createServerSide(Level.OVERWORLD, 100L, 11L);

        StubAnimatedBlockEntity be = new StubAnimatedBlockEntity(type, pos, pressed, 4, 0.0f, 1.0f, 1.0f);

        // Release sets afterglowTicks = 4 and decrements to 3 on the same tick
        AbstractAnimatedCompatBlockEntity.clientTick(clientLevel, pos, unpressed, be);
        assertEquals(3.0f / 4.0f, be.getAfterglowFactor(1.0f), EPSILON);
        assertEquals(1, be.particleHookCalls());
        assertTrue(be.isActivelyAnimating(false));

        AbstractAnimatedCompatBlockEntity.clientTick(clientLevel, pos, unpressed, be);
        assertEquals(2.0f / 4.0f, be.getAfterglowFactor(1.0f), EPSILON);
        assertEquals(2.5f / 4.0f, be.getAfterglowFactor(0.5f), EPSILON);
        assertEquals(2, be.particleHookCalls());

        AbstractAnimatedCompatBlockEntity.clientTick(clientLevel, pos, unpressed, be);
        assertEquals(1.0f / 4.0f, be.getAfterglowFactor(1.0f), EPSILON);
        assertEquals(3, be.particleHookCalls());

        // 4th tick brings afterglowTicks to 0; particle hook does not fire once afterglow hits 0
        AbstractAnimatedCompatBlockEntity.clientTick(clientLevel, pos, unpressed, be);
        assertEquals(0.0f, be.getAfterglowFactor(1.0f), EPSILON);
        assertEquals(0.5f / 4.0f, be.getAfterglowFactor(0.5f), EPSILON);
        assertEquals(3, be.particleHookCalls());
        assertFalse(be.isActivelyAnimating(false));

        // Server-side pressed tick never invokes particle hook
        AbstractAnimatedCompatBlockEntity.clientTick(serverLevel, pos, pressed, be);
        assertEquals(3, be.particleHookCalls());

        // Disabling interactionParticles suppresses particle hook even on client side while pressed
        InfinityButtonsConfig.saveClient(
                tempDir,
                new InfinityButtonsConfig.ClientConfig(false, true, true, true, false, true)
        );
        InfinityButtonsConfig.loadClient(tempDir);
        AbstractAnimatedCompatBlockEntity.clientTick(clientLevel, pos, pressed, be);
        assertEquals(3, be.particleHookCalls());
    }

    @Test
    void testContinuousPhaseIntegratorsVelocityChangeAndSynchronizedWraparound() {
        BopFantasyButton button = constructTestBlock(
                () -> new BopFantasyButton(
                        BopFantasyButton.createProperties(BopFantasyButton.Variant.GLOWSHROOM),
                        BopFantasyButton.Variant.GLOWSHROOM
                )
        );
        BlockEntityType<StubAnimatedBlockEntity> type = constructTestBlockEntityType(button);
        BlockPos pos = BlockPos.ZERO;
        BlockState unpressed = button.defaultBlockState().setValue(AbstractButton.PRESSED, false);
        BlockState pressed = unpressed.setValue(AbstractButton.PRESSED, true);
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 0L, 19L);

        StubAnimatedBlockEntity be = new StubAnimatedBlockEntity(type, pos, unpressed, 10, 0.0f, 0.5f, 0.5f);
        assertEquals(0.0f, be.getInterpolatedSpinPhaseDeg(1.0f), EPSILON);
        assertEquals(0.0f, be.getInterpolatedWavePhaseCycles(1.0f), EPSILON);

        // Drive spin phase near 36000.0f and wave phase near 1000.0f, then cross both wrap thresholds
        be.setSpinVelocity(3599.0f);
        be.setWaveFrequency(99.9f);
        for (int i = 0; i < 10; i++) {
            AbstractAnimatedCompatBlockEntity.clientTick(level, pos, unpressed, be);
        }
        assertEquals(35990.0f, be.getInterpolatedSpinPhaseDeg(1.0f), 1.0e-2f);
        assertEquals(999.0f, be.getInterpolatedWavePhaseCycles(1.0f), 1.0e-2f);

        // Change velocity/frequency dynamically while crossing the wrap boundary
        be.setSpinVelocity(16.0f);
        be.setWaveFrequency(1.6f);
        AbstractAnimatedCompatBlockEntity.clientTick(level, pos, pressed, be);

        // Synchronized wrap keeps Mth.lerp(partialTick, prev, curr) strictly continuous across [0, 1]
        float prevSpin = be.getInterpolatedSpinPhaseDeg(0.0f);
        float prevWave = be.getInterpolatedWavePhaseCycles(0.0f);
        assertEquals(-10.0f, prevSpin, 1.0e-2f);
        assertEquals(-1.0f, prevWave, 1.0e-2f);
        assertEquals(6.0f, be.getInterpolatedSpinPhaseDeg(1.0f), 1.0e-2f);
        assertEquals(0.6f, be.getInterpolatedWavePhaseCycles(1.0f), 1.0e-2f);

        for (int step = 1; step <= 4; step++) {
            float pt = step * 0.25f;
            float spin = be.getInterpolatedSpinPhaseDeg(pt);
            float wave = be.getInterpolatedWavePhaseCycles(pt);
            assertEquals(4.0f, spin - prevSpin, 1.0e-2f,
                    "Spin phase interpolation must advance monotonically with bounded step across wrap");
            assertEquals(0.4f, wave - prevWave, 1.0e-2f,
                    "Wave phase interpolation must advance monotonically with bounded step across wrap");
            prevSpin = spin;
            prevWave = wave;
        }
    }

    private static final class StubAnimatedBlockEntity extends AbstractAnimatedCompatBlockEntity {

        private final float pressSpeed;
        private final float releaseSpeed;
        private boolean advanceAmbient = true;
        private float spinVelocity;
        private float waveFrequency;
        private int particleHookCalls;

        StubAnimatedBlockEntity(
                BlockEntityType<?> type,
                BlockPos pos,
                BlockState state,
                int releaseAfterglowTicks,
                float ambientSeedOffset,
                float pressSpeed,
                float releaseSpeed
        ) {
            super(type, pos, state, AbstractButton.PRESSED, releaseAfterglowTicks, ambientSeedOffset);
            this.pressSpeed = pressSpeed;
            this.releaseSpeed = releaseSpeed;
        }

        void setAdvanceAmbient(boolean advanceAmbient) {
            this.advanceAmbient = advanceAmbient;
        }

        void setSpinVelocity(float spinVelocity) {
            this.spinVelocity = spinVelocity;
        }

        void setWaveFrequency(float waveFrequency) {
            this.waveFrequency = waveFrequency;
        }

        int particleHookCalls() {
            return this.particleHookCalls;
        }

        @Override
        protected float getSpinVelocityDegPerTick(
                BlockState state,
                boolean pressed,
                float progress,
                float afterglowFactor
        ) {
            return this.spinVelocity;
        }

        @Override
        protected float getWaveFrequencyCyclesPerTick(
                BlockState state,
                boolean pressed,
                float progress
        ) {
            return this.waveFrequency;
        }

        @Override
        protected boolean shouldAdvanceAmbientTicks(BlockState state, boolean pressed) {
            return this.advanceAmbient;
        }

        @Override
        protected float getPressSpeed(BlockState state) {
            return this.pressSpeed;
        }

        @Override
        protected float getReleaseSpeed(BlockState state) {
            return this.releaseSpeed;
        }

        @Override
        protected void spawnActiveAndAfterglowParticles(Level level, BlockPos pos, BlockState state, boolean pressed) {
            this.particleHookCalls++;
        }
    }
}
