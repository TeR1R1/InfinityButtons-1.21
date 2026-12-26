package net.larsmans.infinitybuttons.compat.mynethersdelight;

import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
//? if >=1.21.4 {
/*import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.level.block.Block;

public final class MyNethersDelightItems {

    public static final IBRegistry<Item> ITEMS = IBRegistry.create(Registries.ITEM, InfinityButtons.MOD_ID);

    public static final RegistryEntry<Item> POWDERY_TORCH_BUTTON = registerTorch(
            "powdery_torch_button",
            MyNethersDelightBlocks.POWDERY_TORCH_BUTTON,
            MyNethersDelightBlocks.POWDERY_WALL_TORCH_BUTTON
    );
    public static final RegistryEntry<Item> POWDERY_TORCH_LEVER = registerTorch(
            "powdery_torch_lever",
            MyNethersDelightBlocks.POWDERY_TORCH_LEVER,
            MyNethersDelightBlocks.POWDERY_WALL_TORCH_LEVER
    );
    public static final RegistryEntry<Item> HOGLIN_TROPHY_BUTTON = ITEMS.register(
            "hoglin_trophy_button",
            () -> new BlockItem(MyNethersDelightBlocks.HOGLIN_TROPHY_BUTTON.get(), blockItemProperties("hoglin_trophy_button"))
    );

    private MyNethersDelightItems() {
    }

    private static Item.Properties blockItemProperties(String name) {
        Item.Properties props = new Item.Properties();
        //? if >=1.21.4 {
        /*props.setId(ResourceKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, name)));
        props.useBlockDescriptionPrefix();
        *///?}
        return props;
    }

    private static RegistryEntry<Item> registerTorch(String name, RegistryEntry<Block> standing, RegistryEntry<Block> wall) {
        //? if >=1.21.4 {
        /*return ITEMS.register(name, () -> new StandingAndWallBlockItem(standing.get(), wall.get(), Direction.DOWN, blockItemProperties(name)));
        *///?} else {
        return ITEMS.register(name, () -> new StandingAndWallBlockItem(standing.get(), wall.get(), blockItemProperties(name), Direction.DOWN));
        //?}
    }
}
