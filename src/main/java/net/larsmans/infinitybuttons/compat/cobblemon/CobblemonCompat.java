package net.larsmans.infinitybuttons.compat.cobblemon;

import net.larsmans.infinitybuttons.platform.IBServices;
//? if neoforge {
import net.neoforged.bus.api.IEventBus;
//?}

public final class CobblemonCompat {
    public static final String COBBLEMON_MOD_ID = "cobblemon";

    private CobblemonCompat() {
    }

    //? if neoforge {
    public static void register(IEventBus modBus) {
        if (!IBServices.PLATFORM.isModLoaded(COBBLEMON_MOD_ID)) {
            return;
        }
        CobblemonBlocks.BLOCKS.register(modBus);
        CobblemonItems.ITEMS.register(modBus);
    }
    //?} else {
    /*public static void register() {
        if (!IBServices.PLATFORM.isModLoaded(COBBLEMON_MOD_ID)) {
            return;
        }
        CobblemonBlocks.BLOCKS.register();
        CobblemonItems.ITEMS.register();
    }
    *///?}
}
