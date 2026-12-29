package net.larsmans.infinitybuttons.compat.exposure;

import net.larsmans.infinitybuttons.compat.core.CompatSoundHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Sound identifiers for Exposure compatibility buttons.
 * Resolve these via {@link CompatSoundHelper#resolve(ResourceLocation, net.minecraft.sounds.SoundEvent)}.
 */
public final class ExposureSoundHelper {

    public static final ResourceLocation SOUND_SHUTTER_OPEN =
            CompatSoundHelper.soundId(ExposureCompat.EXPOSURE_MOD_ID, "item.camera.shutter_open");
    public static final ResourceLocation SOUND_FILM_ADVANCE =
            CompatSoundHelper.soundId(ExposureCompat.EXPOSURE_MOD_ID, "item.camera.film_advance");
    public static final ResourceLocation SOUND_LIGHTROOM_PRINT =
            CompatSoundHelper.soundId(ExposureCompat.EXPOSURE_MOD_ID, "block.lightroom.print");

    private ExposureSoundHelper() {
    }
}
