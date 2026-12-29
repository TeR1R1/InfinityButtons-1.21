package net.larsmans.infinitybuttons.compat.eternalstarlight;

//? if neoforge {
import net.neoforged.bus.api.IEventBus;
//?}

public final class EternalStarlightCompat {
    public static final String ETERNAL_STARLIGHT_MOD_ID = "eternal_starlight";

    private EternalStarlightCompat() {
    }

    //? if neoforge {
    public static void register(IEventBus modBus) {
        EternalStarlightBlocks.BLOCKS.register(modBus);
        EternalStarlightItems.ITEMS.register(modBus);
        EternalStarlightBlockEntities.BLOCK_ENTITIES.register(modBus);
    }
    //?}
    //? if fabric {
    /*public static void register() {
        EternalStarlightBlocks.BLOCKS.register();
        EternalStarlightItems.ITEMS.register();
        EternalStarlightBlockEntities.BLOCK_ENTITIES.register();
    }
    *///?}
}
