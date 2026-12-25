package net.larsmans.infinitybuttons.compat.mynethersdelight;

import net.neoforged.bus.api.IEventBus;

public final class MyNethersDelightCompat {
    public static final String MY_NETHERS_DELIGHT_MOD_ID = "mynethersdelight";

    private MyNethersDelightCompat() {
    }

    public static void register(IEventBus modBus) {
        MyNethersDelightBlocks.BLOCKS.register(modBus);
        MyNethersDelightItems.ITEMS.register(modBus);
    }
}
