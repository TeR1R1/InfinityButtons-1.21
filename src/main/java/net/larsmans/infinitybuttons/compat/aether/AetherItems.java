package net.larsmans.infinitybuttons.compat.aether;

import net.larsmans.infinitybuttons.registry.IBRegistrationHelpers;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.world.item.Item;

public final class AetherItems {

    public static final IBRegistry<Item> ITEMS = AetherBlocks.FACTORY.itemRegistry();

    public static final RegistryEntry<Item> AMBROSIUM_TORCH_BUTTON =
            IBRegistrationHelpers.registerStandingAndWallTorchItem(
                    ITEMS,
                    "ambrosium_torch_button",
                    AetherBlocks.AMBROSIUM_TORCH_BUTTON,
                    AetherBlocks.AMBROSIUM_WALL_TORCH_BUTTON
            );

    private AetherItems() {
    }
}
