package net.larsmans.infinitybuttons.compat.fishofthieves;

import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.minecraft.world.item.Item;

public final class FishOfThievesItems {
    public static final IBRegistry<Item> ITEMS = FishOfThievesBlocks.FACTORY.itemRegistry();

    private FishOfThievesItems() {
    }
}
