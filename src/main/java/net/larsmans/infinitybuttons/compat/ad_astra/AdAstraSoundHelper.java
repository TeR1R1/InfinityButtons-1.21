package net.larsmans.infinitybuttons.compat.ad_astra;

import net.larsmans.infinitybuttons.compat.core.CompatSoundHelper;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.RandomSource;

/**
 * Sound identifiers and safe vanilla-fallback resolvers for Ad Astra compatibility buttons.
 * Delegates all resolution and pitch jitter to {@link CompatSoundHelper}.
 */
public final class AdAstraSoundHelper {

    public static final ResourceLocation SOUND_SLIDING_DOOR_OPEN =
            CompatSoundHelper.soundId(AdAstraCompat.AD_ASTRA_MOD_ID, "sliding_door_open");
    public static final ResourceLocation SOUND_SLIDING_DOOR_CLOSE =
            CompatSoundHelper.soundId(AdAstraCompat.AD_ASTRA_MOD_ID, "sliding_door_close");
    public static final ResourceLocation SOUND_OXYGEN_INTAKE =
            CompatSoundHelper.soundId(AdAstraCompat.AD_ASTRA_MOD_ID, "oxygen_intake");
    public static final ResourceLocation SOUND_OXYGEN_OUTTAKE =
            CompatSoundHelper.soundId(AdAstraCompat.AD_ASTRA_MOD_ID, "oxygen_outtake");

    private AdAstraSoundHelper() {
    }

    public static SoundEvent resolveSlidingDoorSound(boolean open) {
        return open
                ? CompatSoundHelper.resolve(SOUND_SLIDING_DOOR_OPEN, SoundEvents.IRON_DOOR_OPEN)
                : CompatSoundHelper.resolve(SOUND_SLIDING_DOOR_CLOSE, SoundEvents.IRON_DOOR_CLOSE);
    }

    public static SoundEvent resolveOxygenSound(boolean intake) {
        return intake
                ? CompatSoundHelper.resolve(SOUND_OXYGEN_INTAKE, SoundEvents.PISTON_EXTEND)
                : CompatSoundHelper.resolve(SOUND_OXYGEN_OUTTAKE, SoundEvents.PISTON_CONTRACT);
    }

    public static float randomPitch(RandomSource random, float basePitch, float spread) {
        return CompatSoundHelper.randomPitch(random, basePitch, spread);
    }
}
