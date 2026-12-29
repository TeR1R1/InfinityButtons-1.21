package net.larsmans.infinitybuttons.block;

import net.larsmans.infinitybuttons.InfinityButtons;
import net.larsmans.infinitybuttons.block.custom.Doorbell;
import net.larsmans.infinitybuttons.block.custom.DoorbellButton;
import net.larsmans.infinitybuttons.block.custom.LampButton;
import net.larsmans.infinitybuttons.block.custom.LanternButton;
import net.larsmans.infinitybuttons.block.custom.button.ArrowButton;
import net.larsmans.infinitybuttons.block.custom.button.CopperButton;
import net.larsmans.infinitybuttons.block.custom.button.DiamondButton;
import net.larsmans.infinitybuttons.block.custom.button.EmeraldButton;
import net.larsmans.infinitybuttons.block.custom.button.FallingButton;
import net.larsmans.infinitybuttons.block.custom.button.PrismarineButton;
import net.larsmans.infinitybuttons.block.custom.button.StickyCopperButton;
import net.larsmans.infinitybuttons.block.custom.button.StoneButton;
import net.larsmans.infinitybuttons.block.custom.button.WaxedCopperButton;
import net.larsmans.infinitybuttons.block.custom.button.WoodenButton;
import net.larsmans.infinitybuttons.block.custom.consolebutton.ConsoleButton;
import net.larsmans.infinitybuttons.block.custom.consolebutton.LargeConsoleButton;
import net.larsmans.infinitybuttons.block.custom.consolebutton.SmallConsoleButton;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.EmergencyButton;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SEBStateEnum;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SafeEmergencyButton;
import net.larsmans.infinitybuttons.block.custom.letterbutton.LetterButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.BigBrickSecretButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.BookshelfSecretButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.ChiseledNetherBrickSecretButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.ChiseledStoneBrickSecretButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.DeepslateTileSecretButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.FullBlockBrickSecretButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.MudBrickSecretButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.PlankSecretButton;
import net.larsmans.infinitybuttons.block.custom.secretbutton.TileSecretButton;
import net.larsmans.infinitybuttons.block.custom.torch.RedstoneTorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.RedstoneWallTorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.TorchButton;
import net.larsmans.infinitybuttons.block.custom.torch.WallTorchButton;
import net.larsmans.infinitybuttons.registry.IBRegistrationHelpers;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.WeatheringCopper;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.block.SoundType;

import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

public class InfinityButtonsBlocks {

    public static final IBRegistry<Block> BLOCKS = IBRegistry.create(Registries.BLOCK, InfinityButtons.MOD_ID);

    /**
     * Buttons
     */

    public static final RegistryEntry<Block> DEEPSLATE_BUTTON = registerStoneButton("deepslate");
    public static final RegistryEntry<Block> GRANITE_BUTTON = registerStoneButton("granite");
    public static final RegistryEntry<Block> DIORITE_BUTTON = registerStoneButton("diorite");
    public static final RegistryEntry<Block> ANDESITE_BUTTON = registerStoneButton("andesite");
    public static final RegistryEntry<Block> CALCITE_BUTTON = registerStoneButton("calcite");
    public static final RegistryEntry<Block> TUFF_BUTTON = registerStoneButton("tuff");
    public static final RegistryEntry<Block> DRIPSTONE_BUTTON = registerStoneButton("dripstone");

    public static final RegistryEntry<Block> COPPER_BUTTON = registerCopperButton("copper", WeatheringCopper.WeatherState.UNAFFECTED);
    public static final RegistryEntry<Block> EXPOSED_COPPER_BUTTON = registerCopperButton("exposed_copper", WeatheringCopper.WeatherState.EXPOSED);
    public static final RegistryEntry<Block> WEATHERED_COPPER_BUTTON = registerCopperButton("weathered_copper", WeatheringCopper.WeatherState.WEATHERED);
    public static final RegistryEntry<Block> OXIDIZED_COPPER_BUTTON = registerCopperButton("oxidized_copper", WeatheringCopper.WeatherState.OXIDIZED);

    public static final RegistryEntry<Block> WAXED_COPPER_BUTTON = registerWaxedCopperButton("copper", WeatheringCopper.WeatherState.UNAFFECTED);
    public static final RegistryEntry<Block> WAXED_EXPOSED_COPPER_BUTTON = registerWaxedCopperButton("exposed_copper", WeatheringCopper.WeatherState.EXPOSED);
    public static final RegistryEntry<Block> WAXED_WEATHERED_COPPER_BUTTON = registerWaxedCopperButton("weathered_copper", WeatheringCopper.WeatherState.WEATHERED);
    public static final RegistryEntry<Block> WAXED_OXIDIZED_COPPER_BUTTON = registerWaxedCopperButton("oxidized_copper", WeatheringCopper.WeatherState.OXIDIZED);

    public static final RegistryEntry<Block> STICKY_COPPER_BUTTON = registerStickyCopperButton("copper", WeatheringCopper.WeatherState.UNAFFECTED);
    public static final RegistryEntry<Block> STICKY_EXPOSED_COPPER_BUTTON = registerStickyCopperButton("exposed_copper", WeatheringCopper.WeatherState.EXPOSED);
    public static final RegistryEntry<Block> STICKY_WEATHERED_COPPER_BUTTON = registerStickyCopperButton("weathered_copper", WeatheringCopper.WeatherState.WEATHERED);
    public static final RegistryEntry<Block> STICKY_OXIDIZED_COPPER_BUTTON = registerStickyCopperButton("oxidized_copper", WeatheringCopper.WeatherState.OXIDIZED);

    public static final RegistryEntry<Block> IRON_BUTTON = registerArrowButton("iron");
    public static final RegistryEntry<Block> GOLD_BUTTON = registerArrowButton("gold");

    public static final RegistryEntry<Block> EMERALD_BUTTON = registerBlock("emerald_button", () -> BlockBehaviour.Properties.of().strength(0.5f).noCollission().noOcclusion().pushReaction(PushReaction.DESTROY).sound(SoundType.METAL).requiresCorrectToolForDrops(), props -> new EmeraldButton(props, false));

    public static final RegistryEntry<Block> DIAMOND_BUTTON = registerBlock("diamond_button", () -> BlockBehaviour.Properties.of().strength(0.5f).noCollission().noOcclusion().pushReaction(PushReaction.DESTROY).sound(SoundType.METAL).requiresCorrectToolForDrops(), props -> new DiamondButton(props, false));

