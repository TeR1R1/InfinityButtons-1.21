package net.larsmans.infinitybuttons.compat.twilightforest;

//? if neoforge {
import net.neoforged.bus.api.IEventBus;

public final class TwilightForestCompat {
    public static final String TWILIGHT_FOREST_MOD_ID = "twilightforest";

    private TwilightForestCompat() {
    }

    public static void register(IEventBus modBus) {
        TwilightForestBlocks.BLOCKS.register(modBus);
        TwilightForestItems.ITEMS.register(modBus);
        TwilightForestBlockEntities.BLOCK_ENTITIES.register(modBus);
    }
}
//?}
