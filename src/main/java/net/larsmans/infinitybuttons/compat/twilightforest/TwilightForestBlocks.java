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
                props -> CompatSecretButtonStyle.BIG_BRICK.create(props, FACTORY.lazyModBlock(upstreamBlockPath))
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
                props -> new CarminiteReactorButton(props, FACTORY.lazyModBlock("carminite_reactor"))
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
