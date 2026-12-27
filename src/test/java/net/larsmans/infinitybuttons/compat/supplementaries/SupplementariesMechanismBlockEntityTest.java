package net.larsmans.infinitybuttons.compat.supplementaries;

import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.larsmans.infinitybuttons.client.RecordingClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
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
class SupplementariesMechanismBlockEntityTest {

    private static final float EPSILON = 1.0e-4f;

    @Test
    void testFirstClientTickInitializesSettledStateWithoutEdgeCallbacks() {
        List<String> events = new ArrayList<>();
        TrackingMechanismButton button = constructTestBlock(() -> new TrackingMechanismButton(events));
        BlockEntityType<SupplementariesMechanismBlockEntity> type = constructTestBlockEntityType(button);
        BlockPos pos = new BlockPos(2, 64, 2);
        BlockState unpressed = button.defaultBlockState().setValue(SupplementariesMechanismButton.PRESSED, false);
        BlockState pressed = unpressed.setValue(SupplementariesMechanismButton.PRESSED, true);
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 100L, 42L);

        // Unpressed initial tick settles without firing edge callbacks
        SupplementariesMechanismBlockEntity unpressedBe = new SupplementariesMechanismBlockEntity(type, pos, unpressed);
        assertFalse(unpressedBe.isAnimationInitialized());
        SupplementariesMechanismBlockEntity.clientTick(level, pos, unpressed, unpressedBe);
        assertTrue(unpressedBe.isAnimationInitialized());
        assertTrue(events.isEmpty(), "First tick must not fire edge or active callbacks when unpressed");
        assertEquals(0.0f, unpressedBe.getInterpolatedActiveTicks(1.0f), EPSILON);
        assertEquals(20.0f, unpressedBe.getInterpolatedReleaseTicks(1.0f), EPSILON);

