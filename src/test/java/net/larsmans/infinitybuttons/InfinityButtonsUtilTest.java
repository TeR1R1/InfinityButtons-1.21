package net.larsmans.infinitybuttons;

import net.larsmans.infinitybuttons.block.custom.LanternButton;
import net.larsmans.infinitybuttons.block.custom.button.StoneButton;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.EmergencyButton;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SafeEmergencyButton;
import net.larsmans.infinitybuttons.block.custom.letterbutton.LetterButton;
import net.larsmans.infinitybuttons.client.RecordingClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import static net.larsmans.infinitybuttons.TestBlockFactory.constructTestBlock;
import static net.larsmans.infinitybuttons.TestBlockFactory.testBlockProperties;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class InfinityButtonsUtilTest {

    @Test
    void testCrouchClickOverridesMatchesSafeEmergencyAndLetterButtonsOnly() {
        SafeEmergencyButton safeEmergency = constructTestBlock(
                () -> new SafeEmergencyButton(testBlockProperties("util_safe_emergency"))
        );
        LetterButton letterButton = constructTestBlock(
                () -> new LetterButton(testBlockProperties("util_letter_button"), false)
        );
        EmergencyButton emergencyButton = constructTestBlock(
                () -> new EmergencyButton(testBlockProperties("util_emergency_button"))
        );
        StoneButton stoneButton = constructTestBlock(
                () -> new StoneButton(testBlockProperties("util_stone_button"), false)
        );

        assertTrue(InfinityButtonsUtil.crouchClickOverrides(safeEmergency));
        assertTrue(InfinityButtonsUtil.crouchClickOverrides(letterButton));
        assertFalse(InfinityButtonsUtil.crouchClickOverrides(emergencyButton));
        assertFalse(InfinityButtonsUtil.crouchClickOverrides(stoneButton));
        assertFalse(InfinityButtonsUtil.crouchClickOverrides(Blocks.STONE));
        assertFalse(InfinityButtonsUtil.crouchClickOverrides(Blocks.OAK_BUTTON));
    }

    @Test
    void testIsVerticalChainDistinguishesVerticalAndHorizontalChains() {
        BlockState vertical = Blocks.CHAIN.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState horizontalX = Blocks.CHAIN.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X);
        BlockState horizontalZ = Blocks.CHAIN.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Z);

        assertTrue(InfinityButtonsUtil.isVerticalChain(vertical));
        assertFalse(InfinityButtonsUtil.isVerticalChain(horizontalX));
        assertFalse(InfinityButtonsUtil.isVerticalChain(horizontalZ));
        assertFalse(InfinityButtonsUtil.isVerticalChain(Blocks.STONE.defaultBlockState()));
        assertFalse(InfinityButtonsUtil.isVerticalChain(Blocks.AIR.defaultBlockState()));
    }

    @Test
    void testCheckChainsCountsConsecutiveVerticalChainsAbove() {
        RecordingClientLevel level = RecordingClientLevel.create();
        BlockPos origin = new BlockPos(0, 64, 0);
        BlockState verticalChain = Blocks.CHAIN.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState horizontalChain = Blocks.CHAIN.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X);

        assertEquals(0, InfinityButtonsUtil.checkChains(level, origin));

        level.setBlockState(origin.above(1), verticalChain);
        level.setBlockState(origin.above(2), verticalChain);
        level.setBlockState(origin.above(3), verticalChain);
        level.setBlockState(origin.above(4), horizontalChain);
        level.setBlockState(origin.above(5), verticalChain);

        assertEquals(3, InfinityButtonsUtil.checkChains(level, origin));
    }

    @Test
    void testFindHangingLanternButtonPenetratesVerticalChainsAndHandlesBlockingCases() {
        RecordingClientLevel level = RecordingClientLevel.create();
        BlockPos topPos = new BlockPos(4, 70, 4);
        BlockState verticalChain = Blocks.CHAIN.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState horizontalChain = Blocks.CHAIN.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X);
        LanternButton lanternButton = constructTestBlock(
                () -> new LanternButton(testBlockProperties("util_lantern_button"), false)
        );
        BlockState lanternState = lanternButton.defaultBlockState();

        // Direct lantern button below
        level.setBlockState(topPos.below(1), lanternState);
        assertSame(lanternState, InfinityButtonsUtil.findHangingLanternButton(level, topPos));

        // Vertical chains penetrating down to lantern button
        level.setBlockState(topPos.below(1), verticalChain);
        level.setBlockState(topPos.below(2), verticalChain);
        level.setBlockState(topPos.below(3), lanternState);
        assertSame(lanternState, InfinityButtonsUtil.findHangingLanternButton(level, topPos));

        // Horizontal chain blocks traversal
        level.setBlockState(topPos.below(2), horizontalChain);
        assertNull(InfinityButtonsUtil.findHangingLanternButton(level, topPos));

        // Non-lantern block below returns null
        level.setBlockState(topPos.below(2), verticalChain);
        level.setBlockState(topPos.below(3), Blocks.LANTERN.defaultBlockState());
        assertNull(InfinityButtonsUtil.findHangingLanternButton(level, topPos));

        // LanternButton subclass with LanternBlock.HANGING property
        HangingPropertyLanternButton hangingLantern = constructTestBlock(
                () -> new HangingPropertyLanternButton(testBlockProperties("util_hanging_lantern_button"))
        );
        BlockState standingState = hangingLantern.defaultBlockState().setValue(LanternBlock.HANGING, false);
        BlockState hangingState = hangingLantern.defaultBlockState().setValue(LanternBlock.HANGING, true);

        level.setBlockState(topPos.below(3), standingState);
        assertNull(InfinityButtonsUtil.findHangingLanternButton(level, topPos));

        level.setBlockState(topPos.below(3), hangingState);
        assertSame(hangingState, InfinityButtonsUtil.findHangingLanternButton(level, topPos));
    }

    @Test
    void testTopAndPoweredTopLanternButtonChainDetection() {
        RecordingClientLevel level = RecordingClientLevel.create();
        BlockPos topPos = new BlockPos(8, 72, 8);
        BlockPos middlePos = topPos.below(1);
        BlockPos lanternPos = topPos.below(2);
        BlockState verticalChain = Blocks.CHAIN.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.Y);
        BlockState horizontalChain = Blocks.CHAIN.defaultBlockState().setValue(RotatedPillarBlock.AXIS, Direction.Axis.X);
        LanternButton lanternButton = constructTestBlock(
                () -> new LanternButton(testBlockProperties("util_top_lantern_button"), false)
        );

        BlockState unpressedLantern = lanternButton.defaultBlockState().setValue(LanternButton.PRESSED, false);
        BlockState pressedLantern = lanternButton.defaultBlockState().setValue(LanternButton.PRESSED, true);

        level.setBlockState(topPos, verticalChain);
        level.setBlockState(middlePos, verticalChain);
        level.setBlockState(lanternPos, unpressedLantern);

        // Top chain with unpressed lantern
        assertTrue(InfinityButtonsUtil.isTopLanternButtonChain(verticalChain, level, topPos));
        assertFalse(InfinityButtonsUtil.isPoweredTopLanternButtonChain(verticalChain, level, topPos));

        // Middle chain (another vertical chain above it) -> false for both
        assertFalse(InfinityButtonsUtil.isTopLanternButtonChain(verticalChain, level, middlePos));
        assertFalse(InfinityButtonsUtil.isPoweredTopLanternButtonChain(verticalChain, level, middlePos));

        // Top chain with pressed lantern -> true for both
        level.setBlockState(lanternPos, pressedLantern);
        assertTrue(InfinityButtonsUtil.isTopLanternButtonChain(verticalChain, level, topPos));
        assertTrue(InfinityButtonsUtil.isPoweredTopLanternButtonChain(verticalChain, level, topPos));
        assertFalse(InfinityButtonsUtil.isPoweredTopLanternButtonChain(verticalChain, level, middlePos));

        // Horizontal chain at top -> false for both
        assertFalse(InfinityButtonsUtil.isTopLanternButtonChain(horizontalChain, level, topPos));
        assertFalse(InfinityButtonsUtil.isPoweredTopLanternButtonChain(horizontalChain, level, topPos));

        // No lantern below -> false for both
        level.setBlockState(lanternPos, Blocks.AIR.defaultBlockState());
        assertFalse(InfinityButtonsUtil.isTopLanternButtonChain(verticalChain, level, topPos));
        assertFalse(InfinityButtonsUtil.isPoweredTopLanternButtonChain(verticalChain, level, topPos));
    }

    private static final class HangingPropertyLanternButton extends LanternButton {
        private HangingPropertyLanternButton(Properties properties) {
            super(properties, false);
            this.registerDefaultState(this.defaultBlockState().setValue(LanternBlock.HANGING, true));
        }

        @Override
        protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
            super.createBlockStateDefinition(builder);
            builder.add(LanternBlock.HANGING);
        }
    }
}
