package net.larsmans.infinitybuttons.compat.toughasnails;

import net.larsmans.infinitybuttons.platform.IBServices;
//? if neoforge {
import net.neoforged.bus.api.IEventBus;
//?}

public final class ToughAsNailsCompat {
    public static final String TOUGH_AS_NAILS_MOD_ID = "toughasnails";

    private ToughAsNailsCompat() {
    }

    //? if neoforge {
    public static void register(IEventBus modBus) {
        if (!IBServices.PLATFORM.isModLoaded(TOUGH_AS_NAILS_MOD_ID)) {
            return;
        }
        ToughAsNailsCompatBlocks.BLOCKS.register(modBus);
        ToughAsNailsCompatItems.ITEMS.register(modBus);
    }
    //?} else {
    /*public static void register() {
        if (!IBServices.PLATFORM.isModLoaded(TOUGH_AS_NAILS_MOD_ID)) {
            return;
        }
        ToughAsNailsCompatBlocks.BLOCKS.register();
        ToughAsNailsCompatItems.ITEMS.register();
    }
    *///?}
}
