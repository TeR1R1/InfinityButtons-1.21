package net.larsmans.infinitybuttons.compat.ad_astra;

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
 * Lightweight BlockEntity driving smooth {@code partialTick}-interpolated pneumatic airlock
 * detent, glowing pillar energy pulses, and Sable-projected sci-fi particles for Ad Astra buttons.
 * Strictly free of client-only imports for dedicated-server safety.
 */
public class AdAstraButtonBlockEntity extends AbstractAnimatedCompatBlockEntity {

    private static final int RELEASE_AFTERGLOW_TICKS = 16;

    public AdAstraButtonBlockEntity(BlockPos pos, BlockState state) {
        this(AdAstraBlockEntities.AD_ASTRA_BUTTON.get(), pos, state);
    }

    AdAstraButtonBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(
                type,
                pos,
                state,
                AbstractButton.PRESSED,
                RELEASE_AFTERGLOW_TICKS,
                Math.abs((pos.getX() * 11 + pos.getY() * 17 + pos.getZ() * 23) % 60)
        );
    }

    private static AdAstraButton.Variant resolveVariant(BlockState state) {
        return state.getBlock() instanceof AdAstraButton adAstraButton
                ? adAstraButton.getVariant()
                : AdAstraButton.Variant.DESH_AIRLOCK_CONSOLE;
    }

    @Override
    protected boolean shouldAdvanceAmbientTicks(BlockState state, boolean pressed) {
        return this.isActivelyAnimating(pressed) || resolveVariant(state).isGlowingPillar();
    }

    @Override
    protected float getPressSpeed(BlockState state) {
        return resolveVariant(state).isAirlockConsole() ? 0.44f : 0.38f;
    }

    @Override
    protected float getReleaseSpeed(BlockState state) {
        return resolveVariant(state).isAirlockConsole() ? 0.28f : 0.22f;
    }

    @Override
    protected void spawnActiveAndAfterglowParticles(
            Level level,
            BlockPos pos,
            BlockState state,
            boolean pressed
    ) {
        AdAstraButton.Variant variant = resolveVariant(state);
        RandomSource random = level.getRandom();
        double[] point = AbstractAnimatedCompatButton.surfacePoint(
                state,
                pos,
                random,
                AdAstraButton.SURFACE_OFFSET,
                AdAstraButton.SURFACE_OFFSET,
                AdAstraButton.SURFACE_JITTER
        );
        double[] normal = AbstractAnimatedCompatButton.outwardNormal(state);
        double x = point[0];
        double y = point[1];
        double z = point[2];
        double nx = normal[0];
        double ny = normal[1];
        double nz = normal[2];

        if (variant.isAirlockConsole()) {
            if (pressed && random.nextInt(3) == 0) {
                SableCompat.addParticle(
                        level,
                        ParticleTypes.CLOUD,
                        x, y, z,
                        nx * 0.026 + (random.nextDouble() - 0.5) * 0.016,
                        ny * 0.026 + 0.014,
                        nz * 0.026 + (random.nextDouble() - 0.5) * 0.016
                );
            } else if (!pressed && random.nextInt(4) == 0) {
                SableCompat.addParticle(
                        level,
                        AdAstraButton.accentDustFor(variant),
                        x, y, z,
                        nx * 0.014,
                        ny * 0.014 + 0.010,
                        nz * 0.014
                );
            }
        } else {
            if (pressed && random.nextInt(2) == 0) {
                SableCompat.addParticle(
                        level,
                        ParticleTypes.ELECTRIC_SPARK,
                        x, y, z,
                        nx * 0.024 + (random.nextDouble() - 0.5) * 0.018,
                        ny * 0.024 + 0.018,
                        nz * 0.024 + (random.nextDouble() - 0.5) * 0.018
                );
            } else if (!pressed && random.nextInt(3) == 0) {
                SableCompat.addParticle(
                        level,
                        AdAstraButton.accentDustFor(variant),
                        x, y, z,
                        nx * 0.014,
                        ny * 0.014 + 0.012,
                        nz * 0.014
                );
            }
        }
    }
}
