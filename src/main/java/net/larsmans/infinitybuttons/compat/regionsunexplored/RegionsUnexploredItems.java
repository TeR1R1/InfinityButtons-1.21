package net.larsmans.infinitybuttons.compat.regionsunexplored;

import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.minecraft.world.item.Item;

public final class RegionsUnexploredItems {

    public static final IBRegistry<Item> ITEMS = RegionsUnexploredBlocks.FACTORY.itemRegistry();

    private RegionsUnexploredItems() {
    }
}
