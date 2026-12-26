package net.larsmans.infinitybuttons.compat.handcrafted;

import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.minecraft.world.item.Item;

public final class HandcraftedItems {

    public static final IBRegistry<Item> ITEMS = HandcraftedBlocks.FACTORY.itemRegistry();

    private HandcraftedItems() {
    }
}
