package net.larsmans.infinitybuttons.compat.farmersdelight;

import net.larsmans.infinitybuttons.block.custom.button.AbstractHorizontalButton;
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
 * Lightweight BlockEntity driving smooth frame-interpolated nonlinear animations
 * and lingering culinary afterglow particles for Farmer's Delight kitchen buttons.
 * Strictly free of client-only imports for dedicated-server safety.
 */
public class FarmersDelightKitchenBlockEntity extends BlockEntity {

    private static final float PRESS_SPEED = 0.28f;
    private static final float RELEASE_SPEED = 0.16f;
    private static final int RELEASE_AFTERGLOW_TICKS = 12;

    private float prevAnimProgress;
    private float animProgress;
    private float prevPhaseTicks;
    private float phaseTicks;
    private boolean lastPressed;
    private int afterglowTicks;

    public FarmersDelightKitchenBlockEntity(BlockPos pos, BlockState state) {
        this(FarmersDelightBlockEntities.KITCHEN_BUTTON.get(), pos, state);
    }

    FarmersDelightKitchenBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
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
            FarmersDelightKitchenBlockEntity blockEntity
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
                && state.getBlock() instanceof FarmersDelightKitchenButton kitchenButton) {
            spawnAmbientParticles(level, pos, kitchenButton.getUtensilType(), pressed);
        }
    }

    private void spawnAmbientParticles(
            Level level,
            BlockPos pos,
            FarmersDelightKitchenButton.KitchenUtensilType type,
            boolean pressed
    ) {
        RandomSource random = level.getRandom();
        double cx = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.34;
        double cz = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.34;

        switch (type) {
            case CUTTING_BOARD -> {
                if (pressed && random.nextInt(5) == 0) {
                    SableCompat.addParticle(level, ParticleTypes.SMOKE, cx, pos.getY() + 0.16, cz, 0.0, 0.012, 0.0);
                }
            }
            case SKILLET -> {
                if (pressed) {
                    if (random.nextInt(2) == 0) {
                        SableCompat.addParticle(level, ParticleTypes.SMOKE, cx, pos.getY() + 0.34, cz,
                                (random.nextDouble() - 0.5) * 0.01, 0.028, (random.nextDouble() - 0.5) * 0.01);
                    }
                    if (random.nextInt(4) == 0) {
                        SableCompat.addParticle(level, ParticleTypes.SMALL_FLAME, cx, pos.getY() + 0.30, cz,
                                (random.nextDouble() - 0.5) * 0.015, 0.022, (random.nextDouble() - 0.5) * 0.015);
                    }
                } else if (random.nextInt(3) == 0) {
                    SableCompat.addParticle(level, ParticleTypes.SMOKE, cx, pos.getY() + 0.28, cz, 0.0, 0.018, 0.0);
                }
            }
            case COOKING_POT -> {
                if (pressed) {
                    if (random.nextInt(2) == 0) {
                        SableCompat.addParticle(level, ParticleTypes.CAMPFIRE_COSY_SMOKE, cx, pos.getY() + 0.86, cz,
                                (random.nextDouble() - 0.5) * 0.008, 0.042, (random.nextDouble() - 0.5) * 0.008);
                    }
                    if (random.nextInt(4) == 0) {
                        SableCompat.addParticle(level, ParticleTypes.CLOUD, cx, pos.getY() + 0.78, cz,
                                (random.nextDouble() - 0.5) * 0.015, 0.024, (random.nextDouble() - 0.5) * 0.015);
                    }
                } else if (random.nextInt(3) == 0) {
                    SableCompat.addParticle(level, ParticleTypes.CAMPFIRE_COSY_SMOKE, cx, pos.getY() + 0.80, cz,
                            0.0, 0.026, 0.0);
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
