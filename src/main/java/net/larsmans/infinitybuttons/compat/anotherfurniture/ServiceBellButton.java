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
 * Floor/counter-standing Another Furniture service bell button.
 * Pressing smoothly plunges and rebounds the brass bell plunger, emits {@code NOTE} and metallic
 * glint particles from the crown, plays {@code another_furniture:block.service_bell.use} (with
 * vanilla fallback) plus a subtle metallic resonance layer when enhanced sounds are enabled,
 * and outputs a 20-tick redstone pulse.
 */
public class ServiceBellButton extends AnotherFurnitureMechanismButton implements AttachedButtonBlock {

    public static final String SOUND_SERVICE_BELL_USE = "block.service_bell.use";

    private static final VoxelShape IDLE_SHAPE = Block.box(4, 0, 4, 12, 7, 12);
    private static final VoxelShape PRESSED_SHAPE = Block.box(4, 0, 4, 12, 6, 12);

    public ServiceBellButton(Properties properties) {
        this(properties, AnotherFurnitureBlocks.FACTORY.lazyModBlock("service_bell"));
    }

    public ServiceBellButton(Properties properties, Supplier<Block> disguiseBlock) {
        super(
                properties,
                disguiseBlock,
                "service_bell_button",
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
        return simpleCodec(ServiceBellButton::new);
    }

    @Override
    public int getPressTicks() {
        return 20;
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        if (pressed) {
            return resolveAnotherFurnitureSound(SOUND_SERVICE_BELL_USE, SoundEvents.BELL_BLOCK);
        }
        return SoundEvents.METAL_PRESSURE_PLATE_CLICK_OFF;
    }

    @Override
    public MaterialFeedbackType getMaterialFeedbackType() {
        return MaterialFeedbackType.METAL;
    }

    @Override
    protected float getSoundVolume(boolean pressed) {
        return pressed ? 0.75f : 0.35f;
    }

    @Override
    protected float getSoundPitch(boolean pressed) {
        return pressed ? 1.18f : 0.95f;
    }

    @Override
    protected void spawnActivationParticles(ServerLevel level, BlockPos pos, BlockState state) {
        double cx = pos.getX() + 0.5;
        double cy = pos.getY() + 0.52;
        double cz = pos.getZ() + 0.5;
        SableCompat.sendParticles(level, ParticleTypes.NOTE, cx, cy + 0.08, cz, 2, 0.08, 0.04, 0.08, 0.5);
        SableCompat.sendParticles(level, ParticleTypes.END_ROD, cx, cy, cz, 3, 0.12, 0.05, 0.12, 0.015);
    }

    @Override
    protected void onClientPressStart(Level level, BlockPos pos, BlockState state) {
        RandomSource random = level.getRandom();
        double cx = pos.getX() + 0.5;
        double cy = pos.getY() + 0.52;
        double cz = pos.getZ() + 0.5;
        SableCompat.addParticle(level, ParticleTypes.NOTE, cx, cy + 0.10, cz, 0.5, 0.0, 0.0);
        for (int i = 0; i < 5; i++) {
            double angle = (Math.PI * 2.0 * i) / 5.0 + random.nextDouble() * 0.3;
            SableCompat.addParticle(
                    level,
                    ParticleTypes.WAX_ON,
                    cx + Math.cos(angle) * 0.14,
                    cy,
                    cz + Math.sin(angle) * 0.14,
                    Math.cos(angle) * 0.025,
                    0.035,
                    Math.sin(angle) * 0.025
            );
        }
    }

    @Override
    protected void onClientActiveTick(Level level, BlockPos pos, BlockState state, int activeTick) {
        if (activeTick == 2) {
            playLocalLayeredSound(level, pos, SoundEvents.AMETHYST_BLOCK_CHIME, 0.24f, 1.85f);
        } else if (activeTick == 6) {
            SableCompat.addParticle(level, ParticleTypes.NOTE, pos.getX() + 0.5, pos.getY() + 0.62, pos.getZ() + 0.5, 0.65, 0.0, 0.0);
        }
    }

    @Override
    protected void onClientReleaseStart(Level level, BlockPos pos, BlockState state) {
        playLocalLayeredSound(level, pos, SoundEvents.CHAIN_STEP, 0.18f, 1.65f);
    }

    @Override
    protected void spawnActiveAmbientParticles(Level level, BlockPos pos, BlockState state, RandomSource random) {
        if (random.nextInt(4) == 0) {
            double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.18;
            double y = pos.getY() + 0.50;
            double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.18;
            SableCompat.addParticle(level, ParticleTypes.END_ROD, x, y, z, 0.0, 0.02, 0.0);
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
