package net.larsmans.infinitybuttons.block.custom.torch;

import com.mojang.serialization.MapCodec;

import net.larsmans.infinitybuttons.block.custom.AttachedButtonBlock;
import net.larsmans.infinitybuttons.block.custom.button.AbstractHorizontalButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
//? if <1.21.4 {
import net.minecraft.world.level.LevelAccessor;
//?}
import net.minecraft.world.level.LevelReader;
//? if >=1.21.4 {
/*import net.minecraft.world.level.ScheduledTickAccess;
*///?}
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public class TorchButton extends AbstractHorizontalButton implements AttachedButtonBlock {
    @Override
    public MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(p -> new TorchButton(p, ParticleTypes.FLAME, false));
    }
    protected static final VoxelShape BOUNDING_SHAPE = Block.box(6.0, 0.0, 6.0, 10.0, 10.0, 10.0);
    protected final ParticleOptions particle;
    public final boolean lever;
    @Nullable
    private final Supplier<Block> jadeBlockSupplier;
    @Nullable
    private volatile Block resolvedJadeBlock;

    public TorchButton(Properties properties, ParticleOptions particle, boolean lever) {
        this(properties, particle, lever, particle == ParticleTypes.SOUL_FIRE_FLAME ? Blocks.SOUL_TORCH : Blocks.TORCH);
    }

    public TorchButton(Properties properties, ParticleOptions particle, boolean lever, @Nullable Block jadeBlock) {
        this(properties, particle, lever, () -> jadeBlock);
    }

    public TorchButton(Properties properties, ParticleOptions particle, boolean lever, @Nullable Supplier<Block> jadeBlockSupplier) {
        super(properties, BOUNDING_SHAPE, BOUNDING_SHAPE, BOUNDING_SHAPE, BOUNDING_SHAPE, BOUNDING_SHAPE, BOUNDING_SHAPE, BOUNDING_SHAPE, BOUNDING_SHAPE);
        this.particle = particle;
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
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (this.lever) {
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
            //? if >=1.21.4 {
            /*return InteractionResult.SUCCESS;
            *///?} else {
            return InteractionResult.sidedSuccess(level.isClientSide);
            //?}
        }
        return super.useWithoutItem(state, level, pos, player, hitResult);
    }

    @Override
    public void powerOn(BlockState state, Level level, BlockPos pos) {
        level.setBlock(pos, state.setValue(PRESSED, true), Block.UPDATE_ALL);
        this.updateNeighbors(state, level, pos);
        if (!this.lever) {
            level.scheduleTick(pos, this, this.getPressTicks());
        }
    }

    public void powerOff(BlockState state, Level level, BlockPos pos) {
        level.setBlock(pos, state.setValue(PRESSED, false), Block.UPDATE_ALL);
        this.updateNeighbors(state, level, pos);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return BOUNDING_SHAPE;
    }

    @Override
    //? if >=1.21.4 {
    /*protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess scheduledTickAccess, BlockPos pos, Direction direction, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        if (direction == Direction.DOWN && !this.canSurvive(state, level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return state;
    }
    *///?} else {
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (direction == Direction.DOWN && !this.canSurvive(state, level, pos)) {
            return Blocks.AIR.defaultBlockState();
        }
        return state;
    }
    //?}

    @Override
    public Direction getAttachmentDirection(BlockState state) {
        return Direction.DOWN;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return canSupportCenter(level, pos.below(), Direction.UP);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        Direction direction = state.getValue(FACING);
        if (state.getValue(PRESSED)) {
            double d = pos.getX() + 0.5;
            double e = pos.getY() + 0.63;
            double f = pos.getZ() + 0.5;
            Direction opposite = direction.getOpposite();
            SableCompat.addParticle(level, ParticleTypes.SMOKE, d + 0.23 * opposite.getStepX(), e, f + 0.23 * opposite.getStepZ(), 0.0, 0.0, 0.0);
            SableCompat.addParticle(level, this.particle, d + 0.23 * opposite.getStepX(), e, f + 0.23 * opposite.getStepZ(), 0.0, 0.0, 0.0);
        } else {
            double d = pos.getX() + 0.5;
            double e = pos.getY() + 0.7;
            double f = pos.getZ() + 0.5;
            SableCompat.addParticle(level, ParticleTypes.SMOKE, d, e, f, 0.0, 0.0, 0.0);
            SableCompat.addParticle(level, this.particle, d, e, f, 0.0, 0.0, 0.0);
        }
    }

    @Override
    public int getPressTicks() {
        return 50;
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        return pressed ? SoundEvents.WOODEN_BUTTON_CLICK_ON : SoundEvents.WOODEN_BUTTON_CLICK_OFF;
    }

    @Override
    public MaterialFeedbackType getMaterialFeedbackType() {
        return MaterialFeedbackType.FLAME;
    }

    public boolean isSoulTorch() {
        if (this.particle == ParticleTypes.SOUL_FIRE_FLAME) {
            return true;
        }
        Block jade = this.getJadeBlock();
        return jade == Blocks.SOUL_TORCH || jade == Blocks.SOUL_WALL_TORCH;
    }

    @Override
    public ParticleOptions resolveInteractionParticle(BlockState state, boolean pressed) {
        if (this.isSoulTorch()) {
            return ParticleTypes.SOUL_FIRE_FLAME;
        }
        return pressed ? ParticleTypes.FLAME : ParticleTypes.SMALL_FLAME;
    }

    @Override
    public Vec3 resolveParticleAnchor(Level level, BlockPos pos, BlockState state) {
        if (state.getValue(PRESSED)) {
            Direction opposite = state.getValue(FACING).getOpposite();
            return new Vec3(
                    pos.getX() + 0.5d + 0.23d * opposite.getStepX(),
                    pos.getY() + 0.65d,
                    pos.getZ() + 0.5d + 0.23d * opposite.getStepZ()
            );
        }
        return new Vec3(pos.getX() + 0.5d, pos.getY() + 0.72d, pos.getZ() + 0.5d);
    }

    @Override
    protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(PRESSED) && Direction.DOWN.getOpposite() == direction ? 15 : 0;
    }

    @Override
    public void updateNeighbors(BlockState state, Level level, BlockPos pos) {
        level.updateNeighborsAt(pos, this);
        level.updateNeighborsAt(pos.relative(Direction.DOWN), this);
    }
}
