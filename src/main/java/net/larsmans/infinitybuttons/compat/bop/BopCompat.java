package net.larsmans.infinitybuttons.compat.bop;

//? if neoforge {
import net.neoforged.bus.api.IEventBus;
//?}

public final class BopCompat {
    public static final String BOP_MOD_ID = "biomesoplenty";

    private BopCompat() {
    }

    //? if neoforge {
    public static void register(IEventBus modBus) {
        BopBlocks.BLOCKS.register(modBus);
        BopItems.ITEMS.register(modBus);
        BopBlockEntities.BLOCK_ENTITIES.register(modBus);
    }
    //?}
    //? if fabric {
    /*public static void register() {
        BopBlocks.BLOCKS.register();
        BopItems.ITEMS.register();
        BopBlockEntities.BLOCK_ENTITIES.register();
    }
    *///?}
}
