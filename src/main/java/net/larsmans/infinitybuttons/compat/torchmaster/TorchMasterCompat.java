package net.larsmans.infinitybuttons.compat.torchmaster;

import net.larsmans.infinitybuttons.platform.IBServices;
//? if neoforge {
import net.neoforged.bus.api.IEventBus;
//?}

public final class TorchMasterCompat {
    public static final String TORCHMASTER_MOD_ID = "torchmaster";

    private TorchMasterCompat() {
    }

    //? if neoforge {
    public static void register(IEventBus modBus) {
        if (!IBServices.PLATFORM.isModLoaded(TORCHMASTER_MOD_ID)) {
            return;
        }
        TorchMasterBlocks.BLOCKS.register(modBus);
        TorchMasterItems.ITEMS.register(modBus);
    }
    //?} else {
    /*public static void register() {
        if (!IBServices.PLATFORM.isModLoaded(TORCHMASTER_MOD_ID)) {
            return;
        }
        TorchMasterBlocks.BLOCKS.register();
        TorchMasterItems.ITEMS.register();
    }
    *///?}
}
