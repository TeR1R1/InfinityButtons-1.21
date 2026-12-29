package net.larsmans.infinitybuttons.compat.cobblemon;

import net.larsmans.infinitybuttons.compat.core.CompatBlockFactory;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class CobblemonBlocks {
    static final CompatBlockFactory FACTORY = CompatBlockFactory.create(CobblemonCompat.COBBLEMON_MOD_ID);
    public static final IBRegistry<Block> BLOCKS = FACTORY.blockRegistry();

    public static final RegistryEntry<Block> COBBLEMON_HEALING_MACHINE_SECRET_BUTTON = registerSecretButton(
            CobblemonSecretButton.Variant.HEALING_MACHINE,
            MapColor.METAL,
            SoundType.METAL,
            2.5f
    );

    public static final RegistryEntry<Block> COBBLEMON_FOSSIL_ANALYZER_SECRET_BUTTON = registerSecretButton(
            CobblemonSecretButton.Variant.FOSSIL_ANALYZER,
            MapColor.METAL,
            SoundType.METAL,
            2.5f
    );

    public static final RegistryEntry<Block> COBBLEMON_MONITOR_SECRET_BUTTON = registerSecretButton(
            CobblemonSecretButton.Variant.MONITOR,
            MapColor.METAL,
            SoundType.METAL,
            2.0f
    );

    public static final RegistryEntry<Block> COBBLEMON_DISPLAY_CASE_SECRET_BUTTON = registerSecretButton(
            CobblemonSecretButton.Variant.DISPLAY_CASE,
            MapColor.STONE,
            SoundType.GLASS,
            2.0f
    );

    public static final RegistryEntry<Block> COBBLEMON_GILDED_CHEST_SECRET_BUTTON = registerSecretButton(
            CobblemonSecretButton.Variant.GILDED_CHEST,
            MapColor.GOLD,
            SoundType.METAL,
            2.5f
    );

    private CobblemonBlocks() {
    }

    private static RegistryEntry<Block> registerSecretButton(
            CobblemonSecretButton.Variant variant,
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
                props -> new CobblemonSecretButton(
                        props,
                        variant,
                        FACTORY.lazyModBlock(variant.disguiseTargetPath())
                )
        );
        FACTORY.registerBlockItem(variant.blockId(), block);
        return block;
    }
}
