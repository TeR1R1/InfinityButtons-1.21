package net.larsmans.infinitybuttons.compat.mynethersdelight;

import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.registry.IBRegistrationHelpers;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;

public final class MyNethersDelightItems {

    public static final IBRegistry<Item> ITEMS = IBRegistry.create(Registries.ITEM, InfinityButtons.MOD_ID);

    public static final RegistryEntry<Item> POWDERY_TORCH_BUTTON = IBRegistrationHelpers.registerStandingAndWallTorchItem(
            ITEMS,
            "powdery_torch_button",
            MyNethersDelightBlocks.POWDERY_TORCH_BUTTON,
            MyNethersDelightBlocks.POWDERY_WALL_TORCH_BUTTON
    );
    public static final RegistryEntry<Item> POWDERY_TORCH_LEVER = IBRegistrationHelpers.registerStandingAndWallTorchItem(
            ITEMS,
            "powdery_torch_lever",
            MyNethersDelightBlocks.POWDERY_TORCH_LEVER,
            MyNethersDelightBlocks.POWDERY_WALL_TORCH_LEVER
    );
    public static final RegistryEntry<Item> HOGLIN_TROPHY_BUTTON = ITEMS.register(
            "hoglin_trophy_button",
            () -> new BlockItem(MyNethersDelightBlocks.HOGLIN_TROPHY_BUTTON.get(), IBRegistrationHelpers.blockItemProperties("hoglin_trophy_button"))
    );

    private MyNethersDelightItems() {
    }
}
