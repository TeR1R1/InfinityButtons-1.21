package net.larsmans.infinitybuttons.compat.supplementaries;

import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.minecraft.world.item.Item;

public final class SupplementariesItems {

    public static final IBRegistry<Item> ITEMS = SupplementariesBlocks.FACTORY.itemRegistry();

    private SupplementariesItems() {
    }
}
