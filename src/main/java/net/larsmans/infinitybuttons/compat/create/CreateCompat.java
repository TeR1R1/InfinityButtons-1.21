package net.larsmans.infinitybuttons.compat.create;

//? if neoforge {
import net.neoforged.bus.api.IEventBus;
//?}

public final class CreateCompat {
    public static final String CREATE_MOD_ID = "create";

    private CreateCompat() {
    }

    //? if neoforge {
    public static void register(IEventBus modBus) {
        CreateBlocks.BLOCKS.register(modBus);
        CreateItems.ITEMS.register(modBus);
        CreateBlockEntities.BLOCK_ENTITIES.register(modBus);
    }
    //?}
    //? if fabric {
    /*public static void register() {
        CreateBlocks.BLOCKS.register();
        CreateItems.ITEMS.register();
        CreateBlockEntities.BLOCK_ENTITIES.register();
    }
    *///?}

    //? if neoforge && <1.21.4 {
    public static void commonSetup() {
        CreateContraptionCompat.registerMovementChecks();
    }
    //?}
}
