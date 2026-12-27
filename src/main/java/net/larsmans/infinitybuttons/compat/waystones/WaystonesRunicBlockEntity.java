package net.larsmans.infinitybuttons.compat.waystones;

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
 * animations, staggered coordinate-hashed runic breathing cycles, lock rotations,
 * and post-release afterglow particles for Waystones arcane runic buttons.
 * Strictly free of client-only imports for dedicated-server safety.
 */
public class WaystonesRunicBlockEntity extends BlockEntity {

    private static final int RELEASE_AFTERGLOW_TICKS = 18;

    private float prevAnimProgress;
    private float animProgress;
    private float prevPhaseTicks;
    private float phaseTicks;
    private float prevAmbientTicks;
    private float ambientTicks;
    private boolean lastPressed;
    private int prevAfterglowTicks;
    private int afterglowTicks;

    public WaystonesRunicBlockEntity(BlockPos pos, BlockState state) {
        super(WaystonesBlockEntities.RUNIC_BUTTON.get(), pos, state);
        boolean initialPressed = state.hasProperty(AbstractButton.PRESSED)
                && state.getValue(AbstractButton.PRESSED);
        this.lastPressed = initialPressed;
        this.animProgress = initialPressed ? 1.0f : 0.0f;
        this.prevAnimProgress = this.animProgress;
        this.phaseTicks = 40.0f;
        this.prevPhaseTicks = 40.0f;
        // Phase-offset ambient breathing cycle by BlockPos hash so adjacent runic buttons breathe out of lockstep
        float seedOffset = Math.abs((pos.getX() * 19 + pos.getY() * 11 + pos.getZ() * 23) % 64);
        this.ambientTicks = seedOffset;
        this.prevAmbientTicks = seedOffset;
    }

    public static void clientTick(
            Level level,
            BlockPos pos,
            BlockState state,
            WaystonesRunicBlockEntity blockEntity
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

        WaystonesRunicButton.Variant variant = state.getBlock() instanceof WaystonesRunicButton runicButton
                ? runicButton.getVariant()
                : WaystonesRunicButton.Variant.WAYSTONE;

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

    private static float pressSpeed(WaystonesRunicButton.Variant variant) {
        return switch (variant) {
            case WAYSTONE, DEEPSLATE_WAYSTONE, BLACKSTONE_WAYSTONE, END_STONE_WAYSTONE -> 0.36f;
            case WARP_PLATE_LOCK -> 0.24f;
            case SHARESTONE, PORTSTONE -> 0.40f;
        };
    }

    private static float releaseSpeed(WaystonesRunicButton.Variant variant) {
        return switch (variant) {
            case WAYSTONE, DEEPSLATE_WAYSTONE, BLACKSTONE_WAYSTONE, END_STONE_WAYSTONE -> 0.20f;
            case WARP_PLATE_LOCK -> 0.22f;
            case SHARESTONE, PORTSTONE -> 0.24f;
        };
    }

    private void spawnActiveAndAfterglowParticles(
            Level level,
            BlockPos pos,
            BlockState state,
            WaystonesRunicButton.Variant variant,
            boolean pressed
    ) {
        RandomSource random = level.getRandom();
        double[] point = WaystonesRunicButton.surfacePoint(state, pos, random);
        double[] normal = WaystonesRunicButton.outwardNormal(state);
        double x = point[0];
        double y = point[1];
        double z = point[2];
        double nx = normal[0];
        double ny = normal[1];
        double nz = normal[2];

        switch (variant) {
            case WAYSTONE, DEEPSLATE_WAYSTONE, BLACKSTONE_WAYSTONE, END_STONE_WAYSTONE -> {
                if (pressed && random.nextInt(3) == 0) {
                    SableCompat.addParticle(level, ParticleTypes.PORTAL, x, y, z,
                            nx * 0.04 + (random.nextDouble() - 0.5) * 0.04,
                            ny * 0.04 + 0.015,
                            nz * 0.04 + (random.nextDouble() - 0.5) * 0.04);
                } else if (!pressed && random.nextInt(4) == 0) {
                    SableCompat.addParticle(level, WaystonesRunicButton.ARCANE_VIOLET_DUST, x, y, z,
                            nx * 0.014, ny * 0.014 + 0.008, nz * 0.014);
                }
            }
            case WARP_PLATE_LOCK -> {
                if (pressed) {
                    if (random.nextInt(4) == 0) {
                        SableCompat.addParticle(level, ParticleTypes.ENCHANT, x, y + 0.12, z,
                                nx * 0.02 + (random.nextDouble() - 0.5) * 0.03,
                                ny * 0.02 + 0.02,
                                nz * 0.02 + (random.nextDouble() - 0.5) * 0.03);
                    }
                    if (random.nextInt(3) == 0) {
                        SableCompat.addParticle(level, WaystonesRunicButton.WARP_CYAN_DUST, x, y, z,
                                nx * 0.016, ny * 0.016 + 0.01, nz * 0.016);
                    }
                } else if (random.nextInt(4) == 0) {
                    SableCompat.addParticle(level, WaystonesRunicButton.WARP_CYAN_DUST, x, y, z,
                            nx * 0.01, ny * 0.01, nz * 0.01);
                }
            }
            case SHARESTONE -> {
                if (pressed) {
                    if (random.nextInt(3) == 0) {
                        SableCompat.addParticle(level, ParticleTypes.ENCHANT, x, y + 0.15, z,
                                nx * 0.03 + (random.nextDouble() - 0.5) * 0.04,
                                ny * 0.03 + 0.025,
                                nz * 0.03 + (random.nextDouble() - 0.5) * 0.04);
                    }
                    if (random.nextInt(3) == 0) {
                        SableCompat.addParticle(level, WaystonesRunicButton.SHARESTONE_AMETHYST_DUST, x, y, z,
                                nx * 0.018, ny * 0.018 + 0.01, nz * 0.018);
                    }
                } else if (random.nextInt(4) == 0) {
                    SableCompat.addParticle(level, WaystonesRunicButton.SHARESTONE_AMETHYST_DUST, x, y, z,
                            nx * 0.012, ny * 0.012, nz * 0.012);
                }
            }
            case PORTSTONE -> {
                if (pressed) {
                    if (random.nextInt(3) == 0) {
                        SableCompat.addParticle(level, ParticleTypes.REVERSE_PORTAL, x, y, z,
                                nx * 0.03 + (random.nextDouble() - 0.5) * 0.025,
                                ny * 0.03 + 0.018,
                                nz * 0.03 + (random.nextDouble() - 0.5) * 0.025);
                    }
                    if (random.nextInt(3) == 0) {
                        SableCompat.addParticle(level, WaystonesRunicButton.PORTSTONE_AQUA_DUST, x, y, z,
                                nx * 0.018, ny * 0.018 + 0.01, nz * 0.018);
                    }
                } else if (random.nextInt(4) == 0) {
                    SableCompat.addParticle(level, WaystonesRunicButton.PORTSTONE_AQUA_DUST, x, y, z,
                            nx * 0.012, ny * 0.012, nz * 0.012);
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
        return WaystonesRunicAnimation.clamp01(lerped / (float) RELEASE_AFTERGLOW_TICKS);
    }

    public boolean isPressedState() {
        return this.lastPressed;
    }
}
