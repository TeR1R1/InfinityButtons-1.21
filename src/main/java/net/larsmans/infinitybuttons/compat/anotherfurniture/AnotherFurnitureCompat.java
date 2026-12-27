package net.larsmans.infinitybuttons.compat.anotherfurniture;

//? if neoforge {
import net.neoforged.bus.api.IEventBus;
//?}

public final class AnotherFurnitureCompat {
    public static final String ANOTHER_FURNITURE_MOD_ID = "another_furniture";

    private AnotherFurnitureCompat() {
    }

    //? if neoforge {
    public static void register(IEventBus modBus) {
        AnotherFurnitureBlocks.BLOCKS.register(modBus);
        AnotherFurnitureItems.ITEMS.register(modBus);
        AnotherFurnitureBlockEntities.BLOCK_ENTITIES.register(modBus);
    }
    //?}
    //? if fabric {
    /*public static void register() {
        AnotherFurnitureBlocks.BLOCKS.register();
        AnotherFurnitureItems.ITEMS.register();
        AnotherFurnitureBlockEntities.BLOCK_ENTITIES.register();
    }
    *///?}
}
