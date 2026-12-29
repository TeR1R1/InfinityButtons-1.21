package net.larsmans.infinitybuttons.compat.bwg;

import net.larsmans.infinitybuttons.compat.core.CompatSoundHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;

/**
 * Sound identifiers and safe vanilla-fallback resolvers for Oh The Biomes We've Gone compatibility buttons.
 * Delegates all sound ID construction, registry resolution, and pitch jitter to {@link CompatSoundHelper}.
 */
public final class BwgSoundHelper {

    public static final ResourceLocation SOUND_BLIZZARD_START =
            CompatSoundHelper.soundId(BwgCompat.BWG_MOD_ID, "bizzar.blizzard_start");

    private BwgSoundHelper() {
    }

    public static SoundEvent resolveBlizzardStartSound() {
        return CompatSoundHelper.resolve(SOUND_BLIZZARD_START, SoundEvents.AMETHYST_BLOCK_CHIME);
    }

    public static float randomPitch(RandomSource random, float basePitch, float spread) {
        return CompatSoundHelper.randomPitch(random, basePitch, spread);
    }
}
