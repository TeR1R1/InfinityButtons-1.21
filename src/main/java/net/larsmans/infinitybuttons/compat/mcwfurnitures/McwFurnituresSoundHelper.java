package net.larsmans.infinitybuttons.compat.mcwfurnitures;

import net.larsmans.infinitybuttons.compat.core.CompatSoundHelper;
import net.minecraft.resources.ResourceLocation;

/**
 * Sound identifiers for Macaw's Furniture compatibility buttons.
 * Resolve these via {@link CompatSoundHelper#resolve(ResourceLocation, net.minecraft.sounds.SoundEvent)}.
 */
public final class McwFurnituresSoundHelper {

    public static final ResourceLocation SOUND_CABINET_OPEN =
            CompatSoundHelper.soundId(McwFurnituresCompat.MCW_FURNITURES_MOD_ID, "block.cabinet_open");
    public static final ResourceLocation SOUND_CABINET_CLOSE =
            CompatSoundHelper.soundId(McwFurnituresCompat.MCW_FURNITURES_MOD_ID, "block.cabinet_close");
    public static final ResourceLocation SOUND_DRAWER_OPEN =
            CompatSoundHelper.soundId(McwFurnituresCompat.MCW_FURNITURES_MOD_ID, "block.drawer_open");
    public static final ResourceLocation SOUND_DRAWER_CLOSE =
            CompatSoundHelper.soundId(McwFurnituresCompat.MCW_FURNITURES_MOD_ID, "block.drawer_close");

    private McwFurnituresSoundHelper() {
    }
}
