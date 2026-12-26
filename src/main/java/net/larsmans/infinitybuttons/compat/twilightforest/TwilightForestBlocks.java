package net.larsmans.infinitybuttons.compat.twilightforest;

//? if neoforge {
import net.larsmans.infinitybuttons.compat.core.CompatBlockFactory;
import net.larsmans.infinitybuttons.compat.core.CompatMaterialSet;
import net.larsmans.infinitybuttons.compat.core.CompatSecretButtonStyle;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class TwilightForestBlocks {

    public static final CompatBlockFactory FACTORY = CompatBlockFactory.create(TwilightForestCompat.TWILIGHT_FOREST_MOD_ID);
    public static final IBRegistry<Block> BLOCKS = FACTORY.blockRegistry();

    // 8 Twilight Forest wood plank secret buttons (twilight_mangrove_* avoids colliding with vanilla mangrove)
    public static final CompatMaterialSet TWILIGHT_OAK = registerWood("twilight_oak", MapColor.WOOD);
    public static final CompatMaterialSet CANOPY = registerWood("canopy", MapColor.PODZOL);
    public static final CompatMaterialSet TWILIGHT_MANGROVE = FACTORY.registerWoodFamily(
            "twilight_mangrove",
            MapColor.COLOR_LIGHT_GREEN,
            SoundType.WOOD,
            "mangrove_planks",
            false,
            false,
            true
    );
    public static final CompatMaterialSet DARK = registerWood("dark", MapColor.COLOR_BROWN);
    public static final CompatMaterialSet TIME = registerWood("time", MapColor.GOLD);
    public static final CompatMaterialSet TRANSFORMATION = registerWood("transformation", MapColor.COLOR_CYAN);
    public static final CompatMaterialSet MINING = registerWood("mining", MapColor.TERRACOTTA_YELLOW);
    public static final CompatMaterialSet SORTING = registerWood("sorting", MapColor.TERRACOTTA_BROWN);

    // 3 core dungeon brick secret buttons
    public static final RegistryEntry<Block> MAZESTONE_BRICK_SECRET_BUTTON = registerDungeonBrick(
            "mazestone_brick_secret_button",
            "mazestone_brick",
            MapColor.STONE,
            3.0f,
            6.0f
    );
    public static final RegistryEntry<Block> UNDERBRICK_SECRET_BUTTON = registerDungeonBrick(
            "underbrick_secret_button",
            "underbrick",
            MapColor.TERRACOTTA_GRAY,
            1.5f,
            6.0f
    );
    public static final RegistryEntry<Block> CASTLE_BRICK_SECRET_BUTTON = registerDungeonBrick(
            "castle_brick_secret_button",
            "castle_brick",
            MapColor.QUARTZ,
            2.0f,
            6.0f
    );

    // 9 Twilight Forest Boss Trophy interactive buttons
    public static final RegistryEntry<Block> NAGA_TROPHY_BUTTON = registerBossTrophy(
            "naga_trophy_button",
            TwilightBossTrophyButton.BossTrophyType.NAGA,
            MapColor.COLOR_GREEN
    );
    public static final RegistryEntry<Block> LICH_TROPHY_BUTTON = registerBossTrophy(
            "lich_trophy_button",
            TwilightBossTrophyButton.BossTrophyType.LICH,
            MapColor.GOLD
    );
    public static final RegistryEntry<Block> MINOSHROOM_TROPHY_BUTTON = registerBossTrophy(
            "minoshroom_trophy_button",
            TwilightBossTrophyButton.BossTrophyType.MINOSHROOM,
            MapColor.COLOR_RED
    );
    public static final RegistryEntry<Block> HYDRA_TROPHY_BUTTON = registerBossTrophy(
            "hydra_trophy_button",
            TwilightBossTrophyButton.BossTrophyType.HYDRA,
            MapColor.COLOR_CYAN
    );
    public static final RegistryEntry<Block> KNIGHT_PHANTOM_TROPHY_BUTTON = registerBossTrophy(
            "knight_phantom_trophy_button",
            TwilightBossTrophyButton.BossTrophyType.KNIGHT_PHANTOM,
            MapColor.METAL
    );
    public static final RegistryEntry<Block> UR_GHAST_TROPHY_BUTTON = registerBossTrophy(
            "ur_ghast_trophy_button",
            TwilightBossTrophyButton.BossTrophyType.UR_GHAST,
            MapColor.CRIMSON_NYLIUM
    );
    public static final RegistryEntry<Block> ALPHA_YETI_TROPHY_BUTTON = registerBossTrophy(
            "alpha_yeti_trophy_button",
            TwilightBossTrophyButton.BossTrophyType.ALPHA_YETI,
            MapColor.SNOW
    );
    public static final RegistryEntry<Block> SNOW_QUEEN_TROPHY_BUTTON = registerBossTrophy(
            "snow_queen_trophy_button",
            TwilightBossTrophyButton.BossTrophyType.SNOW_QUEEN,
            MapColor.ICE
    );
    public static final RegistryEntry<Block> QUEST_RAM_TROPHY_BUTTON = registerBossTrophy(
            "quest_ram_trophy_button",
            TwilightBossTrophyButton.BossTrophyType.QUEST_RAM,
            MapColor.WOOL
    );

    // 3 Twilight Forest fantasy redstone mechanism buttons
    public static final RegistryEntry<Block> CARMINITE_REACTOR_BUTTON = registerCarminiteReactor();
    public static final RegistryEntry<Block> FIREFLY_JAR_BUTTON = registerJarButton(
            "firefly_jar_button",
            TwilightJarButton.JarType.FIREFLY,
            MapColor.COLOR_YELLOW
    );
    public static final RegistryEntry<Block> CICADA_JAR_BUTTON = registerJarButton(
            "cicada_jar_button",
            TwilightJarButton.JarType.CICADA,
            MapColor.COLOR_LIGHT_BLUE
    );

    private TwilightForestBlocks() {
    }

    private static CompatMaterialSet registerWood(String materialName, MapColor mapColor) {
        return FACTORY.registerWoodFamily(materialName, mapColor, false, false, true);
    }

    private static RegistryEntry<Block> registerDungeonBrick(
            String blockId,
            String upstreamBlockPath,
            MapColor mapColor,
            float destroyTime,
            float explosionResistance
    ) {
        RegistryEntry<Block> block = FACTORY.registerBlock(
                blockId,
                () -> CompatBlockFactory.secretProperties(mapColor, SoundType.STONE, true, destroyTime, explosionResistance),
                props -> CompatSecretButtonStyle.BIG_BRICK.create(props, FACTORY.resolveModBlock(upstreamBlockPath))
        );
        FACTORY.registerBlockItem(blockId, block);
        return block;
    }

    private static RegistryEntry<Block> registerBossTrophy(
            String blockId,
            TwilightBossTrophyButton.BossTrophyType bossType,
            MapColor mapColor
    ) {
        RegistryEntry<Block> block = FACTORY.registerBlock(
                blockId,
                () -> BlockBehaviour.Properties.of()
                        .mapColor(mapColor)
                        .noOcclusion()
                        .strength(1.0f)
                        .sound(SoundType.WOOD)
                        .lightLevel(state -> state.getValue(TwilightBossTrophyButton.PRESSED) ? 7 : 0),
                props -> new TwilightBossTrophyButton(props, bossType)
        );
        FACTORY.registerBlockItem(blockId, block);
        return block;
    }

    private static RegistryEntry<Block> registerCarminiteReactor() {
        String blockId = "carminite_reactor_button";
        RegistryEntry<Block> block = FACTORY.registerBlock(
                blockId,
                () -> CompatBlockFactory.secretProperties(MapColor.COLOR_RED, SoundType.WOOD, true, 1.5f, 6.0f)
                        .lightLevel(state -> state.getValue(CarminiteReactorButton.PRESSED) ? 13 : 4),
                props -> new CarminiteReactorButton(props, () -> FACTORY.resolveModBlock("carminite_reactor"))
        );
        FACTORY.registerBlockItem(blockId, block);
        return block;
    }

    private static RegistryEntry<Block> registerJarButton(
            String blockId,
            TwilightJarButton.JarType jarType,
            MapColor mapColor
    ) {
        RegistryEntry<Block> block = FACTORY.registerBlock(
                blockId,
                () -> BlockBehaviour.Properties.of()
                        .mapColor(mapColor)
                        .noOcclusion()
                        .strength(0.4f)
                        .sound(SoundType.GLASS)
                        .lightLevel(jarType::lightForState),
                props -> new TwilightJarButton(props, jarType)
        );
        FACTORY.registerBlockItem(blockId, block);
        return block;
    }
}
//?}
