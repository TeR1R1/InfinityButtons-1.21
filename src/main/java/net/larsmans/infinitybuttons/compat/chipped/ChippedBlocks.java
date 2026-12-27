package net.larsmans.infinitybuttons.compat.chipped;

import net.larsmans.infinitybuttons.compat.core.CompatBlockFactory;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

public final class ChippedBlocks {

    public static final CompatBlockFactory FACTORY = CompatBlockFactory.create(ChippedCompat.CHIPPED_MOD_ID);
    public static final IBRegistry<Block> BLOCKS = FACTORY.blockRegistry();

    public static final RegistryEntry<Block> ALCHEMY_BENCH_BUTTON = registerWorkbench(
            "alchemy_bench_button",
            ChippedWorkbenchButton.WorkbenchType.ALCHEMY_BENCH,
            MapColor.WOOD,
            SoundType.WOOD,
            false,
            2.5f,
            2.5f
    );
    public static final RegistryEntry<Block> BOTANIST_WORKBENCH_BUTTON = registerWorkbench(
            "botanist_workbench_button",
            ChippedWorkbenchButton.WorkbenchType.BOTANIST_WORKBENCH,
            MapColor.WOOD,
            SoundType.WOOD,
            false,
            2.5f,
            2.5f
    );
    public static final RegistryEntry<Block> CARPENTERS_TABLE_BUTTON = registerWorkbench(
            "carpenters_table_button",
            ChippedWorkbenchButton.WorkbenchType.CARPENTERS_TABLE,
            MapColor.WOOD,
            SoundType.WOOD,
            false,
            2.5f,
            2.5f
    );
    public static final RegistryEntry<Block> GLASSBLOWER_BUTTON = registerWorkbench(
            "glassblower_button",
            ChippedWorkbenchButton.WorkbenchType.GLASSBLOWER,
            MapColor.STONE,
            SoundType.STONE,
            true,
            3.5f,
            3.5f
    );
    public static final RegistryEntry<Block> LOOM_TABLE_BUTTON = registerWorkbench(
            "loom_table_button",
            ChippedWorkbenchButton.WorkbenchType.LOOM_TABLE,
            MapColor.WOOD,
            SoundType.WOOD,
            false,
            2.5f,
            2.5f
    );
    public static final RegistryEntry<Block> MASON_TABLE_BUTTON = registerWorkbench(
            "mason_table_button",
            ChippedWorkbenchButton.WorkbenchType.MASON_TABLE,
            MapColor.STONE,
            SoundType.STONE,
            true,
            3.5f,
            3.5f
    );
    public static final RegistryEntry<Block> TINKERING_TABLE_BUTTON = registerWorkbench(
            "tinkering_table_button",
            ChippedWorkbenchButton.WorkbenchType.TINKERING_TABLE,
            MapColor.METAL,
            SoundType.METAL,
            true,
            3.5f,
            3.5f
    );

    public static final RegistryEntry<Block> BIG_LANTERN_BUTTON = registerBigLantern(
            "big_lantern_button",
            "big_lantern",
            false,
            15
    );
    public static final RegistryEntry<Block> BIG_SOUL_LANTERN_BUTTON = registerBigLantern(
            "big_soul_lantern_button",
            "big_soul_lantern",
            true,
            10
    );

    private ChippedBlocks() {
    }

    private static RegistryEntry<Block> registerWorkbench(
            String blockId,
            ChippedWorkbenchButton.WorkbenchType workbenchType,
            MapColor mapColor,
            SoundType soundType,
            boolean requiresCorrectTool,
            float destroyTime,
            float explosionResistance
    ) {
        RegistryEntry<Block> block = FACTORY.registerBlock(
                blockId,
                () -> CompatBlockFactory.secretProperties(
                        mapColor,
                        soundType,
                        requiresCorrectTool,
                        destroyTime,
                        explosionResistance
                ),
                props -> new ChippedWorkbenchButton(props, workbenchType)
        );
        FACTORY.registerBlockItem(blockId, block);
        return block;
    }

    private static RegistryEntry<Block> registerBigLantern(
            String blockId,
            String upstreamBlockPath,
            boolean soul,
            int lightLevel
    ) {
        RegistryEntry<Block> block = FACTORY.registerBlock(
                blockId,
                () -> BlockBehaviour.Properties.of()
                        .mapColor(MapColor.METAL)
                        .requiresCorrectToolForDrops()
                        .strength(3.5f)
                        .sound(SoundType.LANTERN)
                        .lightLevel(state -> lightLevel)
                        .noOcclusion(),
                props -> new ChippedBigLanternButton(props, false, soul, FACTORY.lazyModBlock(upstreamBlockPath))
        );
        FACTORY.registerBlockItem(blockId, block);
        return block;
    }
}
