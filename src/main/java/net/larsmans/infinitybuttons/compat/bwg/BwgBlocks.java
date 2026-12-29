package net.larsmans.infinitybuttons.compat.bwg;

import net.larsmans.infinitybuttons.block.custom.button.FallingButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.ChiseledStoneBrickSecretButton;
import net.larsmans.infinitybuttons.compat.core.CompatBlockFactory;
import net.larsmans.infinitybuttons.compat.core.CompatSecretButtonStyle;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;

public final class BwgBlocks {

    public static final CompatBlockFactory FACTORY =
            CompatBlockFactory.create(BwgCompat.BWG_MOD_ID);
    public static final IBRegistry<Block> BLOCKS = FACTORY.blockRegistry();

    // 3 animated BER arcane & frost buttons
    public static final RegistryEntry<Block> BLUE_ENCHANTED_IMBUED_BUTTON =
            registerArcaneButton(BwgArcaneButton.Variant.BLUE_ENCHANTED_IMBUED);
    public static final RegistryEntry<Block> GREEN_ENCHANTED_IMBUED_BUTTON =
            registerArcaneButton(BwgArcaneButton.Variant.GREEN_ENCHANTED_IMBUED);
    public static final RegistryEntry<Block> FROSTED_AMBER_BUTTON =
            registerArcaneButton(BwgArcaneButton.Variant.FROSTED_AMBER);

    // 4 signature secret buttons
    public static final RegistryEntry<Block> BLUE_ENCHANTED_BOOKSHELF_SECRET_BUTTON =
            registerBookshelfSecretButton(
                    "blue_enchanted_bookshelf_secret_button",
                    "blue_enchanted_bookshelf",
                    MapColor.COLOR_BLUE
            );
    public static final RegistryEntry<Block> CHISELED_DACITE_BRICK_SECRET_BUTTON =
            registerChiseledBrickSecretButton(
                    "chiseled_dacite_brick_secret_button",
                    "chiseled_dacite_bricks",
                    MapColor.STONE,
                    SoundType.STONE,
                    1.5f,
                    6.0f
            );
    public static final RegistryEntry<Block> CHISELED_RED_ROCK_BRICK_SECRET_BUTTON =
            registerChiseledBrickSecretButton(
                    "chiseled_red_rock_brick_secret_button",
                    "chiseled_red_rock_bricks",
                    MapColor.TERRACOTTA_RED,
                    SoundType.STONE,
                    1.5f,
                    6.0f
            );
    public static final RegistryEntry<Block> CHISELED_FROSTED_AMBER_BRICK_SECRET_BUTTON =
            registerChiseledBrickSecretButton(
                    "chiseled_frosted_amber_brick_secret_button",
                    "chiseled_frosted_amber_bricks",
                    MapColor.ICE,
                    SoundType.AMETHYST,
                    1.5f,
                    6.0f
            );

    // 2 black sand falling buttons (bwg_ prefix avoids collision with BopBlocks.BLACK_SAND_BUTTON)
    public static final RegistryEntry<Block> BWG_BLACK_SAND_BUTTON =
            registerSandButton("bwg_black_sand", MapColor.COLOR_BLACK, false);
    public static final RegistryEntry<Block> BWG_BLACK_SAND_LARGE_BUTTON =
            registerSandButton("bwg_black_sand", MapColor.COLOR_BLACK, true);

    private BwgBlocks() {
    }

    private static RegistryEntry<Block> registerArcaneButton(BwgArcaneButton.Variant variant) {
        String blockId = variant.blockId();
        RegistryEntry<Block> block = FACTORY.registerBlock(
                blockId,
                () -> BwgArcaneButton.createProperties(variant),
                props -> new BwgArcaneButton(props, variant)
        );
        FACTORY.registerBlockItem(blockId, block);
        return block;
    }

    private static RegistryEntry<Block> registerBookshelfSecretButton(
            String blockId,
            String baseBlockPath,
            MapColor mapColor
    ) {
        RegistryEntry<Block> block = FACTORY.registerBlock(
                blockId,
                () -> CompatBlockFactory.secretProperties(mapColor, SoundType.WOOD, false, 1.5f, 1.5f),
                props -> CompatSecretButtonStyle.BOOKSHELF.create(
                        props,
                        FACTORY.lazyModBlock(baseBlockPath)
                )
        );
        FACTORY.registerBlockItem(blockId, block);
        return block;
    }

    private static RegistryEntry<Block> registerChiseledBrickSecretButton(
            String blockId,
            String baseBlockPath,
            MapColor mapColor,
            SoundType soundType,
            float destroyTime,
            float explosionResistance
    ) {
        RegistryEntry<Block> block = FACTORY.registerBlock(
                blockId,
                () -> CompatBlockFactory.secretProperties(
                        mapColor,
                        soundType,
                        true,
                        destroyTime,
                        explosionResistance
                ),
                props -> new ChiseledStoneBrickSecretButton(
                        props,
                        FACTORY.lazyModBlock(baseBlockPath)
                )
        );
        FACTORY.registerBlockItem(blockId, block);
        return block;
    }

    private static RegistryEntry<Block> registerSandButton(String name, MapColor mapColor, boolean large) {
        String blockId = large ? name + "_large_button" : name + "_button";
        RegistryEntry<Block> block = FACTORY.registerBlock(
                blockId,
                () -> CompatBlockFactory.smallButtonProperties(mapColor, SoundType.SAND, false),
                props -> new FallingButton(false, props, large)
        );
        FACTORY.registerBlockItem(blockId, block);
        return block;
    }
}
