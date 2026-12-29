package net.larsmans.infinitybuttons.compat.vinery;

import net.larsmans.infinitybuttons.platform.IBServices;
//? if neoforge {
import net.neoforged.bus.api.IEventBus;
//?}

public final class VineryCompat {
    public static final String VINERY_MOD_ID = "vinery";

    private VineryCompat() {
    }

    //? if neoforge {
    public static void register(IEventBus modBus) {
        if (!IBServices.PLATFORM.isModLoaded(VINERY_MOD_ID)) {
            return;
        }
        VineryBlocks.BLOCKS.register(modBus);
        VineryItems.ITEMS.register(modBus);
    }
    //?} else {
    /*public static void register() {
        if (!IBServices.PLATFORM.isModLoaded(VINERY_MOD_ID)) {
            return;
        }
        VineryBlocks.BLOCKS.register();
        VineryItems.ITEMS.register();
    }
    *///?}
}
