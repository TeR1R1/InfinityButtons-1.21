package net.larsmans.infinitybuttons.block.custom;

import com.mojang.serialization.MapCodec;

import net.larsmans.infinitybuttons.block.custom.button.AbstractWallButton;
import net.larsmans.infinitybuttons.client.ClientTooltipHelper;
import net.larsmans.infinitybuttons.sounds.InfinityButtonsSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.LevelAccessor;
//? if >=1.21.4 {
/*import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
*///?}
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class DoorbellButton extends AbstractWallButton implements HoverTextBlock {
    @Override
    public MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(DoorbellButton::new);
    }
    protected static final VoxelShape NORTH_PRESSED_SHAPE = Block.box(6, 4, 14, 10, 12, 16);
    protected static final VoxelShape EAST_PRESSED_SHAPE = Block.box(0, 4, 6, 2, 12, 10);
    protected static final VoxelShape SOUTH_PRESSED_SHAPE = Block.box(6, 4, 0, 10, 12, 2);
    protected static final VoxelShape WEST_PRESSED_SHAPE = Block.box(14, 4, 6, 16, 12, 10);
    protected static final VoxelShape NORTH_SHAPE = Shapes.or(NORTH_PRESSED_SHAPE, Block.box(7, 6, 13, 9, 10, 14));
    protected static final VoxelShape EAST_SHAPE = Shapes.or(EAST_PRESSED_SHAPE, Block.box(2, 6, 7, 3, 10, 9));
    protected static final VoxelShape SOUTH_SHAPE = Shapes.or(SOUTH_PRESSED_SHAPE, Block.box(7, 6, 2, 9, 10, 3));
    protected static final VoxelShape WEST_SHAPE = Shapes.or(WEST_PRESSED_SHAPE, Block.box(13, 6, 7, 14, 10, 9));

    public DoorbellButton(Properties properties) {
        super(properties, NORTH_SHAPE, EAST_SHAPE, SOUTH_SHAPE, WEST_SHAPE, NORTH_PRESSED_SHAPE, EAST_PRESSED_SHAPE, SOUTH_PRESSED_SHAPE, WEST_PRESSED_SHAPE);
    }

    @Override
    public int getPressTicks() {
        return 15;
    }

    @Override
    protected void playClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
        level.playSound(pressed ? player : null, pos, this.getClickSound(pressed), SoundSource.BLOCKS, 0.3f, 1f);
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        return InfinityButtonsSounds.DOORBELL.get();
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(PRESSED)) {
            level.setBlock(pos, state.setValue(PRESSED, false), Block.UPDATE_ALL);
            this.updateNeighbors(state, level, pos);
            level.gameEvent(null, GameEvent.BLOCK_DEACTIVATE, pos);
        }
    }

    @Override
    //? if >=1.21.4 {
    /*protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess scheduledTickAccess, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (direction.getOpposite() == state.getValue(FACING) && !state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return state;
    }
    *///?} else {
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (direction.getOpposite() == state.getValue(FACING) && !state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return state;
    }
    //?}

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (FMLEnvironment.dist == Dist.CLIENT) {
            ClientTooltipHelper.tooltip(tooltip, "doorbell_button");
        }
    }
}
