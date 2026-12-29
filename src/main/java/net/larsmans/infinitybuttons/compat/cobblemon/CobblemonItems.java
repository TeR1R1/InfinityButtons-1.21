package net.larsmans.infinitybuttons.compat.cobblemon;

import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.minecraft.world.item.Item;

public final class CobblemonItems {
    public static final IBRegistry<Item> ITEMS = CobblemonBlocks.FACTORY.itemRegistry();

    private CobblemonItems() {
    }
}
