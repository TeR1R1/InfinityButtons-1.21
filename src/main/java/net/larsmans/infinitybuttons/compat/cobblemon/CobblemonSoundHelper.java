package net.larsmans.infinitybuttons.compat.cobblemon;

import net.larsmans.infinitybuttons.compat.core.CompatSoundHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Sound identifiers for Cobblemon compatibility buttons.
 * Resolve these via {@link CompatSoundHelper#resolve(ResourceLocation, net.minecraft.sounds.SoundEvent)}.
 */
public final class CobblemonSoundHelper {

    public static final ResourceLocation SOUND_HEALING_MACHINE_ACTIVE =
            CompatSoundHelper.soundId(CobblemonCompat.COBBLEMON_MOD_ID, "block.healing_machine.active");
    public static final ResourceLocation SOUND_FOSSIL_MACHINE_ACTIVATE =
            CompatSoundHelper.soundId(CobblemonCompat.COBBLEMON_MOD_ID, "block.fossil_machine.activate");
    public static final ResourceLocation SOUND_PC_ON =
            CompatSoundHelper.soundId(CobblemonCompat.COBBLEMON_MOD_ID, "pc.on");
    public static final ResourceLocation SOUND_PC_OFF =
            CompatSoundHelper.soundId(CobblemonCompat.COBBLEMON_MOD_ID, "pc.off");
    public static final ResourceLocation SOUND_DISPLAY_CASE_ADD_ITEM =
            CompatSoundHelper.soundId(CobblemonCompat.COBBLEMON_MOD_ID, "block.display_case.add_item");
    public static final ResourceLocation SOUND_DISPLAY_CASE_REMOVE_ITEM =
            CompatSoundHelper.soundId(CobblemonCompat.COBBLEMON_MOD_ID, "block.display_case.remove_item");
    public static final ResourceLocation SOUND_GILDED_CHEST_OPEN =
            CompatSoundHelper.soundId(CobblemonCompat.COBBLEMON_MOD_ID, "block.gilded_chest.open");
    public static final ResourceLocation SOUND_GILDED_CHEST_CLOSE =
            CompatSoundHelper.soundId(CobblemonCompat.COBBLEMON_MOD_ID, "block.gilded_chest.close");

    private CobblemonSoundHelper() {
    }
}
