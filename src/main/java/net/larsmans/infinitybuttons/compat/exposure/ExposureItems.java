package net.larsmans.infinitybuttons.compat.exposure;

import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.minecraft.world.item.Item;

public final class ExposureItems {

    public static final IBRegistry<Item> ITEMS = ExposureBlocks.FACTORY.itemRegistry();

    private ExposureItems() {
    }
}
