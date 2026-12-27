package net.larsmans.infinitybuttons.compat.aether;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;

import java.util.Objects;

/**
 * Safely resolves The Aether {@link SoundEvent} instances from the built-in sound registry
 * with vanilla fallbacks so missing or renamed sounds never throw when Aether is absent.
 */
public final class AetherSoundHelper {

    public static final ResourceLocation SOUND_BLUE_AERCLOUD_BOUNCE =
            aetherSoundId("block.aercloud.blue_aercloud_bounce");
    public static final ResourceLocation SOUND_ALTAR_CRACKLE =
            aetherSoundId("block.altar.crackle");
    public static final ResourceLocation SOUND_CHEST_MIMIC_OPEN =
            aetherSoundId("block.chest_mimic.open");
    public static final ResourceLocation SOUND_DUNGEON_TRAP_TRIGGER =
            aetherSoundId("block.dungeon_trap.trigger");

    private AetherSoundHelper() {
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
        ResourceLocation soundId = ResourceLocation.tryBuild(AetherCompat.AETHER_MOD_ID, path);
        return soundId != null ? resolve(soundId, fallback) : fallback;
    }

    public static ResourceLocation aetherSoundId(String path) {
        return ResourceLocation.fromNamespaceAndPath(AetherCompat.AETHER_MOD_ID, path);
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
