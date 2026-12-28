package net.larsmans.infinitybuttons.compat.lootr;

import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.minecraft.world.item.Item;

public final class LootrItems {
    public static final IBRegistry<Item> ITEMS = LootrBlocks.FACTORY.itemRegistry();

    private LootrItems() {
    }
}
