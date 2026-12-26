package net.larsmans.infinitybuttons.block.custom.button;

import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
//? if >=1.21.4 {
/*import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
*///?} else {
import net.minecraft.world.level.LevelAccessor;
//?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public abstract class TrophyButton extends AbstractWallButton {
    protected static final VoxelShape NORTH_SHAPE = Block.box(0, 0, 13, 16, 16, 16);
    protected static final VoxelShape EAST_SHAPE = Block.box(0, 0, 0, 3, 16, 16);
    protected static final VoxelShape SOUTH_SHAPE = Block.box(0, 0, 0, 16, 16, 3);
    protected static final VoxelShape WEST_SHAPE = Block.box(13, 0, 0, 16, 16, 16);

    protected static final VoxelShape NORTH_PRESSED_SHAPE = Block.box(0, 0, 14, 16, 16, 16);
    protected static final VoxelShape EAST_PRESSED_SHAPE = Block.box(0, 0, 0, 2, 16, 16);
    protected static final VoxelShape SOUTH_PRESSED_SHAPE = Block.box(0, 0, 0, 16, 16, 2);
    protected static final VoxelShape WEST_PRESSED_SHAPE = Block.box(14, 0, 0, 16, 16, 16);

    protected TrophyButton(Properties properties) {
        this(
                properties,
                NORTH_SHAPE, EAST_SHAPE, SOUTH_SHAPE, WEST_SHAPE,
                NORTH_PRESSED_SHAPE, EAST_PRESSED_SHAPE, SOUTH_PRESSED_SHAPE, WEST_PRESSED_SHAPE
        );
    }

    protected TrophyButton(
            Properties properties,
            VoxelShape northShape,
            VoxelShape eastShape,
            VoxelShape southShape,
            VoxelShape westShape
    ) {
        this(
                properties,
                northShape, eastShape, southShape, westShape,
                northShape, eastShape, southShape, westShape
        );
    }

    protected TrophyButton(
            Properties properties,
            VoxelShape northShape,
            VoxelShape eastShape,
            VoxelShape southShape,
            VoxelShape westShape,
            VoxelShape northPressedShape,
            VoxelShape eastPressedShape,
            VoxelShape southPressedShape,
            VoxelShape westPressedShape
    ) {
        super(properties, northShape, eastShape, southShape, westShape,
                northPressedShape, eastPressedShape, southPressedShape, westPressedShape);
    }

    public static VoxelShape getDefaultIdleShape(Direction facing) {
        return switch (facing) {
            case NORTH -> NORTH_SHAPE;
            case EAST -> EAST_SHAPE;
            case SOUTH -> SOUTH_SHAPE;
            default -> WEST_SHAPE;
        };
    }

    public static VoxelShape getDefaultPressedShape(Direction facing) {
        return switch (facing) {
            case NORTH -> NORTH_PRESSED_SHAPE;
            case EAST -> EAST_PRESSED_SHAPE;
            case SOUTH -> SOUTH_PRESSED_SHAPE;
            default -> WEST_PRESSED_SHAPE;
        };
    }

    @Override
    public int getPressTicks() {
        return 15;
    }

    @Override
    public void powerOn(BlockState state, Level level, BlockPos pos) {
        super.powerOn(state, level, pos);
        if (level instanceof ServerLevel serverLevel) {
            this.spawnPressParticles(serverLevel, pos, state);
        }
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        boolean wasPressed = state.getValue(PRESSED);
        super.tick(state, level, pos, random);
        if (wasPressed) {
            this.spawnReleaseParticles(level, pos, state);
        }
    }

    protected void spawnPressParticles(ServerLevel level, BlockPos pos, BlockState state) {
    }

    protected void spawnReleaseParticles(ServerLevel level, BlockPos pos, BlockState state) {
    }

    protected static void spawnTrophyHalo(
            ServerLevel level,
            ParticleOptions particle,
            BlockPos pos,
            Direction facing,
            double radius,
            int points,
            double speed
    ) {
        double cx = pos.getX() + 0.5 + facing.getStepX() * 0.2;
        double cy = pos.getY() + 0.54;
        double cz = pos.getZ() + 0.5 + facing.getStepZ() * 0.2;
        boolean alongZ = facing.getAxis() == Direction.Axis.Z;
        for (int i = 0; i < points; i++) {
            double angle = (2.0 * Math.PI * i) / points;
            double tangent = Math.cos(angle) * radius;
            double vertical = Math.sin(angle) * radius * 0.85;
            double px = cx + (alongZ ? tangent : 0.0);
            double pz = cz + (alongZ ? 0.0 : tangent);
            level.sendParticles(particle, px, cy + vertical, pz, 1, 0.02, 0.02, 0.02, speed);
        }
    }

    @Override
    protected void playClickSound(@Nullable Player player, net.minecraft.world.level.LevelAccessor level, BlockPos pos, boolean pressed) {
        ButtonFeedbackHelper.playClickSound(
                player,
                level,
                pos,
                this.getMaterialFeedbackType(),
                this.getClickSound(pressed),
                0.35f,
                this.getClickSoundPitch(pressed),
                pressed
        );
        if (ButtonFeedbackHelper.shouldPlayEnhancedSounds(level)) {
            SoundEvent accent = this.getAccentSound(pressed);
            if (accent != null) {
                float accentPitch = ButtonFeedbackHelper.computeRandomizedPitch(
                        this.getAccentSoundPitch(pressed),
                        0.06f,
                        level.getRandom()
                );
                level.playSound(
                        player,
                        pos,
                        accent,
                        SoundSource.BLOCKS,
                        this.getAccentSoundVolume(pressed),
                        accentPitch
                );
            }
        }
    }

    protected float getClickSoundPitch(boolean pressed) {
        return pressed ? 0.6f : 0.5f;
    }

    @Nullable
    protected SoundEvent getAccentSound(boolean pressed) {
        return null;
    }

    protected float getAccentSoundVolume(boolean pressed) {
        return 0.25f;
    }

    protected float getAccentSoundPitch(boolean pressed) {
        return pressed ? 1.15f : 0.9f;
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        return pressed ? SoundEvents.WOODEN_BUTTON_CLICK_ON : SoundEvents.WOODEN_BUTTON_CLICK_OFF;
    }

    @Override
    public MaterialFeedbackType getMaterialFeedbackType() {
        return MaterialFeedbackType.WOOD;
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
