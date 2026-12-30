package net.larsmans.infinitybuttons.compat.cookingforblockheads;

import net.larsmans.infinitybuttons.platform.IBServices;
//? if neoforge {
import net.neoforged.bus.api.IEventBus;
//?}

public final class CookingForBlockheadsCompat {
    public static final String COOKING_FOR_BLOCKHEADS_MOD_ID = "cookingforblockheads";

    private CookingForBlockheadsCompat() {
    }

    //? if neoforge {
    public static void register(IEventBus modBus) {
        if (!IBServices.PLATFORM.isModLoaded(COOKING_FOR_BLOCKHEADS_MOD_ID)) {
            return;
        }
        CookingForBlockheadsBlocks.BLOCKS.register(modBus);
        CookingForBlockheadsItems.ITEMS.register(modBus);
    }
    //?} else {
    /*public static void register() {
        if (!IBServices.PLATFORM.isModLoaded(COOKING_FOR_BLOCKHEADS_MOD_ID)) {
            return;
        }
        CookingForBlockheadsBlocks.BLOCKS.register();
        CookingForBlockheadsItems.ITEMS.register();
    }
    *///?}
}
