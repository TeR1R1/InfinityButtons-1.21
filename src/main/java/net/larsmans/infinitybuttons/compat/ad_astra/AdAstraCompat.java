package net.larsmans.infinitybuttons.compat.ad_astra;

//? if neoforge {
import net.neoforged.bus.api.IEventBus;
//?}

public final class AdAstraCompat {
    public static final String AD_ASTRA_MOD_ID = "ad_astra";

    private AdAstraCompat() {
    }

    //? if neoforge {
    public static void register(IEventBus modBus) {
        AdAstraBlocks.BLOCKS.register(modBus);
        AdAstraItems.ITEMS.register(modBus);
        AdAstraBlockEntities.BLOCK_ENTITIES.register(modBus);
    }
    //?}
    //? if fabric {
    /*public static void register() {
        AdAstraBlocks.BLOCKS.register();
        AdAstraItems.ITEMS.register();
        AdAstraBlockEntities.BLOCK_ENTITIES.register();
    }
    *///?}
}
