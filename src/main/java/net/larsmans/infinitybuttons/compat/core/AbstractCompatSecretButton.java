package net.larsmans.infinitybuttons.compat.core;

import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.Objects;
import java.util.function.Supplier;

/**
 * Shared base class for {@link CompatSecretButtonVariant}-driven mod compatibility secret buttons.
 * Centralizes variant storage, non-recessed pressed model behavior, press duration, dust-block
 * fallback resolution, clickable-face policy, render-layer flags, and safe compat click-sound
 * resolution while remaining strictly free of client-only and optional-mod imports.
 *
 * @param <V> the concrete variant enum implementing {@link CompatSecretButtonVariant}
 */
public abstract class AbstractCompatSecretButton<V extends Enum<V> & CompatSecretButtonVariant>
        extends AbstractSecretButton {

    protected final V variant;

    protected AbstractCompatSecretButton(
            Properties properties,
            V variant,
            VoxelShape shape,
            Supplier<Block> jadeBlockSupplier
    ) {
        this(properties, variant, shape, shape, shape, shape, shape, jadeBlockSupplier);
    }

    protected AbstractCompatSecretButton(
            Properties properties,
            V variant,
            VoxelShape north,
            VoxelShape east,
            VoxelShape south,
            VoxelShape west,
            VoxelShape off,
            Supplier<Block> jadeBlockSupplier
    ) {
        super(
                properties,
                north,
                east,
                south,
                west,
                off,
                jadeBlockSupplier,
                Objects.requireNonNull(variant, "variant").feedbackProfile()
        );
        this.variant = variant;
    }

    public V getVariant() {
        return this.variant;
    }

    public boolean isCutout() {
        return this.variant.isCutout();
    }

    public boolean isTranslucent() {
        return this.variant.isTranslucent();
    }

    @Override
    public boolean isClickableFace(BlockState state, Direction hitFace) {
        return this.variant.isAnyFaceClickable() || super.isClickableFace(state, hitFace);
    }

    @Override
    public boolean hasRecessedPressedModel() {
        return false;
    }

    @Override
    public int getPressTicks() {
        return this.variant.pressTicks();
    }

    @Override
    public Block resolveDustBlock() {
        Block jade = this.getJadeBlock();
        if (jade != null && jade != Blocks.AIR) {
            return jade;
        }
        return this.variant.fallbackDustBlock();
    }

    @Override
    public SoundEvent getClickSound(boolean pressed) {
        ResourceLocation soundId = pressed ? this.variant.pressSoundId() : this.variant.releaseSoundId();
        SoundEvent fallback = pressed ? this.variant.fallbackPressSound() : this.variant.fallbackReleaseSound();
        if (fallback == null) {
            fallback = pressed ? SoundEvents.STONE_BUTTON_CLICK_ON : SoundEvents.STONE_BUTTON_CLICK_OFF;
        }
        return soundId != null ? CompatSoundHelper.resolve(soundId, fallback) : fallback;
    }
}
