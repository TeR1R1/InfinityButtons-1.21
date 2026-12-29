package net.larsmans.infinitybuttons.compat.mcwlights;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

import java.util.Objects;

/**
 * Safely resolves Macaw's Lights and Lamps {@link SoundEvent} instances from the built-in
 * sound registry with vanilla fallbacks so missing or renamed sounds never throw.
 */
public final class McwLightsSoundHelper {

    public static final ResourceLocation SOUND_LIGHT_SWITCH = mcwLightsSoundId("block.light_switch");
    public static final ResourceLocation SOUND_TORCH_ON = mcwLightsSoundId("block.torch_on");

    private McwLightsSoundHelper() {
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
        ResourceLocation soundId = ResourceLocation.tryBuild(McwLightsCompat.MCW_LIGHTS_MOD_ID, path);
        return soundId != null ? resolve(soundId, fallback) : fallback;
    }

    public static ResourceLocation mcwLightsSoundId(String path) {
        return ResourceLocation.fromNamespaceAndPath(McwLightsCompat.MCW_LIGHTS_MOD_ID, path);
    }
}
