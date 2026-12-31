package net.larsmans.infinitybuttons.compat.storagedrawers;

import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.minecraft.world.item.Item;

public final class StorageDrawersItems {
    public static final IBRegistry<Item> ITEMS = StorageDrawersBlocks.FACTORY.itemRegistry();

    private StorageDrawersItems() {
    }
}
