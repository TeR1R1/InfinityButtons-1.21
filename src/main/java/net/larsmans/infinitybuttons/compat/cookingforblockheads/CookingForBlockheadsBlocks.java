package net.larsmans.infinitybuttons.compat.cookingforblockheads;

import net.larsmans.infinitybuttons.compat.core.CompatBlockFactory;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class CookingForBlockheadsBlocks {
    static final CompatBlockFactory FACTORY = CompatBlockFactory.create(
            CookingForBlockheadsCompat.COOKING_FOR_BLOCKHEADS_MOD_ID
    );
    public static final IBRegistry<Block> BLOCKS = FACTORY.blockRegistry();

    public static final RegistryEntry<Block> CFB_TOASTER_SECRET_BUTTON = registerSecretButton(
            CookingForBlockheadsSecretButton.Variant.TOASTER,
            MapColor.METAL,
            SoundType.METAL,
            2.0f
    );

    public static final RegistryEntry<Block> CFB_WHITE_OVEN_SECRET_BUTTON = registerSecretButton(
            CookingForBlockheadsSecretButton.Variant.WHITE_OVEN,
            MapColor.QUARTZ,
            SoundType.METAL,
            3.5f
    );

    public static final RegistryEntry<Block> CFB_COW_JAR_SECRET_BUTTON = registerSecretButton(
            CookingForBlockheadsSecretButton.Variant.COW_JAR,
            MapColor.NONE,
            SoundType.GLASS,
            0.5f
    );

    public static final RegistryEntry<Block> CFB_SPICE_RACK_SECRET_BUTTON = registerSecretButton(
            CookingForBlockheadsSecretButton.Variant.SPICE_RACK,
            MapColor.WOOD,
            SoundType.WOOD,
            2.0f
    );

    public static final RegistryEntry<Block> CFB_TOOL_RACK_SECRET_BUTTON = registerSecretButton(
            CookingForBlockheadsSecretButton.Variant.TOOL_RACK,
            MapColor.METAL,
            SoundType.METAL,
            2.0f
    );

    public static final RegistryEntry<Block> CFB_CUTTING_BOARD_SECRET_BUTTON = registerSecretButton(
            CookingForBlockheadsSecretButton.Variant.CUTTING_BOARD,
            MapColor.WOOD,
            SoundType.WOOD,
            1.5f
    );

    private CookingForBlockheadsBlocks() {
    }

    private static RegistryEntry<Block> registerSecretButton(
            CookingForBlockheadsSecretButton.Variant variant,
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
                    if (variant.pressedLightLevel() > 0 || variant.unpressedLightLevel() > 0) {
                        props.lightLevel(state -> variant.lightLevel(
                                state.getValue(CookingForBlockheadsSecretButton.PRESSED)
                        ));
                    }
                    return props;
                },
                props -> new CookingForBlockheadsSecretButton(
                        props,
                        variant,
                        FACTORY.lazyModBlock(variant.disguiseTargetPath())
                )
        );
        FACTORY.registerBlockItem(variant.blockId(), block);
        return block;
    }
}
