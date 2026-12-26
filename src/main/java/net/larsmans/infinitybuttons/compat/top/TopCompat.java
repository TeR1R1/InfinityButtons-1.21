package net.larsmans.infinitybuttons.compat.top;

//? if neoforge && <1.21.4 {
import net.larsmans.infinitybuttons.platform.IBServices;
import net.neoforged.fml.InterModComms;
import net.neoforged.fml.event.lifecycle.InterModEnqueueEvent;
//?}

public final class TopCompat {
    public static final String TOP_MOD_ID = "theoneprobe";
    public static final String GET_THE_ONE_PROBE_METHOD = "getTheOneProbe";

    private TopCompat() {
    }

    //? if neoforge && <1.21.4 {
    public static void enqueueImc(InterModEnqueueEvent event) {
        if (IBServices.PLATFORM.isModLoaded(TOP_MOD_ID)) {
            InterModComms.sendTo(TOP_MOD_ID, GET_THE_ONE_PROBE_METHOD, InfinityButtonsTopPlugin::new);
        }
    }
    //?}
}
