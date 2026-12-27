package net.larsmans.infinitybuttons.compat.exposure;

//? if neoforge {
import net.neoforged.bus.api.IEventBus;
//?}

public final class ExposureCompat {
    public static final String EXPOSURE_MOD_ID = "exposure";

    private ExposureCompat() {
    }

    //? if neoforge {
    public static void register(IEventBus modBus) {
        ExposureBlocks.BLOCKS.register(modBus);
        ExposureItems.ITEMS.register(modBus);
        ExposureBlockEntities.BLOCK_ENTITIES.register(modBus);
    }
    //?}
    //? if fabric {
    /*public static void register() {
        ExposureBlocks.BLOCKS.register();
        ExposureItems.ITEMS.register();
        ExposureBlockEntities.BLOCK_ENTITIES.register();
    }
    *///?}
}
