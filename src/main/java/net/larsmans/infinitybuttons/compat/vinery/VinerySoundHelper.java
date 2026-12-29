package net.larsmans.infinitybuttons.compat.vinery;

import net.larsmans.infinitybuttons.compat.core.CompatSoundHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Sound identifiers for [Let's Do] Vinery compatibility buttons.
 * Resolve these via {@link CompatSoundHelper#resolve(ResourceLocation, net.minecraft.sounds.SoundEvent)}.
 */
public final class VinerySoundHelper {

    public static final ResourceLocation SOUND_CABINET_OPEN =
            CompatSoundHelper.soundId(VineryCompat.VINERY_MOD_ID, "cabinet_open");
    public static final ResourceLocation SOUND_CABINET_CLOSE =
            CompatSoundHelper.soundId(VineryCompat.VINERY_MOD_ID, "cabinet_close");
    public static final ResourceLocation SOUND_DRAWER_OPEN =
            CompatSoundHelper.soundId(VineryCompat.VINERY_MOD_ID, "drawer_open");
    public static final ResourceLocation SOUND_DRAWER_CLOSE =
            CompatSoundHelper.soundId(VineryCompat.VINERY_MOD_ID, "drawer_close");
    public static final ResourceLocation SOUND_GRAPEVINE_POT_SQUEEZE =
            CompatSoundHelper.soundId(VineryCompat.VINERY_MOD_ID, "block.grapevine_pot.squeeze");

    private VinerySoundHelper() {
    }
}
