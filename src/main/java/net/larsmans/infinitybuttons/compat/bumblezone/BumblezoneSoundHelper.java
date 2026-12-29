package net.larsmans.infinitybuttons.compat.bumblezone;

import net.larsmans.infinitybuttons.compat.core.CompatSoundHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;

/**
 * Sound identifiers and safe vanilla-fallback resolvers for The Bumblezone compatibility buttons.
 * Delegates all sound ID construction, registry resolution, and pitch jitter to {@link CompatSoundHelper}.
 */
public final class BumblezoneSoundHelper {

    public static final ResourceLocation SOUND_HONEY_CRYSTAL_CHIME =
            CompatSoundHelper.soundId(
                    BumblezoneCompat.BUMBLEZONE_MOD_ID,
                    "block.the_bumblezone.honey_crystal_block.chime"
            );
    public static final ResourceLocation SOUND_ROYAL_JELLY_SLIDE =
            CompatSoundHelper.soundId(
                    BumblezoneCompat.BUMBLEZONE_MOD_ID,
                    "block.the_bumblezone.royal_jelly_block.slide"
            );

    private BumblezoneSoundHelper() {
    }

    public static SoundEvent resolveHoneyCrystalChime() {
        return CompatSoundHelper.resolve(SOUND_HONEY_CRYSTAL_CHIME, SoundEvents.AMETHYST_BLOCK_CHIME);
    }

    public static SoundEvent resolveRoyalJellySlide() {
        return CompatSoundHelper.resolve(SOUND_ROYAL_JELLY_SLIDE, SoundEvents.HONEY_BLOCK_SLIDE);
    }

    public static float randomPitch(RandomSource random, float basePitch, float spread) {
        return CompatSoundHelper.randomPitch(random, basePitch, spread);
    }
}
