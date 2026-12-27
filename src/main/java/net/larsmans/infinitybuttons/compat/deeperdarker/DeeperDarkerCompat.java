package net.larsmans.infinitybuttons.compat.deeperdarker;

//? if neoforge {
import net.neoforged.bus.api.IEventBus;
//?}

public final class DeeperDarkerCompat {
    public static final String DEEPER_DARKER_MOD_ID = "deeperdarker";

    private DeeperDarkerCompat() {
    }

    //? if neoforge {
    public static void register(IEventBus modBus) {
        DeeperDarkerBlocks.BLOCKS.register(modBus);
        DeeperDarkerItems.ITEMS.register(modBus);
        DeeperDarkerBlockEntities.BLOCK_ENTITIES.register(modBus);
    }
    //?}
    //? if fabric {
    /*public static void register() {
        DeeperDarkerBlocks.BLOCKS.register();
        DeeperDarkerItems.ITEMS.register();
        DeeperDarkerBlockEntities.BLOCK_ENTITIES.register();
    }
    *///?}
}
