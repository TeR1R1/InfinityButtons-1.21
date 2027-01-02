package net.larsmans.infinitybuttons;

import net.larsmans.infinitybuttons.block.InfinityButtonsBlocks;
import net.larsmans.infinitybuttons.block.custom.HoverTextBlock;
import net.larsmans.infinitybuttons.block.custom.button.ArrowButton;
import net.larsmans.infinitybuttons.block.custom.emergencybutton.SafeEmergencyButton;
import net.larsmans.infinitybuttons.compat.ad_astra.AdAstraBlocks;
import net.larsmans.infinitybuttons.compat.ad_astra.AdAstraItems;
import net.larsmans.infinitybuttons.compat.aether.AetherBlocks;
import net.larsmans.infinitybuttons.compat.aether.AetherItems;
import net.larsmans.infinitybuttons.compat.tomsstorage.TomsStorageBlocks;
import net.larsmans.infinitybuttons.compat.tomsstorage.TomsStorageItems;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureBlocks;
import net.larsmans.infinitybuttons.compat.anotherfurniture.AnotherFurnitureItems;
import net.larsmans.infinitybuttons.compat.bop.BopBlocks;
import net.larsmans.infinitybuttons.compat.bop.BopItems;
import net.larsmans.infinitybuttons.compat.bumblezone.BumblezoneBlocks;
import net.larsmans.infinitybuttons.compat.bumblezone.BumblezoneItems;
import net.larsmans.infinitybuttons.compat.cookingforblockheads.CookingForBlockheadsBlocks;
import net.larsmans.infinitybuttons.compat.cookingforblockheads.CookingForBlockheadsItems;
import net.larsmans.infinitybuttons.compat.mcwfurnitures.McwFurnituresBlocks;
import net.larsmans.infinitybuttons.compat.mcwfurnitures.McwFurnituresItems;
import net.larsmans.infinitybuttons.compat.storagedrawers.StorageDrawersBlocks;
import net.larsmans.infinitybuttons.compat.storagedrawers.StorageDrawersItems;
import net.larsmans.infinitybuttons.compat.fishofthieves.FishOfThievesBlocks;
import net.larsmans.infinitybuttons.compat.fishofthieves.FishOfThievesItems;
import net.larsmans.infinitybuttons.compat.pfm.PfmCompatBlocks;
import net.larsmans.infinitybuttons.compat.pfm.PfmCompatItems;
import net.larsmans.infinitybuttons.compat.toughasnails.ToughAsNailsCompatBlocks;
import net.larsmans.infinitybuttons.compat.toughasnails.ToughAsNailsCompatItems;
import net.larsmans.infinitybuttons.compat.magnumtorch.MagnumTorchBlocks;
import net.larsmans.infinitybuttons.compat.magnumtorch.MagnumTorchItems;
import net.larsmans.infinitybuttons.compat.torchmaster.TorchMasterBlocks;
import net.larsmans.infinitybuttons.compat.torchmaster.TorchMasterItems;
import net.larsmans.infinitybuttons.compat.bwg.BwgBlocks;
import net.larsmans.infinitybuttons.compat.bwg.BwgItems;
import net.larsmans.infinitybuttons.compat.cobblemon.CobblemonBlocks;
import net.larsmans.infinitybuttons.compat.cobblemon.CobblemonItems;
import net.larsmans.infinitybuttons.compat.vinery.VineryBlocks;
import net.larsmans.infinitybuttons.compat.vinery.VineryItems;
import net.larsmans.infinitybuttons.compat.core.CompatBlockFactory;
import net.larsmans.infinitybuttons.compat.core.CompatMaterialSet;
import net.larsmans.infinitybuttons.compat.create.CreateBlocks;
import net.larsmans.infinitybuttons.compat.create.CreateItems;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerBlocks;
import net.larsmans.infinitybuttons.compat.deeperdarker.DeeperDarkerItems;
import net.larsmans.infinitybuttons.compat.eternalstarlight.EternalStarlightBlocks;
import net.larsmans.infinitybuttons.compat.eternalstarlight.EternalStarlightItems;
import net.larsmans.infinitybuttons.compat.exposure.ExposureBlocks;
import net.larsmans.infinitybuttons.compat.exposure.ExposureItems;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightBlocks;
import net.larsmans.infinitybuttons.compat.farmersdelight.FarmersDelightItems;
import net.larsmans.infinitybuttons.compat.friendsandfoes.FriendsAndFoesBlocks;
import net.larsmans.infinitybuttons.compat.friendsandfoes.FriendsAndFoesItems;
import net.larsmans.infinitybuttons.compat.galosphere.GalosphereBlocks;
import net.larsmans.infinitybuttons.compat.galosphere.GalosphereItems;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedBlocks;
import net.larsmans.infinitybuttons.compat.handcrafted.HandcraftedItems;
import net.larsmans.infinitybuttons.compat.lootr.LootrBlocks;
import net.larsmans.infinitybuttons.compat.lootr.LootrItems;
import net.larsmans.infinitybuttons.compat.mcwlights.McwLightsBlocks;
import net.larsmans.infinitybuttons.compat.mcwlights.McwLightsItems;
import net.larsmans.infinitybuttons.compat.mynethersdelight.MyNethersDelightBlocks;
import net.larsmans.infinitybuttons.compat.mynethersdelight.MyNethersDelightItems;
import net.larsmans.infinitybuttons.compat.regionsunexplored.RegionsUnexploredBlocks;
import net.larsmans.infinitybuttons.compat.regionsunexplored.RegionsUnexploredItems;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesBlocks;
import net.larsmans.infinitybuttons.compat.supplementaries.SupplementariesItems;
//? if neoforge {
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightForestBlocks;
import net.larsmans.infinitybuttons.compat.twilightforest.TwilightForestItems;
//?}
import net.larsmans.infinitybuttons.compat.waystones.WaystonesBlocks;
import net.larsmans.infinitybuttons.compat.waystones.WaystonesItems;
import net.larsmans.infinitybuttons.item.InfinityButtonsItems;
import net.larsmans.infinitybuttons.item.SafeEmergencyButtonItem;
import net.larsmans.infinitybuttons.registry.IBRegistrationHelpers;
import net.larsmans.infinitybuttons.registry.IBRegistry;
import net.larsmans.infinitybuttons.registry.RegistryEntry;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
//? if >=1.21.4 {
/*import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
*///?}
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
//? if >=1.21.5 {
/*import net.minecraft.world.item.component.TooltipDisplay;
*///?}
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import java.io.IOException;
import java.lang.reflect.Field;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;
import java.util.function.Supplier;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

