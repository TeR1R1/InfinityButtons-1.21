package net.larsmans.infinitybuttons.compat.fishofthieves;

import net.larsmans.infinitybuttons.platform.IBServices;
//? if neoforge {
import net.neoforged.bus.api.IEventBus;
//?}

public final class FishOfThievesCompat {
    public static final String FISH_OF_THIEVES_MOD_ID = "fishofthieves";

    private FishOfThievesCompat() {
    }

    //? if neoforge {
    public static void register(IEventBus modBus) {
        if (!IBServices.PLATFORM.isModLoaded(FISH_OF_THIEVES_MOD_ID)) {
            return;
        }
        FishOfThievesBlocks.BLOCKS.register(modBus);
        FishOfThievesItems.ITEMS.register(modBus);
    }
    //?} else {
    /*public static void register() {
        if (!IBServices.PLATFORM.isModLoaded(FISH_OF_THIEVES_MOD_ID)) {
            return;
        }
        FishOfThievesBlocks.BLOCKS.register();
        FishOfThievesItems.ITEMS.register();
    }
    *///?}
}
