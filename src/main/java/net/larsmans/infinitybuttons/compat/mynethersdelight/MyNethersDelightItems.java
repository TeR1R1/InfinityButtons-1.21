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
    public static final RegistryEntry<Item> HOGLIN_TROPHY_BUTTON = registerBlockItem(
            "hoglin_trophy_button",
            MyNethersDelightBlocks.HOGLIN_TROPHY_BUTTON
    );
    public static final RegistryEntry<Item> ZOGLIN_TROPHY_BUTTON = registerBlockItem(
            "zoglin_trophy_button",
            MyNethersDelightBlocks.ZOGLIN_TROPHY_BUTTON
    );
    public static final RegistryEntry<Item> SKOGLIN_TROPHY_BUTTON = registerBlockItem(
            "skoglin_trophy_button",
            MyNethersDelightBlocks.SKOGLIN_TROPHY_BUTTON
    );
    public static final RegistryEntry<Item> GOLDEN_TROPHY_BUTTON = registerBlockItem(
            "golden_trophy_button",
            MyNethersDelightBlocks.GOLDEN_TROPHY_BUTTON
    );
    public static final RegistryEntry<Item> BLAZIER_BUTTON = registerBlockItem(
            "blazier_button",
            MyNethersDelightBlocks.BLAZIER_BUTTON
    );
    public static final RegistryEntry<Item> POTTED_BULLET_PEPPER_BUTTON = registerBlockItem(
            "potted_bullet_pepper_button",
            MyNethersDelightBlocks.POTTED_BULLET_PEPPER_BUTTON
    );
    public static final RegistryEntry<Item> NETHER_STOVE_SECRET_BUTTON = registerBlockItem(
            "nether_stove_secret_button",
            MyNethersDelightBlocks.NETHER_STOVE_SECRET_BUTTON
    );
    public static final RegistryEntry<Item> BULLET_PEPPER_CRATE_SECRET_BUTTON = registerBlockItem(
            "bullet_pepper_crate_secret_button",
            MyNethersDelightBlocks.BULLET_PEPPER_CRATE_SECRET_BUTTON
    );

    private MyNethersDelightItems() {
    }

    private static RegistryEntry<Item> registerBlockItem(String name, RegistryEntry<net.minecraft.world.level.block.Block> block) {
        return ITEMS.register(name, () -> new BlockItem(block.get(), IBRegistrationHelpers.blockItemProperties(name)));
    }
}
