package net.larsmans.infinitybuttons.compat.exposure;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;

import java.util.Objects;

/**
 * Safely resolves Exposure {@link SoundEvent} instances from the built-in sound registry
 * with vanilla fallbacks so missing or renamed sounds never throw.
 */
public final class ExposureSoundHelper {

    public static final ResourceLocation SOUND_RELEASE_BUTTON_CLICK = exposureSoundId("item.camera.release_button_click");
    public static final ResourceLocation SOUND_SHUTTER_OPEN = exposureSoundId("item.camera.shutter_open");
    public static final ResourceLocation SOUND_SHUTTER_CLOSE = exposureSoundId("item.camera.shutter_close");
    public static final ResourceLocation SOUND_FLASH = exposureSoundId("item.camera.flash");
    public static final ResourceLocation SOUND_FILM_ADVANCE = exposureSoundId("item.camera.film_advance");
    public static final ResourceLocation SOUND_LIGHTROOM_PRINT = exposureSoundId("block.lightroom.print");
    public static final ResourceLocation SOUND_PHOTOGRAPH_FRAME_ROTATE = exposureSoundId("item.photograph_frame.rotate_item");

    private ExposureSoundHelper() {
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
        ResourceLocation soundId = ResourceLocation.tryBuild(ExposureCompat.EXPOSURE_MOD_ID, path);
        return soundId != null ? resolve(soundId, fallback) : fallback;
    }

    public static ResourceLocation exposureSoundId(String path) {
        return ResourceLocation.fromNamespaceAndPath(ExposureCompat.EXPOSURE_MOD_ID, path);
    }

    /**
     * Returns {@code basePitch} perturbed uniformly within {@code [-spread * 0.5, +spread * 0.5]},
     * clamped to a safe audible range {@code [0.5f, 2.0f]}.
     */
    public static float randomPitch(RandomSource random, float basePitch, float spread) {
        float jitter = (random.nextFloat() - 0.5f) * Math.max(0.0f, spread);
        return Math.max(0.5f, Math.min(2.0f, basePitch + jitter));
    }
}
