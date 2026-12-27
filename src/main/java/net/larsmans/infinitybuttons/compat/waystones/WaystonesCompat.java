package net.larsmans.infinitybuttons.compat.waystones;

//? if neoforge {
import net.neoforged.bus.api.IEventBus;
//?}

public final class WaystonesCompat {
    public static final String WAYSTONES_MOD_ID = "waystones";

    private WaystonesCompat() {
    }

    //? if neoforge {
    public static void register(IEventBus modBus) {
        WaystonesBlocks.BLOCKS.register(modBus);
        WaystonesItems.ITEMS.register(modBus);
        WaystonesBlockEntities.BLOCK_ENTITIES.register(modBus);
    }
    //?}
    //? if fabric {
    /*public static void register() {
        WaystonesBlocks.BLOCKS.register();
        WaystonesItems.ITEMS.register();
        WaystonesBlockEntities.BLOCK_ENTITIES.register();
    }
    *///?}
}
