package net.larsmans.infinitybuttons.compat.bop;

import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.minecraft.world.item.Item;

public final class BopItems {

    public static final IBRegistry<Item> ITEMS = BopBlocks.FACTORY.itemRegistry();

    private BopItems() {
    }
}
