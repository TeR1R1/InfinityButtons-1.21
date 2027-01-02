package net.larsmans.infinitybuttons.compat.torchmaster;

import net.larsmans.infinitybuttons.compat.core.CompatBlockFactory;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class TorchMasterBlocks {
    static final CompatBlockFactory FACTORY = CompatBlockFactory.create(
            TorchMasterCompat.TORCHMASTER_MOD_ID
    );
    public static final IBRegistry<Block> BLOCKS = FACTORY.blockRegistry();

    public static final RegistryEntry<Block> TORCHMASTER_MEGATORCH_SECRET_BUTTON = registerSecretButton(
            TorchMasterSecretButton.Variant.MEGA_TORCH,
            MapColor.WOOD,
            SoundType.WOOD,
            2.0f
    );

    public static final RegistryEntry<Block> TORCHMASTER_DREADLAMP_SECRET_BUTTON = registerSecretButton(
            TorchMasterSecretButton.Variant.DREAD_LAMP,
            MapColor.COLOR_BLACK,
            SoundType.STONE,
            3.0f
    );

    public static final RegistryEntry<Block> TORCHMASTER_FERAL_FLARE_LANTERN_SECRET_BUTTON = registerSecretButton(
            TorchMasterSecretButton.Variant.FERAL_FLARE_LANTERN,
            MapColor.METAL,
            SoundType.LANTERN,
            3.0f
    );

    private TorchMasterBlocks() {
    }

    private static RegistryEntry<Block> registerSecretButton(
            TorchMasterSecretButton.Variant variant,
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
                                state.getValue(TorchMasterSecretButton.PRESSED)
                        )),
                props -> new TorchMasterSecretButton(
                        props,
                        variant,
                        FACTORY.lazyModBlock(variant.disguiseTargetPath())
                )
        );
        FACTORY.registerBlockItem(variant.blockId(), block);
        return block;
    }
}
