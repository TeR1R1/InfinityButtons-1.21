package net.larsmans.infinitybuttons.compat.supplementaries;

//? if neoforge {
import net.neoforged.bus.api.IEventBus;
//?}

public final class SupplementariesCompat {
    public static final String SUPPLEMENTARIES_MOD_ID = "supplementaries";

    private SupplementariesCompat() {
    }

    //? if neoforge {
    public static void register(IEventBus modBus) {
        SupplementariesBlocks.BLOCKS.register(modBus);
        SupplementariesItems.ITEMS.register(modBus);
        SupplementariesBlockEntities.BLOCK_ENTITIES.register(modBus);
    }
    //?}
    //? if fabric {
    /*public static void register() {
        SupplementariesBlocks.BLOCKS.register();
        SupplementariesItems.ITEMS.register();
        SupplementariesBlockEntities.BLOCK_ENTITIES.register();
    }
    *///?}
}
