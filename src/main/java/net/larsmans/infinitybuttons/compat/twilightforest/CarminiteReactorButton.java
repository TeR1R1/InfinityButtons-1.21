package net.larsmans.infinitybuttons.compat.twilightforest;

//? if neoforge {
import com.mojang.serialization.MapCodec;
import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

/**
 * Disguised Carminite Reactor mechanism button.
 * Appears as an inactive Carminite Reactor block (with full Jade/WTHIT/TOP disguise support)
 * and erupts with an animated energy-pulse scaling core via the zero-{@code BlockEntity}
 * articulated client animation framework, crimson redstone ring &amp; portal spiral bursts,
 * 3-layer reactor audio with pitch randomization, dynamic light (4 -&gt; 13), and a 30-tick redstone signal.
 */
public class CarminiteReactorButton extends AbstractSecretButton {

    public static final ResourceLocation PRESS_SOUND_ID =
            TwilightSoundHelper.tfSoundId("block.twilightforest.reactor.ambient");
    public static final ResourceLocation RELEASE_SOUND_ID =
            TwilightSoundHelper.tfSoundId("block.twilightforest.door.reappear");

    private static final VoxelShape FULL_BLOCK = Shapes.block();
    private static final VoxelShape PRESSED_NORTH = Shapes.or(
            Block.box(0, 0, 0, 16, 16, 16),
            Block.box(4, 4, -1, 12, 12, 0)
    );
    private static final VoxelShape PRESSED_EAST = Shapes.or(
            Block.box(0, 0, 0, 16, 16, 16),
            Block.box(16, 4, 4, 17, 12, 12)
    );
    private static final VoxelShape PRESSED_SOUTH = Shapes.or(
            Block.box(0, 0, 0, 16, 16, 16),
            Block.box(4, 4, 16, 12, 12, 17)
    );
    private static final VoxelShape PRESSED_WEST = Shapes.or(
            Block.box(0, 0, 0, 16, 16, 16),
            Block.box(-1, 4, 4, 0, 12, 12)
    );

    private static final int REACTOR_PRESS_TICKS = 30;

    public CarminiteReactorButton(Properties properties, @Nullable Supplier<Block> jadeBlockSupplier) {
        super(properties, PRESSED_NORTH, PRESSED_EAST, PRESSED_SOUTH, PRESSED_WEST, FULL_BLOCK, jadeBlockSupplier);
    }

