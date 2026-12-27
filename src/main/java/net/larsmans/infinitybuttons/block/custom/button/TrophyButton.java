package net.larsmans.infinitybuttons.block.custom.button;

import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfile;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;
//? if >=1.21.4 {
/*import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
*///?}
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Objects;

public abstract class TrophyButton extends AbstractWallButton {
    protected static final VoxelShape NORTH_SHAPE = Block.box(0, 0, 13, 16, 16, 16);
    protected static final VoxelShape EAST_SHAPE = Block.box(0, 0, 0, 3, 16, 16);
    protected static final VoxelShape SOUTH_SHAPE = Block.box(0, 0, 0, 16, 16, 3);
    protected static final VoxelShape WEST_SHAPE = Block.box(13, 0, 0, 16, 16, 16);

    protected static final VoxelShape NORTH_PRESSED_SHAPE = Block.box(0, 0, 14, 16, 16, 16);
    protected static final VoxelShape EAST_PRESSED_SHAPE = Block.box(0, 0, 0, 2, 16, 16);
    protected static final VoxelShape SOUTH_PRESSED_SHAPE = Block.box(0, 0, 0, 16, 16, 2);
    protected static final VoxelShape WEST_PRESSED_SHAPE = Block.box(14, 0, 0, 16, 16, 16);

    private final MaterialFeedbackType materialFeedbackType;
    @Nullable
    private final ButtonFeedbackProfile feedbackProfile;

    protected TrophyButton(Properties properties) {
        this(properties, MaterialFeedbackType.WOOD, null);
    }

    protected TrophyButton(
            Properties properties,
            MaterialFeedbackType materialFeedbackType,
            @Nullable ButtonFeedbackProfile feedbackProfile
    ) {
        this(
                properties,
                NORTH_SHAPE,
                EAST_SHAPE,
                SOUTH_SHAPE,
                WEST_SHAPE,
                NORTH_PRESSED_SHAPE,
                EAST_PRESSED_SHAPE,
                SOUTH_PRESSED_SHAPE,
                WEST_PRESSED_SHAPE,
                materialFeedbackType,
                feedbackProfile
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
                northShape,
                eastShape,
                southShape,
                westShape,
                NORTH_PRESSED_SHAPE,
                EAST_PRESSED_SHAPE,
                SOUTH_PRESSED_SHAPE,
                WEST_PRESSED_SHAPE,
                MaterialFeedbackType.WOOD,
                null
        );
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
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
        this(
                properties,
                northShape,
                eastShape,
                southShape,
                westShape,
                northPressedShape,
                eastPressedShape,
                southPressedShape,
                westPressedShape,
                MaterialFeedbackType.WOOD,
                null
        );
    }