@ExtendWith(MinecraftTestBootstrapExtension.class)
class HoverTextBlockItemBridgeTest {

    private static final Set<String> REQUIRED_COMPAT_HOVER_BUTTONS = Set.of(
            // Biomes O' Plenty: 6 FallingButton + 4 BopFantasyButton
            "white_sand_button",
            "white_sand_large_button",
            "orange_sand_button",
            "orange_sand_large_button",
            "black_sand_button",
            "black_sand_large_button",
            "glowshroom_button",
            "rose_quartz_button",
            "flesh_button",
            "brimstone_fumarole_button",
            // Supplementaries: 3 SupplementariesMechanismButton
            "faucet_button",
            "crank_button",
            "hourglass_button"
    );

    @Test
    void testCreateAndRegisterBlockItemAndSafeEmergencyButtonForwardHoverText() {
        Component lineOne = Component.literal("Synthetic hover text line 1");
        Component lineTwo = Component.literal("Synthetic hover text line 2");

        Block hoverBlock = constructTestBlock(
                () -> new SyntheticHoverBlock(testBlockProperties("test_synthetic_hover_block"), List.of(lineOne, lineTwo))
        );
        Block plainBlock = constructTestBlock(
                () -> new Block(testBlockProperties("test_synthetic_plain_block"))
        );

        BlockItem hoverItem = constructTestItem(
                () -> IBRegistrationHelpers.createBlockItem(hoverBlock, IBRegistrationHelpers.blockItemProperties("test_synthetic_hover_block"))
        );
        BlockItem plainItem = constructTestItem(
                () -> IBRegistrationHelpers.createBlockItem(plainBlock, IBRegistrationHelpers.blockItemProperties("test_synthetic_plain_block"))
        );
        SafeEmergencyButtonItem safeItem = constructTestItem(
                () -> new SafeEmergencyButtonItem(hoverBlock, IBRegistrationHelpers.blockItemProperties("test_synthetic_safe_hover_block"))
        );

        IBRegistry<Block> testBlocks = IBRegistry.create(Registries.BLOCK, InfinityButtons.MOD_ID);
        IBRegistry<Item> testItems = IBRegistry.create(Registries.ITEM, InfinityButtons.MOD_ID);
        RegistryEntry<Block> registeredHoverBlock = testBlocks.register("test_registered_hover_block", () -> hoverBlock);
        RegistryEntry<Item> registeredHoverItemEntry = IBRegistrationHelpers.registerBlockItem(
                testItems,
                "test_registered_hover_block",
                registeredHoverBlock
        );
        Item registeredHoverItem = instantiateItemWithBoundBlock(registeredHoverBlock, hoverBlock, registeredHoverItemEntry);

        assertSame(hoverBlock, hoverItem.getBlock());
        assertSame(plainBlock, plainItem.getBlock());
        assertSame(hoverBlock, safeItem.getBlock());
        assertEquals(BlockItem.class, plainItem.getClass(),
                "Non-HoverTextBlock must use standard BlockItem");

        //? if >=1.21.5 {
        /*assertInstanceOf(IBRegistrationHelpers.HoverTextBlockItem.class, hoverItem,
                "HoverTextBlock must be wrapped in HoverTextBlockItem on >=1.21.5");
        assertInstanceOf(IBRegistrationHelpers.HoverTextBlockItem.class, registeredHoverItem,
                "IBRegistrationHelpers.registerBlockItem must wrap HoverTextBlock in HoverTextBlockItem on >=1.21.5");

        List<Component> createCaptured = new ArrayList<>();
        hoverItem.appendHoverText(
                new ItemStack(hoverItem),
                Item.TooltipContext.EMPTY,
                TooltipDisplay.DEFAULT,
                createCaptured::add,
                TooltipFlag.NORMAL
        );
        assertEquals(List.of(lineOne, lineTwo), createCaptured,
                "HoverTextBlockItem must forward all lines from HoverTextBlock.appendHoverText");

        List<Component> registeredCaptured = new ArrayList<>();
        registeredHoverItem.appendHoverText(
                new ItemStack(registeredHoverItem),
                Item.TooltipContext.EMPTY,
                TooltipDisplay.DEFAULT,
                registeredCaptured::add,
                TooltipFlag.NORMAL
        );
        assertEquals(List.of(lineOne, lineTwo), registeredCaptured,
                "registerBlockItem item must forward all lines from HoverTextBlock.appendHoverText");

        List<Component> safeCaptured = new ArrayList<>();
        safeItem.appendHoverText(
                new ItemStack(safeItem),
                Item.TooltipContext.EMPTY,
                TooltipDisplay.DEFAULT,
                safeCaptured::add,
                TooltipFlag.NORMAL
        );
        assertEquals(List.of(lineOne, lineTwo), safeCaptured,
                "SafeEmergencyButtonItem must forward all lines via shared IBRegistrationHelpers.appendBlockHoverText");
        *///?} else {
        assertEquals(BlockItem.class, hoverItem.getClass(),
                "On <1.21.5 createBlockItem must return standard BlockItem");
        assertEquals(BlockItem.class, registeredHoverItem.getClass(),
                "On <1.21.5 registerBlockItem must return standard BlockItem");
        //?}
    }

