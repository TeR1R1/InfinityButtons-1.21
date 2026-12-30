package net.larsmans.infinitybuttons.compat.mcwfurnitures;

import net.larsmans.infinitybuttons.platform.IBServices;
//? if neoforge {
import net.neoforged.bus.api.IEventBus;
//?}

public final class McwFurnituresCompat {
    public static final String MCW_FURNITURES_MOD_ID = "mcwfurnitures";

    private McwFurnituresCompat() {
    }

    //? if neoforge {
    public static void register(IEventBus modBus) {
        if (!IBServices.PLATFORM.isModLoaded(MCW_FURNITURES_MOD_ID)) {
            return;
        }
        McwFurnituresBlocks.BLOCKS.register(modBus);
        McwFurnituresItems.ITEMS.register(modBus);
    }
    //?} else {
    /*public static void register() {
        if (!IBServices.PLATFORM.isModLoaded(MCW_FURNITURES_MOD_ID)) {
            return;
        }
        McwFurnituresBlocks.BLOCKS.register();
        McwFurnituresItems.ITEMS.register();
    }
    *///?}
}