    @SuppressWarnings("checkstyle:ParameterNumber")
    protected TrophyButton(
            Properties properties,
            VoxelShape northShape,
            VoxelShape eastShape,
            VoxelShape southShape,
            VoxelShape westShape,
            VoxelShape northPressedShape,
            VoxelShape eastPressedShape,
            VoxelShape southPressedShape,
            VoxelShape westPressedShape,
            MaterialFeedbackType materialFeedbackType,
            @Nullable ButtonFeedbackProfile feedbackProfile
    ) {
        super(properties, northShape, eastShape, southShape, westShape,
                northPressedShape, eastPressedShape, southPressedShape, westPressedShape);
        this.materialFeedbackType = Objects.requireNonNull(materialFeedbackType, "materialFeedbackType");
        this.feedbackProfile = feedbackProfile;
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
    protected void spawnAdditionalInteractionParticles(Level level, BlockPos pos, BlockState state, boolean pressed) {
        if (!ButtonFeedbackHelper.areInteractionParticlesEnabled()) {
            return;
        }
        if (pressed) {
            this.spawnPressParticles(level, pos, state);
        } else {
            this.spawnReleaseParticles(level, pos, state);
        }
    }

    protected void spawnPressParticles(Level level, BlockPos pos, BlockState state) {
    }

    protected void spawnReleaseParticles(Level level, BlockPos pos, BlockState state) {
    }

    protected static void spawnTrophyBurst(
            Level level,
            ParticleOptions particle,
            double cx,
            double cy,
            double cz,
            int count,
            double dx,
            double dy,
            double dz,
            double speed
    ) {
        if (!ButtonFeedbackHelper.areInteractionParticlesEnabled()) {
            return;
        }
        int scaled = ButtonFeedbackHelper.resolveScaledParticleCount(count);
        if (scaled <= 0) {
            return;
        }
        RandomSource random = level.getRandom();
        for (int i = 0; i < scaled; i++) {
            double px = cx + (random.nextDouble() - 0.5) * 2.0 * dx;
            double py = cy + (random.nextDouble() - 0.5) * 2.0 * dy;
            double pz = cz + (random.nextDouble() - 0.5) * 2.0 * dz;
            double vx = (random.nextDouble() - 0.5) * speed;
            double vy = random.nextDouble() * speed;
            double vz = (random.nextDouble() - 0.5) * speed;
            SableCompat.addParticle(level, particle, px, py, pz, vx, vy, vz);
        }
    }

    protected static void spawnTrophyHalo(
            Level level,
            ParticleOptions particle,
            BlockPos pos,
            Direction facing,
            double radius,
            int points,
            double speed
    ) {
        if (!ButtonFeedbackHelper.areInteractionParticlesEnabled()) {
            return;
        }
        int scaled = ButtonFeedbackHelper.resolveScaledParticleCount(points);
        if (scaled <= 0) {
            return;
        }
        RandomSource random = level.getRandom();
        double cx = pos.getX() + 0.5 + facing.getStepX() * 0.2;
        double cy = pos.getY() + 0.54;
        double cz = pos.getZ() + 0.5 + facing.getStepZ() * 0.2;
        boolean alongZ = facing.getAxis() == Direction.Axis.Z;
        for (int i = 0; i < scaled; i++) {
            double angle = (2.0 * Math.PI * i) / scaled;
            double tangent = Math.cos(angle) * radius;
            double vertical = Math.sin(angle) * radius * 0.85;
            double px = cx + (alongZ ? tangent : 0.0) + (random.nextDouble() - 0.5) * 0.04;
            double pz = cz + (alongZ ? 0.0 : tangent) + (random.nextDouble() - 0.5) * 0.04;
            double vx = (random.nextDouble() - 0.5) * speed;
            double vy = random.nextDouble() * speed;
            double vz = (random.nextDouble() - 0.5) * speed;
            SableCompat.addParticle(level, particle, px, cy + vertical, pz, vx, vy, vz);
        }
    }

    @Override
    protected boolean shouldPlayDefaultSecondarySoundOnBlockEvent(BlockState state) {
        return false;
    }

    @Override
    protected void playAdditionalClientEnhancedSounds(LevelAccessor level, BlockPos pos, BlockState state, boolean pressed) {
        ButtonFeedbackProfile profile = this.getFeedbackProfile(state);
        SoundEvent accent = this.getAccentSound(pressed);
        if (accent != null) {
            ButtonFeedbackHelper.playLocalEnhancedSound(
                    level,
                    pos,
                    accent,
                    this.getAccentSoundVolume(pressed),
                    this.getAccentSoundPitch(pressed),
                    profile.pitchJitter()
            );
        } else {
            ButtonFeedbackHelper.playSecondaryClickSound(level, pos, profile, pressed);
        }
    }

    @Override
    protected void playClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
        BlockState state = level.getBlockState(pos);
        ButtonFeedbackProfile profile = this.getFeedbackProfile(state);
        SoundEvent accent = this.getAccentSound(pressed);
        if (accent != null) {
            ButtonFeedbackHelper.playPrimaryClickSound(
                    player,
                    level,
                    pos,
                    profile,
                    this.getClickSound(pressed),
                    0.35f,
                    this.getClickSoundPitch(pressed),
                    pressed
            );
            this.playAdditionalClientEnhancedSounds(level, pos, state, pressed);
            return;
        }
        ButtonFeedbackHelper.playClickSound(
                player,
                level,
                pos,
                profile,
                this.getClickSound(pressed),
                0.35f,
                this.getClickSoundPitch(pressed),
                pressed
        );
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
        if (this.feedbackProfile != null) {
            return this.feedbackProfile.resolvePrimarySound(pressed);
        }
        return pressed ? SoundEvents.WOODEN_BUTTON_CLICK_ON : SoundEvents.WOODEN_BUTTON_CLICK_OFF;
    }

    @Override
    public MaterialFeedbackType getMaterialFeedbackType() {
        return this.materialFeedbackType;
    }

    @Override
    public ButtonFeedbackProfile getFeedbackProfile(@Nullable BlockState state) {
        return this.feedbackProfile != null ? this.feedbackProfile : this.getMaterialFeedbackType().profile();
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
