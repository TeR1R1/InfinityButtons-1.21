package net.larsmans.infinitybuttons.compat.lootr;

import net.larsmans.infinitybuttons.platform.IBServices;
//? if neoforge {
import net.neoforged.bus.api.IEventBus;
//?}

public final class LootrCompat {
    public static final String LOOTR_MOD_ID = "lootr";

    private LootrCompat() {
    }

    //? if neoforge {
    public static void register(IEventBus modBus) {
        if (!IBServices.PLATFORM.isModLoaded(LOOTR_MOD_ID)) {
            return;
        }
        LootrBlocks.BLOCKS.register(modBus);
        LootrItems.ITEMS.register(modBus);
    }
    //?} else {
    /*public static void register() {
        if (!IBServices.PLATFORM.isModLoaded(LOOTR_MOD_ID)) {
            return;
        }
        LootrBlocks.BLOCKS.register();
        LootrItems.ITEMS.register();
    }
    *///?}
}
