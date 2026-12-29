package net.larsmans.infinitybuttons.compat.galosphere;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

import java.util.Objects;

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
        Objects.requireNonNull(soundId, "soundId");
        Objects.requireNonNull(fallback, "fallback");
        //? if >=1.21.4 {
        /*SoundEvent resolved = BuiltInRegistries.SOUND_EVENT.getValue(soundId);
        *///?} else {
        SoundEvent resolved = BuiltInRegistries.SOUND_EVENT.get(soundId);
        //?}
        return resolved != null ? resolved : fallback;
    }

    public static SoundEvent resolvePath(String path, SoundEvent fallback) {
        Objects.requireNonNull(fallback, "fallback");
        if (path == null || path.isBlank()) {
            return fallback;
        }
        ResourceLocation soundId = ResourceLocation.tryBuild(GalosphereCompat.GALOSPHERE_MOD_ID, path);
        return soundId != null ? resolve(soundId, fallback) : fallback;
    }

    public static ResourceLocation galosphereSoundId(String path) {
        return ResourceLocation.fromNamespaceAndPath(GalosphereCompat.GALOSPHERE_MOD_ID, path);
    }
}
