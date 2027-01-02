package net.larsmans.infinitybuttons.compat.magnumtorch;

import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.minecraft.world.item.Item;

public final class MagnumTorchItems {
    public static final IBRegistry<Item> ITEMS = MagnumTorchBlocks.FACTORY.itemRegistry();

    private MagnumTorchItems() {
    }
}