    public static final RegistryEntry<Block> PRISMARINE_BUTTON = registerPrismarineButton("prismarine");
    public static final RegistryEntry<Block> PRISMARINE_BRICK_BUTTON = registerPrismarineButton("prismarine_brick");
    public static final RegistryEntry<Block> DARK_PRISMARINE_BUTTON = registerPrismarineButton("dark_prismarine");

    public static final RegistryEntry<Block> SAND_BUTTON = registerSandButton("sand", false);
    public static final RegistryEntry<Block> RED_SAND_BUTTON = registerSandButton("red_sand", false);
    public static final RegistryEntry<Block> GRAVEL_BUTTON = registerSandButton("gravel", true);

    public static final RegistryEntry<Block> WHITE_CONCRETE_POWDER_BUTTON = registerConcretePowderButton("white");
    public static final RegistryEntry<Block> LIGHT_GRAY_CONCRETE_POWDER_BUTTON = registerConcretePowderButton("light_gray");
    public static final RegistryEntry<Block> GRAY_CONCRETE_POWDER_BUTTON = registerConcretePowderButton("gray");
    public static final RegistryEntry<Block> BLACK_CONCRETE_POWDER_BUTTON = registerConcretePowderButton("black");
    public static final RegistryEntry<Block> BROWN_CONCRETE_POWDER_BUTTON = registerConcretePowderButton("brown");
    public static final RegistryEntry<Block> RED_CONCRETE_POWDER_BUTTON = registerConcretePowderButton("red");
    public static final RegistryEntry<Block> ORANGE_CONCRETE_POWDER_BUTTON = registerConcretePowderButton("orange");
    public static final RegistryEntry<Block> YELLOW_CONCRETE_POWDER_BUTTON = registerConcretePowderButton("yellow");
    public static final RegistryEntry<Block> LIME_CONCRETE_POWDER_BUTTON = registerConcretePowderButton("lime");
    public static final RegistryEntry<Block> GREEN_CONCRETE_POWDER_BUTTON = registerConcretePowderButton("green");
    public static final RegistryEntry<Block> CYAN_CONCRETE_POWDER_BUTTON = registerConcretePowderButton("cyan");
    public static final RegistryEntry<Block> LIGHT_BLUE_CONCRETE_POWDER_BUTTON = registerConcretePowderButton("light_blue");
    public static final RegistryEntry<Block> BLUE_CONCRETE_POWDER_BUTTON = registerConcretePowderButton("blue");
    public static final RegistryEntry<Block> PURPLE_CONCRETE_POWDER_BUTTON = registerConcretePowderButton("purple");
    public static final RegistryEntry<Block> MAGENTA_CONCRETE_POWDER_BUTTON = registerConcretePowderButton("magenta");
    public static final RegistryEntry<Block> PINK_CONCRETE_POWDER_BUTTON = registerConcretePowderButton("pink");

    public static RegistryEntry<Block> registerStoneButton(String name) {
        return registerBlock(name + "_button", () -> BlockBehaviour.Properties.of().strength(0.5f).noCollission().noOcclusion().pushReaction(PushReaction.DESTROY).sound(SoundType.STONE), props -> new StoneButton(props, false));
    }

    public static RegistryEntry<Block> registerCopperButton(String name, WeatheringCopper.WeatherState level) {
        return registerBlock(name + "_button", () -> BlockBehaviour.Properties.of().strength(0.5f).noCollission().noOcclusion().pushReaction(PushReaction.DESTROY).sound(SoundType.METAL).requiresCorrectToolForDrops(), props -> new CopperButton(props, false, level));
    }

    public static RegistryEntry<Block> registerWaxedCopperButton(String name, WeatheringCopper.WeatherState level) {
        return registerBlock("waxed_" + name + "_button", () -> BlockBehaviour.Properties.of().strength(0.5f).noCollission().noOcclusion().pushReaction(PushReaction.DESTROY).sound(SoundType.METAL).requiresCorrectToolForDrops(), props -> new WaxedCopperButton(props, false, level));
    }

    public static RegistryEntry<Block> registerStickyCopperButton(String name, WeatheringCopper.WeatherState level) {
        return registerBlock("sticky_" + name + "_button", () -> BlockBehaviour.Properties.of().strength(0.5f).noCollission().noOcclusion().pushReaction(PushReaction.DESTROY).sound(SoundType.METAL).requiresCorrectToolForDrops(), props -> new StickyCopperButton(props, false, level));
    }

    public static RegistryEntry<Block> registerArrowButton(String name) {
        return registerBlock(name + "_button", () -> BlockBehaviour.Properties.of().strength(0.5f).noCollission().noOcclusion().pushReaction(PushReaction.DESTROY).sound(SoundType.METAL).requiresCorrectToolForDrops(), props -> new ArrowButton(props, false));
    }

    public static RegistryEntry<Block> registerPrismarineButton(String name) {
        return registerBlock(name + "_button", () -> BlockBehaviour.Properties.of().strength(0.5f).noCollission().noOcclusion().pushReaction(PushReaction.DESTROY).sound(SoundType.STONE), props -> new PrismarineButton(props, false));
    }

    public static RegistryEntry<Block> registerConcretePowderButton(String name) {
        return registerSandButton(name + "_concrete_powder", false);
    }

    public static RegistryEntry<Block> registerSandButton(String name, boolean gravel) {
        return registerBlock(name + "_button", () -> BlockBehaviour.Properties.of().strength(0.5f).noCollission().noOcclusion().pushReaction(PushReaction.DESTROY).sound(gravel ? SoundType.GRAVEL : SoundType.SAND), props -> new FallingButton(gravel, props, false));
    }

    /**
     * Large Buttons
     */

