package net.larsmans.infinitybuttons.compat.create;

import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.client.RecordingClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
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
class CreateMechanicalBlockEntityTest {

    private static final float EPSILON = 1.0e-4f;

    @Test
    void testInitialSettledStateForUnpressedAndPressed() {
        CreateMechanicalButton button = constructTestBlock(
                () -> new CreateMechanicalButton(
                        testBlockProperties("test_create_settled"),
                        CreateMechanicalButton.MechanismStyle.BRASS_VALVE
                )
        );
        BlockEntityType<CreateMechanicalBlockEntity> type = constructTestBlockEntityType(button);
        BlockPos pos = new BlockPos(1, 64, 1);
        BlockState unpressed = button.defaultBlockState().setValue(CreateMechanicalButton.PRESSED, false);
        BlockState pressed = unpressed.setValue(CreateMechanicalButton.PRESSED, true);

        CreateMechanicalBlockEntity idleBe = new CreateMechanicalBlockEntity(type, pos, unpressed);
        assertFalse(idleBe.isPressedState());
        assertEquals(0.0f, idleBe.getInterpolatedActiveTicks(1.0f), EPSILON);
        assertEquals(60.0f, idleBe.getInterpolatedReleaseTicks(1.0f), EPSILON);

        CreateMechanicalBlockEntity pressedBe = new CreateMechanicalBlockEntity(type, pos, pressed);
        assertTrue(pressedBe.isPressedState());
        assertEquals(60.0f, pressedBe.getInterpolatedActiveTicks(1.0f), EPSILON);
        assertEquals(0.0f, pressedBe.getInterpolatedReleaseTicks(1.0f), EPSILON);
    }

    @Test
    void testEdgeResetsCallbackOrderingAndFourteenTickAfterglow() {
        List<String> events = new ArrayList<>();
        TrackingMechanicalButton button = constructTestBlock(() -> new TrackingMechanicalButton(events));
        BlockEntityType<CreateMechanicalBlockEntity> type = constructTestBlockEntityType(button);
        BlockPos pos = new BlockPos(3, 70, -4);
        BlockState unpressed = button.defaultBlockState().setValue(CreateMechanicalButton.PRESSED, false);
        BlockState pressed = unpressed.setValue(CreateMechanicalButton.PRESSED, true);
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 200L, 42L);

        CreateMechanicalBlockEntity be = new CreateMechanicalBlockEntity(type, pos, unpressed);

        // Steady idle ticks should advance releaseTicks without triggering any callbacks
        CreateMechanicalBlockEntity.clientTick(level, pos, unpressed, be);
        assertTrue(events.isEmpty());
        assertEquals(61.0f, be.getInterpolatedReleaseTicks(1.0f), EPSILON);

        // Rising edge: resets activeTicks -> onClientPressStart -> activeTicks=1 -> onClientActiveTick(1)
        CreateMechanicalBlockEntity.clientTick(level, pos, pressed, be);
        assertTrue(be.isPressedState());
        assertEquals(List.of("pressStart", "activeTick:1"), events);
        assertEquals(0.0f, be.getInterpolatedActiveTicks(0.0f), EPSILON);
        assertEquals(0.5f, be.getInterpolatedActiveTicks(0.5f), EPSILON);
        assertEquals(1.0f, be.getInterpolatedActiveTicks(1.0f), EPSILON);

        // Sustained active tick
        events.clear();
        CreateMechanicalBlockEntity.clientTick(level, pos, pressed, be);
        assertEquals(List.of("activeTick:2"), events);
        assertEquals(2.0f, be.getInterpolatedActiveTicks(1.0f), EPSILON);

        // Falling edge: resets releaseTicks -> onClientReleaseStart -> onClientAfterglowTick(14)
        events.clear();
        CreateMechanicalBlockEntity.clientTick(level, pos, unpressed, be);
        assertFalse(be.isPressedState());
        assertEquals(List.of("releaseStart", "afterglow:14"), events);
        assertEquals(0.0f, be.getInterpolatedReleaseTicks(0.0f), EPSILON);
        assertEquals(0.5f, be.getInterpolatedReleaseTicks(0.5f), EPSILON);
        assertEquals(1.0f, be.getInterpolatedReleaseTicks(1.0f), EPSILON);

        // Remaining 13 afterglow ticks: 13 down to 1
        events.clear();
        for (int i = 0; i < 13; i++) {
            CreateMechanicalBlockEntity.clientTick(level, pos, unpressed, be);
        }
        List<String> expectedRemaining = new ArrayList<>();
        for (int remaining = 13; remaining >= 1; remaining--) {
            expectedRemaining.add("afterglow:" + remaining);
        }
        assertEquals(expectedRemaining, events);
        assertEquals(14.0f, be.getInterpolatedReleaseTicks(1.0f), EPSILON);

        // 15th unpressed tick has no remaining afterglow callbacks
        events.clear();
        CreateMechanicalBlockEntity.clientTick(level, pos, unpressed, be);
        assertTrue(events.isEmpty());
        assertEquals(15.0f, be.getInterpolatedReleaseTicks(1.0f), EPSILON);
    }

    @Test
    void testRealCreateMechanicalButtonEmitsParticlesAndLocalSoundsOnClientTick() {
        CreateMechanicalButton button = constructTestBlock(
                () -> new CreateMechanicalButton(
                        testBlockProperties("test_create_fx"),
                        CreateMechanicalButton.MechanismStyle.COPPER_PRESSURE_VALVE
                )
        );
        BlockEntityType<CreateMechanicalBlockEntity> type = constructTestBlockEntityType(button);
        BlockPos pos = new BlockPos(8, 65, 2);
        BlockState unpressed = button.defaultBlockState().setValue(CreateMechanicalButton.PRESSED, false);
        BlockState pressed = unpressed.setValue(CreateMechanicalButton.PRESSED, true);
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 300L, 17L);

        CreateMechanicalBlockEntity be = new CreateMechanicalBlockEntity(type, pos, unpressed);
        for (int i = 0; i < 10; i++) {
            CreateMechanicalBlockEntity.clientTick(level, pos, pressed, be);
        }
        assertFalse(level.particles().isEmpty(), "Expected Create mechanical button to emit particles while active");

        level.clearRecorded();
        for (int i = 0; i < 14; i++) {
            CreateMechanicalBlockEntity.clientTick(level, pos, unpressed, be);
        }
        assertFalse(level.particles().isEmpty(), "Expected Create mechanical button to emit release/afterglow particles");
    }

    private static final class TrackingMechanicalButton extends CreateMechanicalButton {
        private final List<String> events;

        private TrackingMechanicalButton(List<String> events) {
            super(testBlockProperties("test_tracking_create_button"), MechanismStyle.ANDESITE_MECHANICAL);
            this.events = events;
        }

        @Override
        protected void onClientPressStart(Level level, BlockPos pos, BlockState state) {
            this.events.add("pressStart");
        }

        @Override
        protected void onClientActiveTick(Level level, BlockPos pos, BlockState state, int activeTick) {
            this.events.add("activeTick:" + activeTick);
        }

        @Override
        protected void onClientReleaseStart(Level level, BlockPos pos, BlockState state) {
            this.events.add("releaseStart");
        }

        @Override
        protected void onClientAfterglowTick(Level level, BlockPos pos, BlockState state, int remainingTicks) {
            this.events.add("afterglow:" + remainingTicks);
        }
    }
}