    @Override
    public MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(props -> new CarminiteReactorButton(props, null));
    }

    @Override
    public int getPressTicks() {
        return REACTOR_PRESS_TICKS;
    }

    @Override
    protected void spawnAdditionalInteractionParticles(Level level, BlockPos pos, BlockState state, boolean pressed) {
        if (!pressed || !level.isClientSide || !ButtonFeedbackHelper.areInteractionParticlesEnabled()) {
            return;
        }
        spawnReactorPulseBurst(level, state, pos);
    }

    private void spawnReactorPulseBurst(Level level, BlockState state, BlockPos pos) {
        Direction facing = state.getValue(FACING);
        double cx = pos.getX() + 0.5 + facing.getStepX() * 0.58;
        double cy = pos.getY() + 0.5;
        double cz = pos.getZ() + 0.5 + facing.getStepZ() * 0.58;

        // Crimson energy pulse ring across the activated face
        int ringPoints = ButtonFeedbackHelper.resolveScaledParticleCount(12);
        double radius = 0.28;
        for (int i = 0; i < ringPoints; i++) {
            double angle = (Math.PI * 2.0 * i) / ringPoints;
            double ox = facing.getAxis() == Direction.Axis.Z ? Math.cos(angle) * radius : 0.0;
            double oz = facing.getAxis() == Direction.Axis.X ? Math.cos(angle) * radius : 0.0;
            double oy = Math.sin(angle) * radius;
            SableCompat.addParticle(level, DustParticleOptions.REDSTONE, cx + ox, cy + oy, cz + oz, 0.0, 0.02, 0.0);
        }
        // Portal vortex + bright energy core spark
        spawnReactorBurst(level, ParticleTypes.PORTAL, pos.getX() + 0.5, cy, pos.getZ() + 0.5, 12, 0.32, 0.32, 0.32, 0.16);
        spawnReactorBurst(level, ParticleTypes.REVERSE_PORTAL, cx, cy, cz, 6, 0.18, 0.18, 0.18, 0.04);
        spawnReactorBurst(level, ParticleTypes.END_ROD, cx, cy, cz, 4, 0.12, 0.12, 0.12, 0.03);
    }

    private static void spawnReactorBurst(
            Level level,
            ParticleOptions particle,
            double cx,
            double cy,
            double cz,
            int baseCount,
            double dx,
            double dy,
            double dz,
            double speed
    ) {
        int count = ButtonFeedbackHelper.resolveScaledParticleCount(baseCount);
        RandomSource random = level.getRandom();
        for (int i = 0; i < count; i++) {
            double ox = (random.nextDouble() - 0.5) * 2.0 * dx;
            double oy = (random.nextDouble() - 0.5) * 2.0 * dy;
            double oz = (random.nextDouble() - 0.5) * 2.0 * dz;
            double vx = (random.nextDouble() - 0.5) * 2.0 * speed;
            double vy = (random.nextDouble() - 0.5) * 2.0 * speed;
            double vz = (random.nextDouble() - 0.5) * 2.0 * speed;
            SableCompat.addParticle(level, particle, cx + ox, cy + oy, cz + oz, vx, vy, vz);
        }
    }

    @Override
    protected SoundEvent getClickSound(boolean pressed) {
        return pressed
                ? TwilightSoundHelper.resolve(PRESS_SOUND_ID, SoundEvents.BEACON_ACTIVATE)
                : TwilightSoundHelper.resolve(RELEASE_SOUND_ID, SoundEvents.BEACON_DEACTIVATE);
    }

    @Override
    protected boolean shouldPlayDefaultSecondarySoundOnBlockEvent(BlockState state) {
        return false;
    }

    @Override
    protected void playClickSound(@Nullable Player player, LevelAccessor level, BlockPos pos, boolean pressed) {
        RandomSource random = level.getRandom();
        boolean enhanced = ButtonFeedbackHelper.shouldPlayEnhancedSounds(level);
        if (pressed) {
            // Verified Twilight Forest Carminite Reactor hum (with vanilla beacon fallback)
            level.playSound(player, pos, this.getClickSound(true), SoundSource.BLOCKS,
                    0.82f, enhanced ? TwilightSoundHelper.randomPitch(random, 1.12f, 0.14f) : 1.12f);
        } else {
            level.playSound(null, pos, this.getClickSound(false), SoundSource.BLOCKS,
                    0.58f, enhanced ? TwilightSoundHelper.randomPitch(random, 0.90f, 0.10f) : 0.90f);
        }
        if (enhanced) {
            this.playAdditionalClientEnhancedSounds(level, pos, level.getBlockState(pos), pressed);
        }
    }

    @Override
    protected void playAdditionalClientEnhancedSounds(LevelAccessor level, BlockPos pos, BlockState state, boolean pressed) {
        RandomSource random = level.getRandom();
        if (pressed) {
            // Deep stone/redstone mechanism latch click
            ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.STONE_BUTTON_CLICK_ON,
                    0.42f, TwilightSoundHelper.randomPitch(random, 0.82f, 0.12f));
            // Arcane energy surge resonance
            ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.RESPAWN_ANCHOR_CHARGE,
                    0.26f, TwilightSoundHelper.randomPitch(random, 1.48f, 0.12f));
        } else {
            ButtonFeedbackHelper.playLocalEnhancedSound(level, pos, SoundEvents.STONE_BUTTON_CLICK_OFF,
                    0.30f, TwilightSoundHelper.randomPitch(random, 0.86f, 0.08f));
        }
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (!ButtonFeedbackHelper.areInteractionParticlesEnabled()
                || ButtonFeedbackHelper.resolveScaledParticleCount(1) <= 0) {
            return;
        }
        boolean pressed = state.getValue(PRESSED);
        if (!pressed && random.nextInt(4) != 0) {
            return;
        }
        Direction facing = state.getValue(FACING);
        double x = pos.getX() + 0.5 + facing.getStepX() * 0.56 + (random.nextDouble() - 0.5) * 0.5;
        double y = pos.getY() + 0.5 + (random.nextDouble() - 0.5) * 0.5;
        double z = pos.getZ() + 0.5 + facing.getStepZ() * 0.56 + (random.nextDouble() - 0.5) * 0.5;
        SableCompat.addParticle(level, DustParticleOptions.REDSTONE, x, y, z, 0.0, 0.01, 0.0);
        if (pressed) {
            SableCompat.addParticle(level, ParticleTypes.PORTAL, x, y, z, 0.0, 0.04, 0.0);
        }
    }
}
//?}
