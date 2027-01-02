package net.larsmans.infinitybuttons.block.custom.button;

import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.MinecraftTestBootstrapExtension;
import net.larsmans.infinitybuttons.TestBlockFactory;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.larsmans.infinitybuttons.client.RecordingClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.FaceAttachedHorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class AbstractLeverableButtonTest {

    private static final int TEST_PRESS_TICKS = 25;

    @Test
    void testLeverModeTogglesOnAndOffWithoutSchedulingTicks() {
        TestLeverableButton leverButton = TestBlockFactory.constructTestBlock(
                () -> new TestLeverableButton(true, TestBlockFactory.testBlockProperties("test_leverable_lever"))
        );
        BlockPos pos = new BlockPos(4, 64, -3);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);

        RecordingClientLevel clientLevel = RecordingClientLevel.create();
        BlockState initial = leverButton.defaultBlockState();
        clientLevel.setBlockState(pos, initial);

        // First click: OFF -> ON without scheduling a release tick
        InteractionResult pressResult = leverButton.useWithoutItem(initial, clientLevel, pos, null, hit);
        assertEquals(InteractionResult.SUCCESS, pressResult);
        BlockState afterPress = clientLevel.getBlockState(pos);
        assertTrue(afterPress.getValue(AbstractButton.PRESSED), "Lever mode should toggle PRESSED to true");
        assertTrue(clientLevel.scheduledTicks().isEmpty(), "Lever mode must not schedule a release tick on press");
        assertFalse(clientLevel.sounds().isEmpty(), "Lever press should emit primary click sound");

        // Second click: ON -> OFF without scheduling a tick
        clientLevel.clearRecorded();
        InteractionResult releaseResult = leverButton.useWithoutItem(afterPress, clientLevel, pos, null, hit);
        assertEquals(InteractionResult.SUCCESS, releaseResult);
        BlockState afterRelease = clientLevel.getBlockState(pos);
        assertFalse(afterRelease.getValue(AbstractButton.PRESSED), "Lever mode should toggle PRESSED back to false");
        assertTrue(clientLevel.scheduledTicks().isEmpty(), "Lever mode must not schedule ticks on release");
        assertFalse(clientLevel.sounds().isEmpty(), "Lever release should emit primary click sound");

        // Server-side toggle also succeeds, dispatches blockEvent feedback, and never schedules ticks
        RecordingClientLevel serverLevel = RecordingClientLevel.createServerSide(Level.OVERWORLD, 200L, 42L);
        serverLevel.setBlockState(pos, initial);
        InteractionResult serverPress = leverButton.useWithoutItem(initial, serverLevel, pos, null, hit);
        assertServerSuccess(serverPress);
        assertTrue(serverLevel.getBlockState(pos).getValue(AbstractButton.PRESSED));
        assertTrue(serverLevel.scheduledTicks().isEmpty());
        assertEquals(1, serverLevel.blockEvents().size());
        assertEquals(ButtonFeedbackHelper.BLOCK_EVENT_PRESS, serverLevel.blockEvents().get(0).eventId());

        serverLevel.clearRecorded();
        InteractionResult serverRelease = leverButton.useWithoutItem(serverLevel.getBlockState(pos), serverLevel, pos, null, hit);
        assertServerSuccess(serverRelease);
        assertFalse(serverLevel.getBlockState(pos).getValue(AbstractButton.PRESSED));
        assertTrue(serverLevel.scheduledTicks().isEmpty());
        assertEquals(1, serverLevel.blockEvents().size());
        assertEquals(ButtonFeedbackHelper.BLOCK_EVENT_RELEASE, serverLevel.blockEvents().get(0).eventId());
    }

    @Test
    void testButtonModeSchedulesPressTicksAndConsumesRepeatedClicksWhilePressed() {
        TestLeverableButton momentaryButton = TestBlockFactory.constructTestBlock(
                () -> new TestLeverableButton(false, TestBlockFactory.testBlockProperties("test_leverable_button"))
        );
        BlockPos pos = new BlockPos(-2, 70, 5);
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);

        RecordingClientLevel clientLevel = RecordingClientLevel.create();
        BlockState initial = momentaryButton.defaultBlockState();
        clientLevel.setBlockState(pos, initial);

        // First click: presses and schedules tick with getPressTicks()
        InteractionResult pressResult = momentaryButton.useWithoutItem(initial, clientLevel, pos, null, hit);
        assertEquals(InteractionResult.SUCCESS, pressResult);
        BlockState pressedState = clientLevel.getBlockState(pos);
        assertTrue(pressedState.getValue(AbstractButton.PRESSED), "Button mode should set PRESSED to true");
        assertEquals(1, clientLevel.scheduledTicks().size(), "Button mode must schedule exactly one release tick");
        assertEquals(pos, clientLevel.scheduledTicks().get(0).pos());
        assertEquals(momentaryButton, clientLevel.scheduledTicks().get(0).block());
        assertEquals(TEST_PRESS_TICKS, clientLevel.scheduledTicks().get(0).delay(),
                "Scheduled tick delay must match getPressTicks()");
        assertFalse(clientLevel.sounds().isEmpty(), "Button press should emit primary click sound");

        // Second click while already pressed: returns CONSUME without scheduling ticks or emitting duplicate feedback
        clientLevel.clearRecorded();
        InteractionResult repeatResult = momentaryButton.useWithoutItem(pressedState, clientLevel, pos, null, hit);
        assertEquals(InteractionResult.CONSUME, repeatResult,
                "Repeated click while PRESSED=true in non-lever mode must return InteractionResult.CONSUME");
        assertTrue(clientLevel.getBlockState(pos).getValue(AbstractButton.PRESSED),
                "Repeated click must leave PRESSED=true");
        assertTrue(clientLevel.scheduledTicks().isEmpty(),
                "Repeated click while pressed must not schedule additional ticks");
        assertTrue(clientLevel.sounds().isEmpty(),
                "Repeated click while pressed must not emit duplicate sounds");
        assertTrue(clientLevel.blockEvents().isEmpty(),
                "Repeated click while pressed must not emit block events");

        // Server-side press also schedules getPressTicks(), emits BLOCK_EVENT_PRESS, and returns CONSUME on repeat
        RecordingClientLevel serverLevel = RecordingClientLevel.createServerSide(Level.OVERWORLD, 300L, 77L);
        serverLevel.setBlockState(pos, initial);
        InteractionResult serverPress = momentaryButton.useWithoutItem(initial, serverLevel, pos, null, hit);
        assertServerSuccess(serverPress);
        assertEquals(1, serverLevel.scheduledTicks().size());
        assertEquals(TEST_PRESS_TICKS, serverLevel.scheduledTicks().get(0).delay());
        assertEquals(1, serverLevel.blockEvents().size());
        assertEquals(ButtonFeedbackHelper.BLOCK_EVENT_PRESS, serverLevel.blockEvents().get(0).eventId());

        serverLevel.clearRecorded();
        InteractionResult serverRepeat = momentaryButton.useWithoutItem(serverLevel.getBlockState(pos), serverLevel, pos, null, hit);
        assertEquals(InteractionResult.CONSUME, serverRepeat);
        assertTrue(serverLevel.scheduledTicks().isEmpty());
        assertTrue(serverLevel.blockEvents().isEmpty());
    }

    private static void assertServerSuccess(InteractionResult result) {
        //? if >=1.21.4 {
        /*assertEquals(InteractionResult.SUCCESS, result);
        *///?} else {
        assertEquals(InteractionResult.CONSUME, result);
        //?}
    }

    private static final class TestLeverableButton extends AbstractLeverableButton {
        private TestLeverableButton(boolean lever, Properties properties) {
            super(lever, properties);
        }

        @Override
        protected MapCodec<? extends FaceAttachedHorizontalDirectionalBlock> codec() {
            return null;
        }

        @Override
        public int getPressTicks() {
            return TEST_PRESS_TICKS;
        }

        @Override
        protected SoundEvent getClickSound(boolean pressed) {
            return pressed ? SoundEvents.STONE_BUTTON_CLICK_ON : SoundEvents.STONE_BUTTON_CLICK_OFF;
        }

        @Override
        public MaterialFeedbackType getMaterialFeedbackType() {
            return MaterialFeedbackType.STONE;
        }
    }
}
