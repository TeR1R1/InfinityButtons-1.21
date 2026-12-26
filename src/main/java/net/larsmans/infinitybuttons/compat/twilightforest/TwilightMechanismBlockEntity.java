package net.larsmans.infinitybuttons.compat.twilightforest;

//? if neoforge {
import net.larsmans.infinitybuttons.block.custom.button.AbstractHorizontalButton;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Lightweight client-ticking {@link BlockEntity} driving smooth {@code partialTick}-interpolated
 * nonlinear animations and lingering afterglow particles for Twilight Forest interactive
 * Boss Trophy, Carminite Reactor, and Firefly/Cicada Jar buttons.
 * Strictly free of {@code net.minecraft.client.*} imports for dedicated-server safety.
 */
public class TwilightMechanismBlockEntity extends BlockEntity {

    private static final float PRESS_SPEED = 0.26f;
    private static final float RELEASE_SPEED = 0.14f;
    private static final int RELEASE_AFTERGLOW_TICKS = 14;

    private float prevAnimProgress;
    private float animProgress;
    private float prevPhaseTicks;
    private float phaseTicks;
    private float prevAgeTicks;
    private float ageTicks;
    private boolean lastPressed;
    private int afterglowTicks;

    public TwilightMechanismBlockEntity(BlockPos pos, BlockState state) {
        super(TwilightForestBlockEntities.MECHANISM_BUTTON.get(), pos, state);
        boolean initialPressed = isStatePressed(state);
        this.lastPressed = initialPressed;
        this.animProgress = initialPressed ? 1.0f : 0.0f;
        this.prevAnimProgress = this.animProgress;
        this.phaseTicks = 40.0f;
        this.prevPhaseTicks = 40.0f;
        // Deterministic spatial phase seed so adjacent trophies/jars do not animate in robotic unison
        float phaseOffset = (float) ((Math.abs(pos.asLong() * 31L) % 628L) * 0.1d);
        this.ageTicks = phaseOffset;
        this.prevAgeTicks = phaseOffset;
    }

    private static boolean isStatePressed(BlockState state) {
        return state.hasProperty(AbstractHorizontalButton.PRESSED)
                && state.getValue(AbstractHorizontalButton.PRESSED);
    }

    public static void clientTick(
            Level level,
            BlockPos pos,
            BlockState state,
            TwilightMechanismBlockEntity blockEntity
    ) {
        blockEntity.tickAnimation(level, pos, state);
    }

    private void tickAnimation(Level level, BlockPos pos, BlockState state) {
        this.prevAnimProgress = this.animProgress;
        this.prevPhaseTicks = this.phaseTicks;
        this.prevAgeTicks = this.ageTicks;

        this.ageTicks = (this.ageTicks + 1.0f) % 62831.85f;
        if (this.ageTicks < this.prevAgeTicks) {
            this.prevAgeTicks = this.ageTicks;
        }

        boolean pressed = isStatePressed(state);
        if (pressed != this.lastPressed) {
            this.lastPressed = pressed;
            this.phaseTicks = 0.0f;
            this.prevPhaseTicks = 0.0f;
            if (!pressed) {
                this.afterglowTicks = RELEASE_AFTERGLOW_TICKS;
            }
        } else {
            this.phaseTicks = Math.min(this.phaseTicks + 1.0f, 1200.0f);
        }

        float target = pressed ? 1.0f : 0.0f;
        float step = pressed ? PRESS_SPEED : RELEASE_SPEED;
        if (this.animProgress < target) {
            this.animProgress = Math.min(target, this.animProgress + step);
        } else if (this.animProgress > target) {
            this.animProgress = Math.max(target, this.animProgress - step);
        }

        if (this.afterglowTicks > 0) {
            this.afterglowTicks--;
        }

        if (level.isClientSide) {
            spawnAmbientAndAfterglowParticles(level, pos, state, pressed);
        }
    }