    @Test
    void testAllMainAndCompatHoverTextBlockItemsUseUnifiedBridge() {
        List<RegistryPair> registryPairs = new ArrayList<>(List.of(
                new RegistryPair("main", InfinityButtonsBlocks.BLOCKS, InfinityButtonsItems.ITEMS),
                new RegistryPair("create", CreateBlocks.BLOCKS, CreateItems.ITEMS),
                new RegistryPair("mynethersdelight", MyNethersDelightBlocks.BLOCKS, MyNethersDelightItems.ITEMS),
                new RegistryPair("bop", BopBlocks.BLOCKS, BopItems.ITEMS),
                new RegistryPair("supplementaries", SupplementariesBlocks.BLOCKS, SupplementariesItems.ITEMS),
                new RegistryPair("farmersdelight", FarmersDelightBlocks.BLOCKS, FarmersDelightItems.ITEMS),
                new RegistryPair("handcrafted", HandcraftedBlocks.BLOCKS, HandcraftedItems.ITEMS),
                new RegistryPair("waystones", WaystonesBlocks.BLOCKS, WaystonesItems.ITEMS),
                new RegistryPair("anotherfurniture", AnotherFurnitureBlocks.BLOCKS, AnotherFurnitureItems.ITEMS),
                new RegistryPair("deeperdarker", DeeperDarkerBlocks.BLOCKS, DeeperDarkerItems.ITEMS),
                new RegistryPair("exposure", ExposureBlocks.BLOCKS, ExposureItems.ITEMS),
                new RegistryPair("aether", AetherBlocks.BLOCKS, AetherItems.ITEMS),
                new RegistryPair("tomsstorage", TomsStorageBlocks.BLOCKS, TomsStorageItems.ITEMS),
                new RegistryPair("lootr", LootrBlocks.BLOCKS, LootrItems.ITEMS),
                new RegistryPair("friendsandfoes", FriendsAndFoesBlocks.BLOCKS, FriendsAndFoesItems.ITEMS),
                new RegistryPair("mcwlights", McwLightsBlocks.BLOCKS, McwLightsItems.ITEMS),
                new RegistryPair("galosphere", GalosphereBlocks.BLOCKS, GalosphereItems.ITEMS),
                new RegistryPair("cobblemon", CobblemonBlocks.BLOCKS, CobblemonItems.ITEMS),
                new RegistryPair("vinery", VineryBlocks.BLOCKS, VineryItems.ITEMS),
                new RegistryPair("ad_astra", AdAstraBlocks.BLOCKS, AdAstraItems.ITEMS),
                new RegistryPair("eternal_starlight", EternalStarlightBlocks.BLOCKS, EternalStarlightItems.ITEMS),
                new RegistryPair("regions_unexplored", RegionsUnexploredBlocks.BLOCKS, RegionsUnexploredItems.ITEMS),
                new RegistryPair("biomeswevegone", BwgBlocks.BLOCKS, BwgItems.ITEMS),
                new RegistryPair("the_bumblezone", BumblezoneBlocks.BLOCKS, BumblezoneItems.ITEMS),
                new RegistryPair("cookingforblockheads", CookingForBlockheadsBlocks.BLOCKS, CookingForBlockheadsItems.ITEMS),
                new RegistryPair("mcwfurnitures", McwFurnituresBlocks.BLOCKS, McwFurnituresItems.ITEMS),
                new RegistryPair("storagedrawers", StorageDrawersBlocks.BLOCKS, StorageDrawersItems.ITEMS),
                new RegistryPair("fishofthieves", FishOfThievesBlocks.BLOCKS, FishOfThievesItems.ITEMS),
                new RegistryPair("pfm", PfmCompatBlocks.BLOCKS, PfmCompatItems.ITEMS),
                new RegistryPair("toughasnails", ToughAsNailsCompatBlocks.BLOCKS, ToughAsNailsCompatItems.ITEMS),
                new RegistryPair("magnumtorch", MagnumTorchBlocks.BLOCKS, MagnumTorchItems.ITEMS),
                new RegistryPair("torchmaster", TorchMasterBlocks.BLOCKS, TorchMasterItems.ITEMS)
        ));
        //? if neoforge {
        registryPairs.add(new RegistryPair("twilightforest", TwilightForestBlocks.BLOCKS, TwilightForestItems.ITEMS));
        //?}

        Set<String> verifiedHoverTextPaths = new TreeSet<>();

        for (RegistryPair pair : registryPairs) {
            Map<String, RegistryEntry<? extends Block>> blocksByPath = new LinkedHashMap<>();
            for (RegistryEntry<? extends Block> blockEntry : pair.blocks().getEntries()) {
                blocksByPath.put(blockEntry.getId().getPath(), blockEntry);
            }

            for (RegistryEntry<? extends Item> itemEntry : pair.items().getEntries()) {
                String path = itemEntry.getId().getPath();
                RegistryEntry<? extends Block> blockEntry = blocksByPath.get(path);
                if (blockEntry == null) {
                    continue;
                }

                Block block = constructTestBlock(blockEntry::createUnregisteredInstance);
                if (!(block instanceof HoverTextBlock)) {
                    continue;
                }

                verifiedHoverTextPaths.add(path);
                Item item = instantiateItemWithBoundBlock(blockEntry, block, itemEntry);
                BlockItem blockItem = assertInstanceOf(
                        BlockItem.class,
                        item,
                        () -> pair.module() + ":" + path + " must be registered as a BlockItem"
                );
                assertSame(block, blockItem.getBlock(),
                        () -> pair.module() + ":" + path + " BlockItem must reference its registered block");

                if (block instanceof SafeEmergencyButton) {
                    assertInstanceOf(
                            SafeEmergencyButtonItem.class,
                            item,
                            () -> pair.module() + ":" + path + " must use SafeEmergencyButtonItem"
                    );
                } else {
                    //? if >=1.21.5 {
                    /*assertInstanceOf(
                            IBRegistrationHelpers.HoverTextBlockItem.class,
                            item,
                            () -> pair.module() + ":" + path + " must use IBRegistrationHelpers.HoverTextBlockItem on >=1.21.5"
                    );
                    *///?} else {
                    assertEquals(
                            BlockItem.class,
                            item.getClass(),
                            () -> pair.module() + ":" + path + " must use standard BlockItem on <1.21.5"
                    );
                    //?}
                }
            }
        }

        for (String requiredCompatButton : REQUIRED_COMPAT_HOVER_BUTTONS) {
            assertTrue(
                    verifiedHoverTextPaths.contains(requiredCompatButton),
                    () -> "Expected compat HoverTextBlock button to be discovered and verified: " + requiredCompatButton
            );
        }
        assertTrue(verifiedHoverTextPaths.contains("diamond_button"),
                "Expected main mod HoverTextBlock diamond_button to be verified");
        assertTrue(verifiedHoverTextPaths.contains("red_safe_emergency_button"),
                "Expected main mod SafeEmergencyButton red_safe_emergency_button to be verified");
    }

