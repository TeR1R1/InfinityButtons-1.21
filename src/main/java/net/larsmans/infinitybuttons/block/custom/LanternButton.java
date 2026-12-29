package net.larsmans.infinitybuttons.block.custom;

import com.mojang.serialization.MapCodec;

import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackProvider;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.larsmans.infinitybuttons.client.ClientTooltipHelper;
import net.larsmans.infinitybuttons.platform.IBServices;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
//? if >=1.21.4 {
/*import net.minecraft.world.level.ScheduledTickAccess;
*///?}
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.function.Supplier;

import static net.larsmans.infinitybuttons.InfinityButtonsUtil.checkChains;
import static net.minecraft.world.level.block.LanternBlock.WATERLOGGED;

public class LanternButton extends Block implements SimpleWaterloggedBlock, HoverTextBlock, MaterialFeedbackProvider, AttachedButtonBlock {
    @Override
    public MapCodec<? extends Block> codec() {
        return simpleCodec(p -> new LanternButton(p, false));
    }
    public static final BooleanProperty PRESSED = BooleanProperty.create("pressed");
    private static final VoxelShape HANGING_SHAPE = Shapes.or(Block.box(5.0, 1.0, 5.0, 11.0, 8.0, 11.0), Block.box(6.0, 8.0, 6.0, 10.0, 10.0, 10.0));
    public static final VoxelShape SHAPE_PRESSED = HANGING_SHAPE.move(0, -1.0 / 16.0, 0);
    private final boolean isLever;
    public final Block jadeBlock;
    @Nullable
    private final Supplier<Block> jadeBlockSupplier;
    @Nullable
    private volatile Block resolvedJadeBlock;

    public LanternButton(Properties properties, boolean isLever) {
        this(properties, isLever, Blocks.LANTERN);
    }

    public LanternButton(Properties properties, boolean isLever, Block jadeBlock) {
        super(properties);
        this.isLever = isLever;
        this.jadeBlock = jadeBlock;
        this.jadeBlockSupplier = null;
        this.resolvedJadeBlock = jadeBlock;
        this.registerDefaultState(this.stateDefinition.any().setValue(WATERLOGGED, false).setValue(PRESSED, false));
    }

    protected LanternButton(
            Properties properties,
            boolean isLever,
            @Nullable Block fallbackJadeBlock,
            @Nullable Supplier<Block> jadeBlockSupplier
    ) {
        super(properties);
        this.isLever = isLever;
        this.jadeBlock = fallbackJadeBlock;
        this.jadeBlockSupplier = jadeBlockSupplier;
        this.registerDefaultState(this.stateDefinition.any().setValue(WATERLOGGED, false).setValue(PRESSED, false));
    }

    @Nullable
    public Block getJadeBlock() {
        Block cached = this.resolvedJadeBlock;
        if (cached != null) {
            return cached;
        }
        if (this.jadeBlockSupplier == null) {
            return this.jadeBlock;
        }
        Block resolved = this.jadeBlockSupplier.get();
        if (resolved != null && resolved != Blocks.AIR) {
            this.resolvedJadeBlock = resolved;
            return resolved;
        }
        return null;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(PRESSED) ? SHAPE_PRESSED : HANGING_SHAPE;
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        FluidState fluid = context.getLevel().getFluidState(context.getClickedPos());
        for (Direction direction : context.getNearestLookingDirections()) {
            if (direction != Direction.UP) {
                continue;
            }
            return this.defaultBlockState().setValue(WATERLOGGED, fluid.getType() == Fluids.WATER);
        }
        return null;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(WATERLOGGED, PRESSED);
    }

    protected int getPressTicks() {
        return 30;
    }

