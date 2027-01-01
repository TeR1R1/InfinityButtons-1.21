package net.larsmans.infinitybuttons.compat.pfm;

import net.larsmans.infinitybuttons.compat.core.CompatBlockFactory;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class PfmCompatBlocks {
    static final CompatBlockFactory FACTORY = CompatBlockFactory.create(
            PfmCompat.PFM_MOD_ID
    );
    public static final IBRegistry<Block> BLOCKS = FACTORY.blockRegistry();

    public static final RegistryEntry<Block> PFM_IRON_MICROWAVE_SECRET_BUTTON = registerSecretButton(
            PfmSecretButton.Variant.IRON_MICROWAVE,
            MapColor.METAL,
            SoundType.METAL,
            2.5f
    );

    public static final RegistryEntry<Block> PFM_IRON_TOASTER_SECRET_BUTTON = registerSecretButton(
            PfmSecretButton.Variant.IRON_TOASTER,
            MapColor.METAL,
            SoundType.METAL,
            2.0f
    );

    public static final RegistryEntry<Block> PFM_LIGHT_SWITCH_SECRET_BUTTON = registerSecretButton(
            PfmSecretButton.Variant.LIGHT_SWITCH,
            MapColor.QUARTZ,
            SoundType.METAL,
            1.0f
    );

    public static final RegistryEntry<Block> PFM_TRASHCAN_SECRET_BUTTON = registerSecretButton(
            PfmSecretButton.Variant.TRASHCAN,
            MapColor.METAL,
            SoundType.METAL,
            2.0f
    );

    public static final RegistryEntry<Block> PFM_SHOWER_HANDLE_SECRET_BUTTON = registerSecretButton(
            PfmSecretButton.Variant.SHOWER_HANDLE,
            MapColor.METAL,
            SoundType.METAL,
            1.5f
    );

    public static final RegistryEntry<Block> PFM_IRON_STOVE_SECRET_BUTTON = registerSecretButton(
            PfmSecretButton.Variant.IRON_STOVE,
            MapColor.METAL,
            SoundType.METAL,
            3.0f
    );

    private PfmCompatBlocks() {
    }

    private static RegistryEntry<Block> registerSecretButton(
            PfmSecretButton.Variant variant,
            MapColor mapColor,
            SoundType soundType,
            float strength
    ) {
        RegistryEntry<Block> block = FACTORY.registerBlock(
                variant.blockId(),
                () -> BlockBehaviour.Properties.of()
                        .mapColor(mapColor)
                        .strength(strength)
                        .sound(soundType)
                        .requiresCorrectToolForDrops()
                        .noOcclusion(),
                props -> new PfmSecretButton(
                        props,
                        variant,
                        FACTORY.lazyModBlock(variant.disguiseTargetPath())
                )
        );
        FACTORY.registerBlockItem(variant.blockId(), block);
        return block;
    }
}
