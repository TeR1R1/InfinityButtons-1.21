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
import net.minecraft.world.level.block.RenderShape;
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
public class HourglassButton extends SupplementariesMechanismButton implements AttachedButtonBlock {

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
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.INVISIBLE;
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
    public MaterialFeedbackType getMaterialFeedbackType() {
        return MaterialFeedbackType.CRYSTAL;
    }

    @Override
    protected float getSoundPitch(boolean pressed) {
        return pressed ? 1.12f : 0.92f;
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
        double centerX = pos.getX() + 0.5;
        double centerY = pos.getY() + 0.52;
        double centerZ = pos.getZ() + 0.5;
        for (int i = 0; i < count; i++) {
            double theta = (Math.PI * 2.0 * i) / count;
            SableCompat.addParticle(
                    level,
                    DustParticleOptions.REDSTONE,
                    centerX + Math.cos(theta) * 0.16,
                    centerY + Math.sin(theta) * 0.14,
                    centerZ + Math.sin(theta) * 0.16,
                    -Math.sin(theta) * 0.015,
                    0.025,
                    Math.cos(theta) * 0.015
            );
        }
    }

    @Override
    protected void onClientActiveTick(Level level, BlockPos pos, BlockState state, int activeTick) {
        RandomSource random = level.getRandom();
        double centerX = pos.getX() + 0.5;
        double centerZ = pos.getZ() + 0.5;
        boolean spawnParticles = ButtonFeedbackHelper.areInteractionParticlesEnabled()
                && ButtonFeedbackHelper.resolveScaledParticleCount(1) > 0;

        if (activeTick == 6) {
            playLocalLayeredSound(level, pos, SoundEvents.AMETHYST_BLOCK_CHIME, 0.26f, 1.55f);
            if (spawnParticles) {
                SableCompat.addParticle(level, ParticleTypes.END_ROD, centerX, pos.getY() + 0.72, centerZ, 0.0, 0.025, 0.0);
            }
        } else if (activeTick == 20) {
            playLocalLayeredSound(
                    level,
                    pos,
                    resolveSupplementariesSound(SOUND_TICK, SoundEvents.WOODEN_BUTTON_CLICK_ON),
                    0.30f,
                    1.15f
            );
        }

        if (spawnParticles && activeTick >= 8 && activeTick % 2 == 0) {
            double jitterX = (random.nextDouble() - 0.5) * 0.05;
            double jitterZ = (random.nextDouble() - 0.5) * 0.05;
            SableCompat.addParticle(
                    level,
                    DustParticleOptions.REDSTONE,
                    centerX + jitterX,
                    pos.getY() + 0.54,
                    centerZ + jitterZ,
                    0.0,
                    -0.03,
                    0.0
            );
        }
        if (spawnParticles && activeTick >= 10 && activeTick % 9 == 0) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            SableCompat.addParticle(
                    level,
                    ParticleTypes.END_ROD,
                    centerX + Math.cos(angle) * 0.14,
                    pos.getY() + 0.78,
                    centerZ + Math.sin(angle) * 0.14,
                    0.0,
                    0.018,
                    0.0
            );
        }
    }

    @Override
    protected void onClientReleaseStart(Level level, BlockPos pos, BlockState state) {
        playLocalLayeredSound(level, pos, SoundEvents.AMETHYST_BLOCK_RESONATE, 0.24f, 1.65f);
        if (!ButtonFeedbackHelper.areInteractionParticlesEnabled()) {
            return;
        }
        int count = ButtonFeedbackHelper.resolveScaledParticleCount(5);
        if (count <= 0) {
            return;
        }
        double centerX = pos.getX() + 0.5;
        double centerY = pos.getY() + 0.85;
        double centerZ = pos.getZ() + 0.5;
        for (int i = 0; i < count; i++) {
            double theta = (Math.PI * 2.0 * i) / count;
            SableCompat.addParticle(
                    level,
                    ParticleTypes.END_ROD,
                    centerX + Math.cos(theta) * 0.12,
                    centerY,
                    centerZ + Math.sin(theta) * 0.12,
                    Math.cos(theta) * 0.02,
                    0.025,
                    Math.sin(theta) * 0.02
            );
        }
    }

    @Override
    protected void spawnActiveAmbientParticles(Level level, BlockPos pos, BlockState state, RandomSource random) {
        if (random.nextInt(3) == 0) {
            double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.10;
            double y = pos.getY() + 0.54 - random.nextDouble() * 0.22;
            double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.10;
            SableCompat.addParticle(level, DustParticleOptions.REDSTONE, x, y, z, 0.0, -0.02, 0.0);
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
