package net.larsmans.infinitybuttons.compat.deeperdarker;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;

import java.util.Objects;

/**
 * Safely resolves Deeper and Darker {@link SoundEvent} instances from the built-in sound registry
 * with vanilla fallbacks so missing or renamed sounds never throw.
 */
public final class DeeperDarkerSoundHelper {

    public static final ResourceLocation SOUND_SNAPPER_BITE = ddSoundId("entity.snapper.bite");
    public static final ResourceLocation SOUND_TRANSMITTER_LINK = ddSoundId("item.transmitter.link");
    public static final ResourceLocation SOUND_TRANSMITTER_OPEN = ddSoundId("item.transmitter.open");
    public static final ResourceLocation SOUND_SONIC_BOOM = ddSoundId("item.sonorous_staff.sonic_boom");
    public static final ResourceLocation SOUND_POROUS_GLEAM_SHEAR = ddSoundId("block.porous_sculk_gleam.shear");
    public static final ResourceLocation SOUND_SCULK_GLEAM_HIT = ddSoundId("block.sculk_gleam.hit");
    public static final ResourceLocation SOUND_VASE_HIT = ddSoundId("block.vase.hit");
    public static final ResourceLocation SOUND_PORTAL_GROAN = ddSoundId("ambient.portal.groan");

    private DeeperDarkerSoundHelper() {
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
        ResourceLocation soundId = ResourceLocation.tryBuild(DeeperDarkerCompat.DEEPER_DARKER_MOD_ID, path);
        return soundId != null ? resolve(soundId, fallback) : fallback;
    }

    public static ResourceLocation ddSoundId(String path) {
        return ResourceLocation.fromNamespaceAndPath(DeeperDarkerCompat.DEEPER_DARKER_MOD_ID, path);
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
