package net.larsmans.infinitybuttons.compat.create;

import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.block.custom.secretbutton.BigBrickSecretButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.FullBlockBrickSecretButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.TileSecretButton;
import net.larsmans.infinitybuttons.block.feedback.ButtonFeedbackProfiles;
import net.larsmans.infinitybuttons.registry.IBRegistrationHelpers;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;

import java.util.function.Function;
import java.util.function.Supplier;

public final class CreateBlocks {

    public static final IBRegistry<Block> BLOCKS = IBRegistry.create(Registries.BLOCK, InfinityButtons.MOD_ID);

    public static final RegistryEntry<Block> CUT_GRANITE_BRICK_SECRET_BUTTON = registerCutBrick("granite", MapColor.DIRT, SoundType.STONE, 1.5f, 6.0f);
    public static final RegistryEntry<Block> SMALL_GRANITE_BRICK_SECRET_BUTTON = registerSmallBrick("granite", MapColor.DIRT, SoundType.STONE, 1.5f, 6.0f);
    public static final RegistryEntry<Block> CUT_DIORITE_BRICK_SECRET_BUTTON = registerCutBrick("diorite", MapColor.QUARTZ, SoundType.STONE, 1.5f, 6.0f);
    public static final RegistryEntry<Block> SMALL_DIORITE_BRICK_SECRET_BUTTON = registerSmallBrick("diorite", MapColor.QUARTZ, SoundType.STONE, 1.5f, 6.0f);
    public static final RegistryEntry<Block> CUT_ANDESITE_BRICK_SECRET_BUTTON = registerCutBrick("andesite", MapColor.STONE, SoundType.STONE, 1.5f, 6.0f);
    public static final RegistryEntry<Block> SMALL_ANDESITE_BRICK_SECRET_BUTTON = registerSmallBrick("andesite", MapColor.STONE, SoundType.STONE, 1.5f, 6.0f);
    public static final RegistryEntry<Block> CUT_CALCITE_BRICK_SECRET_BUTTON = registerCutBrick("calcite", MapColor.TERRACOTTA_WHITE, SoundType.CALCITE, 0.75f, 0.75f);
    public static final RegistryEntry<Block> SMALL_CALCITE_BRICK_SECRET_BUTTON = registerSmallBrick("calcite", MapColor.TERRACOTTA_WHITE, SoundType.CALCITE, 0.75f, 0.75f);
    public static final RegistryEntry<Block> CUT_DRIPSTONE_BRICK_SECRET_BUTTON = registerCutBrick("dripstone", MapColor.TERRACOTTA_BROWN, SoundType.DRIPSTONE_BLOCK, 1.5f, 1.0f);
    public static final RegistryEntry<Block> SMALL_DRIPSTONE_BRICK_SECRET_BUTTON = registerSmallBrick("dripstone", MapColor.TERRACOTTA_BROWN, SoundType.DRIPSTONE_BLOCK, 1.5f, 1.0f);
    public static final RegistryEntry<Block> CUT_DEEPSLATE_BRICK_SECRET_BUTTON = registerCutBrick("deepslate", MapColor.DEEPSLATE, SoundType.DEEPSLATE_BRICKS, 3.0f, 6.0f);
    public static final RegistryEntry<Block> SMALL_DEEPSLATE_BRICK_SECRET_BUTTON = registerSmallBrick("deepslate", MapColor.DEEPSLATE, SoundType.DEEPSLATE_BRICKS, 3.0f, 6.0f);
    public static final RegistryEntry<Block> CUT_TUFF_BRICK_SECRET_BUTTON = registerCutBrick("tuff", MapColor.TERRACOTTA_GRAY, SoundType.TUFF, 1.5f, 6.0f);
    public static final RegistryEntry<Block> SMALL_TUFF_BRICK_SECRET_BUTTON = registerSmallBrick("tuff", MapColor.TERRACOTTA_GRAY, SoundType.TUFF, 1.5f, 6.0f);
    public static final RegistryEntry<Block> CUT_ASURINE_BRICK_SECRET_BUTTON = registerCutBrick("asurine", MapColor.COLOR_BLUE, SoundType.STONE, 1.25f, 4.2f);
    public static final RegistryEntry<Block> SMALL_ASURINE_BRICK_SECRET_BUTTON = registerSmallBrick("asurine", MapColor.COLOR_BLUE, SoundType.STONE, 1.25f, 4.2f);
    public static final RegistryEntry<Block> CUT_CRIMSITE_BRICK_SECRET_BUTTON = registerCutBrick("crimsite", MapColor.COLOR_RED, SoundType.STONE, 1.25f, 4.2f);
    public static final RegistryEntry<Block> SMALL_CRIMSITE_BRICK_SECRET_BUTTON = registerSmallBrick("crimsite", MapColor.COLOR_RED, SoundType.STONE, 1.25f, 4.2f);
    public static final RegistryEntry<Block> CUT_LIMESTONE_BRICK_SECRET_BUTTON = registerCutBrick("limestone", MapColor.SAND, SoundType.STONE, 1.25f, 4.2f);
    public static final RegistryEntry<Block> SMALL_LIMESTONE_BRICK_SECRET_BUTTON = registerSmallBrick("limestone", MapColor.SAND, SoundType.STONE, 1.25f, 4.2f);
    public static final RegistryEntry<Block> CUT_OCHRUM_BRICK_SECRET_BUTTON = registerCutBrick("ochrum", MapColor.TERRACOTTA_YELLOW, SoundType.STONE, 1.25f, 4.2f);
    public static final RegistryEntry<Block> SMALL_OCHRUM_BRICK_SECRET_BUTTON = registerSmallBrick("ochrum", MapColor.TERRACOTTA_YELLOW, SoundType.STONE, 1.25f, 4.2f);
    public static final RegistryEntry<Block> CUT_SCORIA_BRICK_SECRET_BUTTON = registerCutBrick("scoria", MapColor.TERRACOTTA_BROWN, SoundType.STONE, 1.25f, 4.2f);
    public static final RegistryEntry<Block> SMALL_SCORIA_BRICK_SECRET_BUTTON = registerSmallBrick("scoria", MapColor.TERRACOTTA_BROWN, SoundType.STONE, 1.25f, 4.2f);
    public static final RegistryEntry<Block> CUT_SCORCHIA_BRICK_SECRET_BUTTON = registerCutBrick("scorchia", MapColor.COLOR_BLACK, SoundType.STONE, 1.25f, 4.2f);
    public static final RegistryEntry<Block> SMALL_SCORCHIA_BRICK_SECRET_BUTTON = registerSmallBrick("scorchia", MapColor.COLOR_BLACK, SoundType.STONE, 1.25f, 4.2f);
    public static final RegistryEntry<Block> CUT_VERIDIUM_BRICK_SECRET_BUTTON = registerCutBrick("veridium", MapColor.WARPED_NYLIUM, SoundType.STONE, 1.25f, 4.2f);
    public static final RegistryEntry<Block> SMALL_VERIDIUM_BRICK_SECRET_BUTTON = registerSmallBrick("veridium", MapColor.WARPED_NYLIUM, SoundType.STONE, 1.25f, 4.2f);

