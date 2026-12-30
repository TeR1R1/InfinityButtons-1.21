package net.larsmans.infinitybuttons.compat.aether;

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
 * Lightweight BlockEntity driving smooth {@code partialTick}-interpolated elastic bounce,
 * altar breathing luminance pulses, chest mimic lid opening, and Sable-projected celestial
 * particles for The Aether buttons.
 * Strictly free of client-only imports for dedicated-server safety.
 */
public class AetherCelestialBlockEntity extends AbstractAnimatedCompatBlockEntity {

    private static final int RELEASE_AFTERGLOW_TICKS = 16;

    public AetherCelestialBlockEntity(BlockPos pos, BlockState state) {
        this(AetherBlockEntities.CELESTIAL_BUTTON.get(), pos, state);
    }

    AetherCelestialBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(
                type,
                pos,
                state,
                AbstractButton.PRESSED,
                RELEASE_AFTERGLOW_TICKS,
                Math.abs((pos.getX() * 13 + pos.getY() * 7 + pos.getZ() * 17) % 60)
        );
    }

    private static AetherCelestialButton.Variant resolveVariant(BlockState state) {
        return state.getBlock() instanceof AetherCelestialButton celestialButton
                ? celestialButton.getVariant()
                : AetherCelestialButton.Variant.BLUE_AERCLOUD;
    }

    @Override
    protected boolean shouldAdvanceAmbientTicks(BlockState state, boolean pressed) {
        return this.isActivelyAnimating(pressed) || resolveVariant(state).hasIdleBreathing();
    }

    @Override
    protected float getPressSpeed(BlockState state) {
        return switch (resolveVariant(state)) {
            case BLUE_AERCLOUD -> 0.42f;
            case AETHER_ALTAR -> 0.34f;
            case CHEST_MIMIC -> 0.48f;
        };
    }

    @Override
    protected float getReleaseSpeed(BlockState state) {
        return switch (resolveVariant(state)) {
            case BLUE_AERCLOUD -> 0.24f;
            case AETHER_ALTAR -> 0.20f;
            case CHEST_MIMIC -> 0.32f;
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
            case AETHER_ALTAR -> 1.8f + 2.4f * progress;
            case BLUE_AERCLOUD, CHEST_MIMIC -> 0.0f;
        };
    }

    @Override
    protected void spawnActiveAndAfterglowParticles(
            Level level,
            BlockPos pos,
            BlockState state,
            boolean pressed
    ) {
        AetherCelestialButton.Variant variant = resolveVariant(state);
        RandomSource random = level.getRandom();
        double[] point = AbstractAnimatedCompatButton.surfacePoint(
                state,
                pos,
                random,
                AetherCelestialButton.SURFACE_OFFSET,
                AetherCelestialButton.SURFACE_OFFSET,
                AetherCelestialButton.SURFACE_JITTER
        );
        double[] normal = AbstractAnimatedCompatButton.outwardNormal(state);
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
}
