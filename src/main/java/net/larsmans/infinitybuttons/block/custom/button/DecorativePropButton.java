package net.larsmans.infinitybuttons.block.custom.button;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
//? if >=1.21.4 {
/*import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
*///?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Shared base class for floor- or tabletop-mounted decorative prop buttons
 * (braziers, pots, jars, crockery, potted plants) that emit redstone signals,
 * custom press particles, and layered thematic sounds.
 */
public abstract class DecorativePropButton extends AbstractHorizontalButton {

    public enum PropRenderLayer {
        SOLID,
        CUTOUT,
        TRANSLUCENT
    }

    private final int pressTicks;
    private final PropRenderLayer propRenderLayer;

    protected DecorativePropButton(
            Properties properties,
            VoxelShape shape,
            VoxelShape pressedShape,
            int pressTicks,
            PropRenderLayer propRenderLayer
    ) {
        this(
                properties,
                shape, shape, shape, shape,
                pressedShape, pressedShape, pressedShape, pressedShape,
                pressTicks,
                propRenderLayer
        );
    }

    protected DecorativePropButton(
            Properties properties,
            VoxelShape northShape,
            VoxelShape eastShape,
            VoxelShape southShape,
            VoxelShape westShape,
            VoxelShape northPressedShape,
            VoxelShape eastPressedShape,
            VoxelShape southPressedShape,
            VoxelShape westPressedShape,
            int pressTicks,
            PropRenderLayer propRenderLayer
    ) {
        super(
                properties,
                northShape, eastShape, southShape, westShape,
                northPressedShape, eastPressedShape, southPressedShape, westPressedShape
        );
        this.pressTicks = pressTicks;
        this.propRenderLayer = propRenderLayer;
    }

    public PropRenderLayer getPropRenderLayer() {
        return this.propRenderLayer;
    }

    @Override
    public int getPressTicks() {
        return this.pressTicks;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        return Block.canSupportCenter(level, below, Direction.UP);
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        return state != null && state.canSurvive(context.getLevel(), context.getClickedPos()) ? state : null;
    }

    @Override
    public void powerOn(BlockState state, Level level, BlockPos pos) {
        super.powerOn(state, level, pos);
        if (level instanceof ServerLevel serverLevel) {
            this.spawnPressParticles(serverLevel, pos, state);
        }
    }

    @Override
    public void updateNeighbors(BlockState state, Level level, BlockPos pos) {
        super.updateNeighbors(state, level, pos);
        level.updateNeighborsAt(pos.below(), this);
    }

    @Override
    protected int getDirectSignal(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos, Direction direction) {
        if (state.getValue(PRESSED) && (direction == Direction.UP || state.getValue(FACING) == direction)) {
            return 15;
        }
        return 0;
    }

    protected void spawnPressParticles(ServerLevel level, BlockPos pos, BlockState state) {
    }

    @Override
    protected void playClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
        level.playSound(player, pos, this.getClickSound(pressed), SoundSource.BLOCKS, 0.35f, this.getClickSoundPitch(pressed));
        SoundEvent accent = this.getAccentSound(pressed);
        if (accent != null) {
            level.playSound(
                    player,
                    pos,
                    accent,
                    SoundSource.BLOCKS,
                    this.getAccentSoundVolume(pressed),
                    this.getAccentSoundPitch(pressed)
            );
        }
    }

    protected float getClickSoundPitch(boolean pressed) {
        return pressed ? 0.65f : 0.55f;
    }

    @Nullable
    protected SoundEvent getAccentSound(boolean pressed) {
        return null;
    }

    protected float getAccentSoundVolume(boolean pressed) {
        return 0.3f;
    }

    protected float getAccentSoundPitch(boolean pressed) {
        return pressed ? 1.15f : 0.9f;
    }

    @Override
    //? if >=1.21.4 {
    /*protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess scheduledTickAccess, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (direction == Direction.DOWN && !state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return state;
    }
    *///?} else {
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (direction == Direction.DOWN && !state.canSurvive(level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return state;
    }
    //?}
}
