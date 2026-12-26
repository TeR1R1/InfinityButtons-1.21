package net.larsmans.infinitybuttons.compat.twilightforest;

//? if neoforge {
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

import java.util.Objects;

/**
 * Safely resolves Twilight Forest {@link SoundEvent} instances from the built-in sound registry
 * with vanilla fallbacks so missing or renamed sounds never throw.
 */
public final class TwilightSoundHelper {

    private TwilightSoundHelper() {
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

    public static ResourceLocation tfSoundId(String path) {
        return ResourceLocation.fromNamespaceAndPath(TwilightForestCompat.TWILIGHT_FOREST_MOD_ID, path);
    }
}
//?}
