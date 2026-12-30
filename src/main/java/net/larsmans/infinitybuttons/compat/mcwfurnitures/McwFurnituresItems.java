package net.larsmans.infinitybuttons.compat.mcwfurnitures;

import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.minecraft.world.item.Item;

public final class McwFurnituresItems {
    public static final IBRegistry<Item> ITEMS = McwFurnituresBlocks.FACTORY.itemRegistry();

    private McwFurnituresItems() {
    }
}
