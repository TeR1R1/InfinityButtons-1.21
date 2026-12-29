package net.larsmans.infinitybuttons.compat.bwg;

import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.minecraft.world.item.Item;

public final class BwgItems {

    public static final IBRegistry<Item> ITEMS = BwgBlocks.FACTORY.itemRegistry();

    private BwgItems() {
    }
}
