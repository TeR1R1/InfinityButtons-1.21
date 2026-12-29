package net.larsmans.infinitybuttons.block.custom.button;

import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackProvider;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public abstract class AbstractHorizontalButton extends HorizontalDirectionalBlock implements MaterialFeedbackProvider {
    public static final BooleanProperty PRESSED = BooleanProperty.create("pressed");

    public final VoxelShape northShape;
    public final VoxelShape eastShape;
    public final VoxelShape southShape;
    public final VoxelShape westShape;
    public final VoxelShape northPressedShape;
    public final VoxelShape eastPressedShape;
    public final VoxelShape southPressedShape;
    public final VoxelShape westPressedShape;

    protected AbstractHorizontalButton(Properties properties, VoxelShape north, VoxelShape east, VoxelShape south, VoxelShape west,
                                       VoxelShape northPressed, VoxelShape eastPressed, VoxelShape southPressed, VoxelShape westPressed) {
        super(properties);
        northShape = north;
        eastShape = east;
        southShape = south;
        westShape = west;
        northPressedShape = northPressed;
        eastPressedShape = eastPressed;
        southPressedShape = southPressed;
        westPressedShape = westPressed;
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(PRESSED, false));
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        boolean pressed = state.getValue(PRESSED);
        return switch (state.getValue(FACING)) {
            case NORTH -> pressed ? northPressedShape : northShape;
            case EAST -> pressed ? eastPressedShape : eastShape;
            case SOUTH -> pressed ? southPressedShape : southShape;
            default -> pressed ? westPressedShape : westShape;
        };
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(PRESSED, FACING);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (state.getValue(PRESSED)) {
            return InteractionResult.CONSUME;
        }
        this.powerOn(state, level, pos);
        this.playPrimaryClickSound(player, level, pos, true);
        BlockState updatedState = state.setValue(PRESSED, true);
        ButtonFeedbackHelper.dispatchInteractionParticles(level, pos, updatedState, this, this.getFeedbackProfile(updatedState), true, true);
        level.gameEvent(player, GameEvent.BLOCK_ACTIVATE, pos);
        //? if >=1.21.4 {
        /*return InteractionResult.SUCCESS;
        *///?} else {
        return InteractionResult.sidedSuccess(level.isClientSide);
        //?}
    }

    public void powerOn(BlockState state, Level level, BlockPos pos) {
        level.setBlock(pos, state.setValue(PRESSED, true), Block.UPDATE_ALL);
        this.updateNeighbors(state, level, pos);
        level.scheduleTick(pos, this, this.getPressTicks());
    }

    public abstract int getPressTicks();

    protected float getClickVolume(BlockState state, boolean pressed) {
        return ButtonFeedbackHelper.DEFAULT_CLICK_VOLUME;
    }

    protected float getClickBasePitch(BlockState state, boolean pressed) {
        return pressed ? ButtonFeedbackHelper.PRESS_BASE_PITCH : ButtonFeedbackHelper.RELEASE_BASE_PITCH;
    }

    protected void spawnAdditionalInteractionParticles(Level level, BlockPos pos, BlockState state, boolean pressed) {
    }

    protected boolean shouldPlayDefaultSecondarySoundOnBlockEvent(BlockState state) {
        return true;
    }

    protected void playAdditionalClientEnhancedSounds(LevelAccessor level, BlockPos pos, BlockState state, boolean pressed) {
    }

    protected void playPrimaryClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
        BlockState state = level.getBlockState(pos);
        ButtonFeedbackHelper.playPrimaryClickSound(
                player,
                level,
                pos,
                this.getFeedbackProfile(state),
                this.getClickSound(pressed),
                this.getClickVolume(state, pressed),
                this.getClickBasePitch(state, pressed),
                pressed
        );
    }

    protected void playClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
        BlockState state = level.getBlockState(pos);
        ButtonFeedbackHelper.playClickSound(
                player,
                level,
                pos,
                this.getFeedbackProfile(state),
                this.getClickSound(pressed),
                this.getClickVolume(state, pressed),
                this.getClickBasePitch(state, pressed),
                pressed
        );
        if (ButtonFeedbackHelper.shouldPlayEnhancedSounds(level)) {
            this.playAdditionalClientEnhancedSounds(level, pos, state, pressed);
        }
    }

    protected abstract SoundEvent getClickSound(boolean pressed);

    @Override
    public abstract MaterialFeedbackType getMaterialFeedbackType();

    @Override
    protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int param) {
        boolean pressed = id == ButtonFeedbackHelper.BLOCK_EVENT_PRESS;
        if (ButtonFeedbackHelper.handleBlockEvent(
                state,
                level,
                pos,
                this.getFeedbackProfile(state),
                id,
                this.shouldPlayDefaultSecondarySoundOnBlockEvent(state),
                this.getClickBasePitch(state, pressed)
        )) {
            if (level.isClientSide) {
                this.spawnAdditionalInteractionParticles(level, pos, state, pressed);
                if (ButtonFeedbackHelper.shouldPlayEnhancedSounds(level)) {
                    this.playAdditionalClientEnhancedSounds(level, pos, state, pressed);
                }
            }
            return true;
        }
        return super.triggerEvent(state, level, pos, id, param);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        if (!level.isClientSide && movedByPiston && !oldState.is(this) && state.getValue(PRESSED)) {
            this.updateNeighbors(state, level, pos);
            int pressTicks = this.getPressTicks();
            if (pressTicks > 0) {
                level.scheduleTick(pos, this, pressTicks);
            }
        }
    }

    //? if >=1.21.5 {
    /*@Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        if (state.getValue(PRESSED)) {
            this.updateNeighbors(state, level, pos);
        }
    }
    *///?} else {
    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (state.is(newState.getBlock())) {
            return;
        }
        if (state.getValue(PRESSED)) {
            this.updateNeighbors(state, level, pos);
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
    //?}

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(PRESSED) ? 15 : 0;
    }

    @Override
    protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        if (state.getValue(PRESSED) && state.getValue(FACING) == direction) {
            return 15;
        }
        return 0;
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(PRESSED)) {
            BlockState updatedState = state.setValue(PRESSED, false);
            level.setBlock(pos, updatedState, Block.UPDATE_ALL);
            this.updateNeighbors(state, level, pos);
            this.playClickSound(null, level, pos, false);
            ButtonFeedbackHelper.dispatchInteractionParticles(level, pos, updatedState, this, this.getFeedbackProfile(updatedState), false, false);
            level.gameEvent(null, GameEvent.BLOCK_DEACTIVATE, pos);
        }
    }

    public void updateNeighbors(BlockState state, Level level, BlockPos pos) {
        level.updateNeighborsAt(pos, this);
        level.updateNeighborsAt(pos.relative(state.getValue(FACING).getOpposite()), this);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(BlockStateProperties.HORIZONTAL_FACING, context.getHorizontalDirection().getOpposite());
    }
}
