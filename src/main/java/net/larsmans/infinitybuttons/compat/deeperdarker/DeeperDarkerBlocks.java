package net.larsmans.infinitybuttons.compat.deeperdarker;

import net.larsmans.infinitybuttons.compat.core.CompatBlockFactory;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.world.level.block.Block;

public final class DeeperDarkerBlocks {

    public static final CompatBlockFactory FACTORY = CompatBlockFactory.create(DeeperDarkerCompat.DEEPER_DARKER_MOD_ID);
    public static final IBRegistry<Block> BLOCKS = FACTORY.blockRegistry();

    public static final RegistryEntry<Block> SCULK_JAW_BUTTON =
            registerButton(DeeperDarkerButton.Variant.SCULK_JAW);
    public static final RegistryEntry<Block> SCULK_TRANSMITTER_BUTTON =
            registerButton(DeeperDarkerButton.Variant.SCULK_TRANSMITTER);
    public static final RegistryEntry<Block> POROUS_SCULK_GLEAM_BUTTON =
            registerButton(DeeperDarkerButton.Variant.POROUS_SCULK_GLEAM);
    public static final RegistryEntry<Block> ANCIENT_VASE_BUTTON =
            registerButton(DeeperDarkerButton.Variant.ANCIENT_VASE);

    private DeeperDarkerBlocks() {
    }

    private static RegistryEntry<Block> registerButton(DeeperDarkerButton.Variant variant) {
        String blockId = variant.blockId();
        RegistryEntry<Block> block = FACTORY.registerBlock(
                blockId,
                () -> DeeperDarkerButton.createProperties(variant),
                props -> new DeeperDarkerButton(props, variant)
        );
        FACTORY.registerBlockItem(blockId, block);
        return block;
    }
}