    public static final RegistryEntry<Block> OAK_LARGE_BUTTON = registerWoodenLargeButton("oak");
    public static final RegistryEntry<Block> SPRUCE_LARGE_BUTTON = registerWoodenLargeButton("spruce");
    public static final RegistryEntry<Block> BIRCH_LARGE_BUTTON = registerWoodenLargeButton("birch");
    public static final RegistryEntry<Block> JUNGLE_LARGE_BUTTON = registerWoodenLargeButton("jungle");
    public static final RegistryEntry<Block> ACACIA_LARGE_BUTTON = registerWoodenLargeButton("acacia");
    public static final RegistryEntry<Block> DARK_OAK_LARGE_BUTTON = registerWoodenLargeButton("dark_oak");
    public static final RegistryEntry<Block> MANGROVE_LARGE_BUTTON = registerWoodenLargeButton("mangrove");
    public static final RegistryEntry<Block> CHERRY_LARGE_BUTTON = registerWoodenLargeButton("cherry");
    public static final RegistryEntry<Block> BAMBOO_LARGE_BUTTON = registerWoodenLargeButton("bamboo");
    public static final RegistryEntry<Block> WARPED_LARGE_BUTTON = registerWoodenLargeButton("warped");
    public static final RegistryEntry<Block> CRIMSON_LARGE_BUTTON = registerWoodenLargeButton("crimson");

    public static final RegistryEntry<Block> STONE_LARGE_BUTTON = registerStoneLargeButton("stone");
    public static final RegistryEntry<Block> DEEPSLATE_LARGE_BUTTON = registerStoneLargeButton("deepslate");
    public static final RegistryEntry<Block> GRANITE_LARGE_BUTTON = registerStoneLargeButton("granite");
    public static final RegistryEntry<Block> DIORITE_LARGE_BUTTON = registerStoneLargeButton("diorite");
    public static final RegistryEntry<Block> ANDESITE_LARGE_BUTTON = registerStoneLargeButton("andesite");
    public static final RegistryEntry<Block> CALCITE_LARGE_BUTTON = registerStoneLargeButton("calcite");
    public static final RegistryEntry<Block> TUFF_LARGE_BUTTON = registerStoneLargeButton("tuff");
    public static final RegistryEntry<Block> DRIPSTONE_LARGE_BUTTON = registerStoneLargeButton("dripstone");
    public static final RegistryEntry<Block> POLISHED_BLACKSTONE_LARGE_BUTTON = registerStoneLargeButton("polished_blackstone");

    public static final RegistryEntry<Block> COPPER_LARGE_BUTTON = registerCopperLargeButton("copper", WeatheringCopper.WeatherState.UNAFFECTED);
    public static final RegistryEntry<Block> EXPOSED_COPPER_LARGE_BUTTON = registerCopperLargeButton("exposed_copper", WeatheringCopper.WeatherState.EXPOSED);
    public static final RegistryEntry<Block> WEATHERED_COPPER_LARGE_BUTTON = registerCopperLargeButton("weathered_copper", WeatheringCopper.WeatherState.WEATHERED);
    public static final RegistryEntry<Block> OXIDIZED_COPPER_LARGE_BUTTON = registerCopperLargeButton("oxidized_copper", WeatheringCopper.WeatherState.OXIDIZED);

    public static final RegistryEntry<Block> WAXED_COPPER_LARGE_BUTTON = registerWaxedCopperLargeButton("copper", WeatheringCopper.WeatherState.UNAFFECTED);
    public static final RegistryEntry<Block> WAXED_EXPOSED_COPPER_LARGE_BUTTON = registerWaxedCopperLargeButton("exposed_copper", WeatheringCopper.WeatherState.EXPOSED);
    public static final RegistryEntry<Block> WAXED_WEATHERED_COPPER_LARGE_BUTTON = registerWaxedCopperLargeButton("weathered_copper", WeatheringCopper.WeatherState.WEATHERED);
    public static final RegistryEntry<Block> WAXED_OXIDIZED_COPPER_LARGE_BUTTON = registerWaxedCopperLargeButton("oxidized_copper", WeatheringCopper.WeatherState.OXIDIZED);

    public static final RegistryEntry<Block> STICKY_COPPER_LARGE_BUTTON = registerStickyCopperLargeButton("copper", WeatheringCopper.WeatherState.UNAFFECTED);
    public static final RegistryEntry<Block> STICKY_EXPOSED_COPPER_LARGE_BUTTON = registerStickyCopperLargeButton("exposed_copper", WeatheringCopper.WeatherState.EXPOSED);
    public static final RegistryEntry<Block> STICKY_WEATHERED_COPPER_LARGE_BUTTON = registerStickyCopperLargeButton("weathered_copper", WeatheringCopper.WeatherState.WEATHERED);
    public static final RegistryEntry<Block> STICKY_OXIDIZED_COPPER_LARGE_BUTTON = registerStickyCopperLargeButton("oxidized_copper", WeatheringCopper.WeatherState.OXIDIZED);

    public static final RegistryEntry<Block> IRON_LARGE_BUTTON = registerArrowLargeButton("iron");
    public static final RegistryEntry<Block> GOLD_LARGE_BUTTON = registerArrowLargeButton("gold");

    public static final RegistryEntry<Block> EMERALD_LARGE_BUTTON = registerBlock("emerald_large_button", () -> BlockBehaviour.Properties.of().strength(0.5f).noCollission().noOcclusion().pushReaction(PushReaction.DESTROY).sound(SoundType.METAL).requiresCorrectToolForDrops(), props -> new EmeraldButton(props, true));

    public static final RegistryEntry<Block> DIAMOND_LARGE_BUTTON = registerBlock("diamond_large_button", () -> BlockBehaviour.Properties.of().strength(0.5f).noCollission().noOcclusion().pushReaction(PushReaction.DESTROY).sound(SoundType.METAL).requiresCorrectToolForDrops(), props -> new DiamondButton(props, true));

    public static final RegistryEntry<Block> PRISMARINE_LARGE_BUTTON = registerPrismarineLargeButton("prismarine");
    public static final RegistryEntry<Block> PRISMARINE_BRICK_LARGE_BUTTON = registerPrismarineLargeButton("prismarine_brick");
    public static final RegistryEntry<Block> DARK_PRISMARINE_LARGE_BUTTON = registerPrismarineLargeButton("dark_prismarine");

    public static final RegistryEntry<Block> SAND_LARGE_BUTTON = registerSandLargeButton("sand", false);
    public static final RegistryEntry<Block> RED_SAND_LARGE_BUTTON = registerSandLargeButton("red_sand", false);
    public static final RegistryEntry<Block> GRAVEL_LARGE_BUTTON = registerSandLargeButton("gravel", true);

