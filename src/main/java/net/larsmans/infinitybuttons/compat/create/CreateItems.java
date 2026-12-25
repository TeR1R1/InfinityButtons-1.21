package net.larsmans.infinitybuttons.compat.create;

import net.larsmans.infinitybuttons.InfinityButtons;
//? if >=1.21.4 {
/*import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class CreateItems {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(InfinityButtons.MOD_ID);

    static {
        for (DeferredHolder<Block, ? extends Block> holder : CreateBlocks.BLOCKS.getEntries()) {
            String name = holder.getId().getPath();
            ITEMS.register(name, () -> new BlockItem(holder.get(), blockItemProperties(name)));
        }
    }

    private CreateItems() {
    }

    private static Item.Properties blockItemProperties(String name) {
        Item.Properties props = new Item.Properties();
        //? if >=1.21.4 {
        /*props.setId(ResourceKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, name)));
        props.useBlockDescriptionPrefix();
        *///?}
        return props;
    }
}
