package net.larsmans.infinitybuttons.compat.mcwlights;

import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.minecraft.world.item.Item;

public final class McwLightsItems {
    public static final IBRegistry<Item> ITEMS = McwLightsBlocks.FACTORY.itemRegistry();

    private McwLightsItems() {
    }
}
