package net.larsmans.infinitybuttons.compat.create;

import net.neoforged.bus.api.IEventBus;

public final class CreateCompat {
    public static final String CREATE_MOD_ID = "create";

    private CreateCompat() {
    }

    public static void register(IEventBus modBus) {
        CreateBlocks.BLOCKS.register(modBus);
        CreateItems.ITEMS.register(modBus);
    }

    //? if <1.21.4 {
    public static void commonSetup() {
        CreateContraptionCompat.registerMovementChecks();
    }
    //?}
}
