package net.larsmans.infinitybuttons.compat.anotherfurniture;

import net.larsmans.infinitybuttons.compat.core.AbstractMechanismCompatBlockEntity;
import net.larsmans.infinitybuttons.compat.core.AbstractMechanismCompatButton;
import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.function.Supplier;

/**
 * Shared base class for interactive Another Furniture decorative mechanism buttons.
 * Resolves Another Furniture sound events and disguise blocks lazily at runtime without
 * hard-depending on any Another Furniture classes, and attaches a lightweight client-ticked
 * {@link AnotherFurnitureMechanismBlockEntity} for smooth BER animations and Sable-projected feedback.
 */
public abstract class AnotherFurnitureMechanismButton extends AbstractMechanismCompatButton {

    protected AnotherFurnitureMechanismButton(
            Properties properties,
            Supplier<Block> disguiseBlock,
            String tooltipKey,
            VoxelShape north,
            VoxelShape east,
            VoxelShape south,
            VoxelShape west,
            VoxelShape northPressed,
            VoxelShape eastPressed,
            VoxelShape southPressed,
            VoxelShape westPressed
    ) {
        super(
                properties,
                disguiseBlock,
                tooltipKey,
                north,
                east,
                south,
                west,
                northPressed,
                eastPressed,
                southPressed,
                westPressed
        );
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AnotherFurnitureMechanismBlockEntity(pos, state);
    }

    @Override
    protected BlockEntityType<? extends AbstractMechanismCompatBlockEntity> getMechanismBlockEntityType() {
        return AnotherFurnitureBlockEntities.MECHANISM_BUTTON.get();
    }

    @Override
    protected float getSoundPitch(boolean pressed) {
        return pressed ? 1.0f : 0.88f;
    }

    public static SoundEvent resolveAnotherFurnitureSound(String soundPath, SoundEvent fallback) {
        return resolveCompatSound(AnotherFurnitureCompat.ANOTHER_FURNITURE_MOD_ID, soundPath, fallback);
    }
}