    @Test
    void testCompatBlockFactoryRegisterMetalFamilyInheritsHoverTextBridge() {
        CompatBlockFactory factory = CompatBlockFactory.create("hovertest");
        CompatMaterialSet metal = factory.registerMetalFamily("test_brass", MapColor.GOLD, true, true);

        RegistryEntry<Block> buttonEntry = metal.button().orElseThrow();
        RegistryEntry<Item> buttonItemEntry = metal.buttonItem().orElseThrow();
        RegistryEntry<Block> largeButtonEntry = metal.largeButton().orElseThrow();
        RegistryEntry<Item> largeButtonItemEntry = metal.largeButtonItem().orElseThrow();

        Block button = constructTestBlock(buttonEntry::createUnregisteredInstance);
        Block largeButton = constructTestBlock(largeButtonEntry::createUnregisteredInstance);
        assertInstanceOf(ArrowButton.class, button);
        assertInstanceOf(ArrowButton.class, largeButton);
        assertInstanceOf(HoverTextBlock.class, button);
        assertInstanceOf(HoverTextBlock.class, largeButton);

        Item buttonItem = instantiateItemWithBoundBlock(buttonEntry, button, buttonItemEntry);
        Item largeButtonItem = instantiateItemWithBoundBlock(largeButtonEntry, largeButton, largeButtonItemEntry);

        //? if >=1.21.5 {
        /*assertInstanceOf(IBRegistrationHelpers.HoverTextBlockItem.class, buttonItem,
                "registerMetalFamily ArrowButton item must inherit HoverTextBlockItem bridge on >=1.21.5");
        assertInstanceOf(IBRegistrationHelpers.HoverTextBlockItem.class, largeButtonItem,
                "registerMetalFamily large ArrowButton item must inherit HoverTextBlockItem bridge on >=1.21.5");
        *///?} else {
        assertEquals(BlockItem.class, buttonItem.getClass(),
                "registerMetalFamily ArrowButton item must use standard BlockItem on <1.21.5");
        assertEquals(BlockItem.class, largeButtonItem.getClass(),
                "registerMetalFamily large ArrowButton item must use standard BlockItem on <1.21.5");
        //?}
    }

