package net.larsmans.infinitybuttons.compat.exposure;

import net.larsmans.infinitybuttons.block.custom.button.AbstractButton;
import net.larsmans.infinitybuttons.compat.core.AbstractAnimatedCompatBlockEntity;
import net.larsmans.infinitybuttons.compat.core.AbstractAnimatedCompatButton;
import net.larsmans.infinitybuttons.compat.sable.SableCompat;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Lightweight client-only ticking BlockEntity driving smooth {@code partialTick}-interpolated
 * animations, camera flash pulses, and darkroom safelight particles for Exposure optical buttons.
 * Stores no persistent NBT data and performs no server-side ticking.
 */
public class ExposureOpticalBlockEntity extends AbstractAnimatedCompatBlockEntity {

    private static final float PRESS_SPEED = 0.30f;
    private static final float RELEASE_SPEED = 0.18f;
    private static final int RELEASE_AFTERGLOW_TICKS = 14;

    public ExposureOpticalBlockEntity(BlockPos pos, BlockState state) {
        this(ExposureBlockEntities.OPTICAL_BUTTON.get(), pos, state);
    }

    ExposureOpticalBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(
                type,
                pos,
                state,
                AbstractButton.PRESSED,
                RELEASE_AFTERGLOW_TICKS,
                0.0f
        );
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
        RandomSource random = level.getRandom();
        double[] point = AbstractAnimatedCompatButton.surfacePoint(
                state,
                pos,
                random,
                ExposureOpticalButton.VERTICAL_SURFACE_OFFSET,
                ExposureOpticalButton.WALL_SURFACE_OFFSET,
                ExposureOpticalButton.SURFACE_JITTER
        );
        double x = point[0];
        double y = point[1];
        double z = point[2];

        if (pressed && random.nextInt(2) == 0) {
            SableCompat.addParticle(
                    level,
                    ExposureOpticalButton.DARKROOM_RED_DUST,
                    x, y + 0.18, z,
                    (random.nextDouble() - 0.5) * 0.012,
                    0.016 + random.nextDouble() * 0.01,
                    (random.nextDouble() - 0.5) * 0.012
            );
        } else if (!pressed && random.nextInt(4) == 0) {
            SableCompat.addParticle(
                    level,
                    ExposureOpticalButton.DARKROOM_RED_DUST,
                    x, y + 0.14, z,
                    0.0, 0.01, 0.0
            );
        }
    }
}
