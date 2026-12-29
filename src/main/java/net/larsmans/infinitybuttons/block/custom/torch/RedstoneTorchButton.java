package net.larsmans.infinitybuttons.block.custom.torch;

import com.mojang.serialization.MapCodec;

import net.larsmans.infinitybuttons.block.custom.AttachedButtonBlock;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackProvider;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.TorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.gameevent.GameEvent;
//? if >=1.21.4 {
/*import net.minecraft.world.level.redstone.ExperimentalRedstoneUtils;
import net.minecraft.world.level.redstone.Orientation;
*///?}
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public class RedstoneTorchButton extends TorchBlock implements MaterialFeedbackProvider, AttachedButtonBlock {
    @Override
    public MapCodec<? extends TorchBlock> codec() {
        return simpleCodec(p -> new RedstoneTorchButton(p, false));
    }
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public final boolean lever;
    @Nullable
    private final Supplier<Block> jadeBlockSupplier;
    @Nullable
    private volatile Block resolvedJadeBlock;

    public RedstoneTorchButton(Properties properties, boolean lever) {
        this(properties, lever, Blocks.REDSTONE_TORCH);
    }

    public RedstoneTorchButton(Properties properties, boolean lever, @Nullable Block jadeBlock) {
        this(properties, lever, () -> jadeBlock);
    }

    public RedstoneTorchButton(Properties properties, boolean lever, @Nullable Supplier<Block> jadeBlockSupplier) {
        super(ParticleTypes.FLAME, properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(LIT, false));
        this.lever = lever;
        this.jadeBlockSupplier = jadeBlockSupplier;
    }

    @Nullable
    public Block getJadeBlock() {
        Block cached = this.resolvedJadeBlock;
        if (cached != null) {
            return cached;
        }
        if (this.jadeBlockSupplier == null) {
            return null;
        }
        Block resolved = this.jadeBlockSupplier.get();
        if (resolved != null && resolved != Blocks.AIR) {
            this.resolvedJadeBlock = resolved;
            return resolved;
        }
        return null;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (this.lever) {
            if (state.getValue(LIT)) {
                this.powerOff(state, level, pos);
                this.playPrimaryClickSound(player, level, pos, false);
                ButtonFeedbackHelper.dispatchInteractionParticles(level, pos, state.setValue(LIT, false), this, this.getMaterialFeedbackType(), false, true);
                level.gameEvent(player, GameEvent.BLOCK_DEACTIVATE, pos);
            } else {
                this.powerOn(state, level, pos);
                this.playPrimaryClickSound(player, level, pos, true);
                ButtonFeedbackHelper.dispatchInteractionParticles(level, pos, state.setValue(LIT, true), this, this.getMaterialFeedbackType(), true, true);
                level.gameEvent(player, GameEvent.BLOCK_ACTIVATE, pos);
            }
            //? if >=1.21.4 {
            /*return InteractionResult.SUCCESS;
            *///?} else {
            return InteractionResult.sidedSuccess(level.isClientSide);
            //?}
        }
        if (state.getValue(LIT)) {
            return InteractionResult.CONSUME;
        }
        this.powerOn(state, level, pos);
        this.playPrimaryClickSound(player, level, pos, true);
        ButtonFeedbackHelper.dispatchInteractionParticles(level, pos, state.setValue(LIT, true), this, this.getMaterialFeedbackType(), true, true);
        level.gameEvent(player, GameEvent.BLOCK_ACTIVATE, pos);
        //? if >=1.21.4 {
        /*return InteractionResult.SUCCESS;
        *///?} else {
        return InteractionResult.sidedSuccess(level.isClientSide);
        //?}
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(LIT)) {
            level.setBlock(pos, state.setValue(LIT, false), Block.UPDATE_ALL);
            this.updateNeighbors(state, level, pos);
            this.playClickSound(null, level, pos, false);
            ButtonFeedbackHelper.dispatchInteractionParticles(level, pos, state, this, this.getMaterialFeedbackType(), false, false);
            level.gameEvent(null, GameEvent.BLOCK_DEACTIVATE, pos);
        }
    }

    public void powerOn(BlockState state, Level level, BlockPos pos) {
        level.setBlock(pos, state.setValue(LIT, true), Block.UPDATE_ALL);
        this.updateNeighbors(state, level, pos);
        if (!this.lever) {
            level.scheduleTick(pos, this, 60);
        }
    }

    public void powerOff(BlockState state, Level level, BlockPos pos) {
        level.setBlock(pos, state.setValue(LIT, false), Block.UPDATE_ALL);
        this.updateNeighbors(state, level, pos);
    }

    protected void playPrimaryClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean powered) {
        ButtonFeedbackHelper.playPrimaryClickSound(
                player,
                level,
                pos,
                this.getMaterialFeedbackType().profile(),
                this.getClickSound(powered),
                ButtonFeedbackHelper.DEFAULT_CLICK_VOLUME,
                powered ? ButtonFeedbackHelper.PRESS_BASE_PITCH : ButtonFeedbackHelper.RELEASE_BASE_PITCH,
                powered
        );
    }

    protected void playClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean powered) {
        ButtonFeedbackHelper.playClickSound(player, level, pos, this.getMaterialFeedbackType(), this.getClickSound(powered), powered);
    }

    protected SoundEvent getClickSound(boolean powered) {
        return powered ? SoundEvents.WOODEN_BUTTON_CLICK_ON : SoundEvents.WOODEN_BUTTON_CLICK_OFF;
    }

    @Override
    public MaterialFeedbackType getMaterialFeedbackType() {
        return MaterialFeedbackType.REDSTONE;
    }

    @Override
    public Vec3 resolveParticleAnchor(Level level, BlockPos pos, BlockState state) {
        return new Vec3(pos.getX() + 0.5d, pos.getY() + 0.72d, pos.getZ() + 0.5d);
    }

    @Override
    protected boolean triggerEvent(BlockState state, Level level, BlockPos pos, int id, int param) {
        if (ButtonFeedbackHelper.handleBlockEvent(state, level, pos, this.getMaterialFeedbackType(), id)) {
            return true;
        }
        return super.triggerEvent(state, level, pos, id, param);
    }

    public void updateNeighbors(BlockState state, Level level, BlockPos pos) {
        //? if >=1.21.4 {
        /*Orientation orientation = this.getNeighborUpdateOrientation(level, state);
        level.updateNeighborsAt(pos, this, orientation);
        level.updateNeighborsAt(pos.above(), this, orientation);
        *///?} else {
        level.updateNeighborsAt(pos, this);
        level.updateNeighborsAt(pos.above(), this);
        //?}
    }

    //? if >=1.21.4 {
    /*@Nullable
    protected Orientation getNeighborUpdateOrientation(Level level, BlockState state) {
        return ExperimentalRedstoneUtils.initialOrientation(level, null, Direction.UP);
    }
    *///?}

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        for (Direction direction : Direction.values()) {
            level.updateNeighborsAt(pos.relative(direction), this);
        }
    }

    //? if >=1.21.5 {
    /*@Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        for (Direction direction : Direction.values()) {
            level.updateNeighborsAt(pos.relative(direction), this);
        }
    }
    *///?} else {
    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        for (Direction direction : Direction.values()) {
            level.updateNeighborsAt(pos.relative(direction), this);
        }
    }
    //?}

    @Override
    protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        if (direction == Direction.DOWN) {
            return state.getSignal(level, pos, direction);
        }
        return 0;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        if (state.getValue(LIT) && Direction.UP != direction) {
            return 15;
        }
        return 0;
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (state.getValue(LIT)) {
            double d = (double) pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.2;
            double e = (double) pos.getY() + 0.7 + (random.nextDouble() - 0.5) * 0.2;
            double f = (double) pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.2;
            SableCompat.addParticle(level, DustParticleOptions.REDSTONE, d, e, f, 0.0, 0.0, 0.0);
        }
    }

    @Override
    public Direction getAttachmentDirection(BlockState state) {
        return Direction.DOWN;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }
}
