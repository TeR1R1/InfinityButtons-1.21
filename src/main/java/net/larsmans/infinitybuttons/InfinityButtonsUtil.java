package net.larsmans.infinitybuttons;

import com.google.common.base.Suppliers;
import com.google.common.collect.BiMap;
import com.google.common.collect.ImmutableBiMap;
import com.google.common.collect.ImmutableList;
import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.block.custom.LanternButton;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SafeEmergencyButton;
import net.larsmans.infinitybuttons.block.custom.letterbutton.LetterButton;
import net.larsmans.infinitybuttons.item.SafeEmergencyButtonItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ChainBlock;
import net.minecraft.world.level.block.LanternBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Supplier;

public class InfinityButtonsUtil {
    public static final MutableComponent HOLD_SHIFT_TEXT = Component.translatable("infinitybuttons.tooltip.hold_shift").withStyle(ChatFormatting.GRAY);
    public static final MutableComponent SAFE_EMERGENCY_BUTTON_ACTIONBAR_TEXT = Component.translatable("infinitybuttons.actionbar.closed_safety_button");

    public static final Supplier<List<SafeEmergencyButtonItem>> SAFETY_BUTTONS = Suppliers.memoize(() -> {
        ImmutableList.Builder<SafeEmergencyButtonItem> builder = ImmutableList.builder();
        for (Item item : BuiltInRegistries.ITEM) {
            if (item instanceof SafeEmergencyButtonItem safety) {
                builder.add(safety);
            }
        }
        return builder.build();
    });

    public static final Supplier<BiMap<Block, Block>> NEXT_BY_BLOCK = Suppliers.memoize(() -> ImmutableBiMap.<Block, Block>builder()
            .put(InfinityButtonsBlocks.COPPER_BUTTON.get(), InfinityButtonsBlocks.EXPOSED_COPPER_BUTTON.get())
            .put(InfinityButtonsBlocks.EXPOSED_COPPER_BUTTON.get(), InfinityButtonsBlocks.WEATHERED_COPPER_BUTTON.get())
            .put(InfinityButtonsBlocks.WEATHERED_COPPER_BUTTON.get(), InfinityButtonsBlocks.OXIDIZED_COPPER_BUTTON.get())
            .put(InfinityButtonsBlocks.COPPER_LARGE_BUTTON.get(), InfinityButtonsBlocks.EXPOSED_COPPER_LARGE_BUTTON.get())
            .put(InfinityButtonsBlocks.EXPOSED_COPPER_LARGE_BUTTON.get(), InfinityButtonsBlocks.WEATHERED_COPPER_LARGE_BUTTON.get())
            .put(InfinityButtonsBlocks.WEATHERED_COPPER_LARGE_BUTTON.get(), InfinityButtonsBlocks.OXIDIZED_COPPER_LARGE_BUTTON.get())
            .build());

    public static final Supplier<BiMap<Block, Block>> PREVIOUS_BY_BLOCK = Suppliers.memoize(() -> NEXT_BY_BLOCK.get().inverse());

    public static final Supplier<BiMap<Block, Block>> WAX_ON_BY_BLOCK = Suppliers.memoize(() -> ImmutableBiMap.<Block, Block>builder()
            .put(InfinityButtonsBlocks.COPPER_BUTTON.get(), InfinityButtonsBlocks.WAXED_COPPER_BUTTON.get())
            .put(InfinityButtonsBlocks.EXPOSED_COPPER_BUTTON.get(), InfinityButtonsBlocks.WAXED_EXPOSED_COPPER_BUTTON.get())
            .put(InfinityButtonsBlocks.WEATHERED_COPPER_BUTTON.get(), InfinityButtonsBlocks.WAXED_WEATHERED_COPPER_BUTTON.get())
            .put(InfinityButtonsBlocks.OXIDIZED_COPPER_BUTTON.get(), InfinityButtonsBlocks.WAXED_OXIDIZED_COPPER_BUTTON.get())
            .put(InfinityButtonsBlocks.COPPER_LARGE_BUTTON.get(), InfinityButtonsBlocks.WAXED_COPPER_LARGE_BUTTON.get())
            .put(InfinityButtonsBlocks.EXPOSED_COPPER_LARGE_BUTTON.get(), InfinityButtonsBlocks.WAXED_EXPOSED_COPPER_LARGE_BUTTON.get())
            .put(InfinityButtonsBlocks.WEATHERED_COPPER_LARGE_BUTTON.get(), InfinityButtonsBlocks.WAXED_WEATHERED_COPPER_LARGE_BUTTON.get())
            .put(InfinityButtonsBlocks.OXIDIZED_COPPER_LARGE_BUTTON.get(), InfinityButtonsBlocks.WAXED_OXIDIZED_COPPER_LARGE_BUTTON.get())
            .build());

