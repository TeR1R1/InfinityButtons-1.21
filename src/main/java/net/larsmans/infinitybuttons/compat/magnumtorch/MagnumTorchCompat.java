package net.larsmans.infinitybuttons.compat.magnumtorch;

import net.larsmans.infinitybuttons.platform.IBServices;
//? if neoforge {
import net.neoforged.bus.api.IEventBus;
//?}

public final class MagnumTorchCompat {
    public static final String MAGNUM_TORCH_MOD_ID = "magnumtorch";

    private MagnumTorchCompat() {
    }

    //? if neoforge {
    public static void register(IEventBus modBus) {
        if (!IBServices.PLATFORM.isModLoaded(MAGNUM_TORCH_MOD_ID)) {
            return;
        }
        MagnumTorchBlocks.BLOCKS.register(modBus);
        MagnumTorchItems.ITEMS.register(modBus);
    }
    //?} else {
    /*public static void register() {
        if (!IBServices.PLATFORM.isModLoaded(MAGNUM_TORCH_MOD_ID)) {
            return;
        }
        MagnumTorchBlocks.BLOCKS.register();
        MagnumTorchItems.ITEMS.register();
    }
    *///?}
}
