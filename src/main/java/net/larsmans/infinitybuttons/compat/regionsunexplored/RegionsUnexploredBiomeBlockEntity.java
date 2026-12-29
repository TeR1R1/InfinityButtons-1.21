package net.larsmans.infinitybuttons.compat.regionsunexplored;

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
 * Lightweight BlockEntity driving smooth {@code partialTick}-interpolated ash vent pulses,
 * brimwood magma thermal waves, glowing bioshroom breathing cycles, and Sable-projected
 * active/afterglow particles for Regions Unexplored biome buttons.
 * Strictly free of client-only imports for dedicated-server safety.
 */
public class RegionsUnexploredBiomeBlockEntity extends AbstractAnimatedCompatBlockEntity {

    private static final int RELEASE_AFTERGLOW_TICKS = 16;

    public RegionsUnexploredBiomeBlockEntity(BlockPos pos, BlockState state) {
        this(RegionsUnexploredBlockEntities.REGIONS_UNEXPLORED_BIOME_BUTTON.get(), pos, state);
    }

    RegionsUnexploredBiomeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(
                type,
                pos,
                state,
                AbstractButton.PRESSED,
                RELEASE_AFTERGLOW_TICKS,
                Math.abs((pos.getX() * 11 + pos.getY() * 17 + pos.getZ() * 31) % 60)
        );
    }

    private static RegionsUnexploredBiomeButton.Variant resolveVariant(BlockState state) {
        return state.getBlock() instanceof RegionsUnexploredBiomeButton button
                ? button.getVariant()
                : RegionsUnexploredBiomeButton.Variant.ASH_VENT;
    }

    @Override
    protected float getPressSpeed(BlockState state) {
        return switch (resolveVariant(state)) {
            case ASH_VENT -> 0.50f;
            case BRIMWOOD_MAGMA -> 0.34f;
            case GLOWING_BLUE_BIOSHROOM, GLOWING_GREEN_BIOSHROOM, GLOWING_PINK_BIOSHROOM, GLOWING_YELLOW_BIOSHROOM -> 0.38f;
        };
    }

    @Override
    protected float getReleaseSpeed(BlockState state) {
        return switch (resolveVariant(state)) {
            case ASH_VENT -> 0.32f;
            case BRIMWOOD_MAGMA -> 0.22f;
            case GLOWING_BLUE_BIOSHROOM, GLOWING_GREEN_BIOSHROOM, GLOWING_PINK_BIOSHROOM, GLOWING_YELLOW_BIOSHROOM -> 0.24f;
        };
    }

    @Override
    protected void spawnActiveAndAfterglowParticles(
            Level level,
            BlockPos pos,
            BlockState state,
            boolean pressed
    ) {
        RegionsUnexploredBiomeButton.Variant variant = resolveVariant(state);
        RandomSource random = level.getRandom();
        double[] point = AbstractAnimatedCompatButton.surfacePoint(
                state,
                pos,
                random,
                RegionsUnexploredBiomeButton.SURFACE_OFFSET,
                RegionsUnexploredBiomeButton.SURFACE_OFFSET,
                RegionsUnexploredBiomeButton.SURFACE_JITTER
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
                case ASH_VENT -> SableCompat.addParticle(
                        level,
                        ParticleTypes.SMOKE,
                        x, y, z,
                        nx * 0.032 + (random.nextDouble() - 0.5) * 0.014,
                        ny * 0.032 + 0.018,
                        nz * 0.032 + (random.nextDouble() - 0.5) * 0.014
                );
                case BRIMWOOD_MAGMA -> SableCompat.addParticle(
                        level,
                        ParticleTypes.FLAME,
                        x, y, z,
                        nx * 0.024 + (random.nextDouble() - 0.5) * 0.016,
                        ny * 0.024 + 0.018,
                        nz * 0.024 + (random.nextDouble() - 0.5) * 0.016
                );
                case GLOWING_BLUE_BIOSHROOM, GLOWING_GREEN_BIOSHROOM, GLOWING_PINK_BIOSHROOM, GLOWING_YELLOW_BIOSHROOM ->
                        SableCompat.addParticle(
                                level,
                                ParticleTypes.GLOW,
                                x, y, z,
                                nx * 0.018 + (random.nextDouble() - 0.5) * 0.012,
                                ny * 0.018 + 0.012,
                                nz * 0.018 + (random.nextDouble() - 0.5) * 0.012
                        );
            }
        } else if (!pressed && random.nextInt(3) == 0) {
            SableCompat.addParticle(
                    level,
                    RegionsUnexploredBiomeButton.accentDustFor(variant),
                    x, y, z,
                    nx * 0.016,
                    ny * 0.016 + 0.012,
                    nz * 0.016
            );
        }
    }
}
