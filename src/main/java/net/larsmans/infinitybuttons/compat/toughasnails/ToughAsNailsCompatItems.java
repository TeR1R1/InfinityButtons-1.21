package net.larsmans.infinitybuttons.compat.toughasnails;

import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.minecraft.world.item.Item;

public final class ToughAsNailsCompatItems {
    public static final IBRegistry<Item> ITEMS = ToughAsNailsCompatBlocks.FACTORY.itemRegistry();

    private ToughAsNailsCompatItems() {
    }
}
