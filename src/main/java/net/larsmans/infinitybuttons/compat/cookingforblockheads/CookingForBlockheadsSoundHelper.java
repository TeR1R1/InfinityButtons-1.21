package net.larsmans.infinitybuttons.compat.cookingforblockheads;

import net.larsmans.infinitybuttons.compat.core.CompatSoundHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Sound identifiers for Cooking for Blockheads compatibility buttons.
 * Resolve these via {@link CompatSoundHelper#resolve(ResourceLocation, net.minecraft.sounds.SoundEvent)}.
 */
public final class CookingForBlockheadsSoundHelper {

    public static final ResourceLocation SOUND_TOASTER_START =
            CompatSoundHelper.soundId(CookingForBlockheadsCompat.COOKING_FOR_BLOCKHEADS_MOD_ID, "toaster_start");
    public static final ResourceLocation SOUND_TOASTER_STOP =
            CompatSoundHelper.soundId(CookingForBlockheadsCompat.COOKING_FOR_BLOCKHEADS_MOD_ID, "toaster_stop");
    public static final ResourceLocation SOUND_OVEN_OPEN =
            CompatSoundHelper.soundId(CookingForBlockheadsCompat.COOKING_FOR_BLOCKHEADS_MOD_ID, "oven_open");
    public static final ResourceLocation SOUND_OVEN_CLOSE =
            CompatSoundHelper.soundId(CookingForBlockheadsCompat.COOKING_FOR_BLOCKHEADS_MOD_ID, "oven_close");
    public static final ResourceLocation SOUND_FRIDGE_OPEN =
            CompatSoundHelper.soundId(CookingForBlockheadsCompat.COOKING_FOR_BLOCKHEADS_MOD_ID, "fridge_open");
    public static final ResourceLocation SOUND_FRIDGE_CLOSE =
            CompatSoundHelper.soundId(CookingForBlockheadsCompat.COOKING_FOR_BLOCKHEADS_MOD_ID, "fridge_close");

    private CookingForBlockheadsSoundHelper() {
    }
}
