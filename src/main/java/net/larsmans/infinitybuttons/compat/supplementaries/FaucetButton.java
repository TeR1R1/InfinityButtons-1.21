package net.larsmans.infinitybuttons.compat.supplementaries;

import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.block.custom.AttachedButtonBlock;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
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
public class FaucetButton extends SupplementariesMechanismButton implements AttachedButtonBlock {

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
    public MaterialFeedbackType getMaterialFeedbackType() {
        return MaterialFeedbackType.WATER;
    }

    @Override
    protected float getSoundPitch(boolean pressed) {
        return pressed ? 1.08f : 0.82f;
    }

    @Override
    protected void onClientPressStart(Level level, BlockPos pos, BlockState state) {
        if (!ButtonFeedbackHelper.areInteractionParticlesEnabled()) {
            return;
        }
        int count = ButtonFeedbackHelper.resolveScaledParticleCount(6);
        if (count <= 0) {
            return;
        }
        Direction facing = state.getValue(FACING);
        RandomSource random = level.getRandom();
        double spoutX = pos.getX() + 0.5 + facing.getStepX() * 0.0625;
        double spoutY = pos.getY() + 0.31;
        double spoutZ = pos.getZ() + 0.5 + facing.getStepZ() * 0.0625;
        for (int i = 0; i < count; i++) {
            double angle = (Math.PI * 2.0 * i) / count + random.nextDouble() * 0.4;
            double speed = 0.03 + random.nextDouble() * 0.035;
            SableCompat.addParticle(
                    level,
                    ParticleTypes.SPLASH,
                    spoutX,
                    spoutY,
                    spoutZ,
                    Math.cos(angle) * speed + facing.getStepX() * 0.02,
                    -0.05 - random.nextDouble() * 0.04,
                    Math.sin(angle) * speed + facing.getStepZ() * 0.02
            );
        }
    }

    @Override
    protected void onClientActiveTick(Level level, BlockPos pos, BlockState state, int activeTick) {
        Direction facing = state.getValue(FACING);
        RandomSource random = level.getRandom();
        double spoutX = pos.getX() + 0.5 + facing.getStepX() * 0.0625;
        double spoutY = pos.getY() + 0.30;
        double spoutZ = pos.getZ() + 0.5 + facing.getStepZ() * 0.0625;
        boolean spawnParticles = ButtonFeedbackHelper.areInteractionParticlesEnabled()
                && ButtonFeedbackHelper.resolveScaledParticleCount(1) > 0;

        if (activeTick == 3) {
            playLocalLayeredSound(level, pos, SoundEvents.POINTED_DRIPSTONE_DRIP_WATER, 0.32f, 1.35f);
            if (spawnParticles) {
                SableCompat.addParticle(
                        level,
                        ParticleTypes.CLOUD,
                        spoutX,
                        spoutY - 0.02,
                        spoutZ,
                        facing.getStepX() * 0.015,
                        -0.015,
                        facing.getStepZ() * 0.015
                );
            }
        }
        if (spawnParticles && activeTick % 2 == 0) {
            double spreadX = (random.nextDouble() - 0.5) * 0.06;
            double spreadZ = (random.nextDouble() - 0.5) * 0.06;
            SableCompat.addParticle(
                    level,
                    ParticleTypes.FALLING_WATER,
                    spoutX + spreadX,
                    spoutY - 0.02,
                    spoutZ + spreadZ,
                    spreadX * 0.4,
                    -0.06,
                    spreadZ * 0.4
            );
        }
        if (spawnParticles && activeTick % 5 == 0) {
            SableCompat.addParticle(
                    level,
                    ParticleTypes.SPLASH,
                    spoutX + (random.nextDouble() - 0.5) * 0.08,
                    spoutY - 0.14,
                    spoutZ + (random.nextDouble() - 0.5) * 0.08,
                    (random.nextDouble() - 0.5) * 0.03,
                    0.02,
                    (random.nextDouble() - 0.5) * 0.03
            );
        }
    }

    @Override
    protected void onClientReleaseStart(Level level, BlockPos pos, BlockState state) {
        playLocalLayeredSound(level, pos, SoundEvents.BUBBLE_COLUMN_BUBBLE_POP, 0.25f, 1.45f);
        if (!ButtonFeedbackHelper.areInteractionParticlesEnabled()) {
            return;
        }
        int drops = ButtonFeedbackHelper.resolveScaledParticleCount(2);
        if (drops <= 0) {
            return;
        }
        Direction facing = state.getValue(FACING);
        double spoutX = pos.getX() + 0.5 + facing.getStepX() * 0.0625;
        double spoutY = pos.getY() + 0.29;
        double spoutZ = pos.getZ() + 0.5 + facing.getStepZ() * 0.0625;
        for (int i = 0; i < drops; i++) {
            SableCompat.addParticle(level, ParticleTypes.DRIPPING_WATER, spoutX, spoutY - i * 0.03, spoutZ, 0.0, -0.04 - i * 0.02, 0.0);
        }
    }

    @Override
    protected void spawnActiveAmbientParticles(Level level, BlockPos pos, BlockState state, RandomSource random) {
        if (random.nextInt(3) == 0) {
            Direction facing = state.getValue(FACING);
            double spoutX = pos.getX() + 0.5 + facing.getStepX() * 0.0625 + (random.nextDouble() - 0.5) * 0.06;
            double spoutY = pos.getY() + 0.30;
            double spoutZ = pos.getZ() + 0.5 + facing.getStepZ() * 0.0625 + (random.nextDouble() - 0.5) * 0.06;
            SableCompat.addParticle(level, ParticleTypes.DRIPPING_WATER, spoutX, spoutY, spoutZ, 0.0, -0.02, 0.0);
        }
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
}
