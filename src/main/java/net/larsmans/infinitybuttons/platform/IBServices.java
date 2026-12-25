package net.larsmans.infinitybuttons.platform;

public final class IBServices {
    public static final IBPlatform PLATFORM = createPlatform();

    private IBServices() {
    }

    private static IBPlatform createPlatform() {
        return new NeoForgePlatform();
    }
}
