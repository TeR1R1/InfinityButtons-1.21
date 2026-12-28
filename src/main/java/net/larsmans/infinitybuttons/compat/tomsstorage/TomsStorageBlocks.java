package net.larsmans.infinitybuttons.compat.tomsstorage;

import net.larsmans.infinitybuttons.compat.core.CompatBlockFactory;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class TomsStorageBlocks {
    static final CompatBlockFactory FACTORY = CompatBlockFactory.create(TomsStorageCompat.TOMS_STORAGE_MOD_ID);
    public static final IBRegistry<Block> BLOCKS = FACTORY.blockRegistry();

    public static final RegistryEntry<Block> TOMS_FILING_CABINET_SECRET_BUTTON = registerSecretButton(
            TomsStorageSecretButton.Variant.FILING_CABINET,
            MapColor.METAL,
            SoundType.METAL,
            3.0f,
            true
    );

    public static final RegistryEntry<Block> TOMS_INVENTORY_CONNECTOR_SECRET_BUTTON = registerSecretButton(
            TomsStorageSecretButton.Variant.INVENTORY_CONNECTOR,
            MapColor.WOOD,
            SoundType.WOOD,
            2.5f,
            false
    );

    public static final RegistryEntry<Block> TOMS_TRIM_SECRET_BUTTON = registerSecretButton(
            TomsStorageSecretButton.Variant.TRIM,
            MapColor.WOOD,
            SoundType.WOOD,
            2.0f,
            false
    );

    public static final RegistryEntry<Block> TOMS_STORAGE_TERMINAL_BUTTON = registerSecretButton(
            TomsStorageSecretButton.Variant.STORAGE_TERMINAL,
            MapColor.WOOD,
            SoundType.WOOD,
            2.5f,
            false
    );

    public static final RegistryEntry<Block> TOMS_CRAFTING_TERMINAL_BUTTON = registerSecretButton(
            TomsStorageSecretButton.Variant.CRAFTING_TERMINAL,
            MapColor.WOOD,
            SoundType.WOOD,
            2.5f,
            false
    );

    private TomsStorageBlocks() {
    }

    private static RegistryEntry<Block> registerSecretButton(
            TomsStorageSecretButton.Variant variant,
            MapColor mapColor,
            SoundType soundType,
            float strength,
            boolean requiresCorrectTool
    ) {
        RegistryEntry<Block> block = FACTORY.registerBlock(
                variant.blockId(),
                () -> {
                    BlockBehaviour.Properties properties = BlockBehaviour.Properties.of()
                            .mapColor(mapColor)
                            .strength(strength)
                            .sound(soundType);
                    if (requiresCorrectTool) {
                        properties = properties.requiresCorrectToolForDrops();
                    }
                    return properties;
                },
                props -> new TomsStorageSecretButton(
                        props,
                        variant,
                        FACTORY.lazyModBlock(variant.disguiseTargetPath())
                )
        );
        FACTORY.registerBlockItem(variant.blockId(), block);
        return block;
    }
}
