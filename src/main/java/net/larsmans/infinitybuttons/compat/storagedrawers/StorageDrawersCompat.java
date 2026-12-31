package net.larsmans.infinitybuttons.compat.storagedrawers;

import net.larsmans.infinitybuttons.platform.IBServices;
//? if neoforge {
import net.neoforged.bus.api.IEventBus;
//?}

public final class StorageDrawersCompat {
    public static final String STORAGE_DRAWERS_MOD_ID = "storagedrawers";

    private StorageDrawersCompat() {
    }

    //? if neoforge {
    public static void register(IEventBus modBus) {
        if (!IBServices.PLATFORM.isModLoaded(STORAGE_DRAWERS_MOD_ID)) {
            return;
        }
        StorageDrawersBlocks.BLOCKS.register(modBus);
        StorageDrawersItems.ITEMS.register(modBus);
    }
    //?} else {
    /*public static void register() {
        if (!IBServices.PLATFORM.isModLoaded(STORAGE_DRAWERS_MOD_ID)) {
            return;
        }
        StorageDrawersBlocks.BLOCKS.register();
        StorageDrawersItems.ITEMS.register();
    }
    *///?}
}
