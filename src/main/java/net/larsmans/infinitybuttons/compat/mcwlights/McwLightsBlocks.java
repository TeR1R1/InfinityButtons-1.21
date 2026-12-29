package net.larsmans.infinitybuttons.compat.mcwlights;

import net.larsmans.infinitybuttons.compat.core.CompatBlockFactory;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class McwLightsBlocks {
    static final CompatBlockFactory FACTORY = CompatBlockFactory.create(McwLightsCompat.MCW_LIGHTS_MOD_ID);
    public static final IBRegistry<Block> BLOCKS = FACTORY.blockRegistry();

    public static final RegistryEntry<Block> MCWLIGHTS_WHITE_LAMP_SECRET_BUTTON = registerLightButton(
            McwLightsSecretButton.Variant.WHITE_LAMP,
            MapColor.SNOW,
            SoundType.GLASS,
            0.8f
    );

    public static final RegistryEntry<Block> MCWLIGHTS_CEILING_LIGHT_SECRET_BUTTON = registerLightButton(
            McwLightsSecretButton.Variant.CEILING_LIGHT,
            MapColor.SNOW,
            SoundType.GLASS,
            0.8f
    );

    public static final RegistryEntry<Block> MCWLIGHTS_LAVA_LAMP_BUTTON = registerLightButton(
            McwLightsSecretButton.Variant.LAVA_LAMP,
            MapColor.COLOR_ORANGE,
            SoundType.GLASS,
            0.8f
    );

    public static final RegistryEntry<Block> MCWLIGHTS_BELL_LANTERN_BUTTON = registerLightButton(
            McwLightsSecretButton.Variant.BELL_LANTERN,
            MapColor.METAL,
            SoundType.LANTERN,
            2.0f
    );

    public static final RegistryEntry<Block> MCWLIGHTS_FESTIVE_LANTERN_BUTTON = registerLightButton(
            McwLightsSecretButton.Variant.FESTIVE_LANTERN,
            MapColor.COLOR_RED,
            SoundType.LANTERN,
            2.0f
    );

    public static final RegistryEntry<Block> MCWLIGHTS_FRAMED_TORCH_BUTTON = registerLightButton(
            McwLightsSecretButton.Variant.FRAMED_TORCH,
            MapColor.WOOD,
            SoundType.WOOD,
            1.0f
    );

    public static final RegistryEntry<Block> MCWLIGHTS_GOLDEN_CANDLE_HOLDER_BUTTON = registerLightButton(
            McwLightsSecretButton.Variant.GOLDEN_CANDLE_HOLDER,
            MapColor.GOLD,
            SoundType.METAL,
            2.0f
    );

    private McwLightsBlocks() {
    }

    private static RegistryEntry<Block> registerLightButton(
            McwLightsSecretButton.Variant variant,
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
                        .lightLevel(state -> variant.lightLevel(state.getValue(McwLightsSecretButton.PRESSED))),
                props -> new McwLightsSecretButton(
                        props,
                        variant,
                        FACTORY.lazyModBlock(variant.disguiseTargetPath())
                )
        );
        FACTORY.registerBlockItem(variant.blockId(), block);
        return block;
    }
}
