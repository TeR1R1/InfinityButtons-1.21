package net.larsmans.infinitybuttons.compat.mynethersdelight;

//? if neoforge {
import net.neoforged.bus.api.IEventBus;
//?}

public final class MyNethersDelightCompat {
    public static final String MY_NETHERS_DELIGHT_MOD_ID = "mynethersdelight";

    private MyNethersDelightCompat() {
    }

    //? if neoforge {
    public static void register(IEventBus modBus) {
        MyNethersDelightBlocks.BLOCKS.register(modBus);
        MyNethersDelightItems.ITEMS.register(modBus);
    }
    //?}
    //? if fabric {
    /*public static void register() {
        MyNethersDelightBlocks.BLOCKS.register();
        MyNethersDelightItems.ITEMS.register();
    }
    *///?}
}
