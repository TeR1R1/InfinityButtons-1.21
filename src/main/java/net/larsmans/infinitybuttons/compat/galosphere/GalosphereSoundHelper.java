package net.larsmans.infinitybuttons.compat.galosphere;

import net.larsmans.infinitybuttons.compat.core.CompatSoundHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

/**
 * Safely resolves Galosphere {@link SoundEvent} instances from the built-in sound registry
 * with vanilla fallbacks so missing or renamed sounds never throw when Galosphere is absent.
 */
public final class GalosphereSoundHelper {

    public static final ResourceLocation SOUND_MONSTROMETER_ACTIVATE =
            galosphereSoundId("block.monstrometer.activate");
    public static final ResourceLocation SOUND_MONSTROMETER_DEACTIVATE =
            galosphereSoundId("block.monstrometer.deactivate");
    public static final ResourceLocation SOUND_COMBUSTION_TABLE_HIT =
            galosphereSoundId("block.combustion_table.hit");
    public static final ResourceLocation SOUND_LUMIERE_PLACE =
            galosphereSoundId("block.lumiere.place");
    public static final ResourceLocation SOUND_ALLURITE_PLACE =
            galosphereSoundId("block.allurite.place");
    public static final ResourceLocation SOUND_PINK_SALT_LAMP_HIT =
            galosphereSoundId("block.pink_salt_lamp.hit");

    private GalosphereSoundHelper() {
    }

    public static SoundEvent resolve(ResourceLocation soundId, SoundEvent fallback) {
        return CompatSoundHelper.resolve(soundId, fallback);
    }

    public static SoundEvent resolvePath(String path, SoundEvent fallback) {
        return CompatSoundHelper.resolvePath(GalosphereCompat.GALOSPHERE_MOD_ID, path, fallback);
    }

    public static ResourceLocation galosphereSoundId(String path) {
        return CompatSoundHelper.soundId(GalosphereCompat.GALOSPHERE_MOD_ID, path);
    }
}
