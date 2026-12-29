package net.larsmans.infinitybuttons.compat.regionsunexplored;

import net.larsmans.infinitybuttons.compat.core.CompatSoundHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;

/**
 * Sound identifiers and safe vanilla-fallback resolvers for Regions Unexplored compatibility buttons.
 * Delegates all sound ID construction, registry resolution, and pitch jitter to {@link CompatSoundHelper}.
 */
public final class RegionsUnexploredSoundHelper {

    public static final ResourceLocation SOUND_BAOBAB_BUTTON_CLICK_ON =
            CompatSoundHelper.soundId(RegionsUnexploredCompat.REGIONS_UNEXPLORED_MOD_ID, "block.baobab.button_click_on");
    public static final ResourceLocation SOUND_BAOBAB_BUTTON_CLICK_OFF =
            CompatSoundHelper.soundId(RegionsUnexploredCompat.REGIONS_UNEXPLORED_MOD_ID, "block.baobab.button_click_off");
    public static final ResourceLocation SOUND_REDWOOD_BUTTON_CLICK_ON =
            CompatSoundHelper.soundId(RegionsUnexploredCompat.REGIONS_UNEXPLORED_MOD_ID, "block.redwood.button_click_on");
    public static final ResourceLocation SOUND_REDWOOD_BUTTON_CLICK_OFF =
            CompatSoundHelper.soundId(RegionsUnexploredCompat.REGIONS_UNEXPLORED_MOD_ID, "block.redwood.button_click_off");

    private RegionsUnexploredSoundHelper() {
    }

    public static SoundEvent resolveBaobabClickSound(boolean pressed) {
        return pressed
                ? CompatSoundHelper.resolve(SOUND_BAOBAB_BUTTON_CLICK_ON, SoundEvents.WOODEN_BUTTON_CLICK_ON)
                : CompatSoundHelper.resolve(SOUND_BAOBAB_BUTTON_CLICK_OFF, SoundEvents.WOODEN_BUTTON_CLICK_OFF);
    }

    public static SoundEvent resolveRedwoodClickSound(boolean pressed) {
        return pressed
                ? CompatSoundHelper.resolve(SOUND_REDWOOD_BUTTON_CLICK_ON, SoundEvents.WOODEN_BUTTON_CLICK_ON)
                : CompatSoundHelper.resolve(SOUND_REDWOOD_BUTTON_CLICK_OFF, SoundEvents.WOODEN_BUTTON_CLICK_OFF);
    }

    public static float randomPitch(RandomSource random, float basePitch, float spread) {
        return CompatSoundHelper.randomPitch(random, basePitch, spread);
    }
}
