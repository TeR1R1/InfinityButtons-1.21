package net.larsmans.infinitybuttons.compat.farmersdelight;

//? if neoforge {
import net.neoforged.bus.api.IEventBus;
//?}

public final class FarmersDelightCompat {
    public static final String FARMERS_DELIGHT_MOD_ID = "farmersdelight";

    private FarmersDelightCompat() {
    }

    //? if neoforge {
    public static void register(IEventBus modBus) {
        FarmersDelightBlocks.BLOCKS.register(modBus);
        FarmersDelightItems.ITEMS.register(modBus);
        FarmersDelightBlockEntities.BLOCK_ENTITIES.register(modBus);
    }
    //?}
    //? if fabric {
    /*public static void register() {
        FarmersDelightBlocks.BLOCKS.register();
        FarmersDelightItems.ITEMS.register();
        FarmersDelightBlockEntities.BLOCK_ENTITIES.register();
    }
    *///?}
}
