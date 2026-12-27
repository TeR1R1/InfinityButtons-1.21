package net.larsmans.infinitybuttons.compat.deeperdarker;

import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Lightweight BlockEntity driving smooth {@code partialTick}-interpolated nonlinear
 * animations, bioluminescent sculk gleam breathing cycles, and active/afterglow sculk
 * particles for Deeper and Darker interactive mechanisms.
 * Strictly free of client-only imports for dedicated-server safety.
 */
public class DeeperDarkerBlockEntity extends BlockEntity {

    private static final int RELEASE_AFTERGLOW_TICKS = 16;

    private float prevAnimProgress;
    private float animProgress;
    private float prevPhaseTicks;
    private float phaseTicks;
    private float prevAmbientTicks;
    private float ambientTicks;
    private boolean lastPressed;
    private int prevAfterglowTicks;
    private int afterglowTicks;

    public DeeperDarkerBlockEntity(BlockPos pos, BlockState state) {
        super(DeeperDarkerBlockEntities.DEEPER_DARKER_BUTTON.get(), pos, state);
        boolean initialPressed = state.hasProperty(AbstractButton.PRESSED)
                && state.getValue(AbstractButton.PRESSED);
        this.lastPressed = initialPressed;
        this.animProgress = initialPressed ? 1.0f : 0.0f;
        this.prevAnimProgress = this.animProgress;
        this.phaseTicks = 40.0f;
        this.prevPhaseTicks = 40.0f;
        float seedOffset = Math.abs((pos.getX() * 11 + pos.getY() * 7 + pos.getZ() * 19) % 60);
        this.ambientTicks = seedOffset;
        this.prevAmbientTicks = seedOffset;
    }

    public static void clientTick(
            Level level,
            BlockPos pos,
            BlockState state,
            DeeperDarkerBlockEntity blockEntity
    ) {
        blockEntity.tickAnimation(level, pos, state);
    }

    private void tickAnimation(Level level, BlockPos pos, BlockState state) {
        this.prevAnimProgress = this.animProgress;
        this.prevPhaseTicks = this.phaseTicks;
        this.prevAmbientTicks = this.ambientTicks;
        this.prevAfterglowTicks = this.afterglowTicks;

        boolean pressed = state.hasProperty(AbstractButton.PRESSED)
                && state.getValue(AbstractButton.PRESSED);
        DeeperDarkerButton.Variant variant = state.getBlock() instanceof DeeperDarkerButton ddButton
                ? ddButton.getVariant()
                : DeeperDarkerButton.Variant.SCULK_JAW;

        boolean activelyAnimating = pressed || this.animProgress > 0.001f || this.afterglowTicks > 0;
        if (activelyAnimating || variant.hasIdleBreathing()) {
            this.ambientTicks += 1.0f;
            if (this.ambientTicks > 72000.0f) {
                this.ambientTicks -= 72000.0f;
                this.prevAmbientTicks -= 72000.0f;
            }
        }

        if (pressed != this.lastPressed) {
            this.lastPressed = pressed;
            this.phaseTicks = 0.0f;
            this.prevPhaseTicks = 0.0f;
            if (!pressed) {
                this.afterglowTicks = RELEASE_AFTERGLOW_TICKS;
            }
        } else if (this.phaseTicks < 1200.0f) {
            this.phaseTicks = Math.min(this.phaseTicks + 1.0f, 1200.0f);
        }

        float target = pressed ? 1.0f : 0.0f;
        float step = pressed ? pressSpeed(variant) : releaseSpeed(variant);
        if (this.animProgress < target) {
            this.animProgress = Math.min(target, this.animProgress + step);
        } else if (this.animProgress > target) {
            this.animProgress = Math.max(target, this.animProgress - step);
        }

        if (this.afterglowTicks > 0) {
            this.afterglowTicks--;
        }

        if (level.isClientSide && (pressed || this.afterglowTicks > 0)
                && ButtonFeedbackHelper.areInteractionParticlesEnabled()
                && ButtonFeedbackHelper.resolveScaledParticleCount(1) > 0) {
            spawnActiveAndAfterglowParticles(level, pos, state, variant, pressed);
        }
    }

    private static float pressSpeed(DeeperDarkerButton.Variant variant) {
        return switch (variant) {
            case SCULK_JAW -> 0.46f;
            case SCULK_TRANSMITTER -> 0.40f;
            case POROUS_SCULK_GLEAM -> 0.30f;
            case ANCIENT_VASE -> 0.36f;
        };
    }