    @Test
    void testNoProductionClassBypassesUnifiedBlockItemFactory() throws IOException {
        Path repoRoot = findRepositoryRoot();
        Path mainJavaRoot = repoRoot.resolve("src/main/java");

        List<String> bareBlockItemViolations = new ArrayList<>();
        List<String> duplicateTooltipDisplayViolations = new ArrayList<>();

        try (Stream<Path> walk = Files.walk(mainJavaRoot)) {
            List<Path> javaFiles = walk.filter(Files::isRegularFile)
                    .filter(path -> path.toString().endsWith(".java"))
                    .sorted()
                    .toList();

            for (Path javaFile : javaFiles) {
                String relativePath = repoRoot.relativize(javaFile).toString().replace('\\', '/');
                String content = Files.readString(javaFile, StandardCharsets.UTF_8);

                if (content.contains("new BlockItem(")
                        && !relativePath.endsWith("/registry/IBRegistrationHelpers.java")) {
                    bareBlockItemViolations.add(relativePath);
                }

                if (content.contains("TooltipDisplay")
                        && !relativePath.endsWith("/registry/IBRegistrationHelpers.java")
                        && !relativePath.endsWith("/item/SafeEmergencyButtonItem.java")) {
                    duplicateTooltipDisplayViolations.add(relativePath);
                }
            }
        }

        assertTrue(
                bareBlockItemViolations.isEmpty(),
                "Found direct `new BlockItem(...)` bypassing IBRegistrationHelpers: " + bareBlockItemViolations
        );
        assertTrue(
                duplicateTooltipDisplayViolations.isEmpty(),
                "Found duplicated >=1.21.5 TooltipDisplay bridge outside IBRegistrationHelpers/SafeEmergencyButtonItem: "
                        + duplicateTooltipDisplayViolations
        );
    }

