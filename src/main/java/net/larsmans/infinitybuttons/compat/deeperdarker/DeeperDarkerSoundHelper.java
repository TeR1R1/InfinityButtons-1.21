package net.larsmans.infinitybuttons.compat.deeperdarker;

import net.larsmans.infinitybuttons.compat.core.CompatSoundHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Sound identifiers for Deeper and Darker compatibility buttons.
 * Resolve these via {@link CompatSoundHelper#resolve(ResourceLocation, net.minecraft.sounds.SoundEvent)}.
 */
public final class DeeperDarkerSoundHelper {

    public static final ResourceLocation SOUND_SNAPPER_BITE =
            CompatSoundHelper.soundId(DeeperDarkerCompat.DEEPER_DARKER_MOD_ID, "entity.snapper.bite");
    public static final ResourceLocation SOUND_TRANSMITTER_LINK =
            CompatSoundHelper.soundId(DeeperDarkerCompat.DEEPER_DARKER_MOD_ID, "item.transmitter.link");
    public static final ResourceLocation SOUND_TRANSMITTER_OPEN =
            CompatSoundHelper.soundId(DeeperDarkerCompat.DEEPER_DARKER_MOD_ID, "item.transmitter.open");
    public static final ResourceLocation SOUND_SONIC_BOOM =
            CompatSoundHelper.soundId(DeeperDarkerCompat.DEEPER_DARKER_MOD_ID, "item.sonorous_staff.sonic_boom");
    public static final ResourceLocation SOUND_POROUS_GLEAM_SHEAR =
            CompatSoundHelper.soundId(DeeperDarkerCompat.DEEPER_DARKER_MOD_ID, "block.porous_sculk_gleam.shear");
    public static final ResourceLocation SOUND_SCULK_GLEAM_HIT =
            CompatSoundHelper.soundId(DeeperDarkerCompat.DEEPER_DARKER_MOD_ID, "block.sculk_gleam.hit");
    public static final ResourceLocation SOUND_VASE_HIT =
            CompatSoundHelper.soundId(DeeperDarkerCompat.DEEPER_DARKER_MOD_ID, "block.vase.hit");
    public static final ResourceLocation SOUND_PORTAL_GROAN =
            CompatSoundHelper.soundId(DeeperDarkerCompat.DEEPER_DARKER_MOD_ID, "ambient.portal.groan");

    private DeeperDarkerSoundHelper() {
    }
}
