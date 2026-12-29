package net.larsmans.infinitybuttons.compat.bumblezone;

import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.minecraft.world.item.Item;

public final class BumblezoneItems {

    public static final IBRegistry<Item> ITEMS = BumblezoneBlocks.FACTORY.itemRegistry();

    private BumblezoneItems() {
    }
}
