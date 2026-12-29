package net.larsmans.infinitybuttons.compat.aether;

import net.larsmans.infinitybuttons.compat.core.CompatSoundHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Sound identifiers for The Aether compatibility buttons.
 * Resolve these via {@link CompatSoundHelper#resolve(ResourceLocation, net.minecraft.sounds.SoundEvent)}.
 */
public final class AetherSoundHelper {

    public static final ResourceLocation SOUND_BLUE_AERCLOUD_BOUNCE =
            CompatSoundHelper.soundId(AetherCompat.AETHER_MOD_ID, "block.aercloud.blue_aercloud_bounce");
    public static final ResourceLocation SOUND_ALTAR_CRACKLE =
            CompatSoundHelper.soundId(AetherCompat.AETHER_MOD_ID, "block.altar.crackle");
    public static final ResourceLocation SOUND_CHEST_MIMIC_OPEN =
            CompatSoundHelper.soundId(AetherCompat.AETHER_MOD_ID, "block.chest_mimic.open");
    public static final ResourceLocation SOUND_DUNGEON_TRAP_TRIGGER =
            CompatSoundHelper.soundId(AetherCompat.AETHER_MOD_ID, "block.dungeon_trap.trigger");

    private AetherSoundHelper() {
    }
}
