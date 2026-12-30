package net.larsmans.infinitybuttons.compat.bumblezone;

import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
import net.larsmans.infinitybuttons.compat.core.AbstractAnimatedCompatBlockEntity;
import net.larsmans.infinitybuttons.compat.core.AbstractAnimatedCompatButton;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Lightweight BlockEntity driving smooth {@code partialTick}-interpolated animations
 * and Sable-projected particles for The Bumblezone buttons.
 * Strictly free of client-only imports for dedicated-server safety.
 */
public class BumblezoneAnimatedBlockEntity extends AbstractAnimatedCompatBlockEntity {

    private static final int RELEASE_AFTERGLOW_TICKS = 18;

    public BumblezoneAnimatedBlockEntity(BlockPos pos, BlockState state) {
        this(BumblezoneBlockEntities.BUMBLEZONE_BUTTON.get(), pos, state);
    }

    BumblezoneAnimatedBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(
                type,
                pos,
                state,
                AbstractButton.PRESSED,
                RELEASE_AFTERGLOW_TICKS,
                Math.abs((pos.getX() * 13 + pos.getY() * 7 + pos.getZ() * 17) % 60)
        );
    }

    private static BumblezoneAnimatedButton.Variant resolveVariant(BlockState state) {
        return state.getBlock() instanceof BumblezoneAnimatedButton button
                ? button.getVariant()
                : BumblezoneAnimatedButton.Variant.GLISTERING_HONEY_CRYSTAL;
    }

    @Override
    protected boolean shouldAdvanceAmbientTicks(BlockState state, boolean pressed) {
        return this.isActivelyAnimating(pressed) || resolveVariant(state).hasIdleBreathing();
    }

    @Override
    protected float getPressSpeed(BlockState state) {
        return switch (resolveVariant(state)) {
            case GLISTERING_HONEY_CRYSTAL -> 0.36f;
            case ROYAL_JELLY -> 0.22f;
            case LUMINESCENT_WAX -> 0.40f;
        };
    }

    @Override
    protected float getReleaseSpeed(BlockState state) {
        return switch (resolveVariant(state)) {
            case GLISTERING_HONEY_CRYSTAL -> 0.22f;
            case ROYAL_JELLY -> 0.09f;
            case LUMINESCENT_WAX -> 0.28f;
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
            case GLISTERING_HONEY_CRYSTAL -> 1.4f + 2.2f * progress;
            case ROYAL_JELLY, LUMINESCENT_WAX -> 0.0f;
        };
    }

    @Override
    protected float getWaveFrequencyCyclesPerTick(
            BlockState state,
            boolean pressed,
            float progress
    ) {
        return switch (resolveVariant(state)) {
            case LUMINESCENT_WAX -> Mth.lerp(progress, 1.0f / 52.0f, 1.0f / 28.0f);
            case GLISTERING_HONEY_CRYSTAL, ROYAL_JELLY -> 0.0f;
        };
    }

    @Override
    protected void spawnActiveAndAfterglowParticles(
            Level level,
            BlockPos pos,
            BlockState state,
            boolean pressed
    ) {
        BumblezoneAnimatedButton.Variant variant = resolveVariant(state);
        RandomSource random = level.getRandom();
        double[] point = AbstractAnimatedCompatButton.surfacePoint(
                state,
                pos,
                random,
                BumblezoneAnimatedButton.SURFACE_OFFSET,
                BumblezoneAnimatedButton.SURFACE_OFFSET,
                BumblezoneAnimatedButton.SURFACE_JITTER
        );
        double[] normal = AbstractAnimatedCompatButton.outwardNormal(state);
        double x = point[0];
        double y = point[1];
        double z = point[2];
        double nx = normal[0];
        double ny = normal[1];
        double nz = normal[2];

        switch (variant) {
            case GLISTERING_HONEY_CRYSTAL -> {
                if (pressed && random.nextInt(3) == 0) {
                    SableCompat.addParticle(level, ParticleTypes.END_ROD, x, y, z,
                            nx * 0.022 + (random.nextDouble() - 0.5) * 0.018,
                            ny * 0.022 + 0.020,
                            nz * 0.022 + (random.nextDouble() - 0.5) * 0.018);
                } else if (!pressed && random.nextInt(4) == 0) {
                    SableCompat.addParticle(level, BumblezoneAnimatedButton.HONEY_CRYSTAL_DUST, x, y, z,
                            nx * 0.014, ny * 0.014 + 0.012, nz * 0.014);
                }
            }
            case ROYAL_JELLY -> {
                if (pressed && random.nextInt(3) == 0) {
                    SableCompat.addParticle(level, ParticleTypes.FALLING_HONEY, x, y, z,
                            nx * 0.012, ny * 0.012 - 0.010, nz * 0.012);
                } else if (!pressed && random.nextInt(4) == 0) {
                    SableCompat.addParticle(level, BumblezoneAnimatedButton.ROYAL_JELLY_DUST, x, y, z,
                            nx * 0.010, ny * 0.010 + 0.008, nz * 0.010);
                }
            }
            case LUMINESCENT_WAX -> {
                if (pressed && random.nextInt(3) == 0) {
                    SableCompat.addParticle(level, ParticleTypes.GLOW, x, y, z,
                            nx * 0.018 + (random.nextDouble() - 0.5) * 0.016,
                            ny * 0.018 + 0.018,
                            nz * 0.018 + (random.nextDouble() - 0.5) * 0.016);
                } else if (!pressed && random.nextInt(4) == 0) {
                    SableCompat.addParticle(level, BumblezoneAnimatedButton.LUMINESCENT_WAX_DUST, x, y, z,
                            nx * 0.012, ny * 0.012 + 0.012, nz * 0.012);
                }
            }
        }
    }
}
