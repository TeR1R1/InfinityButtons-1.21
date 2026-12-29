package net.larsmans.infinitybuttons.compat.vinery;

import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.minecraft.world.item.Item;

public final class VineryItems {
    public static final IBRegistry<Item> ITEMS = VineryBlocks.FACTORY.itemRegistry();

    private VineryItems() {
    }
}
