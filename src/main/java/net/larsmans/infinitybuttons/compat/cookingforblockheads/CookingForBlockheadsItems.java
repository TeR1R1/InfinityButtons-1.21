package net.larsmans.infinitybuttons.compat.cookingforblockheads;

import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.minecraft.world.item.Item;

public final class CookingForBlockheadsItems {
    public static final IBRegistry<Item> ITEMS = CookingForBlockheadsBlocks.FACTORY.itemRegistry();

    private CookingForBlockheadsItems() {
    }
}
