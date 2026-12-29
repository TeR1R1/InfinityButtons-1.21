package net.larsmans.infinitybuttons.compat.regionsunexplored;

//? if neoforge {
import net.neoforged.bus.api.IEventBus;
//?}

public final class RegionsUnexploredCompat {
    public static final String REGIONS_UNEXPLORED_MOD_ID = "regions_unexplored";

    private RegionsUnexploredCompat() {
    }

    //? if neoforge {
    public static void register(IEventBus modBus) {
        RegionsUnexploredBlocks.BLOCKS.register(modBus);
        RegionsUnexploredItems.ITEMS.register(modBus);
        RegionsUnexploredBlockEntities.BLOCK_ENTITIES.register(modBus);
    }
    //?}
    //? if fabric {
    /*public static void register() {
        RegionsUnexploredBlocks.BLOCKS.register();
        RegionsUnexploredItems.ITEMS.register();
        RegionsUnexploredBlockEntities.BLOCK_ENTITIES.register();
    }
    *///?}
}