    public static final RegistryEntry<Block> ROSE_QUARTZ_TILE_SECRET_BUTTON = registerBlock(
            "rose_quartz_tile_secret_button",
            () -> secretStoneProperties(MapColor.COLOR_PINK, SoundType.STONE, 1.5f, 6.0f),
            props -> new TileSecretButton(props, byCreateBlock("rose_quartz_tiles"), ButtonFeedbackProfiles.SECRET_CRYSTAL)
    );
    public static final RegistryEntry<Block> SMALL_ROSE_QUARTZ_TILE_SECRET_BUTTON = registerBlock(
            "small_rose_quartz_tile_secret_button",
            () -> secretStoneProperties(MapColor.COLOR_PINK, SoundType.STONE, 1.5f, 6.0f),
            props -> new FullBlockBrickSecretButton(props, byCreateBlock("small_rose_quartz_tiles"), ButtonFeedbackProfiles.SECRET_CRYSTAL)
    );

    public static final RegistryEntry<Block> BRASS_VALVE_BUTTON = registerMechanicalButton(
            "brass_valve_button",
            MapColor.GOLD,
            SoundType.METAL,
            CreateMechanicalButton.MechanismStyle.BRASS_VALVE
    );
    public static final RegistryEntry<Block> COPPER_PRESSURE_VALVE_BUTTON = registerMechanicalButton(
            "copper_pressure_valve_button",
            MapColor.COLOR_ORANGE,
            SoundType.COPPER,
            CreateMechanicalButton.MechanismStyle.COPPER_PRESSURE_VALVE
    );
    public static final RegistryEntry<Block> ANDESITE_MECHANICAL_BUTTON = registerMechanicalButton(
            "andesite_mechanical_button",
            MapColor.STONE,
            SoundType.NETHERITE_BLOCK,
            CreateMechanicalButton.MechanismStyle.ANDESITE_MECHANICAL
    );

    private CreateBlocks() {
    }

    private static RegistryEntry<Block> registerMechanicalButton(
            String name,
            MapColor color,
            SoundType sound,
            CreateMechanicalButton.MechanismStyle style
    ) {
        return registerBlock(
                name,
                () -> mechanicalButtonProperties(color, sound),
                props -> new CreateMechanicalButton(props, style)
        );
    }

    private static BlockBehaviour.Properties mechanicalButtonProperties(MapColor color, SoundType sound) {
        return BlockBehaviour.Properties.of()
                .mapColor(color)
                .noCollission()
                .noOcclusion()
                .sound(sound)
                .strength(1.0f, 3.0f);
    }

    private static RegistryEntry<Block> registerCutBrick(String stone, MapColor color, SoundType sound, float destroyTime, float explosionResistance) {
        return registerBlock(
                "cut_" + stone + "_brick_secret_button",
                () -> secretStoneProperties(color, sound, destroyTime, explosionResistance),
                props -> new BigBrickSecretButton(props, byCreateBlock("cut_" + stone + "_bricks"))
        );
    }

    private static RegistryEntry<Block> registerSmallBrick(String stone, MapColor color, SoundType sound, float destroyTime, float explosionResistance) {
        return registerBlock(
                "small_" + stone + "_brick_secret_button",
                () -> secretStoneProperties(color, sound, destroyTime, explosionResistance),
                props -> new FullBlockBrickSecretButton(props, byCreateBlock("small_" + stone + "_bricks"))
        );
    }

    private static BlockBehaviour.Properties secretStoneProperties(MapColor color, SoundType sound, float destroyTime, float explosionResistance) {
        return BlockBehaviour.Properties.of()
                .mapColor(color)
                .noOcclusion()
                .sound(sound)
                .requiresCorrectToolForDrops()
                .strength(destroyTime, explosionResistance);
    }

    private static Supplier<Block> byCreateBlock(String blockPath) {
        return IBRegistrationHelpers.lazyBlockById(CreateCompat.CREATE_MOD_ID, blockPath);
    }

    private static RegistryEntry<Block> registerBlock(String name, Supplier<BlockBehaviour.Properties> properties, Function<BlockBehaviour.Properties, Block> factory) {
        return IBRegistrationHelpers.registerBlock(BLOCKS, name, properties, factory);
    }
}
