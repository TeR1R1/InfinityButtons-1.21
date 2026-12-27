package net.larsmans.infinitybuttons.compat.farmersdelight;

import net.larsmans.infinitybuttons.block.custom.button.AbstractHorizontalButton;
import net.larsmans.infinitybuttons.compat.core.AbstractAnimatedCompatBlockEntity;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Lightweight BlockEntity driving smooth frame-interpolated nonlinear animations
 * and lingering culinary afterglow particles for Farmer's Delight kitchen buttons.
 * Strictly free of client-only imports for dedicated-server safety.
 */
public class FarmersDelightKitchenBlockEntity extends AbstractAnimatedCompatBlockEntity {

    private static final float PRESS_SPEED = 0.28f;
    private static final float RELEASE_SPEED = 0.16f;
    private static final int RELEASE_AFTERGLOW_TICKS = 12;

    public FarmersDelightKitchenBlockEntity(BlockPos pos, BlockState state) {
        this(FarmersDelightBlockEntities.KITCHEN_BUTTON.get(), pos, state);
    }

    FarmersDelightKitchenBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, AbstractHorizontalButton.PRESSED, RELEASE_AFTERGLOW_TICKS, 0.0f);
    }

    @Override
    protected float getPressSpeed(BlockState state) {
        return PRESS_SPEED;
    }

    @Override
    protected float getReleaseSpeed(BlockState state) {
        return RELEASE_SPEED;
    }

    @Override
    protected void spawnActiveAndAfterglowParticles(
            Level level,
            BlockPos pos,
            BlockState state,
            boolean pressed
    ) {
        if (!(state.getBlock() instanceof FarmersDelightKitchenButton kitchenButton)) {
            return;
        }
        FarmersDelightKitchenButton.KitchenUtensilType type = kitchenButton.getUtensilType();
        RandomSource random = level.getRandom();
        double cx = pos.getX() + 0.5 + (random.nextDouble() - 0.5) * 0.34;
        double cz = pos.getZ() + 0.5 + (random.nextDouble() - 0.5) * 0.34;

        switch (type) {
            case CUTTING_BOARD -> {
                if (pressed && random.nextInt(5) == 0) {
                    SableCompat.addParticle(level, ParticleTypes.SMOKE, cx, pos.getY() + 0.16, cz, 0.0, 0.012, 0.0);
                }
            }
            case SKILLET -> {
                if (pressed) {
                    if (random.nextInt(2) == 0) {
                        SableCompat.addParticle(level, ParticleTypes.SMOKE, cx, pos.getY() + 0.34, cz,
                                (random.nextDouble() - 0.5) * 0.01, 0.028, (random.nextDouble() - 0.5) * 0.01);
                    }
                    if (random.nextInt(4) == 0) {
                        SableCompat.addParticle(level, ParticleTypes.SMALL_FLAME, cx, pos.getY() + 0.30, cz,
                                (random.nextDouble() - 0.5) * 0.015, 0.022, (random.nextDouble() - 0.5) * 0.015);
                    }
                } else if (random.nextInt(3) == 0) {
                    SableCompat.addParticle(level, ParticleTypes.SMOKE, cx, pos.getY() + 0.28, cz, 0.0, 0.018, 0.0);
                }
            }
            case COOKING_POT -> {
                if (pressed) {
                    if (random.nextInt(2) == 0) {
                        SableCompat.addParticle(level, ParticleTypes.CAMPFIRE_COSY_SMOKE, cx, pos.getY() + 0.86, cz,
                                (random.nextDouble() - 0.5) * 0.008, 0.042, (random.nextDouble() - 0.5) * 0.008);
                    }
                    if (random.nextInt(4) == 0) {
                        SableCompat.addParticle(level, ParticleTypes.CLOUD, cx, pos.getY() + 0.78, cz,
                                (random.nextDouble() - 0.5) * 0.015, 0.024, (random.nextDouble() - 0.5) * 0.015);
                    }
                } else if (random.nextInt(3) == 0) {
                    SableCompat.addParticle(level, ParticleTypes.CAMPFIRE_COSY_SMOKE, cx, pos.getY() + 0.80, cz,
                            0.0, 0.026, 0.0);
                }
            }
        }
    }
}
