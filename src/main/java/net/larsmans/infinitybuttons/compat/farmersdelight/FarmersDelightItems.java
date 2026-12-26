package net.larsmans.infinitybuttons.compat.farmersdelight;

import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.minecraft.world.item.Item;

public final class FarmersDelightItems {

    public static final IBRegistry<Item> ITEMS = FarmersDelightBlocks.FACTORY.itemRegistry();

    private FarmersDelightItems() {
    }
}
