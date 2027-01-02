package net.larsmans.infinitybuttons.compat.mcwlights;

import net.larsmans.infinitybuttons.compat.core.CompatSoundHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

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
        return CompatSoundHelper.resolve(soundId, fallback);
    }

    public static SoundEvent resolvePath(String path, SoundEvent fallback) {
        return CompatSoundHelper.resolvePath(McwLightsCompat.MCW_LIGHTS_MOD_ID, path, fallback);
    }

    public static ResourceLocation mcwLightsSoundId(String path) {
        return CompatSoundHelper.soundId(McwLightsCompat.MCW_LIGHTS_MOD_ID, path);
    }
}
