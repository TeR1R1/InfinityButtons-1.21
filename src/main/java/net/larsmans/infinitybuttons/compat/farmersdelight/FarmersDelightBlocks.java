package net.larsmans.infinitybuttons.compat.farmersdelight;

import net.larsmans.infinitybuttons.compat.core.CompatBlockFactory;
import net.larsmans.infinitybuttons.compat.core.CompatSecretButtonStyle;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;

public final class FarmersDelightBlocks {

    public static final CompatBlockFactory FACTORY = CompatBlockFactory.create(FarmersDelightCompat.FARMERS_DELIGHT_MOD_ID);
    public static final IBRegistry<Block> BLOCKS = FACTORY.blockRegistry();

    public static final RegistryEntry<Block> TATAMI_SECRET_BUTTON = registerSecret(
            "tatami_secret_button",
            "tatami",
            CompatSecretButtonStyle.PLANK,
            MapColor.SAND,
            SoundType.WOOL,
            0.5f,
            0.5f
    );
    public static final RegistryEntry<Block> STRAW_BALE_SECRET_BUTTON = registerSecret(
            "straw_bale_secret_button",
            "straw_bale",
            CompatSecretButtonStyle.FULL_BLOCK_BRICK,
            MapColor.COLOR_YELLOW,
            SoundType.GRASS,
            0.5f,
            0.5f
    );
    public static final RegistryEntry<Block> RICE_BALE_SECRET_BUTTON = registerSecret(
            "rice_bale_secret_button",
            "rice_bale",
            CompatSecretButtonStyle.FULL_BLOCK_BRICK,
            MapColor.COLOR_YELLOW,
            SoundType.GRASS,
            0.5f,
            0.5f
    );
    public static final RegistryEntry<Block> CARROT_CRATE_SECRET_BUTTON = registerCrate("carrot_crate");
    public static final RegistryEntry<Block> POTATO_CRATE_SECRET_BUTTON = registerCrate("potato_crate");
    public static final RegistryEntry<Block> BEETROOT_CRATE_SECRET_BUTTON = registerCrate("beetroot_crate");
    public static final RegistryEntry<Block> CABBAGE_CRATE_SECRET_BUTTON = registerCrate("cabbage_crate");
    public static final RegistryEntry<Block> TOMATO_CRATE_SECRET_BUTTON = registerCrate("tomato_crate");
    public static final RegistryEntry<Block> ONION_CRATE_SECRET_BUTTON = registerCrate("onion_crate");

    private FarmersDelightBlocks() {
    }

    private static RegistryEntry<Block> registerCrate(String cratePath) {
        return registerSecret(
                cratePath + "_secret_button",
                cratePath,
                CompatSecretButtonStyle.PLANK,
                MapColor.WOOD,
                SoundType.WOOD,
                2.0f,
                3.0f
        );
    }

    private static RegistryEntry<Block> registerSecret(
            String blockId,
            String upstreamBlockPath,
            CompatSecretButtonStyle style,
            MapColor mapColor,
            SoundType soundType,
            float destroyTime,
            float explosionResistance
    ) {
        RegistryEntry<Block> block = FACTORY.registerBlock(
                blockId,
                () -> CompatBlockFactory.secretProperties(mapColor, soundType, false, destroyTime, explosionResistance),
                props -> style.create(props, FACTORY.resolveModBlock(upstreamBlockPath))
        );
        FACTORY.registerBlockItem(blockId, block);
        return block;
    }
}
