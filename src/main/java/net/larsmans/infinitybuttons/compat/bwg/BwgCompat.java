package net.larsmans.infinitybuttons.compat.bwg;

//? if neoforge {
import net.neoforged.bus.api.IEventBus;
//?}

public final class BwgCompat {
    public static final String BWG_MOD_ID = "biomeswevegone";

    private BwgCompat() {
    }

    //? if neoforge {
    public static void register(IEventBus modBus) {
        BwgBlocks.BLOCKS.register(modBus);
        BwgItems.ITEMS.register(modBus);
        BwgBlockEntities.BLOCK_ENTITIES.register(modBus);
    }
    //?}
    //? if fabric {
    /*public static void register() {
        BwgBlocks.BLOCKS.register();
        BwgItems.ITEMS.register();
        BwgBlockEntities.BLOCK_ENTITIES.register();
    }
    *///?}
}
