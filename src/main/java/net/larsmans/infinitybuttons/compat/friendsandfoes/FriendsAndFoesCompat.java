package net.larsmans.infinitybuttons.compat.friendsandfoes;

//? if neoforge {
import net.neoforged.bus.api.IEventBus;
//?}

public final class FriendsAndFoesCompat {
    public static final String FRIENDS_AND_FOES_MOD_ID = "friendsandfoes";

    private FriendsAndFoesCompat() {
    }

    //? if neoforge {
    public static void register(IEventBus modBus) {
        FriendsAndFoesBlocks.BLOCKS.register(modBus);
        FriendsAndFoesItems.ITEMS.register(modBus);
        FriendsAndFoesBlockEntities.BLOCK_ENTITIES.register(modBus);
    }
    //?}
    //? if fabric {
    /*public static void register() {
        FriendsAndFoesBlocks.BLOCKS.register();
        FriendsAndFoesItems.ITEMS.register();
        FriendsAndFoesBlockEntities.BLOCK_ENTITIES.register();
    }
    *///?}
}
