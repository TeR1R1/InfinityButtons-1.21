package net.larsmans.infinitybuttons.compat.aether;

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
 * Lightweight BlockEntity driving smooth {@code partialTick}-interpolated elastic bounce,
 * altar breathing luminance pulses, chest mimic lid opening, and Sable-projected celestial
 * particles for The Aether buttons.
 * Strictly free of client-only imports for dedicated-server safety.
 */
public class AetherCelestialBlockEntity extends BlockEntity {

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

    public AetherCelestialBlockEntity(BlockPos pos, BlockState state) {
        super(AetherBlockEntities.CELESTIAL_BUTTON.get(), pos, state);
        boolean initialPressed = state.hasProperty(AbstractButton.PRESSED)
                && state.getValue(AbstractButton.PRESSED);
        this.lastPressed = initialPressed;
        this.animProgress = initialPressed ? 1.0f : 0.0f;
        this.prevAnimProgress = this.animProgress;
        this.phaseTicks = 40.0f;
        this.prevPhaseTicks = 40.0f;
        float seedOffset = Math.abs((pos.getX() * 13 + pos.getY() * 7 + pos.getZ() * 17) % 60);
        this.ambientTicks = seedOffset;
        this.prevAmbientTicks = seedOffset;
    }

    public static void clientTick(
            Level level,
            BlockPos pos,
            BlockState state,
            AetherCelestialBlockEntity blockEntity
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
        AetherCelestialButton.Variant variant = state.getBlock() instanceof AetherCelestialButton celestialButton
                ? celestialButton.getVariant()
                : AetherCelestialButton.Variant.BLUE_AERCLOUD;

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

        if (level.isClientSide
                && ButtonFeedbackHelper.areInteractionParticlesEnabled()
                && (pressed || this.afterglowTicks > 0)) {
            spawnActiveAndAfterglowParticles(level, pos, state, variant, pressed);
        }
    }

    private static float pressSpeed(AetherCelestialButton.Variant variant) {
        return switch (variant) {
            case BLUE_AERCLOUD -> 0.42f;
            case AETHER_ALTAR -> 0.34f;
            case CHEST_MIMIC -> 0.48f;
        };
    }

    private static float releaseSpeed(AetherCelestialButton.Variant variant) {
        return switch (variant) {
            case BLUE_AERCLOUD -> 0.24f;
            case AETHER_ALTAR -> 0.20f;
            case CHEST_MIMIC -> 0.32f;
        };
    }

    private void spawnActiveAndAfterglowParticles(
            Level level,
            BlockPos pos,
            BlockState state,
            AetherCelestialButton.Variant variant,
            boolean pressed
    ) {
        if (ButtonFeedbackHelper.resolveScaledParticleCount(1) <= 0) {
            return;
        }
        RandomSource random = level.getRandom();
        double[] point = AetherCelestialButton.surfacePoint(state, pos, random);
        double[] normal = AetherCelestialButton.outwardNormal(state);
        double x = point[0];
        double y = point[1];
        double z = point[2];
        double nx = normal[0];
        double ny = normal[1];
        double nz = normal[2];

        switch (variant) {
            case BLUE_AERCLOUD -> {
                if (pressed && random.nextInt(3) == 0) {
                    SableCompat.addParticle(level, ParticleTypes.CLOUD, x, y, z,
                            nx * 0.03 + (random.nextDouble() - 0.5) * 0.02,
                            ny * 0.03 + 0.02,
                            nz * 0.03 + (random.nextDouble() - 0.5) * 0.02);
                } else if (!pressed && random.nextInt(4) == 0) {
                    SableCompat.addParticle(level, AetherCelestialButton.AERCLOUD_MIST_DUST, x, y, z,
                            nx * 0.015, ny * 0.015 + 0.012, nz * 0.015);
                }
            }
            case AETHER_ALTAR -> {
                if (pressed && random.nextInt(2) == 0) {
                    SableCompat.addParticle(level, ParticleTypes.END_ROD, x, y, z,
                            nx * 0.025 + (random.nextDouble() - 0.5) * 0.02,
                            ny * 0.025 + 0.024,
                            nz * 0.025 + (random.nextDouble() - 0.5) * 0.02);
                } else if (!pressed && random.nextInt(3) == 0) {
                    SableCompat.addParticle(level, AetherCelestialButton.ALTAR_GOLD_DUST, x, y, z,
                            nx * 0.014, ny * 0.014 + 0.014, nz * 0.014);
                }
            }
            case CHEST_MIMIC -> {
                if (pressed && random.nextInt(4) == 0) {
                    SableCompat.addParticle(level, AetherCelestialButton.MIMIC_SPARK_DUST, x, y, z,
                            nx * 0.02 + (random.nextDouble() - 0.5) * 0.018,
                            ny * 0.02 + 0.016,
                            nz * 0.02 + (random.nextDouble() - 0.5) * 0.018);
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
        return AetherCelestialAnimation.clamp01(lerped / (float) RELEASE_AFTERGLOW_TICKS);
    }

    public boolean isPressedState() {
        return this.lastPressed;
    }
}
