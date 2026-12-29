package net.larsmans.infinitybuttons.compat.galosphere;

import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.minecraft.world.item.Item;

public final class GalosphereItems {
    public static final IBRegistry<Item> ITEMS = GalosphereBlocks.FACTORY.itemRegistry();

    private GalosphereItems() {
    }
}
