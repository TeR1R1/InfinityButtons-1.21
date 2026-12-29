package net.larsmans.infinitybuttons.compat.supplementaries;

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
 * Shared base class for interactive Supplementaries decorative mechanism buttons.
 * Resolves Supplementaries sound events and disguise blocks lazily at runtime without
 * hard-depending on any Supplementaries classes, and attaches a lightweight client-ticked
 * {@link SupplementariesMechanismBlockEntity} for nonlinear BER animations and staged audio/particles.
 */
public abstract class SupplementariesMechanismButton extends AbstractMechanismCompatButton {

    protected SupplementariesMechanismButton(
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
        return new SupplementariesMechanismBlockEntity(pos, state);
    }

    @Override
    protected BlockEntityType<? extends AbstractMechanismCompatBlockEntity> getMechanismBlockEntityType() {
        return SupplementariesBlockEntities.MECHANISM_BUTTON.get();
    }

    @Override
    protected float getSoundPitch(boolean pressed) {
        return pressed ? 1.0f : 0.85f;
    }

    public static SoundEvent resolveSupplementariesSound(String soundPath, SoundEvent fallback) {
        return resolveCompatSound(SupplementariesCompat.SUPPLEMENTARIES_MOD_ID, soundPath, fallback);
    }
}
