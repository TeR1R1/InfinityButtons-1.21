package net.larsmans.infinitybuttons.compat.anotherfurniture;

import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.block.custom.button.AbstractHorizontalButton;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.larsmans.infinitybuttons.client.RecordingClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.util.ArrayList;
import java.util.List;

import static net.larsmans.infinitybuttons.TestBlockFactory.constructTestBlock;
import static net.larsmans.infinitybuttons.TestBlockFactory.constructTestBlockEntityType;
import static net.larsmans.infinitybuttons.TestBlockFactory.testBlockProperties;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class AnotherFurnitureMechanismBlockEntityTest {

    private static final float EPSILON = 1.0e-4f;

    @Test
    void testIgnoresNonMechanismBlockState() {
        RecordingMechanismButton button = constructTestBlock(RecordingMechanismButton::new);
        BlockEntityType<AnotherFurnitureMechanismBlockEntity> type = constructTestBlockEntityType(button);
        BlockPos pos = new BlockPos(1, 64, 1);
        BlockState unpressed = button.defaultBlockState().setValue(AbstractHorizontalButton.PRESSED, false);
        BlockState stoneState = Blocks.STONE.defaultBlockState();
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 100L, 42L);

        AnotherFurnitureMechanismBlockEntity be = new AnotherFurnitureMechanismBlockEntity(type, pos, unpressed);
        assertFalse(be.isAnimationInitialized());

        AnotherFurnitureMechanismBlockEntity.clientTick(level, pos, stoneState, be);
        assertFalse(be.isAnimationInitialized(), "Non-mechanism block state must be ignored without initializing");
    }

    @Test
    void testFirstTickInitializationForUnpressedAndPressedStates() {
        RecordingMechanismButton button = constructTestBlock(RecordingMechanismButton::new);
        BlockEntityType<AnotherFurnitureMechanismBlockEntity> type = constructTestBlockEntityType(button);
        BlockPos pos = new BlockPos(2, 64, 3);
        BlockState unpressed = button.defaultBlockState().setValue(AbstractHorizontalButton.PRESSED, false);
        BlockState pressed = unpressed.setValue(AbstractHorizontalButton.PRESSED, true);
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 100L, 42L);

        // First tick when starting unpressed
        AnotherFurnitureMechanismBlockEntity idleBe = new AnotherFurnitureMechanismBlockEntity(type, pos, unpressed);
        assertFalse(idleBe.isAnimationInitialized());
        AnotherFurnitureMechanismBlockEntity.clientTick(level, pos, unpressed, idleBe);
        assertTrue(idleBe.isAnimationInitialized());
        assertEquals(0.0f, idleBe.getInterpolatedActiveTicks(0.0f), EPSILON);
        assertEquals(0.0f, idleBe.getInterpolatedActiveTicks(1.0f), EPSILON);
        assertEquals(20.0f, idleBe.getInterpolatedReleaseTicks(0.0f), EPSILON);
        assertEquals(20.0f, idleBe.getInterpolatedReleaseTicks(1.0f), EPSILON);
        assertEquals(0, button.pressStartCount());
        assertEquals(0, button.releaseStartCount());
        assertTrue(button.activeTickIndices().isEmpty());

        // First tick when starting already pressed initializes activeTicks to SERVICE_BELL_PRESS_DURATION (6.0f)
        AnotherFurnitureMechanismBlockEntity pressedBe = new AnotherFurnitureMechanismBlockEntity(type, pos, pressed);
        AnotherFurnitureMechanismBlockEntity.clientTick(level, pos, pressed, pressedBe);
        assertTrue(pressedBe.isAnimationInitialized());
        assertEquals(AnotherFurnitureAnimationCurves.SERVICE_BELL_PRESS_DURATION,
                pressedBe.getInterpolatedActiveTicks(0.0f), EPSILON);
        assertEquals(AnotherFurnitureAnimationCurves.SERVICE_BELL_PRESS_DURATION,
                pressedBe.getInterpolatedActiveTicks(1.0f), EPSILON);
        assertEquals(20.0f, pressedBe.getInterpolatedReleaseTicks(1.0f), EPSILON);
        assertEquals(0, button.pressStartCount(), "Initial already-pressed state must not trigger press-start edge");
    }

    @Test
    void testPressActiveAndReleaseClockStateMachine() {
        RecordingMechanismButton button = constructTestBlock(RecordingMechanismButton::new);
        BlockEntityType<AnotherFurnitureMechanismBlockEntity> type = constructTestBlockEntityType(button);
        BlockPos pos = new BlockPos(4, 65, -2);
        BlockState unpressed = button.defaultBlockState().setValue(AbstractHorizontalButton.PRESSED, false);
        BlockState pressed = unpressed.setValue(AbstractHorizontalButton.PRESSED, true);
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 100L, 42L);

        AnotherFurnitureMechanismBlockEntity be = new AnotherFurnitureMechanismBlockEntity(type, pos, unpressed);
        // Initialize unpressed
        AnotherFurnitureMechanismBlockEntity.clientTick(level, pos, unpressed, be);

        // Press edge resets activeTicks to 0, invokes onClientPressStart, then increments activeTicks to 1
        AnotherFurnitureMechanismBlockEntity.clientTick(level, pos, pressed, be);
        assertEquals(1, button.pressStartCount());
        assertEquals(List.of(1), button.activeTickIndices());
        assertEquals(0.0f, be.getInterpolatedActiveTicks(0.0f), EPSILON);
        assertEquals(0.5f, be.getInterpolatedActiveTicks(0.5f), EPSILON);
        assertEquals(1.0f, be.getInterpolatedActiveTicks(1.0f), EPSILON);

        // Subsequent pressed ticks advance activeTicks and notify onClientActiveTick
        AnotherFurnitureMechanismBlockEntity.clientTick(level, pos, pressed, be);
        AnotherFurnitureMechanismBlockEntity.clientTick(level, pos, pressed, be);
        assertEquals(1, button.pressStartCount());
        assertEquals(List.of(1, 2, 3), button.activeTickIndices());
        assertEquals(2.5f, be.getInterpolatedActiveTicks(0.5f), EPSILON);
        assertEquals(3.0f, be.getInterpolatedActiveTicks(1.0f), EPSILON);

        // Release edge resets releaseTicks to 0, invokes onClientReleaseStart, then increments releaseTicks to 1
        AnotherFurnitureMechanismBlockEntity.clientTick(level, pos, unpressed, be);
        assertEquals(1, button.releaseStartCount());
        assertEquals(0.0f, be.getInterpolatedReleaseTicks(0.0f), EPSILON);
        assertEquals(0.5f, be.getInterpolatedReleaseTicks(0.5f), EPSILON);
        assertEquals(1.0f, be.getInterpolatedReleaseTicks(1.0f), EPSILON);

        // Advance past SETTLED_RELEASE_TICKS (20.0f) and verify clamping
        for (int i = 0; i < 25; i++) {
            AnotherFurnitureMechanismBlockEntity.clientTick(level, pos, unpressed, be);
        }
        assertEquals(20.0f, be.getInterpolatedReleaseTicks(0.0f), EPSILON);
        assertEquals(20.0f, be.getInterpolatedReleaseTicks(1.0f), EPSILON);
    }

    @Test
    void testServiceBellButtonClientCallbacksEmitParticlesAndLayeredSounds() {
        ServiceBellButton serviceBell = constructTestBlock(
                () -> new ServiceBellButton(testBlockProperties("test_service_bell_be"), () -> Blocks.BELL)
        );
        BlockEntityType<AnotherFurnitureMechanismBlockEntity> type = constructTestBlockEntityType(serviceBell);
        BlockPos pos = new BlockPos(0, 64, 0);
        BlockState unpressed = serviceBell.defaultBlockState().setValue(AbstractHorizontalButton.PRESSED, false);
        BlockState pressed = unpressed.setValue(AbstractHorizontalButton.PRESSED, true);
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 100L, 12345L);

        AnotherFurnitureMechanismBlockEntity be = new AnotherFurnitureMechanismBlockEntity(type, pos, unpressed);
        AnotherFurnitureMechanismBlockEntity.clientTick(level, pos, unpressed, be);
        assertTrue(level.particles().isEmpty());
        assertTrue(level.localSounds().isEmpty());

        for (int i = 0; i < 8; i++) {
            AnotherFurnitureMechanismBlockEntity.clientTick(level, pos, pressed, be);
        }
        assertFalse(level.particles().isEmpty(), "Pressing ServiceBellButton must emit client feedback particles");
    }

    private static final class RecordingMechanismButton extends AnotherFurnitureMechanismButton {

        private static final VoxelShape SHAPE = Block.box(4, 0, 4, 12, 6, 12);

        private int pressStartCount;
        private int releaseStartCount;
        private final List<Integer> activeTickIndices = new ArrayList<>();

        RecordingMechanismButton() {
            super(
                    testBlockProperties("test_recording_mechanism"),
                    () -> Blocks.OAK_PLANKS,
                    "test_mechanism",
                    SHAPE, SHAPE, SHAPE, SHAPE,
                    SHAPE, SHAPE, SHAPE, SHAPE
            );
        }

        int pressStartCount() {
            return this.pressStartCount;
        }

        int releaseStartCount() {
            return this.releaseStartCount;
        }

        List<Integer> activeTickIndices() {
            return this.activeTickIndices;
        }

        @Override
        public MapCodec<? extends HorizontalDirectionalBlock> codec() {
            return simpleCodec(p -> new RecordingMechanismButton());
        }

        @Override
        public int getPressTicks() {
            return 20;
        }

        @Override
        protected SoundEvent getClickSound(boolean pressed) {
            return pressed ? SoundEvents.WOODEN_BUTTON_CLICK_ON : SoundEvents.WOODEN_BUTTON_CLICK_OFF;
        }

        @Override
        public MaterialFeedbackType getMaterialFeedbackType() {
            return MaterialFeedbackType.WOOD;
        }

        @Override
        protected void onClientPressStart(Level level, BlockPos pos, BlockState state) {
            this.pressStartCount++;
        }

        @Override
        protected void onClientActiveTick(Level level, BlockPos pos, BlockState state, int activeTick) {
            this.activeTickIndices.add(activeTick);
        }

        @Override
        protected void onClientReleaseStart(Level level, BlockPos pos, BlockState state) {
            this.releaseStartCount++;
        }

        @Override
        protected void spawnActiveAmbientParticles(Level level, BlockPos pos, BlockState state, RandomSource random) {
        }
    }
}