    private void spawnAmbientAndAfterglowParticles(
            Level level,
            BlockPos pos,
            BlockState state,
            boolean pressed
    ) {
        Block block = state.getBlock();
        RandomSource random = level.getRandom();
        boolean activeOrGlow = pressed || this.afterglowTicks > 0;

        if (block instanceof TwilightBossTrophyButton trophyButton) {
            if (!activeOrGlow) {
                return;
            }
            if (pressed && random.nextInt(3) == 0 || !pressed && random.nextInt(5) == 0) {
                Direction facing = state.getValue(AbstractHorizontalButton.FACING);
                double angle = this.ageTicks * 0.35 + random.nextDouble() * 0.6;
                double radius = 0.24 + random.nextDouble() * 0.10;
                double lateralX = facing.getAxis() == Direction.Axis.Z ? Math.cos(angle) * radius : 0.0;
                double lateralZ = facing.getAxis() == Direction.Axis.X ? Math.cos(angle) * radius : 0.0;
                double x = pos.getX() + 0.5 + facing.getStepX() * 0.26 + lateralX;
                double y = pos.getY() + 0.52 + Math.sin(angle) * radius;
                double z = pos.getZ() + 0.5 + facing.getStepZ() * 0.26 + lateralZ;
                var particle = pressed
                        ? trophyButton.getBossType().particle()
                        : trophyButton.getBossType().secondaryParticle();
                level.addParticle(particle, x, y, z,
                        facing.getStepX() * 0.015, 0.018, facing.getStepZ() * 0.015);
            }
        } else if (block instanceof CarminiteReactorButton) {
            if (!activeOrGlow) {
                return;
            }
            Direction facing = state.getValue(AbstractHorizontalButton.FACING);
            if (pressed && random.nextInt(2) == 0 || !pressed && random.nextInt(4) == 0) {
                double orbit = this.ageTicks * 0.42;
                double radius = 0.22;
                double lateralX = facing.getAxis() == Direction.Axis.Z ? Math.cos(orbit) * radius : 0.0;
                double lateralZ = facing.getAxis() == Direction.Axis.X ? Math.cos(orbit) * radius : 0.0;
                double x = pos.getX() + 0.5 + facing.getStepX() * 0.58 + lateralX;
                double y = pos.getY() + 0.5 + Math.sin(orbit) * radius;
                double z = pos.getZ() + 0.5 + facing.getStepZ() * 0.58 + lateralZ;
                level.addParticle(DustParticleOptions.REDSTONE, x, y, z, 0.0, 0.012, 0.0);
                if (pressed && random.nextInt(3) == 0) {
                    level.addParticle(ParticleTypes.PORTAL, x, y, z,
                            facing.getStepX() * 0.03, 0.025, facing.getStepZ() * 0.03);
                }
            }
        } else if (block instanceof TwilightJarButton jarButton) {
            if (jarButton.getJarType() == TwilightJarButton.JarType.FIREFLY) {
                if (pressed && random.nextInt(3) == 0) {
                    double angle = this.ageTicks * 0.45;
                    double x = pos.getX() + 0.5 + Math.cos(angle) * 0.22;
                    double y = pos.getY() + 0.45 + random.nextDouble() * 0.35;
                    double z = pos.getZ() + 0.5 + Math.sin(angle) * 0.22;
                    level.addParticle(ParticleTypes.END_ROD, x, y, z, 0.0, 0.022, 0.0);
                } else if (this.afterglowTicks > 0 && random.nextInt(4) == 0) {
                    double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.32;
                    double y = pos.getY() + 0.55 + random.nextDouble() * 0.35;
                    double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.32;
                    level.addParticle(ParticleTypes.GLOW, x, y, z, 0.0, 0.014, 0.0);
                }
            } else if (pressed && random.nextInt(5) == 0) {
                double x = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.28;
                double y = pos.getY() + 0.92;
                double z = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.28;
                level.addParticle(ParticleTypes.NOTE, x, y, z, random.nextDouble(), 0.0, 0.0);
            }
        }
    }

    public float getInterpolatedProgress(float partialTick) {
        return Mth.lerp(partialTick, this.prevAnimProgress, this.animProgress);
    }

    public float getInterpolatedPhaseTicks(float partialTick) {
        return Mth.lerp(partialTick, this.prevPhaseTicks, this.phaseTicks);
    }

    public float getInterpolatedAgeTicks(float partialTick) {
        return Mth.lerp(partialTick, this.prevAgeTicks, this.ageTicks);
    }

    public boolean isPressedState() {
        return this.lastPressed;
    }
}
//?}
