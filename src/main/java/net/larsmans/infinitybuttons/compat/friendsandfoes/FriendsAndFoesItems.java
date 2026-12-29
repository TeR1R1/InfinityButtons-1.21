package net.larsmans.infinitybuttons.compat.friendsandfoes;

import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.minecraft.world.item.Item;

public final class FriendsAndFoesItems {

    public static final IBRegistry<Item> ITEMS = FriendsAndFoesBlocks.FACTORY.itemRegistry();

    private FriendsAndFoesItems() {
    }
}
