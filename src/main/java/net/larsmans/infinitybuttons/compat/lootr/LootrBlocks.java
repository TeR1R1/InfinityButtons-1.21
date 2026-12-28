package net.larsmans.infinitybuttons.compat.lootr;

import net.larsmans.infinitybuttons.compat.core.CompatBlockFactory;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class LootrBlocks {
    static final CompatBlockFactory FACTORY = CompatBlockFactory.create(LootrCompat.LOOTR_MOD_ID);
    public static final IBRegistry<Block> BLOCKS = FACTORY.blockRegistry();

    public static final RegistryEntry<Block> LOOTR_TROPHY_BUTTON = registerSecretButton(
            LootrSecretButton.Variant.TROPHY,
            MapColor.GOLD,
            SoundType.METAL,
            3.0f,
            true,
            true
    );

    public static final RegistryEntry<Block> LOOTR_BARREL_SECRET_BUTTON = registerSecretButton(
            LootrSecretButton.Variant.BARREL,
            MapColor.WOOD,
            SoundType.WOOD,
            2.5f,
            false,
            false
    );

    public static final RegistryEntry<Block> LOOTR_OPENED_BARREL_SECRET_BUTTON = registerSecretButton(
            LootrSecretButton.Variant.OPENED_BARREL,
            MapColor.WOOD,
            SoundType.WOOD,
            2.5f,
            false,
            false
    );

    private LootrBlocks() {
    }

    private static RegistryEntry<Block> registerSecretButton(
            LootrSecretButton.Variant variant,
            MapColor mapColor,
            SoundType soundType,
            float strength,
            boolean requiresCorrectTool,
            boolean noOcclusion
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
                    if (noOcclusion) {
                        properties = properties.noOcclusion();
                    }
                    return properties;
                },
                props -> new LootrSecretButton(
                        props,
                        variant,
                        FACTORY.lazyModBlock(variant.disguiseTargetPath())
                )
        );
        FACTORY.registerBlockItem(variant.blockId(), block);
        return block;
    }
}
