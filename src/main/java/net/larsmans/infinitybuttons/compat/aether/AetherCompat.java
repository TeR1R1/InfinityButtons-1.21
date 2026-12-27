package net.larsmans.infinitybuttons.compat.aether;

//? if neoforge {
import net.neoforged.bus.api.IEventBus;
//?}

public final class AetherCompat {
    public static final String AETHER_MOD_ID = "aether";

    private AetherCompat() {
    }

    //? if neoforge {
    public static void register(IEventBus modBus) {
        AetherBlocks.BLOCKS.register(modBus);
        AetherItems.ITEMS.register(modBus);
        AetherBlockEntities.BLOCK_ENTITIES.register(modBus);
    }
    //?}
    //? if fabric {
    /*public static void register() {
        AetherBlocks.BLOCKS.register();
        AetherItems.ITEMS.register();
        AetherBlockEntities.BLOCK_ENTITIES.register();
    }
    *///?}
}
