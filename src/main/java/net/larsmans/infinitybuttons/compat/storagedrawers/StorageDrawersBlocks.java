package net.larsmans.infinitybuttons.compat.storagedrawers;

import net.larsmans.infinitybuttons.compat.core.CompatBlockFactory;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class StorageDrawersBlocks {
    static final CompatBlockFactory FACTORY = CompatBlockFactory.create(
            StorageDrawersCompat.STORAGE_DRAWERS_MOD_ID
    );
    public static final IBRegistry<Block> BLOCKS = FACTORY.blockRegistry();

    public static final RegistryEntry<Block> STORAGEDRAWERS_CONTROLLER_SECRET_BUTTON = registerSecretButton(
            StorageDrawersSecretButton.Variant.CONTROLLER,
            MapColor.STONE,
            SoundType.STONE,
            3.5f,
            true
    );

    public static final RegistryEntry<Block> STORAGEDRAWERS_CONTROLLER_IO_SECRET_BUTTON = registerSecretButton(
            StorageDrawersSecretButton.Variant.CONTROLLER_IO,
            MapColor.STONE,
            SoundType.STONE,
            3.5f,
            true
    );

    public static final RegistryEntry<Block> STORAGEDRAWERS_COMPACTING_DRAWER_SECRET_BUTTON = registerSecretButton(
            StorageDrawersSecretButton.Variant.COMPACTING_DRAWER,
            MapColor.STONE,
            SoundType.STONE,
            3.5f,
            true
    );

    public static final RegistryEntry<Block> STORAGEDRAWERS_OAK_FULL_DRAWERS_1_SECRET_BUTTON = registerSecretButton(
            StorageDrawersSecretButton.Variant.OAK_FULL_DRAWERS_1,
            MapColor.WOOD,
            SoundType.WOOD,
            2.0f,
            false
    );

    public static final RegistryEntry<Block> STORAGEDRAWERS_OAK_FULL_DRAWERS_2_SECRET_BUTTON = registerSecretButton(
            StorageDrawersSecretButton.Variant.OAK_FULL_DRAWERS_2,
            MapColor.WOOD,
            SoundType.WOOD,
            2.0f,
            false
    );

    public static final RegistryEntry<Block> STORAGEDRAWERS_OAK_FULL_DRAWERS_4_SECRET_BUTTON = registerSecretButton(
            StorageDrawersSecretButton.Variant.OAK_FULL_DRAWERS_4,
            MapColor.WOOD,
            SoundType.WOOD,
            2.0f,
            false
    );

    private StorageDrawersBlocks() {
    }

    private static RegistryEntry<Block> registerSecretButton(
            StorageDrawersSecretButton.Variant variant,
            MapColor mapColor,
            SoundType soundType,
            float strength,
            boolean requiresCorrectToolForDrops
    ) {
        RegistryEntry<Block> block = FACTORY.registerBlock(
                variant.blockId(),
                () -> {
                    BlockBehaviour.Properties props = BlockBehaviour.Properties.of()
                            .mapColor(mapColor)
                            .strength(strength)
                            .sound(soundType)
                            .noOcclusion();
                    if (requiresCorrectToolForDrops) {
                        props.requiresCorrectToolForDrops();
                    }
                    return props;
                },
                props -> new StorageDrawersSecretButton(
                        props,
                        variant,
                        FACTORY.lazyModBlock(variant.disguiseTargetPath())
                )
        );
        FACTORY.registerBlockItem(variant.blockId(), block);
        return block;
    }
}
