package net.larsmans.infinitybuttons.compat.anotherfurniture;

import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.block.custom.AttachedButtonBlock;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
 * Floor-standing Another Furniture grandfather clock pendulum secret button.
 * Clicking the pendulum cabinet triggers a damped pendulum swing animation, emits gentle dust
 * and clockwork glint particles, plays subtle wooden latch and tick sounds, disguises as
 * {@code another_furniture:oak_grandfather_clock} in HUD inspection mods, and outputs a 40-tick
 * redstone pulse.
 */
public class GrandfatherClockButton extends AnotherFurnitureMechanismButton implements AttachedButtonBlock {

    public static final String SOUND_CLOCK_LATCH = "block.chair.tuck";
    public static final String SOUND_CLOCK_RELEASE = "block.chair.untuck";

    private static final VoxelShape IDLE_SHAPE = Block.box(2, 0, 2, 14, 16, 14);
    private static final VoxelShape PRESSED_SHAPE = Block.box(2, 0, 2, 14, 15.5, 14);

    public GrandfatherClockButton(Properties properties) {
        this(properties, AnotherFurnitureBlocks.FACTORY.lazyModBlock("oak_grandfather_clock"));
    }

    public GrandfatherClockButton(Properties properties, Supplier<Block> disguiseBlock) {
        super(
                properties,
                disguiseBlock,
                "grandfather_clock_button",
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
        return simpleCodec(GrandfatherClockButton::new);
    }

    @Override
    public int getPressTicks() {
        return 40;
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        if (pressed) {
            return resolveAnotherFurnitureSound(SOUND_CLOCK_LATCH, SoundEvents.WOODEN_BUTTON_CLICK_ON);
        }
        return resolveAnotherFurnitureSound(SOUND_CLOCK_RELEASE, SoundEvents.WOODEN_BUTTON_CLICK_OFF);
    }

    @Override
    public MaterialFeedbackType getMaterialFeedbackType() {
        return MaterialFeedbackType.WOOD;
    }

    @Override
    protected float getSoundPitch(boolean pressed) {
        return pressed ? 0.92f : 0.80f;
    }

    @Override
    protected void spawnActivationParticles(ServerLevel level, BlockPos pos, BlockState state) {
        double cx = pos.getX() + 0.5;
        double cy = pos.getY() + 0.45;
        double cz = pos.getZ() + 0.5;
        SableCompat.sendParticles(level, ParticleTypes.WHITE_ASH, cx, cy, cz, 5, 0.16, 0.20, 0.16, 0.01);
        SableCompat.sendParticles(level, ParticleTypes.END_ROD, cx, cy + 0.25, cz, 2, 0.08, 0.08, 0.08, 0.008);
    }

    @Override
    protected void onClientPressStart(Level level, BlockPos pos, BlockState state) {
        Direction facing = state.getValue(FACING);
        RandomSource random = level.getRandom();
        double cx = pos.getX() + 0.5 + facing.getStepX() * 0.25;
        double cy = pos.getY() + 0.42;
        double cz = pos.getZ() + 0.5 + facing.getStepZ() * 0.25;
        for (int i = 0; i < 4; i++) {
            SableCompat.addParticle(
                    level,
                    ParticleTypes.WHITE_ASH,
                    cx + (random.nextDouble() - 0.5) * 0.16,
                    cy + (random.nextDouble() - 0.5) * 0.16,
                    cz + (random.nextDouble() - 0.5) * 0.16,
                    facing.getStepX() * 0.01,
                    0.012,
                    facing.getStepZ() * 0.01
            );
        }
    }

    @Override
    protected void onClientActiveTick(Level level, BlockPos pos, BlockState state, int activeTick) {
        if (activeTick == 8 || activeTick == 20 || activeTick == 32) {
            float pitch = (activeTick == 20) ? 1.15f : 0.95f;
            playLocalLayeredSound(level, pos, SoundEvents.WOODEN_PRESSURE_PLATE_CLICK_ON, 0.22f, pitch);
        }
        if (activeTick % 10 == 0) {
            Direction facing = state.getValue(FACING);
            SableCompat.addParticle(
                    level,
                    ParticleTypes.WHITE_ASH,
                    pos.getX() + 0.5 + facing.getStepX() * 0.22,
                    pos.getY() + 0.35,
                    pos.getZ() + 0.5 + facing.getStepZ() * 0.22,
                    0.0,
                    -0.01,
                    0.0
            );
        }
    }

    @Override
    protected void onClientReleaseStart(Level level, BlockPos pos, BlockState state) {
        playLocalLayeredSound(level, pos, SoundEvents.WOODEN_PRESSURE_PLATE_CLICK_OFF, 0.20f, 0.85f);
    }

    @Override
    protected void spawnActiveAmbientParticles(Level level, BlockPos pos, BlockState state, RandomSource random) {
        if (random.nextInt(4) == 0) {
            double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.22;
            double y = pos.getY() + 0.35 + random.nextDouble() * 0.25;
            double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.22;
            SableCompat.addParticle(level, ParticleTypes.WHITE_ASH, x, y, z, 0.0, -0.01, 0.0);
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
    public Direction getAttachmentDirection(BlockState state) {
        return Direction.DOWN;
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