    private static float releaseSpeed(DeeperDarkerButton.Variant variant) {
        return switch (variant) {
            case SCULK_JAW -> 0.20f;
            case SCULK_TRANSMITTER -> 0.24f;
            case POROUS_SCULK_GLEAM -> 0.16f;
            case ANCIENT_VASE -> 0.22f;
        };
    }

    private void spawnActiveAndAfterglowParticles(
            Level level,
            BlockPos pos,
            BlockState state,
            DeeperDarkerButton.Variant variant,
            boolean pressed
    ) {
        RandomSource random = level.getRandom();
        double[] point = DeeperDarkerButton.surfacePoint(state, pos, random);
        double[] normal = DeeperDarkerButton.outwardNormal(state);
        double x = point[0];
        double y = point[1];
        double z = point[2];
        double nx = normal[0];
        double ny = normal[1];
        double nz = normal[2];

        switch (variant) {
            case SCULK_JAW -> {
                if (pressed && random.nextInt(3) == 0) {
                    SableCompat.addParticle(level, ParticleTypes.SCULK_CHARGE_POP, x, y, z,
                            nx * 0.03 + (random.nextDouble() - 0.5) * 0.02,
                            ny * 0.03 + 0.015,
                            nz * 0.03 + (random.nextDouble() - 0.5) * 0.02);
                } else if (!pressed && random.nextInt(4) == 0) {
                    SableCompat.addParticle(level, DeeperDarkerButton.SCULK_CYAN_DUST, x, y, z,
                            nx * 0.014, ny * 0.014 + 0.01, nz * 0.014);
                }
            }
            case SCULK_TRANSMITTER -> {
                if (pressed && random.nextInt(2) == 0) {
                    SableCompat.addParticle(level, ParticleTypes.SCULK_CHARGE_POP, x, y, z,
                            nx * 0.04 + (random.nextDouble() - 0.5) * 0.025,
                            ny * 0.04 + 0.018,
                            nz * 0.04 + (random.nextDouble() - 0.5) * 0.025);
                } else if (!pressed && random.nextInt(4) == 0) {
                    SableCompat.addParticle(level, DeeperDarkerButton.SONIC_TEAL_DUST, x, y, z,
                            nx * 0.018, ny * 0.018 + 0.01, nz * 0.018);
                }
            }
            case POROUS_SCULK_GLEAM -> {
                if (pressed && random.nextInt(3) == 0) {
                    SableCompat.addParticle(level, ParticleTypes.GLOW, x, y, z,
                            nx * 0.025 + (random.nextDouble() - 0.5) * 0.02,
                            ny * 0.025 + 0.015,
                            nz * 0.025 + (random.nextDouble() - 0.5) * 0.02);
                } else if (!pressed && random.nextInt(4) == 0) {
                    SableCompat.addParticle(level, DeeperDarkerButton.GLEAM_LIME_DUST, x, y, z,
                            nx * 0.012, ny * 0.012 + 0.01, nz * 0.012);
                }
            }
            case ANCIENT_VASE -> {
                if (pressed && random.nextInt(3) == 0) {
                    SableCompat.addParticle(level, ParticleTypes.SCULK_SOUL, x, y + 0.12, z,
                            nx * 0.015 + (random.nextDouble() - 0.5) * 0.015,
                            0.028 + random.nextDouble() * 0.015,
                            nz * 0.015 + (random.nextDouble() - 0.5) * 0.015);
                } else if (!pressed && random.nextInt(4) == 0) {
                    SableCompat.addParticle(level, DeeperDarkerButton.VASE_SOUL_DUST, x, y + 0.08, z,
                            nx * 0.01, 0.015, nz * 0.01);
                }
            }
        }
    }

    public float getInterpolatedProgress(float partialTick) {
        return Mth.lerp(partialTick, this.prevAnimProgress, this.animProgress);
    }

    public float getInterpolatedPhaseTicks(float partialTick) {
        return Mth.lerp(partialTick, this.prevPhaseTicks, this.phaseTicks);
    }

    public float getInterpolatedAmbientTicks(float partialTick) {
        return Mth.lerp(partialTick, this.prevAmbientTicks, this.ambientTicks);
    }

    public float getAfterglowFactor(float partialTick) {
        float lerped = Mth.lerp(partialTick, (float) this.prevAfterglowTicks, (float) this.afterglowTicks);
        return DeeperDarkerAnimation.clamp01(lerped / (float) RELEASE_AFTERGLOW_TICKS);
    }

    public boolean isPressedState() {
        return this.lastPressed;
    }
}
