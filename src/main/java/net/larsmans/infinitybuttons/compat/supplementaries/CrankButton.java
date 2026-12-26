package net.larsmans.infinitybuttons.compat.supplementaries;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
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
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * Wall-mounted Supplementaries crank mechanism button.
 * Activating rotates the wooden crank handle 90 degrees, emits redstone mechanical sparks,
 * plays Supplementaries' crank sound (with vanilla fallback), and pulses redstone for 25 ticks.
 */
public class CrankButton extends SupplementariesMechanismButton {

    public static final String SOUND_CRANK = "block.crank";

    private static final VoxelShape NORTH_SHAPE = Shapes.or(
            Block.box(2, 2, 14, 14, 14, 16),
            Block.box(7, 5, 10, 9, 16, 14)
    );
    private static final VoxelShape EAST_SHAPE = Shapes.or(
            Block.box(0, 2, 2, 2, 14, 14),
            Block.box(2, 5, 7, 6, 16, 9)
    );
    private static final VoxelShape SOUTH_SHAPE = Shapes.or(
            Block.box(2, 2, 0, 14, 14, 2),
            Block.box(7, 5, 2, 9, 16, 6)
    );
    private static final VoxelShape WEST_SHAPE = Shapes.or(
            Block.box(14, 2, 2, 16, 14, 14),
            Block.box(10, 5, 7, 14, 16, 9)
    );

    private static final VoxelShape NORTH_PRESSED_SHAPE = Shapes.or(
            Block.box(2, 2, 14, 14, 14, 16),
            Block.box(0, 7, 10, 11, 9, 14)
    );
    private static final VoxelShape EAST_PRESSED_SHAPE = Shapes.or(
            Block.box(0, 2, 2, 2, 14, 14),
            Block.box(2, 7, 0, 6, 9, 11)
    );
    private static final VoxelShape SOUTH_PRESSED_SHAPE = Shapes.or(
            Block.box(2, 2, 0, 14, 14, 2),
            Block.box(5, 7, 2, 16, 9, 6)
    );
    private static final VoxelShape WEST_PRESSED_SHAPE = Shapes.or(
            Block.box(14, 2, 2, 16, 14, 14),
            Block.box(10, 7, 5, 14, 9, 16)
    );

    public CrankButton(Properties properties) {
        this(properties, SupplementariesBlocks.FACTORY.lazyModBlock("crank"));
    }

    public CrankButton(Properties properties, Supplier<Block> disguiseBlock) {
        super(
                properties,
                disguiseBlock,
                "crank_button",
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
        return simpleCodec(CrankButton::new);
    }

    @Override
    public int getPressTicks() {
        return 25;
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        return resolveSupplementariesSound(
                SOUND_CRANK,
                pressed ? SoundEvents.STONE_BUTTON_CLICK_ON : SoundEvents.STONE_BUTTON_CLICK_OFF
        );
    }

    @Override
    protected float getSoundPitch(boolean pressed) {
        return pressed ? 1.05f : 0.8f;
    }

    @Override
    protected void spawnActivationParticles(ServerLevel level, BlockPos pos, BlockState state) {
        Direction facing = state.getValue(FACING);
        double hubX = pos.getX() + 0.5 - facing.getStepX() * 0.25;
        double hubY = pos.getY() + 0.5;
        double hubZ = pos.getZ() + 0.5 - facing.getStepZ() * 0.25;
        level.sendParticles(DustParticleOptions.REDSTONE, hubX, hubY, hubZ, 8, 0.16, 0.16, 0.16, 0.01);
    }

    @Override
    protected void spawnActiveAmbientParticles(Level level, BlockPos pos, BlockState state, RandomSource random) {
        if (random.nextInt(3) == 0) {
            Direction facing = state.getValue(FACING);
            double hubX = pos.getX() + 0.5 - facing.getStepX() * 0.25 + (random.nextDouble() - 0.5) * 0.2;
            double hubY = pos.getY() + 0.5 + (random.nextDouble() - 0.5) * 0.2;
            double hubZ = pos.getZ() + 0.5 - facing.getStepZ() * 0.25 + (random.nextDouble() - 0.5) * 0.2;
            level.addParticle(DustParticleOptions.REDSTONE, hubX, hubY, hubZ, 0.0, 0.0, 0.0);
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
