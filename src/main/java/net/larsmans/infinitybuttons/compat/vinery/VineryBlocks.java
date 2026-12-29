package net.larsmans.infinitybuttons.compat.vinery;

import net.larsmans.infinitybuttons.compat.core.CompatBlockFactory;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class VineryBlocks {
    static final CompatBlockFactory FACTORY = CompatBlockFactory.create(VineryCompat.VINERY_MOD_ID);
    public static final IBRegistry<Block> BLOCKS = FACTORY.blockRegistry();

    public static final RegistryEntry<Block> VINERY_WINE_BOX_SECRET_BUTTON = registerSecretButton(
            VinerySecretButton.Variant.WINE_BOX,
            MapColor.WOOD,
            SoundType.WOOD,
            2.0f
    );

    public static final RegistryEntry<Block> VINERY_DARK_CHERRY_DRAWER_SECRET_BUTTON = registerSecretButton(
            VinerySecretButton.Variant.DARK_CHERRY_DRAWER,
            MapColor.WOOD,
            SoundType.WOOD,
            2.0f
    );

    public static final RegistryEntry<Block> VINERY_OAK_WINE_RACK_SECRET_BUTTON = registerSecretButton(
            VinerySecretButton.Variant.OAK_WINE_RACK,
            MapColor.WOOD,
            SoundType.WOOD,
            2.0f
    );

    public static final RegistryEntry<Block> VINERY_FERMENTATION_BARREL_SECRET_BUTTON = registerSecretButton(
            VinerySecretButton.Variant.FERMENTATION_BARREL,
            MapColor.WOOD,
            SoundType.WOOD,
            2.5f
    );

    public static final RegistryEntry<Block> VINERY_GRAPEVINE_POT_SECRET_BUTTON = registerSecretButton(
            VinerySecretButton.Variant.GRAPEVINE_POT,
            MapColor.WOOD,
            SoundType.WOOD,
            2.0f
    );

    public static final RegistryEntry<Block> VINERY_STORAGE_POT_SECRET_BUTTON = registerSecretButton(
            VinerySecretButton.Variant.STORAGE_POT,
            MapColor.TERRACOTTA_ORANGE,
            SoundType.DECORATED_POT,
            1.5f
    );

    private VineryBlocks() {
    }

    private static RegistryEntry<Block> registerSecretButton(
            VinerySecretButton.Variant variant,
            MapColor mapColor,
            SoundType soundType,
            float strength
    ) {
        RegistryEntry<Block> block = FACTORY.registerBlock(
                variant.blockId(),
                () -> {
                    BlockBehaviour.Properties props = BlockBehaviour.Properties.of()
                            .mapColor(mapColor)
                            .strength(strength)
                            .sound(soundType);
                    if (variant.isCutout()) {
                        props.noOcclusion();
                    }
                    return props;
                },
                props -> new VinerySecretButton(
                        props,
                        variant,
                        FACTORY.lazyModBlock(variant.disguiseTargetPath())
                )
        );
        FACTORY.registerBlockItem(variant.blockId(), block);
        return block;
    }
}
