package net.larsmans.infinitybuttons.compat.handcrafted;

//? if neoforge {
import net.neoforged.bus.api.IEventBus;
//?}

public final class HandcraftedCompat {
    public static final String HANDCRAFTED_MOD_ID = "handcrafted";

    private HandcraftedCompat() {
    }

    //? if neoforge {
    public static void register(IEventBus modBus) {
        HandcraftedBlocks.BLOCKS.register(modBus);
        HandcraftedItems.ITEMS.register(modBus);
    }
    //?}
    //? if fabric {
    /*public static void register() {
        HandcraftedBlocks.BLOCKS.register();
        HandcraftedItems.ITEMS.register();
    }
    *///?}
}