    public static final RegistryEntry<Block> WHITE_CONCRETE_POWDER_LARGE_BUTTON = registerConcretePowderLargeButton("white");
    public static final RegistryEntry<Block> LIGHT_GRAY_CONCRETE_POWDER_LARGE_BUTTON = registerConcretePowderLargeButton("light_gray");
    public static final RegistryEntry<Block> GRAY_CONCRETE_POWDER_LARGE_BUTTON = registerConcretePowderLargeButton("gray");
    public static final RegistryEntry<Block> BLACK_CONCRETE_POWDER_LARGE_BUTTON = registerConcretePowderLargeButton("black");
    public static final RegistryEntry<Block> BROWN_CONCRETE_POWDER_LARGE_BUTTON = registerConcretePowderLargeButton("brown");
    public static final RegistryEntry<Block> RED_CONCRETE_POWDER_LARGE_BUTTON = registerConcretePowderLargeButton("red");
    public static final RegistryEntry<Block> ORANGE_CONCRETE_POWDER_LARGE_BUTTON = registerConcretePowderLargeButton("orange");
    public static final RegistryEntry<Block> YELLOW_CONCRETE_POWDER_LARGE_BUTTON = registerConcretePowderLargeButton("yellow");
    public static final RegistryEntry<Block> LIME_CONCRETE_POWDER_LARGE_BUTTON = registerConcretePowderLargeButton("lime");
    public static final RegistryEntry<Block> GREEN_CONCRETE_POWDER_LARGE_BUTTON = registerConcretePowderLargeButton("green");
    public static final RegistryEntry<Block> CYAN_CONCRETE_POWDER_LARGE_BUTTON = registerConcretePowderLargeButton("cyan");
    public static final RegistryEntry<Block> LIGHT_BLUE_CONCRETE_POWDER_LARGE_BUTTON = registerConcretePowderLargeButton("light_blue");
    public static final RegistryEntry<Block> BLUE_CONCRETE_POWDER_LARGE_BUTTON = registerConcretePowderLargeButton("blue");
    public static final RegistryEntry<Block> PURPLE_CONCRETE_POWDER_LARGE_BUTTON = registerConcretePowderLargeButton("purple");
    public static final RegistryEntry<Block> MAGENTA_CONCRETE_POWDER_LARGE_BUTTON = registerConcretePowderLargeButton("magenta");
    public static final RegistryEntry<Block> PINK_CONCRETE_POWDER_LARGE_BUTTON = registerConcretePowderLargeButton("pink");

    public static RegistryEntry<Block> registerWoodenLargeButton(String name) {
        return registerBlock(name + "_large_button", () -> BlockBehaviour.Properties.of().strength(0.5f).noCollission().noOcclusion().pushReaction(PushReaction.DESTROY).sound(SoundType.WOOD), props -> new WoodenButton(props, true));
    }

    public static RegistryEntry<Block> registerStoneLargeButton(String name) {
        return registerBlock(name + "_large_button", () -> BlockBehaviour.Properties.of().strength(0.5f).noCollission().noOcclusion().pushReaction(PushReaction.DESTROY).sound(SoundType.STONE), props -> new StoneButton(props, true));
    }

    public static RegistryEntry<Block> registerCopperLargeButton(String name, WeatheringCopper.WeatherState level) {
        return registerBlock(name + "_large_button", () -> BlockBehaviour.Properties.of().strength(0.5f).noCollission().noOcclusion().pushReaction(PushReaction.DESTROY).sound(SoundType.METAL).requiresCorrectToolForDrops(), props -> new CopperButton(props, true, level));
    }

    public static RegistryEntry<Block> registerWaxedCopperLargeButton(String name, WeatheringCopper.WeatherState level) {
        return registerBlock("waxed_" + name + "_large_button", () -> BlockBehaviour.Properties.of().strength(0.5f).noCollission().noOcclusion().pushReaction(PushReaction.DESTROY).sound(SoundType.METAL).requiresCorrectToolForDrops(), props -> new WaxedCopperButton(props, true, level));
    }

    public static RegistryEntry<Block> registerStickyCopperLargeButton(String name, WeatheringCopper.WeatherState level) {
        return registerBlock("sticky_" + name + "_large_button", () -> BlockBehaviour.Properties.of().strength(0.5f).noCollission().noOcclusion().pushReaction(PushReaction.DESTROY).sound(SoundType.METAL).requiresCorrectToolForDrops(), props -> new StickyCopperButton(props, true, level));
    }

    public static RegistryEntry<Block> registerArrowLargeButton(String name) {
        return registerBlock(name + "_large_button", () -> BlockBehaviour.Properties.of().strength(0.5f).noCollission().noOcclusion().pushReaction(PushReaction.DESTROY).sound(SoundType.METAL).requiresCorrectToolForDrops(), props -> new ArrowButton(props, true));
    }

    public static RegistryEntry<Block> registerPrismarineLargeButton(String name) {
        return registerBlock(name + "_large_button", () -> BlockBehaviour.Properties.of().strength(0.5f).noCollission().noOcclusion().pushReaction(PushReaction.DESTROY).sound(SoundType.STONE), props -> new PrismarineButton(props, true));
    }

    public static RegistryEntry<Block> registerConcretePowderLargeButton(String name) {
        return registerSandLargeButton(name + "_concrete_powder", false);
    }

    public static RegistryEntry<Block> registerSandLargeButton(String name, boolean gravel) {
        return registerBlock(name + "_large_button", () -> BlockBehaviour.Properties.of().strength(0.5f).noCollission().noOcclusion().pushReaction(PushReaction.DESTROY).sound(gravel ? SoundType.GRAVEL : SoundType.SAND), props -> new FallingButton(gravel, props, true));
    }

    /**
     * Emergency Buttons
     */

