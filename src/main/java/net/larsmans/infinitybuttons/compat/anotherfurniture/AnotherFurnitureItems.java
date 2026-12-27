package net.larsmans.infinitybuttons.compat.anotherfurniture;

import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.minecraft.world.item.Item;

public final class AnotherFurnitureItems {

    public static final IBRegistry<Item> ITEMS = AnotherFurnitureBlocks.FACTORY.itemRegistry();

    private AnotherFurnitureItems() {
    }
}