        // Pressed initial tick settles at HOURGLASS_FLIP_DURATION without firing edge callbacks
        SupplementariesMechanismBlockEntity pressedBe = new SupplementariesMechanismBlockEntity(type, pos, pressed);
        assertFalse(pressedBe.isAnimationInitialized());
        SupplementariesMechanismBlockEntity.clientTick(level, pos, pressed, pressedBe);
        assertTrue(pressedBe.isAnimationInitialized());
        assertTrue(events.isEmpty(), "First tick must not fire edge or active callbacks when pressed");
        assertEquals(MechanismAnimationCurves.HOURGLASS_FLIP_DURATION, pressedBe.getInterpolatedActiveTicks(1.0f), EPSILON);
        assertEquals(20.0f, pressedBe.getInterpolatedReleaseTicks(1.0f), EPSILON);
    }

    @Test
    void testRisingAndFallingEdgeCallbacksActiveTicksIncrementAndReleaseTicksConvergence() {
        List<String> events = new ArrayList<>();
        TrackingMechanismButton button = constructTestBlock(() -> new TrackingMechanismButton(events));
        BlockEntityType<SupplementariesMechanismBlockEntity> type = constructTestBlockEntityType(button);
        BlockPos pos = new BlockPos(-3, 68, 7);
        BlockState unpressed = button.defaultBlockState().setValue(SupplementariesMechanismButton.PRESSED, false);
        BlockState pressed = unpressed.setValue(SupplementariesMechanismButton.PRESSED, true);
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 100L, 19L);

        SupplementariesMechanismBlockEntity be = new SupplementariesMechanismBlockEntity(type, pos, unpressed);
        // First tick initializes settled unpressed state
        SupplementariesMechanismBlockEntity.clientTick(level, pos, unpressed, be);
        assertTrue(events.isEmpty());

        // Rising edge: resets activeTicks -> onClientPressStart -> activeTicks=1 -> onClientActiveTick(1)
        SupplementariesMechanismBlockEntity.clientTick(level, pos, pressed, be);
        assertEquals(List.of("pressStart", "activeTick:1"), events);
        assertEquals(0.0f, be.getInterpolatedActiveTicks(0.0f), EPSILON);
        assertEquals(0.5f, be.getInterpolatedActiveTicks(0.5f), EPSILON);
        assertEquals(1.0f, be.getInterpolatedActiveTicks(1.0f), EPSILON);

        // Sustained active ticks increment continuously
        events.clear();
        SupplementariesMechanismBlockEntity.clientTick(level, pos, pressed, be);
        SupplementariesMechanismBlockEntity.clientTick(level, pos, pressed, be);
        assertEquals(List.of("activeTick:2", "activeTick:3"), events);
        assertEquals(2.5f, be.getInterpolatedActiveTicks(0.5f), EPSILON);
        assertEquals(3.0f, be.getInterpolatedActiveTicks(1.0f), EPSILON);

        // Falling edge: resets releaseTicks -> onClientReleaseStart -> releaseTicks=1
        events.clear();
        SupplementariesMechanismBlockEntity.clientTick(level, pos, unpressed, be);
        assertEquals(List.of("releaseStart"), events);
        assertEquals(0.0f, be.getInterpolatedReleaseTicks(0.0f), EPSILON);
        assertEquals(0.5f, be.getInterpolatedReleaseTicks(0.5f), EPSILON);
        assertEquals(1.0f, be.getInterpolatedReleaseTicks(1.0f), EPSILON);

        // Advance 19 more ticks -> releaseTicks converges to 20.0f
        events.clear();
        for (int i = 0; i < 19; i++) {
            SupplementariesMechanismBlockEntity.clientTick(level, pos, unpressed, be);
        }
        assertTrue(events.isEmpty());
        assertEquals(20.0f, be.getInterpolatedReleaseTicks(1.0f), EPSILON);

        // Further ticks remain clamped at 20.0f
        SupplementariesMechanismBlockEntity.clientTick(level, pos, unpressed, be);
        assertEquals(20.0f, be.getInterpolatedReleaseTicks(0.0f), EPSILON);
        assertEquals(20.0f, be.getInterpolatedReleaseTicks(1.0f), EPSILON);
    }

    @Test
    void testNonMechanismBlockStateReturnsEarlyWithoutInitializing() {
        TrackingMechanismButton button = constructTestBlock(() -> new TrackingMechanismButton(new ArrayList<>()));
        BlockEntityType<SupplementariesMechanismBlockEntity> type = constructTestBlockEntityType(button);
        BlockPos pos = BlockPos.ZERO;
        RecordingClientLevel level = RecordingClientLevel.create(Level.OVERWORLD, 50L, 1L);

        SupplementariesMechanismBlockEntity be = new SupplementariesMechanismBlockEntity(
                type,
                pos,
                button.defaultBlockState()
        );
        SupplementariesMechanismBlockEntity.clientTick(level, pos, Blocks.STONE.defaultBlockState(), be);
        assertFalse(be.isAnimationInitialized());
    }

    @Test
    void testHourglassButtonUsesInvisibleRenderShapeForSeamlessFlip() {
        HourglassButton hourglass = constructTestBlock(
                () -> new HourglassButton(testBlockProperties("test_hourglass_button"), () -> Blocks.GLASS)
        );
        assertEquals(
                RenderShape.INVISIBLE,
                hourglass.defaultBlockState().getRenderShape(),
                "HourglassButton must use RenderShape.INVISIBLE so the BER renders the entire flipping assembly seamlessly"
        );
    }

    private static final class TrackingMechanismButton extends SupplementariesMechanismButton {
        private final List<String> events;

        private TrackingMechanismButton(List<String> events) {
            super(
                    testBlockProperties("test_tracking_supp_button"),
                    () -> Blocks.STONE,
                    "tooltip.infinitybuttons.test",
                    Shapes.block(),
                    Shapes.block(),
                    Shapes.block(),
                    Shapes.block(),
                    Shapes.block(),
                    Shapes.block(),
                    Shapes.block(),
                    Shapes.block()
            );
            this.events = events;
        }

        @Override
        protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
            return simpleCodec(props -> new TrackingMechanismButton(new ArrayList<>()));
        }

        @Override
        public int getPressTicks() {
            return 20;
        }

        @Override
        public MaterialFeedbackType getMaterialFeedbackType() {
            return MaterialFeedbackType.METAL;
        }

        @Override
        protected SoundEvent getClickSound(boolean pressed) {
            return pressed ? SoundEvents.STONE_BUTTON_CLICK_ON : SoundEvents.STONE_BUTTON_CLICK_OFF;
        }

        @Override
        protected void spawnActivationParticles(ServerLevel level, BlockPos pos, BlockState state) {
        }

        @Override
        protected void spawnActiveAmbientParticles(Level level, BlockPos pos, BlockState state, RandomSource random) {
        }

        @Override
        protected void onClientPressStart(Level level, BlockPos pos, BlockState state) {
            this.events.add("pressStart");
        }

        @Override
        protected void onClientActiveTick(Level level, BlockPos pos, BlockState state, int tickIndex) {
            this.events.add("activeTick:" + tickIndex);
        }

        @Override
        protected void onClientReleaseStart(Level level, BlockPos pos, BlockState state) {
            this.events.add("releaseStart");
        }
    }
}
