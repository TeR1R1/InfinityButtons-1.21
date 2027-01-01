package net.larsmans.infinitybuttons.compat.pfm;

import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.minecraft.world.item.Item;

public final class PfmCompatItems {
    public static final IBRegistry<Item> ITEMS = PfmCompatBlocks.FACTORY.itemRegistry();

    private PfmCompatItems() {
    }
}
