package net.larsmans.infinitybuttons.block.custom.torch;

import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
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
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WallTorchBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public class WallTorchButton extends TorchButton {
    public WallTorchButton(Properties properties, ParticleOptions particle, boolean lever) {
        this(properties, particle, lever, particle == ParticleTypes.SOUL_FIRE_FLAME ? Blocks.SOUL_WALL_TORCH : Blocks.WALL_TORCH);
    }

    public WallTorchButton(Properties properties, ParticleOptions particle, boolean lever, @Nullable Block jadeBlock) {
        super(properties, particle, lever, jadeBlock);
    }

    public WallTorchButton(Properties properties, ParticleOptions particle, boolean lever, @Nullable Supplier<Block> jadeBlockSupplier) {
        super(properties, particle, lever, jadeBlockSupplier);
    }

    //? if <1.21.4 {
    @Override
    public String getDescriptionId() {
        return this.asItem().getDescriptionId();
    }
    //?}

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return WallTorchBlock.getShape(state);
    }

    @Override
    public Direction getAttachmentDirection(BlockState state) {
        return state.getValue(FACING).getOpposite();
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Direction direction = state.getValue(FACING);
        BlockPos behind = pos.relative(direction.getOpposite());
        return level.getBlockState(behind).isFaceSturdy(level, behind, direction);
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = this.defaultBlockState();
        for (Direction direction : context.getNearestLookingDirections()) {
            if (!direction.getAxis().isHorizontal()) {
                continue;
            }
            state = state.setValue(FACING, direction.getOpposite());
            if (state.canSurvive(context.getLevel(), context.getClickedPos())) {
                return state;
            }
        }
        return null;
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
    public void updateNeighbors(BlockState state, Level level, BlockPos pos) {
        level.updateNeighborsAt(pos, this);
        level.updateNeighborsAt(pos.relative(state.getValue(FACING).getOpposite()), this);
    }

    @Override
    protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(PRESSED) && state.getValue(FACING) == direction ? 15 : 0;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        Direction direction = state.getValue(FACING);
        if (state.getValue(PRESSED)) {
            double d = pos.getX() + 0.5;
            double e = pos.getY() + 0.6;
            double f = pos.getZ() + 0.5;
            Direction opposite = direction.getOpposite();
            SableCompat.addParticle(level, ParticleTypes.SMOKE, d + 0.05 * opposite.getStepX(), e + 0.15, f + 0.05 * opposite.getStepZ(), 0.0, 0.0, 0.0);
            SableCompat.addParticle(level, this.particle, d + 0.05 * opposite.getStepX(), e + 0.15, f + 0.05 * opposite.getStepZ(), 0.0, 0.0, 0.0);
        } else {
            double d = pos.getX() + 0.5;
            double e = pos.getY() + 0.7;
            double f = pos.getZ() + 0.5;
            Direction opposite = direction.getOpposite();
            SableCompat.addParticle(level, ParticleTypes.SMOKE, d + 0.27 * opposite.getStepX(), e + 0.22, f + 0.27 * opposite.getStepZ(), 0.0, 0.0, 0.0);
            SableCompat.addParticle(level, this.particle, d + 0.27 * opposite.getStepX(), e + 0.22, f + 0.27 * opposite.getStepZ(), 0.0, 0.0, 0.0);
        }
    }

    @Override
    public Vec3 resolveParticleAnchor(Level level, BlockPos pos, BlockState state) {
        Direction opposite = state.getValue(FACING).getOpposite();
        if (state.getValue(PRESSED)) {
            return new Vec3(
                    pos.getX() + 0.5d + 0.05d * opposite.getStepX(),
                    pos.getY() + 0.75d,
                    pos.getZ() + 0.5d + 0.05d * opposite.getStepZ()
            );
        }
        return new Vec3(
                pos.getX() + 0.5d + 0.27d * opposite.getStepX(),
                pos.getY() + 0.92d,
                pos.getZ() + 0.5d + 0.27d * opposite.getStepZ()
        );
    }
}