    public static final RegistryEntry<Block> WHITE_EMERGENCY_BUTTON = registerEmergencyButton("white");
    public static final RegistryEntry<Block> LIGHT_GRAY_EMERGENCY_BUTTON = registerEmergencyButton("light_gray");
    public static final RegistryEntry<Block> GRAY_EMERGENCY_BUTTON = registerEmergencyButton("gray");
    public static final RegistryEntry<Block> BLACK_EMERGENCY_BUTTON = registerEmergencyButton("black");
    public static final RegistryEntry<Block> BROWN_EMERGENCY_BUTTON = registerEmergencyButton("brown");
    public static final RegistryEntry<Block> RED_EMERGENCY_BUTTON = registerEmergencyButton("red");
    public static final RegistryEntry<Block> ORANGE_EMERGENCY_BUTTON = registerEmergencyButton("orange");
    public static final RegistryEntry<Block> YELLOW_EMERGENCY_BUTTON = registerEmergencyButton("yellow");
    public static final RegistryEntry<Block> LIME_EMERGENCY_BUTTON = registerEmergencyButton("lime");
    public static final RegistryEntry<Block> GREEN_EMERGENCY_BUTTON = registerEmergencyButton("green");
    public static final RegistryEntry<Block> CYAN_EMERGENCY_BUTTON = registerEmergencyButton("cyan");
    public static final RegistryEntry<Block> LIGHT_BLUE_EMERGENCY_BUTTON = registerEmergencyButton("light_blue");
    public static final RegistryEntry<Block> BLUE_EMERGENCY_BUTTON = registerEmergencyButton("blue");
    public static final RegistryEntry<Block> PURPLE_EMERGENCY_BUTTON = registerEmergencyButton("purple");
    public static final RegistryEntry<Block> MAGENTA_EMERGENCY_BUTTON = registerEmergencyButton("magenta");
    public static final RegistryEntry<Block> PINK_EMERGENCY_BUTTON = registerEmergencyButton("pink");
    public static final RegistryEntry<Block> FANCY_EMERGENCY_BUTTON = registerEmergencyButton("fancy");

    public static final RegistryEntry<Block> WHITE_SAFE_EMERGENCY_BUTTON = registerSafeEmergencyButton("white");
    public static final RegistryEntry<Block> LIGHT_GRAY_SAFE_EMERGENCY_BUTTON = registerSafeEmergencyButton("light_gray");
    public static final RegistryEntry<Block> GRAY_SAFE_EMERGENCY_BUTTON = registerSafeEmergencyButton("gray");
    public static final RegistryEntry<Block> BLACK_SAFE_EMERGENCY_BUTTON = registerSafeEmergencyButton("black");
    public static final RegistryEntry<Block> BROWN_SAFE_EMERGENCY_BUTTON = registerSafeEmergencyButton("brown");
    public static final RegistryEntry<Block> RED_SAFE_EMERGENCY_BUTTON = registerSafeEmergencyButton("red");
    public static final RegistryEntry<Block> ORANGE_SAFE_EMERGENCY_BUTTON = registerSafeEmergencyButton("orange");
    public static final RegistryEntry<Block> YELLOW_SAFE_EMERGENCY_BUTTON = registerSafeEmergencyButton("yellow");
    public static final RegistryEntry<Block> LIME_SAFE_EMERGENCY_BUTTON = registerSafeEmergencyButton("lime");
    public static final RegistryEntry<Block> GREEN_SAFE_EMERGENCY_BUTTON = registerSafeEmergencyButton("green");
    public static final RegistryEntry<Block> CYAN_SAFE_EMERGENCY_BUTTON = registerSafeEmergencyButton("cyan");
    public static final RegistryEntry<Block> LIGHT_BLUE_SAFE_EMERGENCY_BUTTON = registerSafeEmergencyButton("light_blue");
    public static final RegistryEntry<Block> BLUE_SAFE_EMERGENCY_BUTTON = registerSafeEmergencyButton("blue");
    public static final RegistryEntry<Block> PURPLE_SAFE_EMERGENCY_BUTTON = registerSafeEmergencyButton("purple");
    public static final RegistryEntry<Block> MAGENTA_SAFE_EMERGENCY_BUTTON = registerSafeEmergencyButton("magenta");
    public static final RegistryEntry<Block> PINK_SAFE_EMERGENCY_BUTTON = registerSafeEmergencyButton("pink");
    public static final RegistryEntry<Block> FANCY_SAFE_EMERGENCY_BUTTON = registerSafeEmergencyButton("fancy");

    public static final int EMERGENCY_PRESSED_LIGHT_LEVEL = 10;

    public static RegistryEntry<Block> registerEmergencyButton(String name) {
        return registerBlock(
                name + "_emergency_button",
                () -> BlockBehaviour.Properties.of()
                        .strength(0.5f)
                        .noOcclusion()
                        .pushReaction(PushReaction.DESTROY)
                        .sound(SoundType.METAL)
                        .lightLevel(state -> state.getValue(EmergencyButton.PRESSED) ? EMERGENCY_PRESSED_LIGHT_LEVEL : 0),
                EmergencyButton::new
        );
    }

    public static RegistryEntry<Block> registerSafeEmergencyButton(String name) {
        return registerBlock(
                name + "_safe_emergency_button",
                () -> BlockBehaviour.Properties.of()
                        .strength(0.5f)
                        .noOcclusion()
                        .pushReaction(PushReaction.DESTROY)
                        .sound(SoundType.METAL)
                        .lightLevel(state -> state.getValue(SafeEmergencyButton.STATE) == SEBStateEnum.PRESSED
                                ? EMERGENCY_PRESSED_LIGHT_LEVEL
                                : 0),
                SafeEmergencyButton::new
        );
    }

    /**
     * Secret Buttons
     */

    public static final RegistryEntry<Block> BOOKSHELF_SECRET_BUTTON = registerBlock("bookshelf_secret_button", () -> BlockBehaviour.Properties.of().mapColor(MapColor.WOOD).noOcclusion().sound(SoundType.WOOD).strength(1.5f), props -> new BookshelfSecretButton(props, byName("bookshelf")));

