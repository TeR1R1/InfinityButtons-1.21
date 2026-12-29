package net.larsmans.infinitybuttons.compat.supplementaries;

import net.larsmans.infinitybuttons.compat.core.AbstractMechanismCompatBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Lightweight client-animated {@link AbstractMechanismCompatBlockEntity} for Supplementaries
 * decorative mechanism buttons.
 */
public class SupplementariesMechanismBlockEntity extends AbstractMechanismCompatBlockEntity {

    public SupplementariesMechanismBlockEntity(BlockPos pos, BlockState state) {
        this(SupplementariesBlockEntities.MECHANISM_BUTTON.get(), pos, state);
    }

    SupplementariesMechanismBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected float getInitialPressedTicks() {
        return MechanismAnimationCurves.HOURGLASS_FLIP_DURATION;
    }

    public static void clientTick(
            Level level,
            BlockPos pos,
            BlockState state,
            SupplementariesMechanismBlockEntity blockEntity
    ) {
        AbstractMechanismCompatBlockEntity.clientTick(level, pos, state, blockEntity);
    }
}
