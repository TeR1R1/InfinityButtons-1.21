package net.larsmans.infinitybuttons.compat.waystones;

import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.minecraft.world.item.Item;

public final class WaystonesItems {

    public static final IBRegistry<Item> ITEMS = WaystonesBlocks.FACTORY.itemRegistry();

    private WaystonesItems() {
    }
}
