package net.larsmans.infinitybuttons.compat.handcrafted;

import net.larsmans.infinitybuttons.block.custom.secretbutton.BookshelfSecretButton;
import net.larsmans.infinitybuttons.compat.core.CompatBlockFactory;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class HandcraftedBlocks {

    public static final CompatBlockFactory FACTORY = CompatBlockFactory.create(HandcraftedCompat.HANDCRAFTED_MOD_ID);
    public static final IBRegistry<Block> BLOCKS = FACTORY.blockRegistry();

    public static final RegistryEntry<Block> BEAR_TROPHY_BUTTON = registerTrophy("bear_trophy_button", HandcraftedTrophyButton.TrophyTheme.BEAR);
    public static final RegistryEntry<Block> BLAZE_TROPHY_BUTTON = registerTrophy("blaze_trophy_button", HandcraftedTrophyButton.TrophyTheme.BLAZE);
    public static final RegistryEntry<Block> FOX_TROPHY_BUTTON = registerTrophy("fox_trophy_button", HandcraftedTrophyButton.TrophyTheme.FOX);
    public static final RegistryEntry<Block> GOAT_TROPHY_BUTTON = registerTrophy("goat_trophy_button", HandcraftedTrophyButton.TrophyTheme.GOAT);
    public static final RegistryEntry<Block> WOLF_TROPHY_BUTTON = registerTrophy("wolf_trophy_button", HandcraftedTrophyButton.TrophyTheme.WOLF);
    public static final RegistryEntry<Block> WITHER_SKELETON_TROPHY_BUTTON = registerTrophy("wither_skeleton_trophy_button", HandcraftedTrophyButton.TrophyTheme.WITHER_SKELETON);

    public static final RegistryEntry<Block> STACKABLE_BOOK_SECRET_BUTTON = registerStackableBook();

    private HandcraftedBlocks() {
    }

    private static RegistryEntry<Block> registerTrophy(String blockId, HandcraftedTrophyButton.TrophyTheme theme) {
        RegistryEntry<Block> block = FACTORY.registerBlock(
                blockId,
                () -> BlockBehaviour.Properties.of()
                        .mapColor(MapColor.WOOD)
                        .noOcclusion()
                        .strength(0.5f)
                        .sound(SoundType.WOOD),
                props -> new HandcraftedTrophyButton(props, theme)
        );
        FACTORY.registerBlockItem(blockId, block);
        return block;
    }

    private static RegistryEntry<Block> registerStackableBook() {
        String blockId = "stackable_book_secret_button";
        RegistryEntry<Block> block = FACTORY.registerBlock(
                blockId,
                () -> CompatBlockFactory.secretProperties(MapColor.WOOD, SoundType.WOOD, false, 1.5f, 1.5f),
                props -> new BookshelfSecretButton(props, FACTORY.resolveModBlock("stackable_book"))
        );
        FACTORY.registerBlockItem(blockId, block);
        return block;
    }
}
