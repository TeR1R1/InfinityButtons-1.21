package net.larsmans.infinitybuttons.compat.eternalstarlight;

import net.larsmans.infinitybuttons.compat.core.CompatSoundHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;

/**
 * Sound identifiers and safe vanilla-fallback resolvers for Eternal Starlight compatibility buttons.
 * Delegates all sound ID construction, registry resolution, and pitch jitter to {@link CompatSoundHelper}.
 */
public final class EternalStarlightSoundHelper {

    public static final ResourceLocation SOUND_ETHER_TRANSFORM =
            CompatSoundHelper.soundId(EternalStarlightCompat.ETERNAL_STARLIGHT_MOD_ID, "block.ether.transform");
    public static final ResourceLocation SOUND_GOLEM_PREPARE_CHARGE =
            CompatSoundHelper.soundId(EternalStarlightCompat.ETERNAL_STARLIGHT_MOD_ID, "entity.starlight_golem.prepare_charge");
    public static final ResourceLocation SOUND_GOLEM_PREPARE_BEAM =
            CompatSoundHelper.soundId(EternalStarlightCompat.ETERNAL_STARLIGHT_MOD_ID, "entity.starlight_golem.prepare_beam");
    public static final ResourceLocation SOUND_STARFIRE_WHOOSH =
            CompatSoundHelper.soundId(EternalStarlightCompat.ETERNAL_STARLIGHT_MOD_ID, "entity.starfire.whoosh");

    private EternalStarlightSoundHelper() {
    }

    public static SoundEvent resolveEtherTransformSound() {
        return CompatSoundHelper.resolve(SOUND_ETHER_TRANSFORM, SoundEvents.AMETHYST_BLOCK_CHIME);
    }

    public static SoundEvent resolveGolemPrepareChargeSound() {
        return CompatSoundHelper.resolve(SOUND_GOLEM_PREPARE_CHARGE, SoundEvents.BEACON_ACTIVATE);
    }

    public static SoundEvent resolveGolemPrepareBeamSound() {
        return CompatSoundHelper.resolve(SOUND_GOLEM_PREPARE_BEAM, SoundEvents.BEACON_DEACTIVATE);
    }

    public static SoundEvent resolveStarfireWhooshSound() {
        return CompatSoundHelper.resolve(SOUND_STARFIRE_WHOOSH, SoundEvents.BLAZE_SHOOT);
    }

    public static float randomPitch(RandomSource random, float basePitch, float spread) {
        return CompatSoundHelper.randomPitch(random, basePitch, spread);
    }
}
