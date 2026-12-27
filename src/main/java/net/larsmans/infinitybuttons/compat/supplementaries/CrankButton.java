package net.larsmans.infinitybuttons.compat.supplementaries;

import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.block.custom.AttachedButtonBlock;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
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
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * Wall-mounted Supplementaries crank mechanism button.
 * Activating rotates the wooden crank handle 90 degrees, emits redstone mechanical sparks,
 * plays Supplementaries' crank sound (with vanilla fallback), and pulses redstone for 25 ticks.
 */
public class CrankButton extends SupplementariesMechanismButton implements AttachedButtonBlock {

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
    public MaterialFeedbackType getMaterialFeedbackType() {
        return MaterialFeedbackType.REDSTONE;
    }

    @Override
    protected float getSoundPitch(boolean pressed) {
        return pressed ? 1.06f : 0.78f;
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
        Direction right = facing.getClockWise();
        double hubX = pos.getX() + 0.5 - facing.getStepX() * 0.22;
        double hubY = pos.getY() + 0.5;
        double hubZ = pos.getZ() + 0.5 - facing.getStepZ() * 0.22;
        for (int i = 0; i < count; i++) {
            double frac = count > 1 ? i / (double) (count - 1) : 0.5;
            double theta = frac * (Math.PI * 0.5);
            double r = 0.24;
            double px = hubX + right.getStepX() * (-Math.sin(theta) * r);
            double py = hubY + Math.cos(theta) * r;
            double pz = hubZ + right.getStepZ() * (-Math.sin(theta) * r);
            SableCompat.addParticle(
                    level,
                    DustParticleOptions.REDSTONE,
                    px,
                    py,
                    pz,
                    right.getStepX() * -0.02 + facing.getStepX() * 0.015,
                    -0.015,
                    right.getStepZ() * -0.02 + facing.getStepZ() * 0.015
            );
        }
    }

    @Override
    protected void onClientActiveTick(Level level, BlockPos pos, BlockState state, int activeTick) {
        Direction facing = state.getValue(FACING);
        RandomSource random = level.getRandom();
        double hubX = pos.getX() + 0.5 - facing.getStepX() * 0.22;
        double hubY = pos.getY() + 0.5;
        double hubZ = pos.getZ() + 0.5 - facing.getStepZ() * 0.22;
        boolean spawnParticles = ButtonFeedbackHelper.areInteractionParticlesEnabled()
                && ButtonFeedbackHelper.resolveScaledParticleCount(1) > 0;

        if (activeTick == 4) {
            playLocalLayeredSound(level, pos, SoundEvents.TRIPWIRE_CLICK_ON, 0.26f, 1.45f);
            if (spawnParticles) {
                SableCompat.addParticle(
                        level,
                        ParticleTypes.SMOKE,
                        hubX,
                        hubY,
                        hubZ,
                        facing.getStepX() * 0.02,
                        0.015,
                        facing.getStepZ() * 0.02
                );
            }
        }
        if (spawnParticles && activeTick % 4 == 0) {
            SableCompat.addParticle(
                    level,
                    DustParticleOptions.REDSTONE,
                    hubX + (random.nextDouble() - 0.5) * 0.16,
                    hubY + (random.nextDouble() - 0.5) * 0.16,
                    hubZ + (random.nextDouble() - 0.5) * 0.16,
                    0.0,
                    0.01,
                    0.0
            );
        }
    }

    @Override
    protected void onClientReleaseStart(Level level, BlockPos pos, BlockState state) {
        playLocalLayeredSound(level, pos, SoundEvents.WOODEN_BUTTON_CLICK_OFF, 0.30f, 1.25f);
        if (!ButtonFeedbackHelper.areInteractionParticlesEnabled()
                || ButtonFeedbackHelper.resolveScaledParticleCount(1) <= 0) {
            return;
        }
        Direction facing = state.getValue(FACING);
        double hubX = pos.getX() + 0.5 - facing.getStepX() * 0.22;
        double hubY = pos.getY() + 0.5;
        double hubZ = pos.getZ() + 0.5 - facing.getStepZ() * 0.22;
        SableCompat.addParticle(
                level,
                ParticleTypes.SMOKE,
                hubX,
                hubY + 0.08,
                hubZ,
                facing.getStepX() * 0.015,
                0.02,
                facing.getStepZ() * 0.015
        );
    }

    @Override
    protected void spawnActiveAmbientParticles(Level level, BlockPos pos, BlockState state, RandomSource random) {
        if (random.nextInt(4) == 0) {
            Direction facing = state.getValue(FACING);
            double hubX = pos.getX() + 0.5 - facing.getStepX() * 0.25 + (random.nextDouble() - 0.5) * 0.18;
            double hubY = pos.getY() + 0.5 + (random.nextDouble() - 0.5) * 0.18;
            double hubZ = pos.getZ() + 0.5 - facing.getStepZ() * 0.25 + (random.nextDouble() - 0.5) * 0.18;
            SableCompat.addParticle(level, DustParticleOptions.REDSTONE, hubX, hubY, hubZ, 0.0, 0.0, 0.0);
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
