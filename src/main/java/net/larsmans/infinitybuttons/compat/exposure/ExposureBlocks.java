package net.larsmans.infinitybuttons.compat.exposure;

import net.larsmans.infinitybuttons.compat.core.CompatBlockFactory;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.world.level.block.Block;

public final class ExposureBlocks {

    public static final CompatBlockFactory FACTORY = CompatBlockFactory.create(ExposureCompat.EXPOSURE_MOD_ID);
    public static final IBRegistry<Block> BLOCKS = FACTORY.blockRegistry();

    public static final RegistryEntry<Block> CAMERA_SHUTTER_BUTTON =
            registerButton(ExposureOpticalButton.Variant.CAMERA_SHUTTER);
    public static final RegistryEntry<Block> LIGHTROOM_PRINT_BUTTON =
            registerButton(ExposureOpticalButton.Variant.LIGHTROOM_PRINT);
    public static final RegistryEntry<Block> PHOTOGRAPH_FRAME_SECRET_BUTTON =
            registerButton(ExposureOpticalButton.Variant.PHOTOGRAPH_FRAME_SECRET);

    private ExposureBlocks() {
    }

    private static RegistryEntry<Block> registerButton(ExposureOpticalButton.Variant variant) {
        String blockId = variant.blockId();
        RegistryEntry<Block> block = FACTORY.registerBlock(
                blockId,
                () -> ExposureOpticalButton.createProperties(variant),
                props -> new ExposureOpticalButton(props, variant)
        );
        FACTORY.registerBlockItem(blockId, block);
        return block;
    }
}
