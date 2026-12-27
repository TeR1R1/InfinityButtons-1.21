package net.larsmans.infinitybuttons.compat.chipped;

import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.minecraft.world.item.Item;

public final class ChippedItems {

    public static final IBRegistry<Item> ITEMS = ChippedBlocks.FACTORY.itemRegistry();

    private ChippedItems() {
    }
}
