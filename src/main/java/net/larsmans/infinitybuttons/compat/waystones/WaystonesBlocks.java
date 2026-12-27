package net.larsmans.infinitybuttons.compat.waystones;

import net.larsmans.infinitybuttons.compat.core.CompatBlockFactory;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.world.level.block.Block;

public final class WaystonesBlocks {

    public static final CompatBlockFactory FACTORY = CompatBlockFactory.create(WaystonesCompat.WAYSTONES_MOD_ID);
    public static final IBRegistry<Block> BLOCKS = FACTORY.blockRegistry();

    public static final RegistryEntry<Block> WAYSTONE_RUNIC_BUTTON =
            registerRunicButton(WaystonesRunicButton.Variant.WAYSTONE);
    public static final RegistryEntry<Block> DEEPSLATE_WAYSTONE_RUNIC_BUTTON =
            registerRunicButton(WaystonesRunicButton.Variant.DEEPSLATE_WAYSTONE);
    public static final RegistryEntry<Block> BLACKSTONE_WAYSTONE_RUNIC_BUTTON =
            registerRunicButton(WaystonesRunicButton.Variant.BLACKSTONE_WAYSTONE);
    public static final RegistryEntry<Block> END_STONE_WAYSTONE_RUNIC_BUTTON =
            registerRunicButton(WaystonesRunicButton.Variant.END_STONE_WAYSTONE);
    public static final RegistryEntry<Block> WARP_PLATE_LOCK_BUTTON =
            registerRunicButton(WaystonesRunicButton.Variant.WARP_PLATE_LOCK);
    public static final RegistryEntry<Block> SHARESTONE_RESONANCE_BUTTON =
            registerRunicButton(WaystonesRunicButton.Variant.SHARESTONE);
    public static final RegistryEntry<Block> PORTSTONE_RESONANCE_BUTTON =
            registerRunicButton(WaystonesRunicButton.Variant.PORTSTONE);

    private WaystonesBlocks() {
    }

    private static RegistryEntry<Block> registerRunicButton(WaystonesRunicButton.Variant variant) {
        String blockId = variant.blockId();
        RegistryEntry<Block> block = FACTORY.registerBlock(
                blockId,
                () -> WaystonesRunicButton.createProperties(variant),
                props -> new WaystonesRunicButton(props, variant)
        );
        FACTORY.registerBlockItem(blockId, block);
        return block;
    }
}