    private static BlockBehaviour.Properties testBlockProperties(String name) {
        BlockBehaviour.Properties props = BlockBehaviour.Properties.of();
        //? if >=1.21.4 {
        /*props.setId(ResourceKey.create(Registries.BLOCK, ResourceLocation.fromNamespaceAndPath(InfinityButtons.MOD_ID, name)));
        *///?}
        return props;
    }

    private static Item instantiateItemWithBoundBlock(
            RegistryEntry<? extends Block> blockEntry,
            Block block,
            RegistryEntry<? extends Item> itemEntry
    ) {
        try {
            Field boundValueField = RegistryEntry.class.getDeclaredField("boundValue");
            boundValueField.setAccessible(true);
            Object previous = boundValueField.get(blockEntry);
            boundValueField.set(blockEntry, block);
            try {
                return constructTestItem(itemEntry::createUnregisteredInstance);
            } finally {
                boundValueField.set(blockEntry, previous);
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to bind temporary block on RegistryEntry " + blockEntry.getId(), e);
        }
    }

    private static <T extends Block> T constructTestBlock(Supplier<T> factory) {
        return constructOnFrozenRegistry(BuiltInRegistries.BLOCK, factory);
    }

    private static <T extends Item> T constructTestItem(Supplier<T> factory) {
        return constructOnFrozenRegistry(BuiltInRegistries.ITEM, factory);
    }

    private static <T> T constructOnFrozenRegistry(Object registry, Supplier<T> factory) {
        if (!(registry instanceof MappedRegistry<?> mappedRegistry)) {
            return factory.get();
        }
        try {
            Field frozenField = MappedRegistry.class.getDeclaredField("frozen");
            frozenField.setAccessible(true);
            boolean wasFrozen = frozenField.getBoolean(mappedRegistry);
            if (!wasFrozen) {
                return factory.get();
            }
            Field intrusiveField = MappedRegistry.class.getDeclaredField("unregisteredIntrusiveHolders");
            intrusiveField.setAccessible(true);
            frozenField.setBoolean(mappedRegistry, false);
            try {
                T instance = factory.get();
                Object holders = intrusiveField.get(mappedRegistry);
                if (holders instanceof Map<?, ?> holderMap) {
                    holderMap.remove(instance);
                }
                return instance;
            } finally {
                frozenField.setBoolean(mappedRegistry, true);
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Failed to construct test entry on frozen registry", e);
        }
    }

    private static Path findRepositoryRoot() {
        Path dir = Path.of("").toAbsolutePath();
        while (dir != null) {
            if (Files.isRegularFile(dir.resolve("stonecutter.gradle"))
                    && Files.isDirectory(dir.resolve("src/main/java"))) {
                return dir;
            }
            dir = dir.getParent();
        }
        throw new IllegalStateException("Could not locate repository root from " + Path.of("").toAbsolutePath());
    }

    private record RegistryPair(String module, IBRegistry<Block> blocks, IBRegistry<Item> items) {
    }

    private static final class SyntheticHoverBlock extends Block implements HoverTextBlock {
        private final List<Component> lines;

        private SyntheticHoverBlock(Properties properties, List<Component> lines) {
            super(properties);
            this.lines = lines;
        }

        @Override
        public void appendHoverText(ItemStack stack, Item.TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
            tooltip.addAll(this.lines);
        }
    }
}
