package net.larsmans.infinitybuttons.compat.toughasnails;

import net.larsmans.infinitybuttons.compat.core.CompatBlockFactory;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class ToughAsNailsCompatBlocks {
    static final CompatBlockFactory FACTORY = CompatBlockFactory.create(
            ToughAsNailsCompat.TOUGH_AS_NAILS_MOD_ID
    );
    public static final IBRegistry<Block> BLOCKS = FACTORY.blockRegistry();

    public static final RegistryEntry<Block> TAN_TEMPERATURE_GAUGE_SECRET_BUTTON = registerSecretButton(
            ToughAsNailsSecretButton.Variant.TEMPERATURE_GAUGE,
            MapColor.METAL,
            SoundType.METAL,
            2.0f
    );

    public static final RegistryEntry<Block> TAN_THERMOREGULATOR_SECRET_BUTTON = registerSecretButton(
            ToughAsNailsSecretButton.Variant.THERMOREGULATOR,
            MapColor.METAL,
            SoundType.METAL,
            3.0f
    );

    public static final RegistryEntry<Block> TAN_WATER_PURIFIER_SECRET_BUTTON = registerSecretButton(
            ToughAsNailsSecretButton.Variant.WATER_PURIFIER,
            MapColor.METAL,
            SoundType.METAL,
            2.5f
    );

    public static final RegistryEntry<Block> TAN_RAIN_COLLECTOR_SECRET_BUTTON = registerSecretButton(
            ToughAsNailsSecretButton.Variant.RAIN_COLLECTOR,
            MapColor.STONE,
            SoundType.STONE,
            2.5f
    );

    private ToughAsNailsCompatBlocks() {
    }

    private static RegistryEntry<Block> registerSecretButton(
            ToughAsNailsSecretButton.Variant variant,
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
                            .sound(soundType)
                            .requiresCorrectToolForDrops();
                    if (variant.isCutout() || variant.isTranslucent()) {
                        props.noOcclusion();
                    }
                    if (variant.pressedLightLevel() > 0 || variant.unpressedLightLevel() > 0) {
                        props.lightLevel(state -> variant.lightLevel(
                                state.getValue(ToughAsNailsSecretButton.PRESSED)
                        ));
                    }
                    return props;
                },
                props -> new ToughAsNailsSecretButton(
                        props,
                        variant,
                        FACTORY.lazyModBlock(variant.disguiseTargetPath())
                )
        );
        FACTORY.registerBlockItem(variant.blockId(), block);
        return block;
    }
}
