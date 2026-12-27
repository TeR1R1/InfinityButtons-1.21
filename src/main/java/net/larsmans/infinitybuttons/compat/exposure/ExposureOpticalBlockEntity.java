package net.larsmans.infinitybuttons.compat.exposure;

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
 * Lightweight client-only ticking BlockEntity driving smooth {@code partialTick}-interpolated
 * animations, camera flash pulses, and darkroom safelight particles for Exposure optical buttons.
 * Stores no persistent NBT data and performs no server-side ticking.
 */
public class ExposureOpticalBlockEntity extends BlockEntity {

    private static final int RELEASE_AFTERGLOW_TICKS = 14;
    private static final int FLASH_PULSE_DURATION = (int) ExposureOpticalAnimation.FLASH_PULSE_TICKS;

    private float prevAnimProgress;
    private float animProgress;
    private float prevPhaseTicks;
    private float phaseTicks;
    private int prevFlashTicks;
    private int flashTicks;
    private int prevAfterglowTicks;
    private int afterglowTicks;
    private boolean lastPressed;

    public ExposureOpticalBlockEntity(BlockPos pos, BlockState state) {
        super(ExposureBlockEntities.OPTICAL_BUTTON.get(), pos, state);
        boolean initialPressed = state.hasProperty(AbstractButton.PRESSED)
                && state.getValue(AbstractButton.PRESSED);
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
            ExposureOpticalBlockEntity blockEntity
    ) {
        blockEntity.tickAnimation(level, pos, state);
    }

    private void tickAnimation(Level level, BlockPos pos, BlockState state) {
        this.prevAnimProgress = this.animProgress;
        this.prevPhaseTicks = this.phaseTicks;
        this.prevFlashTicks = this.flashTicks;
        this.prevAfterglowTicks = this.afterglowTicks;

        boolean pressed = state.hasProperty(AbstractButton.PRESSED)
                && state.getValue(AbstractButton.PRESSED);
        ExposureOpticalButton.Variant variant = state.getBlock() instanceof ExposureOpticalButton opticalButton
                ? opticalButton.getVariant()
                : ExposureOpticalButton.Variant.CAMERA_SHUTTER;

        if (pressed != this.lastPressed) {
            this.lastPressed = pressed;
            this.phaseTicks = 0.0f;
            this.prevPhaseTicks = 0.0f;
            if (pressed && variant == ExposureOpticalButton.Variant.CAMERA_SHUTTER) {
                this.flashTicks = FLASH_PULSE_DURATION;
                this.prevFlashTicks = FLASH_PULSE_DURATION;
            } else if (!pressed) {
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

        if (this.flashTicks > 0) {
            this.flashTicks--;
        }
        if (this.afterglowTicks > 0) {
            this.afterglowTicks--;
        }

        if (level.isClientSide && ButtonFeedbackHelper.areInteractionParticlesEnabled()
                && ButtonFeedbackHelper.resolveScaledParticleCount(1) > 0
                && (pressed || this.flashTicks > 0 || this.afterglowTicks > 0)) {
            spawnActiveAndAfterglowParticles(level, pos, state, variant, pressed);
        }
    }

    private static float pressSpeed(ExposureOpticalButton.Variant variant) {
        return switch (variant) {
            case CAMERA_SHUTTER -> 0.50f;
            case LIGHTROOM_PRINT -> 0.30f;
            case PHOTOGRAPH_FRAME_SECRET -> 0.34f;
        };
    }

    private static float releaseSpeed(ExposureOpticalButton.Variant variant) {
        return switch (variant) {
            case CAMERA_SHUTTER -> 0.24f;
            case LIGHTROOM_PRINT -> 0.18f;
            case PHOTOGRAPH_FRAME_SECRET -> 0.20f;
        };
    }

    private void spawnActiveAndAfterglowParticles(
            Level level,
            BlockPos pos,
            BlockState state,
            ExposureOpticalButton.Variant variant,
            boolean pressed
    ) {
        RandomSource random = level.getRandom();
        double[] point = ExposureOpticalButton.surfacePoint(state, pos, random);
        double[] normal = ExposureOpticalButton.outwardNormal(state);
        double x = point[0];
        double y = point[1];
        double z = point[2];
        double nx = normal[0];
        double ny = normal[1];
        double nz = normal[2];

        switch (variant) {
            case CAMERA_SHUTTER -> {
                if (this.flashTicks > 0) {
                    SableCompat.addParticle(
                            level,
                            ParticleTypes.END_ROD,
                            x, y, z,
                            nx * 0.045 + (random.nextDouble() - 0.5) * 0.03,
                            ny * 0.045 + (random.nextDouble() - 0.5) * 0.03,
                            nz * 0.045 + (random.nextDouble() - 0.5) * 0.03
                    );
                } else if (pressed && random.nextInt(4) == 0) {
                    SableCompat.addParticle(
                            level,
                            ExposureOpticalButton.FLASH_WHITE_DUST,
                            x, y, z,
                            nx * 0.015, ny * 0.015 + 0.01, nz * 0.015
                    );
                }
            }
            case LIGHTROOM_PRINT -> {
                if (pressed && random.nextInt(2) == 0) {
                    SableCompat.addParticle(
                            level,
                            ExposureOpticalButton.DARKROOM_RED_DUST,
                            x, y + 0.18, z,
                            (random.nextDouble() - 0.5) * 0.012,
                            0.016 + random.nextDouble() * 0.01,
                            (random.nextDouble() - 0.5) * 0.012
                    );
                } else if (!pressed && this.afterglowTicks > 0 && random.nextInt(4) == 0) {
                    SableCompat.addParticle(
                            level,
                            ExposureOpticalButton.DARKROOM_RED_DUST,
                            x, y + 0.14, z,
                            0.0, 0.01, 0.0
                    );
                }
            }
            case PHOTOGRAPH_FRAME_SECRET -> {
                if (pressed && random.nextInt(5) == 0) {
                    SableCompat.addParticle(
                            level,
                            ExposureOpticalButton.FRAME_MOTE_DUST,
                            x, y, z,
                            nx * 0.012, -0.008, nz * 0.012
                    );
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

    public float getInterpolatedFlashTicks(float partialTick) {
        return Mth.lerp(partialTick, (float) this.prevFlashTicks, (float) this.flashTicks);
    }

    public float getAfterglowFactor(float partialTick) {
        float lerped = Mth.lerp(partialTick, (float) this.prevAfterglowTicks, (float) this.afterglowTicks);
        return ExposureOpticalAnimation.clamp01(lerped / (float) RELEASE_AFTERGLOW_TICKS);
    }

    public boolean isPressedState() {
        return this.lastPressed;
    }
}
