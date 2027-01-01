package net.larsmans.infinitybuttons.compat.pfm;

import net.larsmans.infinitybuttons.platform.IBServices;
//? if neoforge {
import net.neoforged.bus.api.IEventBus;
//?}

public final class PfmCompat {
    public static final String PFM_MOD_ID = "pfm";

    private PfmCompat() {
    }

    //? if neoforge {
    public static void register(IEventBus modBus) {
        if (!IBServices.PLATFORM.isModLoaded(PFM_MOD_ID)) {
            return;
        }
        PfmCompatBlocks.BLOCKS.register(modBus);
        PfmCompatItems.ITEMS.register(modBus);
    }
    //?} else {
    /*public static void register() {
        if (!IBServices.PLATFORM.isModLoaded(PFM_MOD_ID)) {
            return;
        }
        PfmCompatBlocks.BLOCKS.register();
        PfmCompatItems.ITEMS.register();
    }
    *///?}
}
