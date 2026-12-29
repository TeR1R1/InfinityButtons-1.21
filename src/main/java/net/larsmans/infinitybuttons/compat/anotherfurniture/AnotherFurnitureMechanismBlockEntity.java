package net.larsmans.infinitybuttons.compat.anotherfurniture;

import net.larsmans.infinitybuttons.compat.core.AbstractMechanismCompatBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Lightweight client-animated {@link AbstractMechanismCompatBlockEntity} for Another Furniture
 * interactive mechanism buttons.
 */
public class AnotherFurnitureMechanismBlockEntity extends AbstractMechanismCompatBlockEntity {

    public AnotherFurnitureMechanismBlockEntity(BlockPos pos, BlockState state) {
        this(AnotherFurnitureBlockEntities.MECHANISM_BUTTON.get(), pos, state);
    }

    AnotherFurnitureMechanismBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected float getInitialPressedTicks() {
        return AnotherFurnitureAnimationCurves.SERVICE_BELL_PRESS_DURATION;
    }

    public static void clientTick(
            Level level,
            BlockPos pos,
            BlockState state,
            AnotherFurnitureMechanismBlockEntity blockEntity
    ) {
        AbstractMechanismCompatBlockEntity.clientTick(level, pos, state, blockEntity);
    }
}
