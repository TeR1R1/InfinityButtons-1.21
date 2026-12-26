package net.larsmans.infinitybuttons.compat.supplementaries;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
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
 * Floor-standing Supplementaries hourglass mechanism button.
 * Activating flips/settles the redstone hourglass so sand streams into the lower bulb,
 * emits shimmering redstone and golden particles, plays Supplementaries' turn/clock sounds
 * (with vanilla fallbacks), and outputs a 40-tick redstone timer pulse into the block below.
 */
public class HourglassButton extends SupplementariesMechanismButton {

    public static final String SOUND_TURN = "block.generic.turn";
    public static final String SOUND_TICK = "block.clock.tick_1";

    private static final VoxelShape IDLE_SHAPE = Block.box(4, 0, 4, 12, 16, 12);
    private static final VoxelShape PRESSED_SHAPE = Block.box(4, 0, 4, 12, 15, 12);

    public HourglassButton(Properties properties) {
        this(properties, SupplementariesBlocks.FACTORY.lazyModBlock("hourglass"));
    }

    public HourglassButton(Properties properties, Supplier<Block> disguiseBlock) {
        super(
                properties,
                disguiseBlock,
                "hourglass_button",
                IDLE_SHAPE,
                IDLE_SHAPE,
                IDLE_SHAPE,
                IDLE_SHAPE,
                PRESSED_SHAPE,
                PRESSED_SHAPE,
                PRESSED_SHAPE,
                PRESSED_SHAPE
        );
    }

    @Override
    public MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(HourglassButton::new);
    }

    @Override
    public int getPressTicks() {
        return 40;
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        if (pressed) {
            return resolveSupplementariesSound(SOUND_TURN, SoundEvents.SAND_FALL);
        }
        return resolveSupplementariesSound(SOUND_TICK, SoundEvents.STONE_BUTTON_CLICK_OFF);
    }

    @Override
    protected float getSoundPitch(boolean pressed) {
        return pressed ? 1.1f : 0.95f;
    }

    @Override
    protected void spawnActivationParticles(ServerLevel level, BlockPos pos, BlockState state) {
        double centerX = pos.getX() + 0.5;
        double centerY = pos.getY() + 0.5;
        double centerZ = pos.getZ() + 0.5;
        level.sendParticles(DustParticleOptions.REDSTONE, centerX, centerY, centerZ, 8, 0.14, 0.22, 0.14, 0.01);
        level.sendParticles(ParticleTypes.END_ROD, centerX, centerY + 0.15, centerZ, 3, 0.08, 0.12, 0.08, 0.01);
    }

    @Override
    protected void spawnActiveAmbientParticles(Level level, BlockPos pos, BlockState state, RandomSource random) {
        if (random.nextInt(2) == 0) {
            double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.12;
            double y = pos.getY() + 0.55 - random.nextDouble() * 0.25;
            double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.12;
            level.addParticle(DustParticleOptions.REDSTONE, x, y, z, 0.0, -0.02, 0.0);
        }
    }

    @Override
    protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(PRESSED) && direction == Direction.UP ? 15 : 0;
    }

    @Override
    public void updateNeighbors(BlockState state, Level level, BlockPos pos) {
        level.updateNeighborsAt(pos, this);
        level.updateNeighborsAt(pos.below(), this);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return Block.canSupportCenter(level, pos.below(), Direction.UP);
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
        return state.canSurvive(context.getLevel(), context.getClickedPos()) ? state : null;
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
