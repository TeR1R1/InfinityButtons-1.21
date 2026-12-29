package net.larsmans.infinitybuttons.compat.ad_astra;

import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.minecraft.world.item.Item;

public final class AdAstraItems {

    public static final IBRegistry<Item> ITEMS = AdAstraBlocks.FACTORY.itemRegistry();

    private AdAstraItems() {
    }
}