    @Override
    //? if >=1.21.4 {
    /*protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess scheduledTickAccess, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (state.getValue(WATERLOGGED)) {
            scheduledTickAccess.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return direction == Direction.UP && !state.canSurvive(level, pos) ? Blocks.AIR.defaultBlockState() : super.updateShape(state, level, scheduledTickAccess, pos, direction, neighborPos, neighborState, random);
    }
    *///?} else {
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (state.getValue(WATERLOGGED)) {
            level.scheduleTick(pos, Fluids.WATER, Fluids.WATER.getTickDelay(level));
        }
        return direction == Direction.UP && !state.canSurvive(level, pos) ? Blocks.AIR.defaultBlockState() : super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }
    //?}

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (isLever) {
            if (state.getValue(PRESSED)) {
                this.powerOff(state, level, pos);
                this.playPrimaryClickSound(player, level, pos, false);
                BlockState updatedState = state.setValue(PRESSED, false);
                ButtonFeedbackHelper.dispatchInteractionParticles(level, pos, updatedState, this, this.getMaterialFeedbackType(), false, true);
                level.gameEvent(player, GameEvent.BLOCK_DEACTIVATE, pos);
            } else {
                this.powerOn(state, level, pos);
                this.playPrimaryClickSound(player, level, pos, true);
                BlockState updatedState = state.setValue(PRESSED, true);
                ButtonFeedbackHelper.dispatchInteractionParticles(level, pos, updatedState, this, this.getMaterialFeedbackType(), true, true);
                level.gameEvent(player, GameEvent.BLOCK_ACTIVATE, pos);
            }
        } else {
            if (state.getValue(PRESSED)) {
                return InteractionResult.CONSUME;
            }
            this.powerOn(state, level, pos);
            level.scheduleTick(pos, this, this.getPressTicks());
            this.playPrimaryClickSound(player, level, pos, true);
            BlockState updatedState = state.setValue(PRESSED, true);
            ButtonFeedbackHelper.dispatchInteractionParticles(level, pos, updatedState, this, this.getMaterialFeedbackType(), true, true);
            level.gameEvent(player, GameEvent.BLOCK_ACTIVATE, pos);
        }
        //? if >=1.21.4 {
        /*return InteractionResult.SUCCESS;
        *///?} else {
        return InteractionResult.sidedSuccess(level.isClientSide);
        //?}
    }

    public void powerOn(BlockState state, Level level, BlockPos pos) {
        level.setBlock(pos, state.setValue(PRESSED, true), Block.UPDATE_ALL);
        this.updateNeighbors(level, pos);
    }

    public void powerOff(BlockState state, Level level, BlockPos pos) {
        level.setBlock(pos, state.setValue(PRESSED, false), Block.UPDATE_ALL);
        this.updateNeighbors(level, pos);
    }

    protected void playPrimaryClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
        ButtonFeedbackHelper.playPrimaryClickSound(
                player,
                level,
                pos,
                this.getMaterialFeedbackType().profile(),
                this.getClickSound(pressed),
                ButtonFeedbackHelper.DEFAULT_CLICK_VOLUME,
                pressed ? ButtonFeedbackHelper.PRESS_BASE_PITCH : ButtonFeedbackHelper.RELEASE_BASE_PITCH,
                pressed
        );
    }

    protected void playClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
        ButtonFeedbackHelper.playClickSound(player, level, pos, this.getMaterialFeedbackType(), this.getClickSound(pressed), pressed);
        this.playLanternResonanceSound(level, pos, pressed);
    }

    private void playLanternResonanceSound(LevelAccessor level, BlockPos pos, boolean pressed) {
        ButtonFeedbackHelper.playLocalEnhancedSound(
                level,
                pos,
                SoundEvents.LANTERN_HIT,
                0.16f,
                pressed ? 1.05f : 0.90f,
                this.getMaterialFeedbackType().profile().pitchJitter()
        );
    }

    protected SoundEvent getClickSound(boolean pressed) {
        return pressed ? SoundEvents.STONE_BUTTON_CLICK_ON : SoundEvents.STONE_BUTTON_CLICK_OFF;
    }

    @Override
    public MaterialFeedbackType getMaterialFeedbackType() {
        return MaterialFeedbackType.METAL;
    }

    public boolean isSoulLantern() {
        return this.jadeBlock == Blocks.SOUL_LANTERN;
    }

    @Override
    public ParticleOptions resolveInteractionParticle(BlockState state, boolean pressed) {
        if (this.isSoulLantern()) {
            return ParticleTypes.SOUL_FIRE_FLAME;
        }
        return pressed ? ParticleTypes.FLAME : ParticleTypes.SMALL_FLAME;
    }

    @Override
    public Vec3 resolveParticleAnchor(Level level, BlockPos pos, BlockState state) {
        double yOffset = state.getValue(PRESSED) ? 0.28d : 0.34d;
        return new Vec3(pos.getX() + 0.5d, pos.getY() + yOffset, pos.getZ() + 0.5d);
    }

    @Override
    protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int param) {
        if (ButtonFeedbackHelper.handleBlockEvent(state, level, pos, this.getMaterialFeedbackType(), id)) {
            if (level.isClientSide) {
                this.playLanternResonanceSound(level, pos, id == ButtonFeedbackHelper.BLOCK_EVENT_PRESS);
            }
            return true;
        }
        return super.triggerEvent(state, level, pos, id, param);
    }

    //? if >=1.21.5 {
    /*@Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        if (!movedByPiston && state.getValue(PRESSED)) {
            this.updateNeighbors(level, pos);
        }
    }
    *///?} else {
    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (movedByPiston || state.is(newState.getBlock())) {
            return;
        }
        if (state.getValue(PRESSED)) {
            this.updateNeighbors(level, pos);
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
        return state.getValue(PRESSED) && direction == Direction.DOWN ? 15 : 0;
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!state.getValue(PRESSED)) {
            return;
        }
        BlockState updatedState = state.setValue(PRESSED, false);
        level.setBlock(pos, updatedState, Block.UPDATE_ALL);
        this.updateNeighbors(level, pos);
        this.playClickSound(null, level, pos, false);
        ButtonFeedbackHelper.dispatchInteractionParticles(level, pos, updatedState, this, this.getMaterialFeedbackType(), false, false);
        level.gameEvent(null, GameEvent.BLOCK_DEACTIVATE, pos);
    }

    public void updateNeighbors(Level level, BlockPos pos) {
        int distance = checkChains(level, pos);
        level.updateNeighborsAt(pos, this);
        level.updateNeighborsAt(pos.above(distance), this);
        level.updateNeighborsAt(pos.above(distance + 1), this);
    }

    @Override
    public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        if (IBServices.PLATFORM.isClient()) {
            ClientTooltipHelper.tooltip(tooltip, "lantern_button");
        }
    }

    @Override
    protected boolean isPathfindable(BlockState state, PathComputationType type) {
        return false;
    }

    @Override
    protected FluidState getFluidState(BlockState state) {
        return state.getValue(WATERLOGGED) ? Fluids.WATER.getSource(false) : super.getFluidState(state);
    }

    @Override
    public Direction getAttachmentDirection(BlockState state) {
        return Direction.UP;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return Block.canSupportCenter(level, pos.relative(Direction.UP), Direction.DOWN);
    }
}
