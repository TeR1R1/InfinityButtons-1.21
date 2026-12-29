package net.larsmans.infinitybuttons.compat.galosphere;

import net.larsmans.infinitybuttons.platform.IBServices;
//? if neoforge {
import net.neoforged.bus.api.IEventBus;
//?}

public final class GalosphereCompat {
    public static final String GALOSPHERE_MOD_ID = "galosphere";

    private GalosphereCompat() {
    }

    //? if neoforge {
    public static void register(IEventBus modBus) {
        if (!IBServices.PLATFORM.isModLoaded(GALOSPHERE_MOD_ID)) {
            return;
        }
        GalosphereBlocks.BLOCKS.register(modBus);
        GalosphereItems.ITEMS.register(modBus);
    }
    //?} else {
    /*public static void register() {
        if (!IBServices.PLATFORM.isModLoaded(GALOSPHERE_MOD_ID)) {
            return;
        }
        GalosphereBlocks.BLOCKS.register();
        GalosphereItems.ITEMS.register();
    }
    *///?}
}
