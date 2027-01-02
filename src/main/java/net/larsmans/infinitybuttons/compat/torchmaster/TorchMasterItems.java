package net.larsmans.infinitybuttons.compat.torchmaster;

import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.minecraft.world.item.Item;

public final class TorchMasterItems {
    public static final IBRegistry<Item> ITEMS = TorchMasterBlocks.FACTORY.itemRegistry();

    private TorchMasterItems() {
    }
}
