package net.larsmans.infinitybuttons.compat.create;

import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.registry.IBRegistrationHelpers;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;

public final class CreateItems {

    public static final IBRegistry<Item> ITEMS = IBRegistry.create(Registries.ITEM, InfinityButtons.MOD_ID);

    static {
        for (RegistryEntry<? extends Block> holder : CreateBlocks.BLOCKS.getEntries()) {
            String name = holder.getId().getPath();
            ITEMS.register(name, () -> new BlockItem(holder.get(), IBRegistrationHelpers.blockItemProperties(name)));
        }
    }

    private CreateItems() {
    }
}
