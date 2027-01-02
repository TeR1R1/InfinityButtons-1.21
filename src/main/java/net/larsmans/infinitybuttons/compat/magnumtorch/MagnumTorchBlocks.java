package net.larsmans.infinitybuttons.compat.magnumtorch;

import net.larsmans.infinitybuttons.compat.core.CompatBlockFactory;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class MagnumTorchBlocks {
    static final CompatBlockFactory FACTORY = CompatBlockFactory.create(
            MagnumTorchCompat.MAGNUM_TORCH_MOD_ID
    );
    public static final IBRegistry<Block> BLOCKS = FACTORY.blockRegistry();

    public static final RegistryEntry<Block> MAGNUMTORCH_DIAMOND_MAGNUM_TORCH_SECRET_BUTTON = registerSecretButton(
            MagnumTorchSecretButton.Variant.DIAMOND,
            MapColor.DIAMOND,
            SoundType.WOOD,
            2.0f
    );

    public static final RegistryEntry<Block> MAGNUMTORCH_EMERALD_MAGNUM_TORCH_SECRET_BUTTON = registerSecretButton(
            MagnumTorchSecretButton.Variant.EMERALD,
            MapColor.EMERALD,
            SoundType.WOOD,
            2.0f
    );

    public static final RegistryEntry<Block> MAGNUMTORCH_AMETHYST_MAGNUM_TORCH_SECRET_BUTTON = registerSecretButton(
            MagnumTorchSecretButton.Variant.AMETHYST,
            MapColor.COLOR_PURPLE,
            SoundType.WOOD,
            2.0f
    );

    private MagnumTorchBlocks() {
    }

    private static RegistryEntry<Block> registerSecretButton(
            MagnumTorchSecretButton.Variant variant,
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
                        .noOcclusion()
                        .lightLevel(state -> variant.lightLevel(
                                state.getValue(MagnumTorchSecretButton.PRESSED)
                        )),
                props -> new MagnumTorchSecretButton(
                        props,
                        variant,
                        FACTORY.lazyModBlock(variant.disguiseTargetPath())
                )
        );
        FACTORY.registerBlockItem(variant.blockId(), block);
        return block;
    }
}