    public static final Supplier<BiMap<Block, Block>> WAX_OFF_BY_BLOCK = Suppliers.memoize(() -> WAX_ON_BY_BLOCK.get().inverse());

    public static final Supplier<BiMap<Block, Block>> STICKY_ON_BY_BLOCK = Suppliers.memoize(() -> ImmutableBiMap.<Block, Block>builder()
            .put(InfinityButtonsBlocks.WAXED_COPPER_BUTTON.get(), InfinityButtonsBlocks.STICKY_COPPER_BUTTON.get())
            .put(InfinityButtonsBlocks.WAXED_EXPOSED_COPPER_BUTTON.get(), InfinityButtonsBlocks.STICKY_EXPOSED_COPPER_BUTTON.get())
            .put(InfinityButtonsBlocks.WAXED_WEATHERED_COPPER_BUTTON.get(), InfinityButtonsBlocks.STICKY_WEATHERED_COPPER_BUTTON.get())
            .put(InfinityButtonsBlocks.WAXED_OXIDIZED_COPPER_BUTTON.get(), InfinityButtonsBlocks.STICKY_OXIDIZED_COPPER_BUTTON.get())
            .put(InfinityButtonsBlocks.WAXED_COPPER_LARGE_BUTTON.get(), InfinityButtonsBlocks.STICKY_COPPER_LARGE_BUTTON.get())
            .put(InfinityButtonsBlocks.WAXED_EXPOSED_COPPER_LARGE_BUTTON.get(), InfinityButtonsBlocks.STICKY_EXPOSED_COPPER_LARGE_BUTTON.get())
            .put(InfinityButtonsBlocks.WAXED_WEATHERED_COPPER_LARGE_BUTTON.get(), InfinityButtonsBlocks.STICKY_WEATHERED_COPPER_LARGE_BUTTON.get())
            .put(InfinityButtonsBlocks.WAXED_OXIDIZED_COPPER_LARGE_BUTTON.get(), InfinityButtonsBlocks.STICKY_OXIDIZED_COPPER_LARGE_BUTTON.get())
            .build());

    public static final Supplier<BiMap<Block, Block>> STICKY_OFF_BY_BLOCK = Suppliers.memoize(() -> STICKY_ON_BY_BLOCK.get().inverse());

    public static boolean crouchClickOverrides(Block block) {
        return block instanceof SafeEmergencyButton || block instanceof LetterButton;
    }

    public static boolean isVerticalChain(BlockState state) {
        return state.getBlock() instanceof ChainBlock
                && state.getValue(RotatedPillarBlock.AXIS) == Direction.Axis.Y;
    }

    public static int checkChains(Level level, BlockPos pos) {
        int i = 0;
        while (isVerticalChain(level.getBlockState(pos.above(i + 1)))) {
            i++;
        }
        return i;
    }

    @Nullable
    public static BlockState findHangingLanternButton(BlockGetter level, BlockPos pos) {
        int i = 1;
        while (level.getBlockState(pos.below(i)).getBlock() instanceof ChainBlock) {
            if (level.getBlockState(pos.below(i)).getValue(RotatedPillarBlock.AXIS) != Direction.Axis.Y) {
                return null;
            }
            i++;
        }
        BlockState belowState = level.getBlockState(pos.below(i));
        if (belowState.getBlock() instanceof LanternButton) {
            if (belowState.hasProperty(LanternBlock.HANGING) && !belowState.getValue(LanternBlock.HANGING)) {
                return null;
            }
            return belowState;
        }
        return null;
    }

    public static boolean isTopLanternButtonChain(BlockState state, BlockGetter level, BlockPos pos) {
        if (!isVerticalChain(state) || isVerticalChain(level.getBlockState(pos.above()))) {
            return false;
        }
        return findHangingLanternButton(level, pos) != null;
    }

    public static boolean isPoweredTopLanternButtonChain(BlockState state, BlockGetter level, BlockPos pos) {
        if (!isVerticalChain(state) || isVerticalChain(level.getBlockState(pos.above()))) {
            return false;
        }
        BlockState lanternState = findHangingLanternButton(level, pos);
        return lanternState != null && lanternState.getValue(LanternButton.PRESSED);
    }
}
