package net.larsmans.infinitybuttons.block.custom.button;

import net.larsmans.infinitybuttons.block.custom.AttachedButtonBlock;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.larsmans.infinitybuttons.block.feedback.MaterialFeedbackType;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
//? if >=1.21.4 {
/*import net.minecraft.world.level.ScheduledTickAccess;
*///?}
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

/**
 * Shared base class for floor- or tabletop-mounted decorative prop buttons
 * (braziers, pots, jars, crockery, potted plants) that emit redstone signals,
 * multi-layered press/release particles, and 3-layer randomized thematic sounds.
 */
public abstract class DecorativePropButton extends AbstractHorizontalButton implements AttachedButtonBlock {

    public enum PropRenderLayer {
        SOLID,
        CUTOUT,
        TRANSLUCENT
    }

    private final int pressTicks;
    private final PropRenderLayer propRenderLayer;

    protected DecorativePropButton(
            Properties properties,
            VoxelShape shape,
            VoxelShape pressedShape,
            int pressTicks,
            PropRenderLayer propRenderLayer
    ) {
        this(
                properties,
                shape, shape, shape, shape,
                pressedShape, pressedShape, pressedShape, pressedShape,
                pressTicks,
                propRenderLayer
        );
    }

    protected DecorativePropButton(
            Properties properties,
            VoxelShape northShape,
            VoxelShape eastShape,
            VoxelShape southShape,
            VoxelShape westShape,
            VoxelShape northPressedShape,
            VoxelShape eastPressedShape,
            VoxelShape southPressedShape,
            VoxelShape westPressedShape,
            int pressTicks,
            PropRenderLayer propRenderLayer
    ) {
        super(
                properties,
                northShape, eastShape, southShape, westShape,
                northPressedShape, eastPressedShape, southPressedShape, westPressedShape
        );
        this.pressTicks = pressTicks;
        this.propRenderLayer = propRenderLayer;
    }

    public PropRenderLayer getPropRenderLayer() {
        return this.propRenderLayer;
    }

    @Override
    public int getPressTicks() {
        return this.pressTicks;
    }

    @Override
    public MaterialFeedbackType getMaterialFeedbackType() {
        return MaterialFeedbackType.STONE;
    }

    @Override
    public Direction getAttachmentDirection(BlockState state) {
        return Direction.DOWN;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        BlockPos below = pos.below();
        return Block.canSupportCenter(level, below, Direction.UP);
    }

    @Override
    @Nullable
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockState state = super.getStateForPlacement(context);
        return state != null && state.canSurvive(context.getLevel(), context.getClickedPos()) ? state : null;
    }

    @Override
    public void updateNeighbors(BlockState state, Level level, BlockPos pos) {
        super.updateNeighbors(state, level, pos);
        level.updateNeighborsAt(pos.below(), this);
    }

    @Override
    protected int getDirectSignal(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos, Direction direction) {
        if (state.getValue(PRESSED) && (direction == Direction.UP || state.getValue(FACING) == direction)) {
            return 15;
        }
        return 0;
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

    protected static void spawnPropBurst(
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

    protected static void spawnPropRing(
            Level level,
            ParticleOptions particle,
            double cx,
            double cy,
            double cz,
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
        for (int i = 0; i < scaled; i++) {
            double angle = (2.0 * Math.PI * i) / scaled;
            double ox = Math.cos(angle) * radius;
            double oz = Math.sin(angle) * radius;
            double vx = (random.nextDouble() - 0.5) * speed;
            double vy = random.nextDouble() * speed;
            double vz = (random.nextDouble() - 0.5) * speed;
            SableCompat.addParticle(
                    level,
                    particle,
                    cx + ox + (random.nextDouble() - 0.5) * 0.04,
                    cy + (random.nextDouble() - 0.5) * 0.04,
                    cz + oz + (random.nextDouble() - 0.5) * 0.04,
                    vx,
                    vy,
                    vz
            );
        }
    }

    @Override
    protected void playClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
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
        this.playAdditionalClientEnhancedSounds(level, pos, level.getBlockState(pos), pressed);
    }

    @Override
    protected void playAdditionalClientEnhancedSounds(LevelAccessor level, BlockPos pos, BlockState state, boolean pressed) {
        SoundEvent accent = this.getAccentSound(pressed);
        if (accent != null) {
            ButtonFeedbackHelper.playLocalEnhancedSound(
                    level,
                    pos,
                    accent,
                    this.getAccentSoundVolume(pressed),
                    this.getAccentSoundPitch(pressed),
                    0.06f
            );
        }
    }

    protected float getClickSoundPitch(boolean pressed) {
        return pressed ? 0.65f : 0.55f;
    }

    @Nullable
    protected SoundEvent getAccentSound(boolean pressed) {
        return null;
    }

    protected float getAccentSoundVolume(boolean pressed) {
        return 0.3f;
    }

    protected float getAccentSoundPitch(boolean pressed) {
        return pressed ? 1.15f : 0.9f;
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
