package net.larsmans.infinitybuttons.compat.chipped;

import net.larsmans.infinitybuttons.block.custom.button.AbstractHorizontalButton;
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
 * Lightweight BlockEntity driving smooth frame-interpolated nonlinear animations
 * and lingering craft afterglow particles for Chipped workbench buttons.
 * Strictly free of client-only imports for dedicated-server safety.
 */
public class ChippedWorkbenchBlockEntity extends BlockEntity {

    private static final float PRESS_SPEED = 0.28f;
    private static final float RELEASE_SPEED = 0.16f;
    private static final int RELEASE_AFTERGLOW_TICKS = 10;

    private float prevAnimProgress;
    private float animProgress;
    private float prevPhaseTicks;
    private float phaseTicks;
    private boolean lastPressed;
    private int afterglowTicks;

    public ChippedWorkbenchBlockEntity(BlockPos pos, BlockState state) {
        super(ChippedBlockEntities.WORKBENCH_BUTTON.get(), pos, state);
        boolean initialPressed = state.hasProperty(AbstractHorizontalButton.PRESSED)
                && state.getValue(AbstractHorizontalButton.PRESSED);
        this.lastPressed = initialPressed;
        this.animProgress = initialPressed ? 1.0f : 0.0f;
        this.prevAnimProgress = this.animProgress;
        this.phaseTicks = 40.0f;
        this.prevPhaseTicks = 40.0f;
    }

    public static void clientTick(
            Level level,
            BlockPos pos,
            BlockState state,
            ChippedWorkbenchBlockEntity blockEntity
    ) {
        blockEntity.tickAnimation(level, pos, state);
    }

    private void tickAnimation(Level level, BlockPos pos, BlockState state) {
        this.prevAnimProgress = this.animProgress;
        this.prevPhaseTicks = this.phaseTicks;

        boolean pressed = state.hasProperty(AbstractHorizontalButton.PRESSED)
                && state.getValue(AbstractHorizontalButton.PRESSED);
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

        if (level.isClientSide && (pressed || this.afterglowTicks > 0)
                && ButtonFeedbackHelper.areInteractionParticlesEnabled()
                && ButtonFeedbackHelper.resolveScaledParticleCount(1) > 0
                && state.getBlock() instanceof ChippedWorkbenchButton workbenchButton) {
            spawnAmbientParticles(level, pos, workbenchButton.getWorkbenchType(), pressed);
        }
    }

    private void spawnAmbientParticles(
            Level level,
            BlockPos pos,
            ChippedWorkbenchButton.WorkbenchType type,
            boolean pressed
    ) {
        RandomSource random = level.getRandom();
        double cx = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.42;
        double cz = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.42;
        double topY = pos.getY() + 1.04;

        switch (type) {
            case ALCHEMY_BENCH -> {
                if (pressed && random.nextInt(3) == 0) {
                    SableCompat.addParticle(level, ParticleTypes.WITCH, cx, topY, cz,
                            (random.nextDouble() - 0.5) * 0.012, 0.032, (random.nextDouble() - 0.5) * 0.012);
                } else if (random.nextInt(5) == 0) {
                    SableCompat.addParticle(level, ParticleTypes.SMOKE, cx, topY, cz, 0.0, 0.018, 0.0);
                }
            }
            case BOTANIST_WORKBENCH -> {
                if (pressed && random.nextInt(4) == 0) {
                    SableCompat.addParticle(level, ParticleTypes.HAPPY_VILLAGER, cx, topY + 0.06, cz,
                            0.0, 0.025, 0.0);
                }
            }
            case CARPENTERS_TABLE -> {
                if (pressed && random.nextInt(4) == 0) {
                    SableCompat.addParticle(level, ParticleTypes.CRIT, cx, topY, cz,
                            (random.nextDouble() - 0.5) * 0.03, 0.025, (random.nextDouble() - 0.5) * 0.03);
                }
            }
            case GLASSBLOWER -> {
                if (pressed) {
                    if (random.nextInt(2) == 0) {
                        SableCompat.addParticle(level, ParticleTypes.FLAME, cx, topY, cz,
                                (random.nextDouble() - 0.5) * 0.012, 0.028, (random.nextDouble() - 0.5) * 0.012);
                    }
                    if (random.nextInt(4) == 0) {
                        SableCompat.addParticle(level, ParticleTypes.SMOKE, cx, topY + 0.05, cz,
                                0.0, 0.022, 0.0);
                    }
                } else if (random.nextInt(4) == 0) {
                    SableCompat.addParticle(level, ParticleTypes.SMOKE, cx, topY, cz, 0.0, 0.016, 0.0);
                }
            }
            case LOOM_TABLE -> {
                if (pressed && random.nextInt(4) == 0) {
                    SableCompat.addParticle(level, ParticleTypes.POOF, cx, topY, cz,
                            (random.nextDouble() - 0.5) * 0.015, 0.016, (random.nextDouble() - 0.5) * 0.015);
                }
            }
            case MASON_TABLE -> {
                if (pressed && random.nextInt(3) == 0) {
                    SableCompat.addParticle(level, ParticleTypes.SMOKE, cx, topY, cz,
                            (random.nextDouble() - 0.5) * 0.02, 0.018, (random.nextDouble() - 0.5) * 0.02);
                }
            }
            case TINKERING_TABLE -> {
                if (pressed && random.nextInt(3) == 0) {
                    SableCompat.addParticle(level, ParticleTypes.ELECTRIC_SPARK, cx, topY + 0.04, cz,
                            (random.nextDouble() - 0.5) * 0.03, 0.03, (random.nextDouble() - 0.5) * 0.03);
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

    public boolean isPressedState() {
        return this.lastPressed;
    }
}
