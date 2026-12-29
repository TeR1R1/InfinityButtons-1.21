package net.larsmans.infinitybuttons.compat.eternalstarlight;

import net.larsmans.infinitybuttons.registry.IBRegistrationHelpers;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.world.item.Item;

public final class EternalStarlightItems {

    public static final IBRegistry<Item> ITEMS = EternalStarlightBlocks.FACTORY.itemRegistry();

    public static final RegistryEntry<Item> DOOMED_TORCH_BUTTON =
            IBRegistrationHelpers.registerStandingAndWallTorchItem(
                    ITEMS,
                    "doomed_torch_button",
                    EternalStarlightBlocks.DOOMED_TORCH_BUTTON,
                    EternalStarlightBlocks.DOOMED_WALL_TORCH_BUTTON
            );

    public static final RegistryEntry<Item> DOOMED_REDSTONE_TORCH_BUTTON =
            IBRegistrationHelpers.registerStandingAndWallTorchItem(
                    ITEMS,
                    "doomed_redstone_torch_button",
                    EternalStarlightBlocks.DOOMED_REDSTONE_TORCH_BUTTON,
                    EternalStarlightBlocks.DOOMED_REDSTONE_WALL_TORCH_BUTTON
            );

    private EternalStarlightItems() {
    }
}
