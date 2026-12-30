package net.larsmans.infinitybuttons.compat.bwg;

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
 * Lightweight BlockEntity driving smooth {@code partialTick}-interpolated arcane rune
 * pulses, frosted amber shimmer, and Sable-projected afterglow particles for BWG buttons.
 * Strictly free of client-only imports for dedicated-server safety.
 */
public class BwgArcaneBlockEntity extends AbstractAnimatedCompatBlockEntity {

    private static final int RELEASE_AFTERGLOW_TICKS = 18;

    public BwgArcaneBlockEntity(BlockPos pos, BlockState state) {
        this(BwgBlockEntities.BWG_ARCANE_BUTTON.get(), pos, state);
    }

    BwgArcaneBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(
                type,
                pos,
                state,
                AbstractButton.PRESSED,
                RELEASE_AFTERGLOW_TICKS,
                Math.abs((pos.getX() * 13 + pos.getY() * 19 + pos.getZ() * 29) % 60)
        );
    }

    private static BwgArcaneButton.Variant resolveVariant(BlockState state) {
        return state.getBlock() instanceof BwgArcaneButton button
                ? button.getVariant()
                : BwgArcaneButton.Variant.BLUE_ENCHANTED_IMBUED;
    }

    @Override
    protected float getPressSpeed(BlockState state) {
        return switch (resolveVariant(state)) {
            case BLUE_ENCHANTED_IMBUED, GREEN_ENCHANTED_IMBUED -> 0.38f;
            case FROSTED_AMBER -> 0.42f;
        };
    }

    @Override
    protected float getReleaseSpeed(BlockState state) {
        return switch (resolveVariant(state)) {
            case BLUE_ENCHANTED_IMBUED, GREEN_ENCHANTED_IMBUED -> 0.24f;
            case FROSTED_AMBER -> 0.26f;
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
            case BLUE_ENCHANTED_IMBUED, GREEN_ENCHANTED_IMBUED -> 2.2f + 2.2f * progress;
            case FROSTED_AMBER -> 0.0f;
        };
    }

    @Override
    protected void spawnActiveAndAfterglowParticles(
            Level level,
            BlockPos pos,
            BlockState state,
            boolean pressed
    ) {
        BwgArcaneButton.Variant variant = resolveVariant(state);
        RandomSource random = level.getRandom();
        double[] point = AbstractAnimatedCompatButton.surfacePoint(
                state,
                pos,
                random,
                BwgArcaneButton.SURFACE_OFFSET,
                BwgArcaneButton.SURFACE_OFFSET,
                BwgArcaneButton.SURFACE_JITTER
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
                case BLUE_ENCHANTED_IMBUED, GREEN_ENCHANTED_IMBUED -> SableCompat.addParticle(
                        level,
                        ParticleTypes.ENCHANT,
                        x, y, z,
                        nx * 0.020 + (random.nextDouble() - 0.5) * 0.014,
                        ny * 0.020 + 0.016,
                        nz * 0.020 + (random.nextDouble() - 0.5) * 0.014
                );
                case FROSTED_AMBER -> SableCompat.addParticle(
                        level,
                        ParticleTypes.SNOWFLAKE,
                        x, y, z,
                        nx * 0.018 + (random.nextDouble() - 0.5) * 0.014,
                        ny * 0.018 + 0.012,
                        nz * 0.018 + (random.nextDouble() - 0.5) * 0.014
                );
            }
        } else if (!pressed && random.nextInt(3) == 0) {
            SableCompat.addParticle(
                    level,
                    BwgArcaneButton.accentDustFor(variant),
                    x, y, z,
                    nx * 0.014,
                    ny * 0.014 + 0.012,
                    nz * 0.014
            );
        }
    }
}
