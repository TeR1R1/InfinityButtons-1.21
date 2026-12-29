package net.larsmans.infinitybuttons.compat.handcrafted;

import net.larsmans.infinitybuttons.block.custom.button.AbstractHorizontalButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.BookshelfSecretButton;
import net.larsmans.infinitybuttons.compat.core.CompatBlockFactory;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;

public final class HandcraftedBlocks {

    public static final CompatBlockFactory FACTORY = CompatBlockFactory.create(HandcraftedCompat.HANDCRAFTED_MOD_ID);
    public static final IBRegistry<Block> BLOCKS = FACTORY.blockRegistry();

    public static final RegistryEntry<Block> BEAR_TROPHY_BUTTON = registerTrophy("bear_trophy_button", HandcraftedTrophyButton.Style.BEAR);
    public static final RegistryEntry<Block> BLAZE_TROPHY_BUTTON = registerTrophy("blaze_trophy_button", HandcraftedTrophyButton.Style.BLAZE);
    public static final RegistryEntry<Block> FOX_TROPHY_BUTTON = registerTrophy("fox_trophy_button", HandcraftedTrophyButton.Style.FOX);
    public static final RegistryEntry<Block> GOAT_TROPHY_BUTTON = registerTrophy("goat_trophy_button", HandcraftedTrophyButton.Style.GOAT);
    public static final RegistryEntry<Block> WOLF_TROPHY_BUTTON = registerTrophy("wolf_trophy_button", HandcraftedTrophyButton.Style.WOLF);
    public static final RegistryEntry<Block> WITHER_SKELETON_TROPHY_BUTTON = registerTrophy("wither_skeleton_trophy_button", HandcraftedTrophyButton.Style.WITHER_SKELETON);

    public static final RegistryEntry<Block> STACKABLE_BOOK_SECRET_BUTTON = registerStackableBook();

    public static final RegistryEntry<Block> BERRY_JAM_JAR_BUTTON = registerProp(
            "berry_jam_jar_button",
            HandcraftedPropButton.Style.BERRY_JAM_JAR,
            MapColor.COLOR_PURPLE,
            SoundType.GLASS,
            0.3f
    );
    public static final RegistryEntry<Block> GOLDEN_MEDIUM_POT_BUTTON = registerProp(
            "golden_medium_pot_button",
            HandcraftedPropButton.Style.GOLDEN_MEDIUM_POT,
            MapColor.GOLD,
            SoundType.METAL,
            0.7f
    );
    public static final RegistryEntry<Block> TERRACOTTA_MEDIUM_POT_BUTTON = registerProp(
            "terracotta_medium_pot_button",
            HandcraftedPropButton.Style.TERRACOTTA_MEDIUM_POT,
            MapColor.TERRACOTTA_ORANGE,
            SoundType.DECORATED_POT,
            0.6f
    );
    public static final RegistryEntry<Block> BLUE_GLAZED_MEDIUM_POT_BUTTON = registerProp(
            "blue_glazed_medium_pot_button",
            HandcraftedPropButton.Style.BLUE_GLAZED_MEDIUM_POT,
            MapColor.COLOR_BLUE,
            SoundType.DECORATED_POT,
            0.6f
    );
    public static final RegistryEntry<Block> TERRACOTTA_CUP_BUTTON = registerProp(
            "terracotta_cup_button",
            HandcraftedPropButton.Style.TERRACOTTA_CUP,
            MapColor.TERRACOTTA_ORANGE,
            SoundType.DECORATED_POT,
            0.3f
    );
    public static final RegistryEntry<Block> WHITE_PLATE_BUTTON = registerProp(
            "white_plate_button",
            HandcraftedPropButton.Style.WHITE_PLATE,
            MapColor.QUARTZ,
            SoundType.DECORATED_POT,
            0.3f
    );
    public static final RegistryEntry<Block> OVEN_SECRET_BUTTON = registerOven();

    private HandcraftedBlocks() {
    }

    private static RegistryEntry<Block> registerTrophy(String blockId, HandcraftedTrophyButton.Style style) {
        RegistryEntry<Block> block = FACTORY.registerBlock(
                blockId,
                () -> BlockBehaviour.Properties.of()
                        .mapColor(MapColor.WOOD)
                        .noOcclusion()
                        .pushReaction(PushReaction.DESTROY)
                        .strength(0.5f)
                        .sound(SoundType.WOOD),
                props -> new HandcraftedTrophyButton(props, style)
        );
        FACTORY.registerBlockItem(blockId, block);
        return block;
    }

    private static RegistryEntry<Block> registerProp(
            String blockId,
            HandcraftedPropButton.Style style,
            MapColor mapColor,
            SoundType soundType,
            float strength
    ) {
        RegistryEntry<Block> block = FACTORY.registerBlock(
                blockId,
                () -> BlockBehaviour.Properties.of()
                        .mapColor(mapColor)
                        .noOcclusion()
                        .pushReaction(PushReaction.DESTROY)
                        .strength(strength)
                        .sound(soundType),
                props -> new HandcraftedPropButton(props, style)
        );
        FACTORY.registerBlockItem(blockId, block);
        return block;
    }

    private static RegistryEntry<Block> registerStackableBook() {
        String blockId = "stackable_book_secret_button";
        RegistryEntry<Block> block = FACTORY.registerBlock(
                blockId,
                () -> CompatBlockFactory.secretProperties(MapColor.WOOD, SoundType.WOOD, false, 1.5f, 1.5f),
                props -> new BookshelfSecretButton(props, FACTORY.lazyModBlock("stackable_book"))
        );
        FACTORY.registerBlockItem(blockId, block);
        return block;
    }

    private static RegistryEntry<Block> registerOven() {
        String blockId = "oven_secret_button";
        RegistryEntry<Block> block = FACTORY.registerBlock(
                blockId,
                () -> CompatBlockFactory.secretProperties(MapColor.STONE, SoundType.STONE, true, 3.5f, 3.5f)
                        .lightLevel(state -> state.getValue(AbstractHorizontalButton.PRESSED) ? 13 : 0),
                props -> new HandcraftedOvenSecretButton(props, FACTORY.lazyModBlock("oven"))
        );
        FACTORY.registerBlockItem(blockId, block);
        return block;
    }
}
