package net.larsmans.infinitybuttons.compat.supplementaries;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
//? if >=1.21.4 {
/*import net.minecraft.world.level.ScheduledTickAccess;
*///?} else {
import net.minecraft.world.level.LevelAccessor;
//?}
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * Wall-mounted Supplementaries faucet mechanism button.
 * Turning the cross-valve rotates the handle, emits water splash and drip particles from the spout,
 * plays Supplementaries' faucet turn sound (with vanilla fallback), and pulses redstone for 30 ticks.
 */
public class FaucetButton extends SupplementariesMechanismButton {

    public static final String SOUND_FAUCET_TURN = "block.faucet.turn";

    private static final VoxelShape NORTH_SHAPE = Block.box(5, 5, 5, 11, 14, 16);
    private static final VoxelShape EAST_SHAPE = Block.box(0, 5, 5, 11, 14, 11);
    private static final VoxelShape SOUTH_SHAPE = Block.box(5, 5, 0, 11, 14, 11);
    private static final VoxelShape WEST_SHAPE = Block.box(5, 5, 5, 16, 14, 11);

    private static final VoxelShape NORTH_PRESSED_SHAPE = Block.box(5, 5, 5, 11, 14.5, 16);
    private static final VoxelShape EAST_PRESSED_SHAPE = Block.box(0, 5, 5, 11, 14.5, 11);
    private static final VoxelShape SOUTH_PRESSED_SHAPE = Block.box(5, 5, 0, 11, 14.5, 11);
    private static final VoxelShape WEST_PRESSED_SHAPE = Block.box(5, 5, 5, 16, 14.5, 11);

    public FaucetButton(Properties properties) {
        this(properties, SupplementariesBlocks.FACTORY.lazyModBlock("faucet"));
    }

    public FaucetButton(Properties properties, Supplier<Block> disguiseBlock) {
        super(
                properties,
                disguiseBlock,
                "faucet_button",
                NORTH_SHAPE,
                EAST_SHAPE,
                SOUTH_SHAPE,
                WEST_SHAPE,
                NORTH_PRESSED_SHAPE,
                EAST_PRESSED_SHAPE,
                SOUTH_PRESSED_SHAPE,
                WEST_PRESSED_SHAPE
        );
    }

    @Override
    public MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(FaucetButton::new);
    }

    @Override
    public int getPressTicks() {
        return 30;
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        return resolveSupplementariesSound(SOUND_FAUCET_TURN, SoundEvents.LEVER_CLICK);
    }

    @Override
    protected float getSoundPitch(boolean pressed) {
        return pressed ? 1.05f : 0.85f;
    }

    @Override
    protected void spawnActivationParticles(ServerLevel level, BlockPos pos, BlockState state) {
        Direction facing = state.getValue(FACING);
        double spoutX = pos.getX() + 0.5 + facing.getStepX() * 0.0625;
        double spoutY = pos.getY() + 0.32;
        double spoutZ = pos.getZ() + 0.5 + facing.getStepZ() * 0.0625;
        level.sendParticles(ParticleTypes.SPLASH, spoutX, spoutY, spoutZ, 6, 0.08, 0.04, 0.08, 0.02);
        level.sendParticles(ParticleTypes.DRIPPING_WATER, spoutX, spoutY - 0.04, spoutZ, 3, 0.04, 0.02, 0.04, 0.0);
    }

    @Override
    protected void spawnActiveAmbientParticles(Level level, BlockPos pos, BlockState state, RandomSource random) {
        if (random.nextInt(2) == 0) {
            Direction facing = state.getValue(FACING);
            double spoutX = pos.getX() + 0.5 + facing.getStepX() * 0.0625 + (random.nextDouble() - 0.5) * 0.08;
            double spoutY = pos.getY() + 0.30;
            double spoutZ = pos.getZ() + 0.5 + facing.getStepZ() * 0.0625 + (random.nextDouble() - 0.5) * 0.08;
            level.addParticle(ParticleTypes.DRIPPING_WATER, spoutX, spoutY, spoutZ, 0.0, -0.02, 0.0);
        }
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
}
