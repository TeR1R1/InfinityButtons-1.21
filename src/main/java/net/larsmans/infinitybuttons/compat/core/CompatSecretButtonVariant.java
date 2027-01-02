package net.larsmans.infinitybuttons.compat.core;

import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfile;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

/**
 * Shared metadata contract for {@code Variant}-driven mod compatibility secret buttons.
 * Strictly free of client-only imports and optional mod references for dedicated-server
 * and optional-mod isolation safety.
 */
public interface CompatSecretButtonVariant {
    String blockId();

    String disguiseTargetPath();

    int pressTicks();

    ButtonFeedbackProfile feedbackProfile();

    Block fallbackDustBlock();

    default boolean isCutout() {
        return false;
    }

    default boolean isTranslucent() {
        return false;
    }

    default boolean isAnyFaceClickable() {
        return false;
    }

    @Nullable
    default ResourceLocation pressSoundId() {
        return null;
    }

    @Nullable
    default ResourceLocation releaseSoundId() {
        return null;
    }

    @Nullable
    default SoundEvent fallbackPressSound() {
        return null;
    }

    @Nullable
    default SoundEvent fallbackReleaseSound() {
        return null;
    }
}
