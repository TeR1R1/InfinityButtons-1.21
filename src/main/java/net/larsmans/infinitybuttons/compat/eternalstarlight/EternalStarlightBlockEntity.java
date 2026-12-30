package net.larsmans.infinitybuttons.compat.eternalstarlight;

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
 * Lightweight BlockEntity driving smooth {@code partialTick}-interpolated starlight crystal
 * pulses, eclipse core spin, and Sable-projected afterglow particles for Eternal Starlight buttons.
 * Strictly free of client-only imports for dedicated-server safety.
 */
public class EternalStarlightBlockEntity extends AbstractAnimatedCompatBlockEntity {

    private static final int RELEASE_AFTERGLOW_TICKS = 18;

    public EternalStarlightBlockEntity(BlockPos pos, BlockState state) {
        this(EternalStarlightBlockEntities.ETERNAL_STARLIGHT_BUTTON.get(), pos, state);
    }

    EternalStarlightBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(
                type,
                pos,
                state,
                AbstractButton.PRESSED,
                RELEASE_AFTERGLOW_TICKS,
                Math.abs((pos.getX() * 13 + pos.getY() * 19 + pos.getZ() * 29) % 60)
        );
    }

    private static EternalStarlightButton.Variant resolveVariant(BlockState state) {
        return state.getBlock() instanceof EternalStarlightButton button
                ? button.getVariant()
                : EternalStarlightButton.Variant.BLUE_STARLIGHT_CRYSTAL;
    }

    @Override
    protected float getPressSpeed(BlockState state) {
        return switch (resolveVariant(state)) {
            case BLUE_STARLIGHT_CRYSTAL, RED_STARLIGHT_CRYSTAL -> 0.40f;
            case ECLIPSE_CORE -> 0.34f;
            case BLAZING_STARCORE -> 0.42f;
        };
    }

    @Override
    protected float getReleaseSpeed(BlockState state) {
        return switch (resolveVariant(state)) {
            case BLUE_STARLIGHT_CRYSTAL, RED_STARLIGHT_CRYSTAL -> 0.24f;
            case ECLIPSE_CORE -> 0.22f;
            case BLAZING_STARCORE -> 0.26f;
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
            case ECLIPSE_CORE -> 2.2f + 3.0f * progress;
            case BLUE_STARLIGHT_CRYSTAL, RED_STARLIGHT_CRYSTAL, BLAZING_STARCORE -> 0.0f;
        };
    }

    @Override
    protected void spawnActiveAndAfterglowParticles(
            Level level,
            BlockPos pos,
            BlockState state,
            boolean pressed
    ) {
        EternalStarlightButton.Variant variant = resolveVariant(state);
        RandomSource random = level.getRandom();
        double[] point = AbstractAnimatedCompatButton.surfacePoint(
                state,
                pos,
                random,
                EternalStarlightButton.SURFACE_OFFSET,
                EternalStarlightButton.SURFACE_OFFSET,
                EternalStarlightButton.SURFACE_JITTER
        );
        double[] normal = AbstractAnimatedCompatButton.outwardNormal(state);
        double x = point[0];
        double y = point[1];
        double z = point[2];
        double nx = normal[0];
        double ny = normal[1];
        double nz = normal[2];

        if (pressed && random.nextInt(3) == 0) {
            switch (variant) {
                case BLUE_STARLIGHT_CRYSTAL, RED_STARLIGHT_CRYSTAL -> SableCompat.addParticle(
                        level,
                        ParticleTypes.END_ROD,
                        x, y, z,
                        nx * 0.020 + (random.nextDouble() - 0.5) * 0.014,
                        ny * 0.020 + 0.014,
                        nz * 0.020 + (random.nextDouble() - 0.5) * 0.014
                );
                case ECLIPSE_CORE -> SableCompat.addParticle(
                        level,
                        ParticleTypes.PORTAL,
                        x, y, z,
                        nx * 0.022 + (random.nextDouble() - 0.5) * 0.018,
                        ny * 0.022 + 0.016,
                        nz * 0.022 + (random.nextDouble() - 0.5) * 0.018
                );
                case BLAZING_STARCORE -> SableCompat.addParticle(
                        level,
                        ParticleTypes.FLAME,
                        x, y, z,
                        nx * 0.024 + (random.nextDouble() - 0.5) * 0.016,
                        ny * 0.024 + 0.018,
                        nz * 0.024 + (random.nextDouble() - 0.5) * 0.016
                );
            }
        } else if (!pressed && random.nextInt(3) == 0) {
            SableCompat.addParticle(
                    level,
                    EternalStarlightButton.accentDustFor(variant),
                    x, y, z,
                    nx * 0.014,
                    ny * 0.014 + 0.012,
                    nz * 0.014
            );
        }
    }
}
