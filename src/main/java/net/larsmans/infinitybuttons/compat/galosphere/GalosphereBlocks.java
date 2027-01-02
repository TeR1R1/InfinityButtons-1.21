package net.larsmans.infinitybuttons.compat.galosphere;

import net.larsmans.infinitybuttons.block.custom.secretbutton.AbstractSecretButton;
import net.larsmans.infinitybuttons.compat.core.CompatBlockFactory;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class GalosphereBlocks {
    static final CompatBlockFactory FACTORY = CompatBlockFactory.create(GalosphereCompat.GALOSPHERE_MOD_ID);
    public static final IBRegistry<Block> BLOCKS = FACTORY.blockRegistry();

    public static final RegistryEntry<Block> GALOSPHERE_BURROW_ANCHOR_SECRET_BUTTON = registerSecretButton(
            GalosphereSecretButton.Variant.BURROW_ANCHOR,
            MapColor.DEEPSLATE,
            SoundType.DEEPSLATE,
            3.0f
    );

    public static final RegistryEntry<Block> GALOSPHERE_COMBUSTION_TABLE_SECRET_BUTTON = registerSecretButton(
            GalosphereSecretButton.Variant.COMBUSTION_TABLE,
            MapColor.METAL,
            SoundType.METAL,
            2.5f
    );

    public static final RegistryEntry<Block> GALOSPHERE_CHANDELIER_BUTTON = registerSecretButton(
            GalosphereSecretButton.Variant.CHANDELIER,
            MapColor.METAL,
            SoundType.LANTERN,
            2.0f
    );

    public static final RegistryEntry<Block> GALOSPHERE_PINK_SALT_LAMP_BUTTON = registerSecretButton(
            GalosphereSecretButton.Variant.PINK_SALT_LAMP,
            MapColor.COLOR_PINK,
            SoundType.AMETHYST,
            1.5f
    );

    public static final RegistryEntry<Block> GALOSPHERE_LUMIERE_LAMP_SECRET_BUTTON = registerSecretButton(
            GalosphereSecretButton.Variant.LUMIERE_LAMP,
            MapColor.COLOR_YELLOW,
            SoundType.AMETHYST,
            2.0f
    );

    public static final RegistryEntry<Block> GALOSPHERE_ALLURITE_LAMP_SECRET_BUTTON = registerSecretButton(
            GalosphereSecretButton.Variant.ALLURITE_LAMP,
            MapColor.COLOR_LIGHT_BLUE,
            SoundType.AMETHYST,
            2.0f
    );

    private GalosphereBlocks() {
    }

    private static RegistryEntry<Block> registerSecretButton(
            GalosphereSecretButton.Variant variant,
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
                    if (variant.unpressedLightLevel() > 0 || variant.pressedLightLevel() > 0) {
                        props.lightLevel(state -> variant.lightLevel(
                                state.getValue(AbstractSecretButton.PRESSED)
                        ));
                    }
                    return props;
                },
                props -> new GalosphereSecretButton(
                        props,
                        variant,
                        FACTORY.lazyModBlock(variant.disguiseTargetPath())
                )
        );
        FACTORY.registerBlockItem(variant.blockId(), block);
        return block;
    }
}
