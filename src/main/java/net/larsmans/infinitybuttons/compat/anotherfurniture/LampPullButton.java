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
 * Floor/table-standing Another Furniture lamp pull-cord switch.
 * Pulling the hanging cord stretches and rebounds the brass chain, brightens the lampshade
 * core with warm glow sparkles, plays a crisp pull-switch sound, and outputs a 30-tick
 * redstone pulse.
 */
public class LampPullButton extends AnotherFurnitureMechanismButton implements AttachedButtonBlock {

    public static final String SOUND_LAMP_PULL = "item.furniture_hammer.use";

    private static final VoxelShape IDLE_SHAPE = Block.box(4, 0, 4, 12, 15, 12);
    private static final VoxelShape PRESSED_SHAPE = Block.box(4, 0, 4, 12, 14.5, 12);

    public LampPullButton(Properties properties) {
        this(properties, AnotherFurnitureBlocks.FACTORY.lazyModBlock("white_lamp"));
    }

    public LampPullButton(Properties properties, Supplier<Block> disguiseBlock) {
        super(
                properties,
                disguiseBlock,
                "lamp_pull_button",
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
        return simpleCodec(LampPullButton::new);
    }

    @Override
    public int getPressTicks() {
        return 30;
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        if (pressed) {
            return resolveAnotherFurnitureSound(SOUND_LAMP_PULL, SoundEvents.LEVER_CLICK);
        }
        return SoundEvents.LEVER_CLICK;
    }

    @Override
    public MaterialFeedbackType getMaterialFeedbackType() {
        return MaterialFeedbackType.CRYSTAL;
    }

    @Override
    protected float getSoundPitch(boolean pressed) {
        return pressed ? 1.22f : 0.90f;
    }

    @Override
    protected void spawnActivationParticles(ServerLevel level, BlockPos pos, BlockState state) {
        double cx = pos.getX() + 0.5;
        double cy = pos.getY() + 0.65;
        double cz = pos.getZ() + 0.5;
        SableCompat.sendParticles(level, ParticleTypes.END_ROD, cx, cy, cz, 4, 0.14, 0.10, 0.14, 0.012);
        SableCompat.sendParticles(level, ParticleTypes.SMALL_FLAME, cx, cy - 0.08, cz, 2, 0.08, 0.04, 0.08, 0.008);
    }

    @Override
    protected void onClientPressStart(Level level, BlockPos pos, BlockState state) {
        RandomSource random = level.getRandom();
        double cx = pos.getX() + 0.5;
        double cy = pos.getY() + 0.68;
        double cz = pos.getZ() + 0.5;
        for (int i = 0; i < 5; i++) {
            double angle = (Math.PI * 2.0 * i) / 5.0 + random.nextDouble() * 0.25;
            SableCompat.addParticle(
                    level,
                    ParticleTypes.END_ROD,
                    cx + Math.cos(angle) * 0.18,
                    cy,
                    cz + Math.sin(angle) * 0.18,
                    Math.cos(angle) * 0.015,
                    0.025,
                    Math.sin(angle) * 0.015
            );
        }
    }

    @Override
    protected void onClientActiveTick(Level level, BlockPos pos, BlockState state, int activeTick) {
        if (activeTick == 3) {
            playLocalLayeredSound(level, pos, SoundEvents.CHAIN_STEP, 0.22f, 1.55f);
        }
        if (activeTick % 7 == 0) {
            RandomSource random = level.getRandom();
            double angle = random.nextDouble() * Math.PI * 2.0;
            SableCompat.addParticle(
                    level,
                    ParticleTypes.SMALL_FLAME,
                    pos.getX() + 0.5 + Math.cos(angle) * 0.16,
                    pos.getY() + 0.64,
                    pos.getZ() + 0.5 + Math.sin(angle) * 0.16,
                    0.0,
                    0.012,
                    0.0
            );
        }
    }

    @Override
    protected void onClientReleaseStart(Level level, BlockPos pos, BlockState state) {
        playLocalLayeredSound(level, pos, SoundEvents.CHAIN_STEP, 0.16f, 1.25f);
    }

    @Override
    protected void spawnActiveAmbientParticles(Level level, BlockPos pos, BlockState state, RandomSource random) {
        if (random.nextInt(3) == 0) {
            double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.24;
            double y = pos.getY() + 0.66;
            double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.24;
            SableCompat.addParticle(level, ParticleTypes.END_ROD, x, y, z, 0.0, 0.015, 0.0);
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
