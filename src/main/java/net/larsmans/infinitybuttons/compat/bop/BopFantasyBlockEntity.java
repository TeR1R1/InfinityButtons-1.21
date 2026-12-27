package net.larsmans.infinitybuttons.compat.bop;

import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackHelper;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Lightweight BlockEntity driving smooth {@code partialTick}-interpolated nonlinear
 * animations, breathing bioluminescence/heartbeat cycles, and layered ecological
 * ambient/afterglow particles for Biomes O' Plenty fantasy biome buttons.
 * Strictly free of client-only imports for dedicated-server safety.
 */
public class BopFantasyBlockEntity extends BlockEntity {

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

    public BopFantasyBlockEntity(BlockPos pos, BlockState state) {
        this(BopBlockEntities.FANTASY_BUTTON.get(), pos, state);
    }

    BopFantasyBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
        boolean initialPressed = state.hasProperty(AbstractButton.PRESSED)
                && state.getValue(AbstractButton.PRESSED);
        this.lastPressed = initialPressed;
        this.animProgress = initialPressed ? 1.0f : 0.0f;
        this.prevAnimProgress = this.animProgress;
        this.phaseTicks = 40.0f;
        this.prevPhaseTicks = 40.0f;
        // Phase-offset ambient cycle by BlockPos hash so adjacent buttons breathe organically out of lockstep
        float seedOffset = Math.abs((pos.getX() * 13 + pos.getY() * 7 + pos.getZ() * 17) % 60);
        this.ambientTicks = seedOffset;
        this.prevAmbientTicks = seedOffset;
    }

    public static void clientTick(
            Level level,
            BlockPos pos,
            BlockState state,
            BopFantasyBlockEntity blockEntity
    ) {
        blockEntity.tickAnimation(level, pos, state);
    }

    private void tickAnimation(Level level, BlockPos pos, BlockState state) {
        this.prevAnimProgress = this.animProgress;
        this.prevPhaseTicks = this.phaseTicks;
        this.prevAmbientTicks = this.ambientTicks;
        this.prevAfterglowTicks = this.afterglowTicks;

        this.ambientTicks += 1.0f;
        if (this.ambientTicks > 72000.0f) {
            this.ambientTicks -= 72000.0f;
            this.prevAmbientTicks -= 72000.0f;
        }

        boolean pressed = state.hasProperty(AbstractButton.PRESSED)
                && state.getValue(AbstractButton.PRESSED);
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

        BopFantasyButton.Variant variant = state.getBlock() instanceof BopFantasyButton fantasyButton
                ? fantasyButton.getVariant()
                : BopFantasyButton.Variant.GLOWSHROOM;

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

    private static float pressSpeed(BopFantasyButton.Variant variant) {
        return switch (variant) {
            case GLOWSHROOM -> 0.34f;
            case ROSE_QUARTZ -> 0.42f;
            case FLESH -> 0.22f;
            case BRIMSTONE_FUMAROLE -> 0.48f;
        };
    }

    private static float releaseSpeed(BopFantasyButton.Variant variant) {
        return switch (variant) {
            case GLOWSHROOM -> 0.18f;
            case ROSE_QUARTZ -> 0.26f;
            case FLESH -> 0.11f;
            case BRIMSTONE_FUMAROLE -> 0.22f;
        };
    }

    private void spawnActiveAndAfterglowParticles(
            Level level,
            BlockPos pos,
            BlockState state,
            BopFantasyButton.Variant variant,
            boolean pressed
    ) {
        RandomSource random = level.getRandom();
        double[] point = BopFantasyButton.surfacePoint(state, pos, random);
        double[] normal = BopFantasyButton.outwardNormal(state);
        double x = point[0];
        double y = point[1];
        double z = point[2];
        double nx = normal[0];
        double ny = normal[1];
        double nz = normal[2];

        switch (variant) {
            case GLOWSHROOM -> {
                if (pressed && random.nextInt(3) == 0) {
                    SableCompat.addParticle(level, ParticleTypes.GLOW, x, y, z,
                            nx * 0.03 + (random.nextDouble() - 0.5) * 0.025,
                            ny * 0.03 + 0.015,
                            nz * 0.03 + (random.nextDouble() - 0.5) * 0.025);
                } else if (!pressed && random.nextInt(4) == 0) {
                    SableCompat.addParticle(level, BopFantasyButton.GLOWSHROOM_CYAN_DUST, x, y, z,
                            nx * 0.015, ny * 0.015 + 0.01, nz * 0.015);
                }
            }
            case ROSE_QUARTZ -> {
                if (pressed) {
                    if (random.nextInt(4) == 0) {
                        SableCompat.addParticle(level, ParticleTypes.END_ROD, x, y, z,
                                nx * 0.025 + (random.nextDouble() - 0.5) * 0.02,
                                ny * 0.025 + 0.01,
                                nz * 0.025 + (random.nextDouble() - 0.5) * 0.02);
                    }
                    if (random.nextInt(3) == 0) {
                        SableCompat.addParticle(
                                level,
                                random.nextBoolean()
                                        ? BopFantasyButton.ROSE_QUARTZ_DUST
                                        : BopFantasyButton.ROSE_QUARTZ_PEARL_DUST,
                                x, y, z,
                                nx * 0.015, ny * 0.015 + 0.008, nz * 0.015);
                    }
                } else if (random.nextInt(4) == 0) {
                    SableCompat.addParticle(level, BopFantasyButton.ROSE_QUARTZ_PEARL_DUST, x, y, z,
                            nx * 0.01, ny * 0.01, nz * 0.01);
                }
            }
            case FLESH -> {
                if (pressed) {
                    if (random.nextInt(3) == 0) {
                        SableCompat.addParticle(
                                level,
                                random.nextBoolean()
                                        ? BopFantasyButton.FLESH_BLOOD_DUST
                                        : BopFantasyButton.FLESH_DEEP_DUST,
                                x, y, z,
                                nx * 0.018, ny * 0.018 - 0.008, nz * 0.018);
                    }
                    if (random.nextInt(5) == 0) {
                        SableCompat.addParticle(level, ParticleTypes.BUBBLE_POP, x, y, z,
                                nx * 0.02, ny * 0.02 + 0.01, nz * 0.02);
                    }
                } else if (random.nextInt(4) == 0) {
                    SableCompat.addParticle(level, ParticleTypes.CRIMSON_SPORE, x, y, z,
                            nx * 0.01, ny * 0.01, nz * 0.01);
                }
            }
            case BRIMSTONE_FUMAROLE -> {
                if (pressed) {
                    if (random.nextInt(2) == 0) {
                        SableCompat.addParticle(level, ParticleTypes.FLAME, x, y, z,
                                nx * 0.045 + (random.nextDouble() - 0.5) * 0.015,
                                ny * 0.045 + 0.015,
                                nz * 0.045 + (random.nextDouble() - 0.5) * 0.015);
                    }
                    if (random.nextInt(2) == 0) {
                        SableCompat.addParticle(level, ParticleTypes.SMOKE, x, y, z,
                                nx * 0.05 + (random.nextDouble() - 0.5) * 0.02,
                                ny * 0.05 + 0.02,
                                nz * 0.05 + (random.nextDouble() - 0.5) * 0.02);
                    }
                    if (random.nextInt(4) == 0) {
                        SableCompat.addParticle(level, BopFantasyButton.BRIMSTONE_SULFUR_DUST, x, y, z,
                                nx * 0.03, ny * 0.03 + 0.01, nz * 0.03);
                    }
                } else if (random.nextInt(3) == 0) {
                    SableCompat.addParticle(level, ParticleTypes.CAMPFIRE_COSY_SMOKE, x, y, z,
                            nx * 0.025, ny * 0.025 + 0.018, nz * 0.025);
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
        return BopFantasyAnimation.clamp01(lerped / (float) RELEASE_AFTERGLOW_TICKS);
    }

    public boolean isPressedState() {
        return this.lastPressed;
    }
}
