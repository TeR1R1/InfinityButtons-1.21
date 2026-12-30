package net.larsmans.infinitybuttons.compat.bop;

import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
import net.larsmans.infinitybuttons.compat.core.AbstractAnimatedCompatBlockEntity;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Lightweight BlockEntity driving smooth {@code partialTick}-interpolated nonlinear
 * animations, breathing bioluminescence/heartbeat cycles, and layered ecological
 * ambient/afterglow particles for Biomes O' Plenty fantasy biome buttons.
 * Strictly free of client-only imports for dedicated-server safety.
 */
public class BopFantasyBlockEntity extends AbstractAnimatedCompatBlockEntity {

    private static final int RELEASE_AFTERGLOW_TICKS = 16;

    public BopFantasyBlockEntity(BlockPos pos, BlockState state) {
        this(BopBlockEntities.FANTASY_BUTTON.get(), pos, state);
    }

    BopFantasyBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        // Phase-offset ambient cycle by BlockPos hash so adjacent buttons breathe organically out of lockstep
        super(
                type,
                pos,
                state,
                AbstractButton.PRESSED,
                RELEASE_AFTERGLOW_TICKS,
                Math.abs((pos.getX() * 13 + pos.getY() * 7 + pos.getZ() * 17) % 60)
        );
    }

    private static BopFantasyButton.Variant resolveVariant(BlockState state) {
        return state.getBlock() instanceof BopFantasyButton fantasyButton
                ? fantasyButton.getVariant()
                : BopFantasyButton.Variant.GLOWSHROOM;
    }

    @Override
    protected float getPressSpeed(BlockState state) {
        return switch (resolveVariant(state)) {
            case GLOWSHROOM -> 0.34f;
            case ROSE_QUARTZ -> 0.42f;
            case FLESH -> 0.22f;
            case BRIMSTONE_FUMAROLE -> 0.48f;
        };
    }

    @Override
    protected float getReleaseSpeed(BlockState state) {
        return switch (resolveVariant(state)) {
            case GLOWSHROOM -> 0.18f;
            case ROSE_QUARTZ -> 0.26f;
            case FLESH -> 0.11f;
            case BRIMSTONE_FUMAROLE -> 0.22f;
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
            case ROSE_QUARTZ -> 1.6f * progress;
            case GLOWSHROOM, FLESH, BRIMSTONE_FUMAROLE -> 0.0f;
        };
    }

    @Override
    protected float getWaveFrequencyCyclesPerTick(
            BlockState state,
            boolean pressed,
            float progress
    ) {
        return switch (resolveVariant(state)) {
            case FLESH -> Mth.lerp(progress, 1.0f / 36.0f, 1.0f / 22.0f);
            case GLOWSHROOM, ROSE_QUARTZ, BRIMSTONE_FUMAROLE -> 0.0f;
        };
    }

    @Override
    protected void spawnActiveAndAfterglowParticles(
            Level level,
            BlockPos pos,
            BlockState state,
            boolean pressed
    ) {
        BopFantasyButton.Variant variant = resolveVariant(state);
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
}
