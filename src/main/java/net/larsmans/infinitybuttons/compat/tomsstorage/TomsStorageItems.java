package net.larsmans.infinitybuttons.compat.tomsstorage;

import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.minecraft.world.item.Item;

public final class TomsStorageItems {
    public static final IBRegistry<Item> ITEMS = TomsStorageBlocks.FACTORY.itemRegistry();

    private TomsStorageItems() {
    }
}
