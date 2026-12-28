package net.larsmans.infinitybuttons.compat.tomsstorage;

import net.larsmans.infinitybuttons.platform.IBServices;
//? if neoforge {
import net.neoforged.bus.api.IEventBus;
//?}

public final class TomsStorageCompat {
    public static final String TOMS_STORAGE_MOD_ID = "toms_storage";

    private TomsStorageCompat() {
    }

    //? if neoforge {
    public static void register(IEventBus modBus) {
        if (!IBServices.PLATFORM.isModLoaded(TOMS_STORAGE_MOD_ID)) {
            return;
        }
        TomsStorageBlocks.BLOCKS.register(modBus);
        TomsStorageItems.ITEMS.register(modBus);
    }
    //?} else {
    /*public static void register() {
        if (!IBServices.PLATFORM.isModLoaded(TOMS_STORAGE_MOD_ID)) {
            return;
        }
        TomsStorageBlocks.BLOCKS.register();
        TomsStorageItems.ITEMS.register();
    }
    *///?}
}
