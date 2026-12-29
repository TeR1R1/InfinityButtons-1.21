package net.larsmans.infinitybuttons.compat.bumblezone;

//? if neoforge {
import net.neoforged.bus.api.IEventBus;
//?}

public final class BumblezoneCompat {
    public static final String BUMBLEZONE_MOD_ID = "the_bumblezone";

    private BumblezoneCompat() {
    }

    //? if neoforge {
    public static void register(IEventBus modBus) {
        BumblezoneBlocks.BLOCKS.register(modBus);
        BumblezoneItems.ITEMS.register(modBus);
        BumblezoneBlockEntities.BLOCK_ENTITIES.register(modBus);
    }
    //?}
    //? if fabric {
    /*public static void register() {
        BumblezoneBlocks.BLOCKS.register();
        BumblezoneItems.ITEMS.register();
        BumblezoneBlockEntities.BLOCK_ENTITIES.register();
    }
    *///?}
}
