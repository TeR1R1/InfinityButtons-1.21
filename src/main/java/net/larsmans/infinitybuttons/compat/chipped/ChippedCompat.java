package net.larsmans.infinitybuttons.compat.chipped;

//? if neoforge {
import net.neoforged.bus.api.IEventBus;
//?}

public final class ChippedCompat {
    public static final String CHIPPED_MOD_ID = "chipped";

    private ChippedCompat() {
    }

    //? if neoforge {
    public static void register(IEventBus modBus) {
        ChippedBlocks.BLOCKS.register(modBus);
        ChippedItems.ITEMS.register(modBus);
        ChippedBlockEntities.BLOCK_ENTITIES.register(modBus);
    }
    //?}
    //? if fabric {
    /*public static void register() {
        ChippedBlocks.BLOCKS.register();
        ChippedItems.ITEMS.register();
        ChippedBlockEntities.BLOCK_ENTITIES.register();
    }
    *///?}
}
