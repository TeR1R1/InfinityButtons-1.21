package net.larsmans.infinitybuttons.compat.bop;

import net.larsmans.infinitybuttons.block.custom.button.FallingButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.ChiseledStoneBrickSecretButton;
import net.larsmans.infinitybuttons.compat.core.CompatBlockFactory;
import net.larsmans.infinitybuttons.compat.core.CompatMaterialSet;
import net.larsmans.infinitybuttons.compat.core.CompatSecretButtonStyle;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;

public final class BopBlocks {

    public static final CompatBlockFactory FACTORY = CompatBlockFactory.create(BopCompat.BOP_MOD_ID);
    public static final IBRegistry<Block> BLOCKS = FACTORY.blockRegistry();

    // 13 wood plank large buttons + 13 wood plank secret buttons (26 blocks)
    public static final CompatMaterialSet FIR = registerWood("fir", MapColor.WOOD);
    public static final CompatMaterialSet PINE = registerWood("pine", MapColor.TERRACOTTA_YELLOW);
    public static final CompatMaterialSet MAPLE = registerWood("maple", MapColor.COLOR_ORANGE);
    public static final CompatMaterialSet REDWOOD = registerWood("redwood", MapColor.TERRACOTTA_RED);
    public static final CompatMaterialSet MAHOGANY = registerWood("mahogany", MapColor.TERRACOTTA_PINK);
    public static final CompatMaterialSet JACARANDA = registerWood("jacaranda", MapColor.TERRACOTTA_WHITE);
    public static final CompatMaterialSet PALM = registerWood("palm", MapColor.TERRACOTTA_YELLOW);
    public static final CompatMaterialSet WILLOW = registerWood("willow", MapColor.TERRACOTTA_LIGHT_GREEN);
    public static final CompatMaterialSet DEAD = registerWood("dead", MapColor.STONE);
    public static final CompatMaterialSet MAGIC = registerWood("magic", MapColor.COLOR_LIGHT_BLUE);
    public static final CompatMaterialSet UMBRAN = registerWood("umbran", MapColor.TERRACOTTA_BLUE);
    public static final CompatMaterialSet HELLBARK = registerWood("hellbark", MapColor.TERRACOTTA_GRAY);
    public static final CompatMaterialSet EMPYREAL = registerWood("empyreal", MapColor.TERRACOTTA_PURPLE);

    // 2 brimstone brick secret buttons
    public static final CompatMaterialSet BRIMSTONE = FACTORY.registerStoneFamily(
            "brimstone",
            MapColor.TERRACOTTA_YELLOW,
            SoundType.STONE,
            1.5f,
            6.0f,
            "brimstone_bricks",
            CompatSecretButtonStyle.BIG_BRICK,
            false,
            false,
            true
    );
    public static final RegistryEntry<Block> BRIMSTONE_BRICK_SECRET_BUTTON = BRIMSTONE.secretButton().orElseThrow();
    public static final RegistryEntry<Block> CHISELED_BRIMSTONE_BRICK_SECRET_BUTTON = registerChiseledBrimstoneBrick();

    // 6 colored sand falling buttons (regular + large)
    public static final RegistryEntry<Block> WHITE_SAND_BUTTON = registerSandButton("white_sand", MapColor.SNOW, false);
    public static final RegistryEntry<Block> WHITE_SAND_LARGE_BUTTON = registerSandButton("white_sand", MapColor.SNOW, true);
    public static final RegistryEntry<Block> ORANGE_SAND_BUTTON = registerSandButton("orange_sand", MapColor.COLOR_ORANGE, false);
    public static final RegistryEntry<Block> ORANGE_SAND_LARGE_BUTTON = registerSandButton("orange_sand", MapColor.COLOR_ORANGE, true);
    public static final RegistryEntry<Block> BLACK_SAND_BUTTON = registerSandButton("black_sand", MapColor.COLOR_BLACK, false);
    public static final RegistryEntry<Block> BLACK_SAND_LARGE_BUTTON = registerSandButton("black_sand", MapColor.COLOR_BLACK, true);

    // 4 fantasy biome interactive buttons (glowing, particles, biome sounds & unique redstone behavior)
    public static final RegistryEntry<Block> GLOWSHROOM_BUTTON = registerFantasyButton(BopFantasyButton.Variant.GLOWSHROOM);
    public static final RegistryEntry<Block> ROSE_QUARTZ_BUTTON = registerFantasyButton(BopFantasyButton.Variant.ROSE_QUARTZ);
    public static final RegistryEntry<Block> FLESH_BUTTON = registerFantasyButton(BopFantasyButton.Variant.FLESH);
    public static final RegistryEntry<Block> BRIMSTONE_FUMAROLE_BUTTON = registerFantasyButton(BopFantasyButton.Variant.BRIMSTONE_FUMAROLE);

    private BopBlocks() {
    }

    private static CompatMaterialSet registerWood(String materialName, MapColor mapColor) {
        return FACTORY.registerWoodFamily(materialName, mapColor, false, true, true);
    }

    private static RegistryEntry<Block> registerChiseledBrimstoneBrick() {
        String blockId = "chiseled_brimstone_brick_secret_button";
        RegistryEntry<Block> block = FACTORY.registerBlock(
                blockId,
                () -> CompatBlockFactory.secretProperties(MapColor.TERRACOTTA_YELLOW, SoundType.STONE, true, 1.5f, 6.0f),
                props -> new ChiseledStoneBrickSecretButton(props, FACTORY.resolveModBlock("chiseled_brimstone_bricks"))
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

    private static RegistryEntry<Block> registerFantasyButton(BopFantasyButton.Variant variant) {
        String blockId = variant.blockId();
        RegistryEntry<Block> block = FACTORY.registerBlock(
                blockId,
                () -> BopFantasyButton.createProperties(variant),
                props -> new BopFantasyButton(props, variant)
        );
        FACTORY.registerBlockItem(blockId, block);
        return block;
    }
}
