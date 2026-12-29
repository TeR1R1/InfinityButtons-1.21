package net.larsmans.infinitybuttons.compat.core;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;

import java.util.Objects;

/**
 * Shared sound resolution and pitch-jitter utility for optional mod compatibility modules.
 * Resolves {@link SoundEvent} entries lazily from {@link BuiltInRegistries#SOUND_EVENT}
 * with vanilla fallbacks so missing or renamed compat sounds never throw.
 */
public final class CompatSoundHelper {

    private static final float MIN_PITCH = 0.5f;
    private static final float MAX_PITCH = 2.0f;

    private CompatSoundHelper() {
    }

    public static SoundEvent resolve(ResourceLocation soundId, SoundEvent fallback) {
        Objects.requireNonNull(soundId, "soundId");
        Objects.requireNonNull(fallback, "fallback");
        return BuiltInRegistries.SOUND_EVENT.getOptional(soundId).orElse(fallback);
    }

    public static SoundEvent resolvePath(String modId, String path, SoundEvent fallback) {
        Objects.requireNonNull(fallback, "fallback");
        if (modId == null || modId.isBlank() || path == null || path.isBlank()) {
            return fallback;
        }
        ResourceLocation soundId = ResourceLocation.tryBuild(modId, path);
        return soundId != null ? resolve(soundId, fallback) : fallback;
    }

    public static SoundEvent resolveId(String soundId, SoundEvent fallback) {
        Objects.requireNonNull(fallback, "fallback");
        if (soundId == null || soundId.isBlank()) {
            return fallback;
        }
        ResourceLocation id = ResourceLocation.tryParse(soundId);
        return id != null ? resolve(id, fallback) : fallback;
    }

    public static ResourceLocation soundId(String modId, String path) {
        Objects.requireNonNull(modId, "modId");
        Objects.requireNonNull(path, "path");
        return ResourceLocation.fromNamespaceAndPath(modId, path);
    }

    /**
     * Returns {@code basePitch} perturbed uniformly within {@code [-spread * 0.5, +spread * 0.5]},
     * clamped to a safe audible range {@code [0.5f, 2.0f]}.
     */
    public static float randomPitch(RandomSource random, float basePitch, float spread) {
        Objects.requireNonNull(random, "random");
        float jitter = (random.nextFloat() - 0.5f) * Math.max(0.0f, spread);
        return Math.max(MIN_PITCH, Math.min(MAX_PITCH, basePitch + jitter));
    }
}
