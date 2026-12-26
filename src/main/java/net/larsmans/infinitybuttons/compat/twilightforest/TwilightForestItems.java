package net.larsmans.infinitybuttons.compat.twilightforest;

//? if neoforge {
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.minecraft.world.item.Item;

public final class TwilightForestItems {

    public static final IBRegistry<Item> ITEMS = TwilightForestBlocks.FACTORY.itemRegistry();

    private TwilightForestItems() {
    }
}
//?}
