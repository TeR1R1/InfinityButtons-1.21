package net.larsmans.infinitybuttons.compat.friendsandfoes;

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
 * Client-ticked block entity for Friends&amp;Foes oxidized lightning rod buttons.
 * Strictly free of client-only imports for dedicated-server safety.
 */
public class CopperRodBlockEntity extends AbstractAnimatedCompatBlockEntity {

    private static final int RELEASE_AFTERGLOW_TICKS = 14;

    public CopperRodBlockEntity(BlockPos pos, BlockState state) {
        this(FriendsAndFoesBlockEntities.COPPER_ROD_BUTTON.get(), pos, state);
    }

    CopperRodBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(
                type,
                pos,
                state,
                AbstractButton.PRESSED,
                RELEASE_AFTERGLOW_TICKS,
                Math.abs((pos.getX() * 11 + pos.getY() * 5 + pos.getZ() * 19) % 60)
        );
    }

    private static CopperRodButton.Variant resolveVariant(BlockState state) {
        return state.getBlock() instanceof CopperRodButton copperRodButton
                ? copperRodButton.getVariant()
                : CopperRodButton.Variant.EXPOSED;
    }

    @Override
    protected boolean shouldAdvanceAmbientTicks(BlockState state, boolean pressed) {
        return true;
    }

    @Override
    protected float getPressSpeed(BlockState state) {
        return switch (resolveVariant(state)) {
            case EXPOSED -> 0.42f;
            case WEATHERED -> 0.34f;
            case OXIDIZED -> 0.26f;
        };
    }

    @Override
    protected float getReleaseSpeed(BlockState state) {
        return switch (resolveVariant(state)) {
            case EXPOSED -> 0.26f;
            case WEATHERED -> 0.20f;
            case OXIDIZED -> 0.14f;
        };
    }

    @Override
    protected void spawnActiveAndAfterglowParticles(
            Level level,
            BlockPos pos,
            BlockState state,
            boolean pressed
    ) {
        if (!pressed) {
            return;
        }
        RandomSource random = level.getRandom();
        if (random.nextInt(4) != 0) {
            return;
        }
        double[] point = AbstractAnimatedCompatButton.surfacePoint(state, pos, random, 0.28, 0.28, 0.32);
        double[] normal = AbstractAnimatedCompatButton.outwardNormal(state);
        SableCompat.addParticle(
                level,
                ParticleTypes.ELECTRIC_SPARK,
                point[0],
                point[1],
                point[2],
                normal[0] * 0.03 + (random.nextDouble() - 0.5) * 0.02,
                normal[1] * 0.03 + 0.02,
                normal[2] * 0.03 + (random.nextDouble() - 0.5) * 0.02
        );
    }
}
