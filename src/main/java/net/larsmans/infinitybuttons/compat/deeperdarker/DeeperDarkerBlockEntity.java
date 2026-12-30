package net.larsmans.infinitybuttons.compat.deeperdarker;

import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
import net.larsmans.infinitybuttons.compat.core.AbstractAnimatedCompatBlockEntity;
import net.larsmans.infinitybuttons.compat.core.AbstractAnimatedCompatButton;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Lightweight BlockEntity driving smooth {@code partialTick}-interpolated nonlinear
 * animations, bioluminescent sculk gleam breathing cycles, and active/afterglow sculk
 * particles for Deeper and Darker interactive mechanisms.
 * Strictly free of client-only imports for dedicated-server safety.
 */
public class DeeperDarkerBlockEntity extends AbstractAnimatedCompatBlockEntity {

    private static final int RELEASE_AFTERGLOW_TICKS = 16;

    public DeeperDarkerBlockEntity(BlockPos pos, BlockState state) {
        this(DeeperDarkerBlockEntities.DEEPER_DARKER_BUTTON.get(), pos, state);
    }

    DeeperDarkerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(
                type,
                pos,
                state,
                AbstractButton.PRESSED,
                RELEASE_AFTERGLOW_TICKS,
                Math.abs((pos.getX() * 11 + pos.getY() * 7 + pos.getZ() * 19) % 60)
        );
    }

    private static DeeperDarkerButton.Variant resolveVariant(BlockState state) {
        return state.getBlock() instanceof DeeperDarkerButton ddButton
                ? ddButton.getVariant()
                : DeeperDarkerButton.Variant.SCULK_JAW;
    }

    @Override
    protected boolean shouldAdvanceAmbientTicks(BlockState state, boolean pressed) {
        return this.isActivelyAnimating(pressed) || resolveVariant(state).hasIdleBreathing();
    }

    @Override
    protected float getPressSpeed(BlockState state) {
        return switch (resolveVariant(state)) {
            case SCULK_JAW -> 0.46f;
            case SCULK_TRANSMITTER -> 0.40f;
            case POROUS_SCULK_GLEAM -> 0.30f;
            case ANCIENT_VASE -> 0.36f;
        };
    }

    @Override
    protected float getReleaseSpeed(BlockState state) {
        return switch (resolveVariant(state)) {
            case SCULK_JAW -> 0.20f;
            case SCULK_TRANSMITTER -> 0.24f;
            case POROUS_SCULK_GLEAM -> 0.16f;
            case ANCIENT_VASE -> 0.22f;
        };
    }

    @Override
    protected float getSpinVelocityDegPerTick(
            BlockState state,
            boolean pressed,
            float progress,
            float afterglowFactor
    ) {
        return switch (resolveVariant(state)) {
            case SCULK_TRANSMITTER -> 2.4f * progress;
            case SCULK_JAW, POROUS_SCULK_GLEAM, ANCIENT_VASE -> 0.0f;
        };
    }

    @Override
    protected void spawnActiveAndAfterglowParticles(
            Level level,
            BlockPos pos,
            BlockState state,
            boolean pressed
    ) {
        DeeperDarkerButton.Variant variant = resolveVariant(state);
        RandomSource random = level.getRandom();
        double[] point = AbstractAnimatedCompatButton.surfacePoint(
                state,
                pos,
                random,
                DeeperDarkerButton.SURFACE_OFFSET,
                DeeperDarkerButton.SURFACE_OFFSET,
                DeeperDarkerButton.SURFACE_JITTER
        );
        double[] normal = AbstractAnimatedCompatButton.outwardNormal(state);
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
}