    public static final RegistryEntry<Block> BRICK_SECRET_BUTTON = registerBlock("brick_secret_button", () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_RED).noOcclusion().sound(SoundType.STONE).requiresCorrectToolForDrops().strength(2.0f, 6.0f), props -> new FullBlockBrickSecretButton(props, byName("bricks")));

    public static final RegistryEntry<Block> STONE_BRICK_SECRET_BUTTON = registerBlock("stone_brick_secret_button", () -> BlockBehaviour.Properties.of().mapColor(MapColor.STONE).noOcclusion().sound(SoundType.STONE).requiresCorrectToolForDrops().strength(1.5f, 6.0f), props -> new BigBrickSecretButton(props, byName("stone_bricks")));

    public static final RegistryEntry<Block> MOSSY_STONE_BRICK_SECRET_BUTTON = registerBlock("mossy_stone_brick_secret_button", () -> BlockBehaviour.Properties.of().mapColor(MapColor.STONE).noOcclusion().sound(SoundType.STONE).requiresCorrectToolForDrops().strength(1.5f, 6.0f), props -> new BigBrickSecretButton(props, byName("mossy_stone_bricks")));

    public static final RegistryEntry<Block> CRACKED_STONE_BRICK_SECRET_BUTTON = registerBlock("cracked_stone_brick_secret_button", () -> BlockBehaviour.Properties.of().mapColor(MapColor.STONE).noOcclusion().sound(SoundType.STONE).requiresCorrectToolForDrops().strength(1.5f, 6.0f), props -> new BigBrickSecretButton(props, byName("cracked_stone_bricks")));

    public static final RegistryEntry<Block> CHISELED_STONE_BRICK_SECRET_BUTTON = registerBlock("chiseled_stone_brick_secret_button", () -> BlockBehaviour.Properties.of().mapColor(MapColor.STONE).noOcclusion().sound(SoundType.STONE).requiresCorrectToolForDrops().strength(1.5f, 6.0f), props -> new ChiseledStoneBrickSecretButton(props, byName("chiseled_stone_bricks")));

    public static final RegistryEntry<Block> DEEPSLATE_BRICK_SECRET_BUTTON = registerBlock("deepslate_brick_secret_button", () -> BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).noOcclusion().sound(SoundType.DEEPSLATE_BRICKS).requiresCorrectToolForDrops().strength(3.5f, 6.0f), props -> new BigBrickSecretButton(props, byName("deepslate_bricks")));

    public static final RegistryEntry<Block> CRACKED_DEEPSLATE_BRICK_SECRET_BUTTON = registerBlock("cracked_deepslate_brick_secret_button", () -> BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).noOcclusion().sound(SoundType.DEEPSLATE_BRICKS).requiresCorrectToolForDrops().strength(3.5f, 6.0f), props -> new BigBrickSecretButton(props, byName("cracked_deepslate_bricks")));

    public static final RegistryEntry<Block> DEEPSLATE_TILE_SECRET_BUTTON = registerBlock("deepslate_tile_secret_button", () -> BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).noOcclusion().sound(SoundType.DEEPSLATE_TILES).requiresCorrectToolForDrops().strength(3.5f, 6.0f), props -> new DeepslateTileSecretButton(props, byName("deepslate_tiles")));

    public static final RegistryEntry<Block> CRACKED_DEEPSLATE_TILE_SECRET_BUTTON = registerBlock("cracked_deepslate_tile_secret_button", () -> BlockBehaviour.Properties.of().mapColor(MapColor.DEEPSLATE).noOcclusion().sound(SoundType.DEEPSLATE_TILES).requiresCorrectToolForDrops().strength(3.5f, 6.0f), props -> new DeepslateTileSecretButton(props, byName("cracked_deepslate_tiles")));

    public static final RegistryEntry<Block> OAK_PLANK_SECRET_BUTTON = registerPlankSecretButton("oak", MapColor.WOOD);
    public static final RegistryEntry<Block> SPRUCE_PLANK_SECRET_BUTTON = registerPlankSecretButton("spruce", MapColor.WOOD);
    public static final RegistryEntry<Block> BIRCH_PLANK_SECRET_BUTTON = registerPlankSecretButton("birch", MapColor.WOOD);
    public static final RegistryEntry<Block> JUNGLE_PLANK_SECRET_BUTTON = registerPlankSecretButton("jungle", MapColor.WOOD);
    public static final RegistryEntry<Block> ACACIA_PLANK_SECRET_BUTTON = registerPlankSecretButton("acacia", MapColor.COLOR_ORANGE);
    public static final RegistryEntry<Block> DARK_OAK_PLANK_SECRET_BUTTON = registerPlankSecretButton("dark_oak", MapColor.WOOD);
    public static final RegistryEntry<Block> MANGROVE_PLANK_SECRET_BUTTON = registerPlankSecretButton("mangrove", MapColor.WOOD);
    public static final RegistryEntry<Block> CHERRY_PLANK_SECRET_BUTTON = registerPlankSecretButton("cherry", MapColor.TERRACOTTA_PINK);
    public static final RegistryEntry<Block> CRIMSON_PLANK_SECRET_BUTTON = registerPlankSecretButton("crimson", MapColor.CRIMSON_STEM);
    public static final RegistryEntry<Block> WARPED_PLANK_SECRET_BUTTON = registerPlankSecretButton("warped", MapColor.WARPED_STEM);

    public static final RegistryEntry<Block> MUD_BRICK_SECRET_BUTTON = registerBlock("mud_brick_secret_button", () -> BlockBehaviour.Properties.of().mapColor(MapColor.TERRACOTTA_LIGHT_GRAY).noOcclusion().sound(SoundType.MUD_BRICKS).requiresCorrectToolForDrops().strength(1.5f, 3.0f), props -> new MudBrickSecretButton(props, byName("mud_bricks")));

    public static final RegistryEntry<Block> END_STONE_BRICK_SECRET_BUTTON = registerBlock("end_stone_brick_secret_button", () -> BlockBehaviour.Properties.of().mapColor(MapColor.SAND).noOcclusion().sound(SoundType.STONE).requiresCorrectToolForDrops().strength(3.0f, 9.0f), props -> new BigBrickSecretButton(props, byName("end_stone_bricks")));

    public static final RegistryEntry<Block> PURPUR_BLOCK_SECRET_BUTTON = registerBlock("purpur_block_secret_button", () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_MAGENTA).strength(1.5f, 6.0f).noOcclusion().sound(SoundType.STONE).requiresCorrectToolForDrops(), props -> new TileSecretButton(props, byName("purpur_block")));

    public static final RegistryEntry<Block> QUARTZ_BRICK_SECRET_BUTTON = registerBlock("quartz_brick_secret_button", () -> BlockBehaviour.Properties.of().mapColor(MapColor.QUARTZ).noOcclusion().sound(SoundType.STONE).requiresCorrectToolForDrops().strength(0.8f), props -> new BigBrickSecretButton(props, byName("quartz_bricks")));

    public static final RegistryEntry<Block> DARK_PRISMARINE_SECRET_BUTTON = registerBlock("dark_prismarine_secret_button", () -> BlockBehaviour.Properties.of().mapColor(MapColor.DIAMOND).noOcclusion().sound(SoundType.STONE).requiresCorrectToolForDrops().strength(1.5f, 6.0f), props -> new FullBlockBrickSecretButton(props, byName("dark_prismarine")));

    public static final RegistryEntry<Block> POLISHED_BLACKSTONE_BRICK_SECRET_BUTTON = registerBlock("polished_blackstone_brick_secret_button", () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).noOcclusion().sound(SoundType.STONE).requiresCorrectToolForDrops().strength(2.0f, 6.0f), props -> new BigBrickSecretButton(props, byName("polished_blackstone_bricks")));

    public static final RegistryEntry<Block> CRACKED_POLISHED_BLACKSTONE_BRICK_SECRET_BUTTON = registerBlock("cracked_polished_blackstone_brick_secret_button", () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).noOcclusion().sound(SoundType.STONE).requiresCorrectToolForDrops().strength(2.0f, 6.0f), props -> new BigBrickSecretButton(props, byName("cracked_polished_blackstone_bricks")));

    public static final RegistryEntry<Block> CHISELED_POLISHED_BLACKSTONE_SECRET_BUTTON = registerBlock("chiseled_polished_blackstone_secret_button", () -> BlockBehaviour.Properties.of().mapColor(MapColor.COLOR_BLACK).noOcclusion().sound(SoundType.STONE).requiresCorrectToolForDrops().strength(2.0f, 6.0f), props -> new ChiseledStoneBrickSecretButton(props, byName("chiseled_polished_blackstone")));

    public static final RegistryEntry<Block> NETHER_BRICK_SECRET_BUTTON = registerBlock("nether_brick_secret_button", () -> BlockBehaviour.Properties.of().mapColor(MapColor.NETHER).noOcclusion().sound(SoundType.NETHER_BRICKS).requiresCorrectToolForDrops().strength(2.0f, 6.0f), props -> new FullBlockBrickSecretButton(props, byName("nether_bricks")));

    public static final RegistryEntry<Block> CRACKED_NETHER_BRICK_SECRET_BUTTON = registerBlock("cracked_nether_brick_secret_button", () -> BlockBehaviour.Properties.of().mapColor(MapColor.NETHER).noOcclusion().sound(SoundType.NETHER_BRICKS).requiresCorrectToolForDrops().strength(2.0f, 6.0f), props -> new FullBlockBrickSecretButton(props, byName("cracked_nether_bricks")));

    public static final RegistryEntry<Block> CHISELED_NETHER_BRICK_SECRET_BUTTON = registerBlock("chiseled_nether_brick_secret_button", () -> BlockBehaviour.Properties.of().mapColor(MapColor.NETHER).noOcclusion().sound(SoundType.NETHER_BRICKS).requiresCorrectToolForDrops().strength(2.0f, 6.0f), props -> new ChiseledNetherBrickSecretButton(props, byName("chiseled_nether_bricks")));

    public static final RegistryEntry<Block> RED_NETHER_BRICK_SECRET_BUTTON = registerBlock("red_nether_brick_secret_button", () -> BlockBehaviour.Properties.of().mapColor(MapColor.NETHER).noOcclusion().sound(SoundType.NETHER_BRICKS).requiresCorrectToolForDrops().strength(2.0f, 6.0f), props -> new FullBlockBrickSecretButton(props, byName("red_nether_bricks")));

    public static RegistryEntry<Block> registerPlankSecretButton(String name, MapColor color) {
        return registerBlock(name + "_plank_secret_button", () -> BlockBehaviour.Properties.of().mapColor(color).noOcclusion().sound(SoundType.WOOD).strength(2.0f, 3.0f), props -> new PlankSecretButton(props, byName(name + "_planks")));
    }

    /**
     * Misc
     */

    public static final RegistryEntry<Block> DOORBELL = registerBlock("doorbell", InfinityButtonsBlocks::doorbellSettings, Doorbell::new);
    public static final RegistryEntry<Block> DOORBELL_BUTTON = registerBlock("doorbell_button", InfinityButtonsBlocks::doorbellSettings, DoorbellButton::new);
    public static final RegistryEntry<Block> LAMP_BUTTON = registerBlock("lamp_button", InfinityButtonsBlocks::lampSettings, props -> new LampButton(props, false));
    public static final RegistryEntry<Block> LAMP_LEVER = registerBlock("lamp_lever", InfinityButtonsBlocks::lampSettings, props -> new LampButton(props, true));
    public static final RegistryEntry<Block> LETTER_BUTTON = registerBlock("letter_button", InfinityButtonsBlocks::letterButtonSettings, props -> new LetterButton(props, false));
    public static final RegistryEntry<Block> LETTER_LEVER = registerBlock("letter_lever", InfinityButtonsBlocks::letterButtonSettings, props -> new LetterButton(props, true));
    public static final RegistryEntry<Block> LANTERN_BUTTON = registerBlock("lantern_button", () -> lanternSettings().lightLevel(state -> 15), props -> new LanternButton(props, false, Blocks.LANTERN));
    public static final RegistryEntry<Block> LANTERN_LEVER = registerBlock("lantern_lever", () -> lanternSettings().lightLevel(state -> 15), props -> new LanternButton(props, true, Blocks.LANTERN));
    public static final RegistryEntry<Block> SOUL_LANTERN_BUTTON = registerBlock("soul_lantern_button", () -> lanternSettings().lightLevel(state -> 10), props -> new LanternButton(props, false, Blocks.SOUL_LANTERN));
    public static final RegistryEntry<Block> SOUL_LANTERN_LEVER = registerBlock("soul_lantern_lever", () -> lanternSettings().lightLevel(state -> 10), props -> new LanternButton(props, true, Blocks.SOUL_LANTERN));

    public static BlockBehaviour.Properties doorbellSettings() {
        return BlockBehaviour.Properties.of().noOcclusion().noCollission().pushReaction(PushReaction.DESTROY).strength(0.5f).sound(SoundType.WOOD);
    }

    public static BlockBehaviour.Properties letterButtonSettings() {
        return BlockBehaviour.Properties.of().strength(0.5f).noCollission().noOcclusion().pushReaction(PushReaction.DESTROY).sound(SoundType.WOOD);
    }

    public static BlockBehaviour.Properties lampSettings() {
        return BlockBehaviour.Properties.of().noOcclusion().pushReaction(PushReaction.DESTROY).strength(0.3f).sound(SoundType.GLASS).lightLevel(getLampButtonLight());
    }

    public static BlockBehaviour.Properties lanternSettings() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).noOcclusion().pushReaction(PushReaction.DESTROY).requiresCorrectToolForDrops().strength(3.5f).sound(SoundType.LANTERN);
    }

    /**
     * Console Buttons
     */

    public static final RegistryEntry<Block> SMALL_CONSOLE_BUTTON = registerBlock("small_console_button", InfinityButtonsBlocks::consoleButtonSettings, props -> new SmallConsoleButton(props, false));
    public static final RegistryEntry<Block> SMALL_CONSOLE_LEVER = registerBlock("small_console_lever", InfinityButtonsBlocks::consoleButtonSettings, props -> new SmallConsoleButton(props, true));
    public static final RegistryEntry<Block> CONSOLE_BUTTON = registerBlock("console_button", InfinityButtonsBlocks::consoleButtonSettings, props -> new ConsoleButton(props, false));
    public static final RegistryEntry<Block> CONSOLE_LEVER = registerBlock("console_lever", InfinityButtonsBlocks::consoleButtonSettings, props -> new ConsoleButton(props, true));
    public static final RegistryEntry<Block> LARGE_CONSOLE_BUTTON = registerBlock("large_console_button", InfinityButtonsBlocks::consoleButtonSettings, props -> new LargeConsoleButton(props, false));
    public static final RegistryEntry<Block> LARGE_CONSOLE_LEVER = registerBlock("large_console_lever", InfinityButtonsBlocks::consoleButtonSettings, props -> new LargeConsoleButton(props, true));
    public static final RegistryEntry<Block> BIG_CONSOLE_BUTTON = registerBlock("big_console_button", InfinityButtonsBlocks::consoleButtonSettings, props -> new LargeConsoleButton(props, false));
    public static final RegistryEntry<Block> BIG_CONSOLE_LEVER = registerBlock("big_console_lever", InfinityButtonsBlocks::consoleButtonSettings, props -> new LargeConsoleButton(props, true));

    public static BlockBehaviour.Properties consoleButtonSettings() {
        return BlockBehaviour.Properties.of().mapColor(MapColor.METAL).noOcclusion().pushReaction(PushReaction.DESTROY).strength(0.5f).sound(SoundType.METAL);
    }

    /**
     * Torches
     */

    public static final RegistryEntry<Block> TORCH_BUTTON = registerBlock("torch_button", () -> torchSettings(14), props -> new TorchButton(props, ParticleTypes.FLAME, false));
    public static final RegistryEntry<Block> WALL_TORCH_BUTTON = registerBlock("wall_torch_button", () -> wallTorchSettings(14, TORCH_BUTTON), props -> new WallTorchButton(props, ParticleTypes.FLAME, false));
    public static final RegistryEntry<Block> TORCH_LEVER = registerBlock("torch_lever", () -> torchSettings(14), props -> new TorchButton(props, ParticleTypes.FLAME, true));
    public static final RegistryEntry<Block> WALL_TORCH_LEVER = registerBlock("wall_torch_lever", () -> wallTorchSettings(14, TORCH_LEVER), props -> new WallTorchButton(props, ParticleTypes.FLAME, true));
    public static final RegistryEntry<Block> SOUL_TORCH_BUTTON = registerBlock("soul_torch_button", () -> torchSettings(10), props -> new TorchButton(props, ParticleTypes.SOUL_FIRE_FLAME, false));
    public static final RegistryEntry<Block> SOUL_WALL_TORCH_BUTTON = registerBlock("soul_wall_torch_button", () -> wallTorchSettings(10, SOUL_TORCH_BUTTON), props -> new WallTorchButton(props, ParticleTypes.SOUL_FIRE_FLAME, false));
    public static final RegistryEntry<Block> SOUL_TORCH_LEVER = registerBlock("soul_torch_lever", () -> torchSettings(10), props -> new TorchButton(props, ParticleTypes.SOUL_FIRE_FLAME, true));
    public static final RegistryEntry<Block> SOUL_WALL_TORCH_LEVER = registerBlock("soul_wall_torch_lever", () -> wallTorchSettings(10, SOUL_TORCH_LEVER), props -> new WallTorchButton(props, ParticleTypes.SOUL_FIRE_FLAME, true));
    public static final RegistryEntry<Block> REDSTONE_TORCH_BUTTON = registerBlock("redstone_torch_button", () -> torchSettings(state -> state.getValue(RedstoneTorchButton.LIT) ? 7 : 0), props -> new RedstoneTorchButton(props, false));
    public static final RegistryEntry<Block> REDSTONE_WALL_TORCH_BUTTON = registerBlock("redstone_wall_torch_button", () -> wallTorchSettings(state -> state.getValue(RedstoneTorchButton.LIT) ? 7 : 0, REDSTONE_TORCH_BUTTON), props -> new RedstoneWallTorchButton(props, false));
    public static final RegistryEntry<Block> REDSTONE_TORCH_LEVER = registerBlock("redstone_torch_lever", () -> torchSettings(state -> state.getValue(RedstoneTorchButton.LIT) ? 7 : 0), props -> new RedstoneTorchButton(props, true));
    public static final RegistryEntry<Block> REDSTONE_WALL_TORCH_LEVER = registerBlock("redstone_wall_torch_lever", () -> wallTorchSettings(state -> state.getValue(RedstoneTorchButton.LIT) ? 7 : 0, REDSTONE_TORCH_LEVER), props -> new RedstoneWallTorchButton(props, true));

    public static BlockBehaviour.Properties torchSettings(int light) {
        return IBRegistrationHelpers.torchProperties(light);
    }

    public static BlockBehaviour.Properties torchSettings(ToIntFunction<BlockState> light) {
        return IBRegistrationHelpers.torchProperties(light);
    }

    private static BlockBehaviour.Properties wallTorchSettings(int light, RegistryEntry<Block> standingTorch) {
        return IBRegistrationHelpers.wallTorchProperties(light, standingTorch);
    }

    private static BlockBehaviour.Properties wallTorchSettings(ToIntFunction<BlockState> light, RegistryEntry<Block> standingTorch) {
        return IBRegistrationHelpers.wallTorchProperties(light, standingTorch);
    }

    /**
     * Methods
     */

    private static Block byName(String block) {
        return IBRegistrationHelpers.blockById(block);
    }

    private static RegistryEntry<Block> registerBlock(String name, Supplier<BlockBehaviour.Properties> properties, Function<BlockBehaviour.Properties, Block> factory) {
        return IBRegistrationHelpers.registerBlock(BLOCKS, name, properties, factory);
    }

    private static ToIntFunction<BlockState> getLampButtonLight() {
        return state -> state.getValue(LampButton.PRESSED) ? 15 : 0;
    }
}
