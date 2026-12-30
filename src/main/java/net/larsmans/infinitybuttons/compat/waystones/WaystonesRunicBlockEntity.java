package net.larsmans.infinitybuttons.compat.waystones;

import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
import net.larsmans.infinitybuttons.compat.core.AbstractAnimatedCompatBlockEntity;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Lightweight BlockEntity driving smooth {@code partialTick}-interpolated nonlinear
 * animations, staggered coordinate-hashed runic breathing cycles, lock rotations,
 * and post-release afterglow particles for Waystones arcane runic buttons.
 * Strictly free of client-only imports for dedicated-server safety.
 */
public class WaystonesRunicBlockEntity extends AbstractAnimatedCompatBlockEntity {

    private static final int RELEASE_AFTERGLOW_TICKS = 18;

    public WaystonesRunicBlockEntity(BlockPos pos, BlockState state) {
        this(WaystonesBlockEntities.RUNIC_BUTTON.get(), pos, state);
    }

    WaystonesRunicBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        // Phase-offset ambient breathing cycle by BlockPos hash so adjacent runic buttons breathe out of lockstep
        super(
                type,
                pos,
                state,
                AbstractButton.PRESSED,
                RELEASE_AFTERGLOW_TICKS,
                Math.abs((pos.getX() * 19 + pos.getY() * 11 + pos.getZ() * 23) % 64)
        );
    }

    private static WaystonesRunicButton.Variant resolveVariant(BlockState state) {
        return state.getBlock() instanceof WaystonesRunicButton runicButton
                ? runicButton.getVariant()
                : WaystonesRunicButton.Variant.WAYSTONE;
    }

    @Override
    protected float getPressSpeed(BlockState state) {
        return switch (resolveVariant(state)) {
            case WAYSTONE, DEEPSLATE_WAYSTONE, BLACKSTONE_WAYSTONE, END_STONE_WAYSTONE -> 0.36f;
            case WARP_PLATE_LOCK -> 0.24f;
            case SHARESTONE, PORTSTONE -> 0.40f;
        };
    }

    @Override
    protected float getReleaseSpeed(BlockState state) {
        return switch (resolveVariant(state)) {
            case WAYSTONE, DEEPSLATE_WAYSTONE, BLACKSTONE_WAYSTONE, END_STONE_WAYSTONE -> 0.20f;
            case WARP_PLATE_LOCK -> 0.22f;
            case SHARESTONE, PORTSTONE -> 0.24f;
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
            case SHARESTONE, PORTSTONE -> 2.2f * (progress + 0.4f * afterglowFactor);
            case WAYSTONE, DEEPSLATE_WAYSTONE, BLACKSTONE_WAYSTONE, END_STONE_WAYSTONE, WARP_PLATE_LOCK -> 0.0f;
        };
    }

    @Override
    protected void spawnActiveAndAfterglowParticles(
            Level level,
            BlockPos pos,
            BlockState state,
            boolean pressed
    ) {
        WaystonesRunicButton.Variant variant = resolveVariant(state);
        RandomSource random = level.getRandom();
        double[] point = WaystonesRunicButton.surfacePoint(state, pos, random);
        double[] normal = WaystonesRunicButton.outwardNormal(state);
        double x = point[0];
        double y = point[1];
        double z = point[2];
        double nx = normal[0];
        double ny = normal[1];
        double nz = normal[2];

        switch (variant) {
            case WAYSTONE, DEEPSLATE_WAYSTONE, BLACKSTONE_WAYSTONE, END_STONE_WAYSTONE -> {
                if (pressed && random.nextInt(3) == 0) {
                    SableCompat.addParticle(level, ParticleTypes.PORTAL, x, y, z,
                            nx * 0.04 + (random.nextDouble() - 0.5) * 0.04,
                            ny * 0.04 + 0.015,
                            nz * 0.04 + (random.nextDouble() - 0.5) * 0.04);
                } else if (!pressed && random.nextInt(4) == 0) {
                    SableCompat.addParticle(level, WaystonesRunicButton.ARCANE_VIOLET_DUST, x, y, z,
                            nx * 0.014, ny * 0.014 + 0.008, nz * 0.014);
                }
            }
            case WARP_PLATE_LOCK -> {
                if (pressed) {
                    if (random.nextInt(4) == 0) {
                        SableCompat.addParticle(level, ParticleTypes.ENCHANT, x, y + 0.12, z,
                                nx * 0.02 + (random.nextDouble() - 0.5) * 0.03,
                                ny * 0.02 + 0.02,
                                nz * 0.02 + (random.nextDouble() - 0.5) * 0.03);
                    }
                    if (random.nextInt(3) == 0) {
                        SableCompat.addParticle(level, WaystonesRunicButton.WARP_CYAN_DUST, x, y, z,
                                nx * 0.016, ny * 0.016 + 0.01, nz * 0.016);
                    }
                } else if (random.nextInt(4) == 0) {
                    SableCompat.addParticle(level, WaystonesRunicButton.WARP_CYAN_DUST, x, y, z,
                            nx * 0.01, ny * 0.01, nz * 0.01);
                }
            }
            case SHARESTONE -> {
                if (pressed) {
                    if (random.nextInt(3) == 0) {
                        SableCompat.addParticle(level, ParticleTypes.ENCHANT, x, y + 0.15, z,
                                nx * 0.03 + (random.nextDouble() - 0.5) * 0.04,
                                ny * 0.03 + 0.025,
                                nz * 0.03 + (random.nextDouble() - 0.5) * 0.04);
                    }
                    if (random.nextInt(3) == 0) {
                        SableCompat.addParticle(level, WaystonesRunicButton.SHARESTONE_AMETHYST_DUST, x, y, z,
                                nx * 0.018, ny * 0.018 + 0.01, nz * 0.018);
                    }
                } else if (random.nextInt(4) == 0) {
                    SableCompat.addParticle(level, WaystonesRunicButton.SHARESTONE_AMETHYST_DUST, x, y, z,
                            nx * 0.012, ny * 0.012, nz * 0.012);
                }
            }
            case PORTSTONE -> {
                if (pressed) {
                    if (random.nextInt(3) == 0) {
                        SableCompat.addParticle(level, ParticleTypes.REVERSE_PORTAL, x, y, z,
                                nx * 0.03 + (random.nextDouble() - 0.5) * 0.025,
                                ny * 0.03 + 0.018,
                                nz * 0.03 + (random.nextDouble() - 0.5) * 0.025);
                    }
                    if (random.nextInt(3) == 0) {
                        SableCompat.addParticle(level, WaystonesRunicButton.PORTSTONE_AQUA_DUST, x, y, z,
                                nx * 0.018, ny * 0.018 + 0.01, nz * 0.018);
                    }
                } else if (random.nextInt(4) == 0) {
                    SableCompat.addParticle(level, WaystonesRunicButton.PORTSTONE_AQUA_DUST, x, y, z,
                            nx * 0.012, ny * 0.012, nz * 0.012);
                }
            }
        }
    }
}
