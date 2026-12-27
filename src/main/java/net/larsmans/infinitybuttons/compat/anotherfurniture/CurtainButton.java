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
 * Wall-mounted Another Furniture curtain secret button.
 * Brushing the curtain shifts and gently sways the pleated fabric panels, emits soft dust motes,
 * plays {@code another_furniture:block.curtain.use} (with vanilla wool fallback), and outputs a
 * 30-tick redstone pulse into the supporting wall block behind it.
 */
public class CurtainButton extends AnotherFurnitureMechanismButton implements AttachedButtonBlock {

    public static final String SOUND_CURTAIN_USE = "block.curtain.use";

    private static final VoxelShape NORTH_SHAPE = Block.box(0, 0, 13, 16, 16, 16);
    private static final VoxelShape EAST_SHAPE = Block.box(0, 0, 0, 3, 16, 16);
    private static final VoxelShape SOUTH_SHAPE = Block.box(0, 0, 0, 16, 16, 3);
    private static final VoxelShape WEST_SHAPE = Block.box(13, 0, 0, 16, 16, 16);

    private static final VoxelShape NORTH_PRESSED_SHAPE = Block.box(0, 0, 12.5, 16, 16, 16);
    private static final VoxelShape EAST_PRESSED_SHAPE = Block.box(0, 0, 0, 3.5, 16, 16);
    private static final VoxelShape SOUTH_PRESSED_SHAPE = Block.box(0, 0, 0, 16, 16, 3.5);
    private static final VoxelShape WEST_PRESSED_SHAPE = Block.box(12.5, 0, 0, 16, 16, 16);

    public CurtainButton(Properties properties) {
        this(properties, AnotherFurnitureBlocks.FACTORY.lazyModBlock("white_curtain"));
    }

    public CurtainButton(Properties properties, Supplier<Block> disguiseBlock) {
        super(
                properties,
                disguiseBlock,
                "curtain_button",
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
        return simpleCodec(CurtainButton::new);
    }

    @Override
    public int getPressTicks() {
        return 30;
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        SoundEvent fallback = pressed ? SoundEvents.WOOL_PLACE : SoundEvents.WOOL_STEP;
        return resolveAnotherFurnitureSound(SOUND_CURTAIN_USE, fallback);
    }

    @Override
    public MaterialFeedbackType getMaterialFeedbackType() {
        return MaterialFeedbackType.WOOD;
    }

    @Override
    protected float getSoundPitch(boolean pressed) {
        return pressed ? 1.05f : 0.88f;
    }

    @Override
    protected void spawnActivationParticles(ServerLevel level, BlockPos pos, BlockState state) {
        Direction facing = state.getValue(FACING);
        double cx = pos.getX() + 0.5 - facing.getStepX() * 0.32;
        double cy = pos.getY() + 0.5;
        double cz = pos.getZ() + 0.5 - facing.getStepZ() * 0.32;
        SableCompat.sendParticles(level, ParticleTypes.WHITE_ASH, cx, cy, cz, 5, 0.22, 0.22, 0.22, 0.01);
        SableCompat.sendParticles(level, ParticleTypes.CLOUD, cx, cy + 0.1, cz, 2, 0.14, 0.12, 0.14, 0.008);
    }

    @Override
    protected void onClientPressStart(Level level, BlockPos pos, BlockState state) {
        Direction facing = state.getValue(FACING);
        RandomSource random = level.getRandom();
        double cx = pos.getX() + 0.5 - facing.getStepX() * 0.32;
        double cy = pos.getY() + 0.52;
        double cz = pos.getZ() + 0.5 - facing.getStepZ() * 0.32;
        for (int i = 0; i < 4; i++) {
            SableCompat.addParticle(
                    level,
                    ParticleTypes.WHITE_ASH,
                    cx + (random.nextDouble() - 0.5) * 0.30,
                    cy + (random.nextDouble() - 0.5) * 0.28,
                    cz + (random.nextDouble() - 0.5) * 0.30,
                    facing.getStepX() * 0.015,
                    0.01,
                    facing.getStepZ() * 0.015
            );
        }
    }

    @Override
    protected void onClientActiveTick(Level level, BlockPos pos, BlockState state, int activeTick) {
        if (activeTick == 4) {
            playLocalLayeredSound(level, pos, SoundEvents.WOOL_HIT, 0.20f, 1.25f);
        }
    }

    @Override
    protected void onClientReleaseStart(Level level, BlockPos pos, BlockState state) {
        playLocalLayeredSound(level, pos, SoundEvents.WOOL_STEP, 0.18f, 0.95f);
    }

    @Override
    protected void spawnActiveAmbientParticles(Level level, BlockPos pos, BlockState state, RandomSource random) {
        if (random.nextInt(5) == 0) {
            Direction facing = state.getValue(FACING);
            double x = pos.getX() + 0.5 - facing.getStepX() * 0.30 + (random.nextDouble() - 0.5) * 0.25;
            double y = pos.getY() + 0.45 + (random.nextDouble() - 0.5) * 0.25;
            double z = pos.getZ() + 0.5 - facing.getStepZ() * 0.30 + (random.nextDouble() - 0.5) * 0.25;
            SableCompat.addParticle(level, ParticleTypes.WHITE_ASH, x, y, z, 0.0, -0.01, 0.0);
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
