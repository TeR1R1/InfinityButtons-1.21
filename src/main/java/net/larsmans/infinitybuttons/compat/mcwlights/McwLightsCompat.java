package net.larsmans.infinitybuttons.compat.mcwlights;

import net.larsmans.infinitybuttons.platform.IBServices;
//? if neoforge {
import net.neoforged.bus.api.IEventBus;
//?}

public final class McwLightsCompat {
    public static final String MCW_LIGHTS_MOD_ID = "mcwlights";

    private McwLightsCompat() {
    }

    //? if neoforge {
    public static void register(IEventBus modBus) {
        if (!IBServices.PLATFORM.isModLoaded(MCW_LIGHTS_MOD_ID)) {
            return;
        }
        McwLightsBlocks.BLOCKS.register(modBus);
        McwLightsItems.ITEMS.register(modBus);
    }
    //?} else {
    /*public static void register() {
        if (!IBServices.PLATFORM.isModLoaded(MCW_LIGHTS_MOD_ID)) {
            return;
        }
        McwLightsBlocks.BLOCKS.register();
        McwLightsItems.ITEMS.register();
    }
    *///?}
}
