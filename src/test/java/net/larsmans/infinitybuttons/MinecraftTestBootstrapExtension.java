package net.larsmans.infinitybuttons;

//? if fabric {
/*import net.minecraft.SharedConstants;
import net.minecraft.server.Bootstrap;
*///?}
import org.junit.jupiter.api.extension.BeforeAllCallback;
import org.junit.jupiter.api.extension.ExtensionContext;

public final class MinecraftTestBootstrapExtension implements BeforeAllCallback {

    @Override
    public void beforeAll(ExtensionContext context) {
        //? if fabric {
        /*SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        *///?}
    }
}
